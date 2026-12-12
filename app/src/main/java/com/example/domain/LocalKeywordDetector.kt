package com.example.domain

import android.text.InputType

object LocalKeywordDetector {
    fun isSensitiveInputField(inputType: Int): Boolean {
        val inputClass = inputType and InputType.TYPE_MASK_CLASS
        val variation = inputType and InputType.TYPE_MASK_VARIATION

        return when (inputClass) {
            InputType.TYPE_CLASS_TEXT -> {
                variation == InputType.TYPE_TEXT_VARIATION_PASSWORD ||
                    variation == InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD ||
                    variation == InputType.TYPE_TEXT_VARIATION_WEB_PASSWORD
            }
            InputType.TYPE_CLASS_NUMBER -> {
                variation == InputType.TYPE_NUMBER_VARIATION_PASSWORD
            }
            else -> false
        }
    }

    fun findMatch(buffer: String, activeKeywords: List<String>): String? {
        if (buffer.isBlank() || activeKeywords.isEmpty()) return null
        val normalizedBuffer = buffer.lowercase().replace(Regex("\\s+"), " ")
        for (rawKeyword in activeKeywords) {
            val keyword = rawKeyword.lowercase().trim()
            if (keyword.isEmpty()) continue
            val escaped = Regex.escape(keyword)
            val pattern = Regex("(^|[^a-z0-9])$escaped($|[^a-z0-9])")
            if (pattern.containsMatchIn(normalizedBuffer)) {
                return keyword
            }
        }
        return null
    }
}
