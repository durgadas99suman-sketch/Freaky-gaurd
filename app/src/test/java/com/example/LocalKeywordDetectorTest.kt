package com.example

import android.text.InputType
import com.example.domain.LocalKeywordDetector
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class LocalKeywordDetectorTest {

    private val sampleKeywords = listOf("porn", "pornhub", "nsfw", "onlyfans", "rule 34")

    @Test
    fun `detects exact keyword and domain boundaries case insensitively`() {
        assertEquals("porn", LocalKeywordDetector.findMatch("Search PORN", sampleKeywords))
        assertEquals("pornhub", LocalKeywordDetector.findMatch("pornhub.com", sampleKeywords))
        assertEquals("rule 34", LocalKeywordDetector.findMatch("check rule 34", sampleKeywords))
    }

    @Test
    fun `ignores innocent substrings inside unrelated words`() {
        assertNull(LocalKeywordDetector.findMatch("popcorn snack", sampleKeywords))
        assertNull(LocalKeywordDetector.findMatch("weather forecast", sampleKeywords))
    }

    @Test
    fun `identifies password and pin variations as sensitive`() {
        assertTrue(
            LocalKeywordDetector.isSensitiveInputField(
                InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
            )
        )
        assertTrue(
            LocalKeywordDetector.isSensitiveInputField(
                InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_WEB_PASSWORD
            )
        )
        assertTrue(
            LocalKeywordDetector.isSensitiveInputField(
                InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
            )
        )
        assertTrue(
            LocalKeywordDetector.isSensitiveInputField(
                InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_VARIATION_PASSWORD
            )
        )
        assertFalse(
            LocalKeywordDetector.isSensitiveInputField(
                InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_URI
            )
        )
    }
}
