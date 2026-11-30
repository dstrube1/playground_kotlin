//AgentTraceToolWindowFactory
//Builds the UI panel inside the tool window and renders live updates from the trace state

//Constructs the Swing UI content for the ContextGuard Trace tool window (a scrollable read-only text area) and subscribes to AgentTraceState so the trace log, verification status, and proposed patch update automatically whenever a run completes.

package com.contextguard.plugin

import com.intellij.openapi.project.Project
import com.intellij.openapi.wm.ToolWindow
import com.intellij.openapi.wm.ToolWindowFactory
import java.awt.BorderLayout
import javax.swing.JPanel
import javax.swing.JScrollPane
import javax.swing.JTextArea

object AgentTraceState {
    private val listeners = mutableListOf<(AgentRunResult) -> Unit>()
    private var latestResult: AgentRunResult? = null

    fun update(project: Project, result: AgentRunResult) {
        latestResult = result
        listeners.forEach { it(result) }
    }

    fun subscribe(onUpdate: (AgentRunResult) -> Unit) {
        listeners += onUpdate
        latestResult?.let(onUpdate)
    }
}

class AgentTraceToolWindowFactory : com.intellij.openapi.wm.ToolWindowFactory {
    override fun createToolWindowContent(project: Project, toolWindow: com.intellij.openapi.wm.ToolWindow) {
        val textArea = JTextArea().apply {
            isEditable = false
            lineWrap = true
            wrapStyleWord = true
            text = "Place your cursor in code and run 'Fix & Verify with PSI Context' (Alt+Shift+G or right-click)."
        }

        val panel = JPanel(BorderLayout()).apply {
            add(JScrollPane(textArea), BorderLayout.CENTER)
        }

        AgentTraceState.subscribe { result ->
            textArea.text = buildString {
                appendLine("Status: ${if (result.success) "VERIFIED" else "NEEDS REVIEW"} (Attempts: ${result.attempts})")
                appendLine("=== Agent Trace ===")
                result.events.forEach { event ->
                    appendLine("[${event.stage}] ${event.detail}")
                }
                appendLine()
                appendLine("=== Proposed Patch ===")
                appendLine(result.finalProposal)
            }
        }

        val content = toolWindow.contentManager.factory.createContent(panel, "Trace", false)
        toolWindow.contentManager.addContent(content)
    }
}
