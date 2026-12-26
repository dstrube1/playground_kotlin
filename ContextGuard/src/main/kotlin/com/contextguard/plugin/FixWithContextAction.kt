//FixWithContextAction
//Connects the editor action (Alt+Shift+G or right-click menu), extracts the PSI context, runs the agent loop off the UI thread via a Task.Backgroundable (ProgressManager), and pushes the resulting trace into AgentTraceState while bringing the ContextGuard Trace tool window into view on the UI thread

package com.contextguard.plugin

import com.intellij.openapi.actionSystem.AnAction
import com.intellij.openapi.actionSystem.AnActionEvent
import com.intellij.openapi.actionSystem.CommonDataKeys
import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.progress.ProgressIndicator
import com.intellij.openapi.progress.ProgressManager
import com.intellij.openapi.progress.Task
import com.intellij.openapi.wm.ToolWindowManager
import com.intellij.openapi.actionSystem.ActionUpdateThread

class FixWithContextAction : AnAction() {

	override fun getActionUpdateThread(): ActionUpdateThread {
        return ActionUpdateThread.BGT
    }

    override fun actionPerformed(e: AnActionEvent) {
        val project = e.getData(CommonDataKeys.PROJECT) ?: return
        val editor = e.getData(CommonDataKeys.EDITOR) ?: return
        val psiFile = e.getData(CommonDataKeys.PSI_FILE) ?: return

        val contextBundle = PsiContextExtractor.extract(psiFile, editor)
        val runner = AgentRunner()

        ProgressManager.getInstance().run(object : Task.Backgroundable(project, "ContextGuard: Analyzing & Verifying", false) {
            override fun run(indicator: ProgressIndicator) {
                indicator.isIndeterminate = true
                val result = runner.run(contextBundle)

                ApplicationManager.getApplication().invokeLater {
                    AgentTraceState.update(project, result)
                    val toolWindow = ToolWindowManager.getInstance(project).getToolWindow("ContextGuard Trace")
                    toolWindow?.show()
                }
            }
        })
    }

    override fun update(e: AnActionEvent) {
        val hasContext = e.getData(CommonDataKeys.PROJECT) != null &&
            e.getData(CommonDataKeys.EDITOR) != null &&
            e.getData(CommonDataKeys.PSI_FILE) != null
        e.presentation.isEnabledAndVisible = hasContext
    }
}

