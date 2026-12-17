package com.etraveli.wanderlist.testutil

import com.etraveli.wanderlist.data.remote.AppJson
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.MockRequestHandleScope
import io.ktor.client.engine.mock.respond
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.HttpRequestData
import io.ktor.client.request.HttpResponseData
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import io.ktor.serialization.kotlinx.json.json

/**
 * A pretend internet. MockEngine replaces the real network engine (OkHttp): the app code runs
 * unchanged, but every request is answered by [handler], a lambda that you write in the test.
 * The rest of the client is configured like createHttpClient() in the app.
 */
fun mockHttpClient(handler: suspend MockRequestHandleScope.(HttpRequestData) -> HttpResponseData): HttpClient =
    HttpClient(MockEngine(handler)) {
        expectSuccess = true // HTTP 4xx and 5xx become exceptions, like in the app
        install(ContentNegotiation) { json(AppJson) }
    }

/** An answer with a JSON text. The content type matters: without it ContentNegotiation does not parse it. */
fun MockRequestHandleScope.respondJson(
    json: String,
    status: HttpStatusCode = HttpStatusCode.OK,
): HttpResponseData = respond(
    content = json,
    status = status,
    headers = headersOf(HttpHeaders.ContentType, "application/json"),
)
