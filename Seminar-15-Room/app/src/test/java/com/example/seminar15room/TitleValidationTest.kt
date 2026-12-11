package com.example.seminar15room

import org.junit.Assert.*
import org.junit.Test

class TitleValidationTest {
    private fun validateTitle(value: String): String {
        val clean = value.trim()
        require(clean.isNotEmpty()) { "Title cannot be blank." }
        require(clean.length <= 100) { "Title must be 100 characters or fewer." }
        return clean
    }

    @Test fun blankTitleIsRejected() {
        try { validateTitle("   "); fail("Expected validation error") }
        catch (e: IllegalArgumentException) { assertEquals("Title cannot be blank.", e.message) }
    }

    @Test fun titleIsTrimmed() {
        assertEquals("Hello", validateTitle("  Hello  "))
    }

    @Test fun longTitleIsRejected() {
        try { validateTitle("x".repeat(101)); fail("Expected validation error") }
        catch (e: IllegalArgumentException) { assertTrue(e.message!!.contains("100")) }
    }
}
