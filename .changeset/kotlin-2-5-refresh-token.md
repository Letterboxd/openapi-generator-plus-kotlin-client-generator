---
"@openapi-generator-plus/kotlin-client-generator": patch
---

Compile `OAuthAccessTokenManager` with Kotlin 2.5. `refreshToken(requestData)` now declares its `Result<Unit>` return type, because Kotlin 2.5 rejects `return` in an expression body with an implicit type. The generated version catalog now uses Kotlin 2.5.0.
