/*
 * Calls each function of the operations in fixtures/request-body-variants.yml against a local
 * recording server, and checks that each function sends its own media type.
 *
 * Run by request-body-variants.spec.ts. It exits with an error when a check fails.
 */

package check

import com.example.kotlin.api.NotesApi
import com.example.kotlin.api.ProfileApi
import com.example.kotlin.api.model.Note
import com.example.kotlin.api.model.NoteForm
import com.example.kotlin.api.model.ProfileImageUpload
import com.example.kotlin.api.model.UserProfilePatch
import com.example.kotlin.api.support.Configuration
import com.sun.net.httpserver.HttpServer
import kotlinx.coroutines.runBlocking
import java.net.InetSocketAddress

/** A request that the server received. */
class Recorded(val method: String, val rawPath: String, val contentType: String?, val body: String)

fun check(condition: Boolean, message: String) {
    if (!condition) {
        throw IllegalStateException(message)
    }
}

fun main() = runBlocking {
    val recorded = mutableListOf<Recorded>()

    val server = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0)
    server.createContext("/") { exchange ->
        recorded.add(Recorded(exchange.requestMethod, exchange.requestURI.rawPath, exchange.requestHeaders.getFirst("Content-Type"), exchange.requestBody.readBytes().decodeToString()))
        exchange.sendResponseHeaders(204, -1)
        exchange.close()
    }
    server.start()

    try {
        val configuration = Configuration(basePath = "http://127.0.0.1:${server.address.port}/")
        val profile = ProfileApi(configuration)
        val notes = NotesApi(configuration)

        /* The first content keeps the operation's function, and sends JSON */
        profile.updateProfile(requestBody = UserProfilePatch(name = "Kim")).getOrThrow()
        val json = recorded.last()
        check(json.method == "PUT" && json.rawPath == "/profile", "json request: ${json.method} ${json.rawPath}")
        check(json.contentType?.startsWith("application/json") == true, "json content type: ${json.contentType}")
        check(json.body == """{"name":"Kim"}""", "json body: ${json.body}")

        /* The multipart content has its own function, which sends the same operation as multipart, and the file part has a filename */
        profile.updateProfileMultipart(requestBody = ProfileImageUpload.MultipartFormData(
            image = ProfileImageUpload.MultipartFormData.ImagePart(value = "jpeg".encodeToByteArray()),
        )).getOrThrow()
        val multipart = recorded.last()
        check(multipart.method == "PUT" && multipart.rawPath == "/profile", "multipart request: ${multipart.method} ${multipart.rawPath}")
        check(multipart.contentType?.startsWith("multipart/form-data; boundary=") == true, "multipart content type: ${multipart.contentType}")
        check(multipart.body.contains("name=\"image\""), "multipart part name: ${multipart.body}")
        check(multipart.body.contains("filename=\"image\""), "multipart filename: ${multipart.body}")
        check(multipart.body.contains("jpeg"), "multipart part value: ${multipart.body}")

        /* The form content sends a form-url-encoded body */
        notes.createNoteForm(requestBody = NoteForm(title = "a b")).getOrThrow()
        val form = recorded.last()
        check(form.method == "POST" && form.rawPath == "/notes", "form request: ${form.method} ${form.rawPath}")
        check(form.contentType?.startsWith("application/x-www-form-urlencoded") == true, "form content type: ${form.contentType}")
        check(form.body == "title=a+b", "form body: ${form.body}")

        /* The text content sends a text body */
        notes.createNoteText(requestBody = "hello").getOrThrow()
        val text = recorded.last()
        check(text.contentType?.startsWith("text/plain") == true, "text content type: ${text.contentType}")
        check(text.body == "hello", "text body: ${text.body}")

        /* The original function of an operation with more than one further content still sends JSON */
        notes.createNote(requestBody = Note(text = "n")).getOrThrow()
        val noteJson = recorded.last()
        check(noteJson.contentType?.startsWith("application/json") == true, "note json content type: ${noteJson.contentType}")
        check(noteJson.body == """{"text":"n"}""", "note json body: ${noteJson.body}")
    } finally {
        server.stop(0)
    }
}
