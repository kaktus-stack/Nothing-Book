package com.kaktus.nothingbook.data

import kotlinx.serialization.Serializable
import java.util.UUID

@Serializable
data class Note(
    val id: String = UUID.randomUUID().toString(),
    val title: String = "",
    val content: String = "",
    val isPinned: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
) {
    val isBlank: Boolean
        get() = title.isBlank() && content.isBlank()

    fun wordCount(): Int {
        val combined = "$title $content".trim()
        if (combined.isEmpty()) return 0
        return combined.split(Regex("\\s+")).count { it.isNotEmpty() }
    }

    fun charCount(): Int = title.length + content.length
}

object NoteChecklistHelper {
    private val UNCHECKED_PREFIX = "- [ ] "
    private val CHECKED_PREFIX = "- [x] "

    /**
     * Toggles checklist state or adds/removes a checklist prefix on the line at [cursorPosition].
     * Returns pair of (updatedContent, newCursorPosition).
     */
    fun toggleChecklistOnCurrentLine(text: String, cursorPosition: Int): Pair<String, Int> {
        val safeCursor = cursorPosition.coerceIn(0, text.length)
        val lineStart = text.lastIndexOf('\n', startIndex = (safeCursor - 1).coerceAtLeast(0))
            .let { if (it == -1) 0 else it + 1 }
        val lineEnd = text.indexOf('\n', startIndex = safeCursor)
            .let { if (it == -1) text.length else it }

        val line = text.substring(lineStart, lineEnd)
        val (newLine, delta) = when {
            line.startsWith(UNCHECKED_PREFIX) -> {
                CHECKED_PREFIX + line.removePrefix(UNCHECKED_PREFIX) to 0
            }
            line.startsWith(CHECKED_PREFIX) -> {
                line.removePrefix(CHECKED_PREFIX) to -CHECKED_PREFIX.length
            }
            else -> {
                UNCHECKED_PREFIX + line to UNCHECKED_PREFIX.length
            }
        }

        val updated = buildString(text.length + delta) {
            append(text, 0, lineStart)
            append(newLine)
            append(text, lineEnd, text.length)
        }
        val newCursor = (safeCursor + delta).coerceIn(lineStart, lineStart + newLine.length)
        return updated to newCursor
    }

    /**
     * Toggles a specific line index between unchecked `- [ ] ` and checked `- [x] `.
     */
    fun toggleChecklistAtLineIndex(text: String, lineIndex: Int): String {
        val lines = text.split('\n').toMutableList()
        if (lineIndex !in lines.indices) return text
        val line = lines[lineIndex]
        lines[lineIndex] = when {
            line.startsWith(UNCHECKED_PREFIX) -> CHECKED_PREFIX + line.removePrefix(UNCHECKED_PREFIX)
            line.startsWith(CHECKED_PREFIX) -> UNCHECKED_PREFIX + line.removePrefix(CHECKED_PREFIX)
            else -> line
        }
        return lines.joinToString("\n")
    }
}
