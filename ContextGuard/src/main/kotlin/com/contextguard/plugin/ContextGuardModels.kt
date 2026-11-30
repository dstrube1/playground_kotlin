//ContextGuardModels
//Data models for the extracted PSI context, trace steps, and run result

package com.contextguard.plugin

data class PsiContextBundle(
    val filePath: String,
    val languageId: String,
    val enclosingSymbol: String,
    val selectedOrCaretSnippet: String,
    val enclosingBlockText: String,
    val referencedDeclarations: List<String>,
    val fullFileCharCount: Int,
    val psiContextCharCount: Int
)

data class TraceEvent(
    val stage: String,
    val detail: String
)

data class AgentRunResult(
    val success: Boolean,
    val finalProposal: String,
    val attempts: Int,
    val events: List<TraceEvent>
)
