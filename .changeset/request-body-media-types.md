---
"@openapi-generator-plus/kotlin-client-generator": minor
---

Add a function for each further media type of a request body

An operation's function sends the first media type of its request body, as before. Each further media type with a different body type now gets its own function, such as `updateProfileMultipart` for `multipart/form-data`, which sends that media type to the same path. Before, the client could not send the further media types.
