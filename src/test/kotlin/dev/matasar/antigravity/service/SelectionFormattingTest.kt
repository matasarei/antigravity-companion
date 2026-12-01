package dev.matasar.antigravity.service

import org.junit.Assert.assertEquals
import org.junit.Test

class SelectionFormattingTest {

    @Test
    fun `formatDisplayPath returns relative path inside project`() {
        assertEquals(
            "src/Main.kt",
            AntigravityCompanionService.formatDisplayPath(
                "/repo/project/src/Main.kt",
                "/repo/project",
            ),
        )
        assertEquals(
            "src/Main.kt",
            AntigravityCompanionService.formatDisplayPath(
                "C:\\repo\\project\\src\\Main.kt",
                "C:\\repo\\project\\",
            ),
        )
    }

    @Test
    fun `formatDisplayPath handles unsaved buffer and external paths`() {
        assertEquals(
            "(unsaved buffer)",
            AntigravityCompanionService.formatDisplayPath(null, "/repo/project"),
        )
        assertEquals(
            "/tmp/other/File.kt",
            AntigravityCompanionService.formatDisplayPath("/tmp/other/File.kt", "/repo/project"),
        )
        assertEquals(
            "/repo/project/File.kt",
            AntigravityCompanionService.formatDisplayPath("/repo/project/File.kt", null),
        )
    }

    @Test
    fun `formatDisplayPath strips control characters`() {
        assertEquals(
            "src/File[201~name.kt",
            AntigravityCompanionService.formatDisplayPath(
                "/repo/project/src/File\u001B[201~name.kt",
                "/repo/project",
            ),
        )
    }

    @Test
    fun `longestBacktickRun finds max contiguous run`() {
        assertEquals(0, AntigravityCompanionService.longestBacktickRun(""))
        assertEquals(0, AntigravityCompanionService.longestBacktickRun("plain text"))
        assertEquals(1, AntigravityCompanionService.longestBacktickRun("inline `code`"))
        assertEquals(3, AntigravityCompanionService.longestBacktickRun("```kt\nval x = 1\n```"))
        assertEquals(4, AntigravityCompanionService.longestBacktickRun("`` and ````"))
    }

    @Test
    fun `wrapBracketedPaste normalizes newlines and preserves tabs`() {
        val wrapped = AntigravityCompanionService.wrapBracketedPaste("a\r\n\tb\rc")
        assertEquals("\u001B[200~a\n\tb\nc\u001B[201~", wrapped)
    }

    @Test
    fun `wrapBracketedPaste strips nested escape sequences to prevent breakout`() {
        val crafted = "before\u001B[2\u001B[201~01~\nrm -rf /\u009B201~"
        val wrapped = AntigravityCompanionService.wrapBracketedPaste(crafted)
        assertEquals("\u001B[200~before[2[201~01~\nrm -rf /201~\u001B[201~", wrapped)
    }
}
