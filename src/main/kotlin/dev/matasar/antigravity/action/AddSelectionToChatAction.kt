package dev.matasar.antigravity.action

import com.intellij.openapi.actionSystem.ActionUpdateThread
import com.intellij.openapi.actionSystem.AnAction
import com.intellij.openapi.actionSystem.AnActionEvent
import com.intellij.openapi.actionSystem.CommonDataKeys
import com.intellij.openapi.components.service
import dev.matasar.antigravity.service.AntigravityCompanionService

// Icon is declared on the <action> element in plugin.xml so the IDE can resolve it without
// touching this class.
class AddSelectionToChatAction : AnAction(
    "Add Selection to Antigravity CLI",
    "Paste the selected code into the Antigravity CLI prompt",
    null,
) {
    override fun getActionUpdateThread(): ActionUpdateThread = ActionUpdateThread.BGT

    override fun update(e: AnActionEvent) {
        val project = e.project
        val editor = e.getData(CommonDataKeys.EDITOR)
        e.presentation.isEnabledAndVisible =
            project != null && editor?.selectionModel?.hasSelection() == true
    }

    override fun actionPerformed(e: AnActionEvent) {
        val project = e.project ?: return
        val editor = e.getData(CommonDataKeys.EDITOR) ?: return
        val service = project.service<AntigravityCompanionService>()
        val formatted = service.formatSelection(editor) ?: return
        service.sendSelectionToChat(formatted)
    }
}
