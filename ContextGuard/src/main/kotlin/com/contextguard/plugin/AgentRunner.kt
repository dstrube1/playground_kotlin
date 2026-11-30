//AgentRunner
//Implements the Context -> Generate -> Verify -> Retry (1x) loop with a clean `LlmClient` and `Verifier` interface so you can swap in a real LLM endpoint or project-specific check anytime

package com.contextguard.plugin

interface LlmClient {
    fun proposeFix(context: PsiContextBundle, previousAttempt: String?, verificationFeedback: String?): String
}

interface CodeVerifier {
    /** Returns null if verification passes, or a concise error message if it fails. */
    fun verify(candidateCode: String, context: PsiContextBundle): String?
}

/**
 * Deterministic local/offline stub so live demos work without network or API keys.
 * Replace or wrap with an HTTP client when you want real model calls.
 */
class DemoDeterministicLlmClient : LlmClient {
    override fun proposeFix(
        context: PsiContextBundle,
        previousAttempt: String?,
        verificationFeedback: String?
    ): String {
        val base = context.selectedOrCaretSnippet.ifBlank { context.enclosingBlockText }
        return if (previousAttempt == null) {
            // Intentional first-pass draft for demoing the verification + retry loop
            "// Draft fix for ${context.enclosingSymbol}\n$base\n// TODO: check edge case"
        } else {
            // Second pass incorporates verification feedback
            "// Verified fix for ${context.enclosingSymbol} (addressed: ${verificationFeedback?.take(120)})\n$base"
        }
    }
}

class BasicSyntaxVerifier : CodeVerifier {
    override fun verify(candidateCode: String, context: PsiContextBundle): String? {
        val openBraces = candidateCode.count { it == '{' }
        val closeBraces = candidateCode.count { it == '}' }
        if (openBraces != closeBraces) {
            return "Unbalanced braces: '{' count ($openBraces) != '}' count ($closeBraces)"
        }
        if (candidateCode.contains("TODO:", ignoreCase = true)) {
            return "Verification gate rejected remaining TODO marker in proposed patch."
        }
        return null
    }
}

class AgentRunner(
    private val llmClient: LlmClient = DemoDeterministicLlmClient(),
    private val verifier: CodeVerifier = BasicSyntaxVerifier(),
    private val maxRetries: Int = 1
) {
    fun run(context: PsiContextBundle): AgentRunResult {
        val events = mutableListOf<TraceEvent>()
        val savingsPct = if (context.fullFileCharCount > 0) {
            ((1.0 - (context.psiContextCharCount.toDouble() / context.fullFileCharCount)) * 100)
                .toInt()
                .coerceIn(0, 99)
        } else {
            0
        }

        events += TraceEvent(
            stage = "PSI_CONTEXT",
            detail = "Symbol='${context.enclosingSymbol}', refs=${context.referencedDeclarations.size}, " +
                "context=${context.psiContextCharCount} chars vs full file=${context.fullFileCharCount} chars (~$savingsPct% smaller)"
        )

        var previousProposal: String? = null
        var feedback: String? = null

        for (attempt in 1..(maxRetries + 1)) {
            events += TraceEvent(
                stage = "GENERATE (Attempt $attempt)",
                detail = if (feedback == null) "Generating candidate patch from PSI context"
                else "Re-generating patch using verification error: $feedback"
            )

            val proposal = llmClient.proposeFix(context, previousProposal, feedback)
            previousProposal = proposal

            val verificationError = verifier.verify(proposal, context)
            if (verificationError == null) {
                events += TraceEvent(
                    stage = "VERIFY_PASS",
                    detail = "Candidate passed verification on attempt $attempt."
                )
                return AgentRunResult(
                    success = true,
                    finalProposal = proposal,
                    attempts = attempt,
                    events = events
                )
            } else {
                feedback = verificationError
                events += TraceEvent(
                    stage = "VERIFY_FAIL",
                    detail = "Attempt $attempt failed verification: $verificationError"
                )
            }
        }

        return AgentRunResult(
            success = false,
            finalProposal = previousProposal.orEmpty(),
            attempts = maxRetries + 1,
            events = events
        )
    }
}
