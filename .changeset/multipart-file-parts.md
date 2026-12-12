---
"@openapi-generator-plus/kotlin-client-generator": major
---

Send each binary part of a multipart body as a `File`, with the filename that the caller gives

A binary part of a `multipart/form-data` body is now a part object whose `value` is the new `File` support class, which holds the content and an optional filename. The part declares the filename only when the `File` has one. Before, the value was a `ByteArray`, and the part always declared the part's name as its filename.

With `@openapi-generator-plus/core` 2.35.0 or later, every binary part is a part object with a `File` value, whatever its content type, and a required multipart request body is non-optional. With an earlier core, only a part of type `application/octet-stream` is a part object.

Callers must change. Wrap the content of each binary part in `File(data)`, or `File(data, filename = "photo.jpg")` to declare a filename. A part that was a plain `ByteArray`, because its content type was not `application/octet-stream`, is now its part object.
