import { ts } from '@openapi-generator-plus/template-utils'
import { KotlinModelContext } from '../types'
import { generatedBy } from '../frag/generatedBy'

/** The `File` support class that holds the content of a file and its original name. */
export function file(ctx: KotlinModelContext): string {
	const root = ctx.root
	return ts`
/*
 * ${generatedBy(root)}
 */

package ${root.supportPackage}

/**
 * A file that the client sends, such as a binary part of a multipart body.
 *
 * Give the file's original name when you know it. A multipart part declares the name as its filename, and some servers
 * treat a part as an uploaded file only when it has a filename.
 */
@kotlinx.serialization.Serializable
data class File(
    /** The content of the file. */
    val data: kotlin.ByteArray,
    /** The original name of the file, when it is known. When it is null, a multipart part does not declare a filename. */
    val filename: kotlin.String? = null,
)${root.isJavaSerializable ? ' : java.io.Serializable' : ''} {

    /** The \`filename\` parameter of a multipart part's \`Content-Disposition\` header, or null when the file does not have a name. */
    internal val contentDispositionFilename: kotlin.String?
        get() = filename?.let { "filename=\\"" + it.replace("\\"", "%22").replace("\\r", "%0D").replace("\\n", "%0A") + "\\"" }

    override fun equals(other: Any?): kotlin.Boolean =
        this === other || (other is File && data.contentEquals(other.data) && filename == other.filename)

    override fun hashCode(): kotlin.Int = 31 * data.contentHashCode() + (filename?.hashCode() ?: 0)
}
`
}
