package com.susankhya.foundation.session

import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class InMemorySessionStorageTest {
    @Test
    fun `round trip and clear values`() = runBlocking {
        val storage = InMemorySessionStorage()
        val session = StoredSession(id = "session-1", payload = "token-123")
        storage.save(session)
        assertEquals(session.payload, storage.read()?.payload)

        storage.clear()
        assertNull(storage.read())
    }
}
