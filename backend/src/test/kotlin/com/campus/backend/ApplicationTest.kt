package com.campus.backend

import io.ktor.client.request.get
import io.ktor.client.statement.bodyAsText
import io.ktor.http.HttpStatusCode
import io.ktor.server.testing.testApplication
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonArray
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ApplicationTest {
    @Test
    fun `get devices by room returns filtered list`() = testApplication {
        application { module() }
        val body = client.get("/devices?room=教一-101").bodyAsText()
        val arr = Json.parseToJsonElement(body).jsonArray
        assertEquals(2, arr.size)
        assertTrue(body.contains("投影仪"))
    }

    @Test
    fun `get devices with unknown room returns empty array`() = testApplication {
        application { module() }
        val body = client.get("/devices?room=不存在的教室").bodyAsText()
        val arr = Json.parseToJsonElement(body).jsonArray
        assertEquals(0, arr.size)
    }

    @Test
    fun `get device by id`() = testApplication {
        application { module() }
        val body = client.get("/devices/D101").bodyAsText()
        assertTrue(body.contains("D101"))
    }

    @Test
    fun `get unknown device returns 404`() = testApplication {
        application { module() }
        val response = client.get("/devices/NOT_EXIST")
        assertEquals(HttpStatusCode.NotFound, response.status)
    }
}
