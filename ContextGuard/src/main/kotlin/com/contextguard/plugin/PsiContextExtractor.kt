//PsiContextExtractor
//Extracts targeted PSI context under `ReadAction` instead of blindly dumping the whole file

/*
Program Structure Interface is the IDE’s live, semantic representation of your code — essentially a rich syntax tree (PsiFile → PsiElement nodes) layered on top of the files in your project. Instead of treating code as plain text or raw strings, PSI lets a plugin understand structure and meaning directly:
	- Find the exact scope at the user's cursor (e.g., walking up from a variable token to its enclosing method or class via PsiTreeUtil).
	- Resolve references across files (e.g., jumping from a function call to its declaration via elem.reference?.resolve()).
	- Inspect and safely edit code in a way that respects language syntax, formatting, and undo history.

For the ContextGuard plugin, using PSI instead of regex or dumping whole files into an LLM prompt is what makes the context extraction accurate and compact, and directly mirrors what IntelliJ-based IDEs rely on under the hood.
*/

package com.contextguard.plugin

import com.intellij.openapi.application.ReadAction
import com.intellij.openapi.editor.Editor
import com.intellij.psi.PsiElement
import com.intellij.psi.PsiFile
import com.intellij.psi.PsiNamedElement
import com.intellij.psi.util.PsiTreeUtil

object PsiContextExtractor {

    fun extract(psiFile: PsiFile, editor: Editor): PsiContextBundle {
        return ReadAction.compute<PsiContextBundle, RuntimeException> {
            val fullText = psiFile.text
            val caretOffset = editor.caretModel.offset.coerceIn(0, fullText.length)
            val elementAtCaret: PsiElement? = psiFile.findElementAt(caretOffset)

            val selection = editor.selectionModel.selectedText
            val snippet = when {
                !selection.isNullOrBlank() -> selection
                elementAtCaret != null -> findReasonableScope(elementAtCaret).text
                else -> ""
            }

            val scopeElement = elementAtCaret?.let { findReasonableScope(it) } ?: psiFile
            val namedParent = PsiTreeUtil.getParentOfType(elementAtCaret, PsiNamedElement::class.java, false)
            val symbolName = namedParent?.name ?: psiFile.name

            val references = collectResolvedDeclarations(scopeElement, psiFile)
            val compactContext = buildString {
                appendLine("File: ${psiFile.virtualFile?.path ?: psiFile.name}")
                appendLine("Enclosing Symbol: $symbolName")
                appendLine("--- Target Snippet ---")
                appendLine(snippet.take(2_000))
                if (references.isNotEmpty()) {
                    appendLine("--- Referenced Declarations ---")
                    references.forEach { appendLine(it.take(600)) }
                }
            }

            PsiContextBundle(
                filePath = psiFile.virtualFile?.path ?: psiFile.name,
                languageId = psiFile.language.id,
                enclosingSymbol = symbolName,
                selectedOrCaretSnippet = snippet,
                enclosingBlockText = scopeElement.text.take(4_000),
                referencedDeclarations = references,
                fullFileCharCount = fullText.length,
                psiContextCharCount = compactContext.length
            )
        }
    }

    private fun findReasonableScope(element: PsiElement): PsiElement {
        // Walk up a few PSI levels so we get a meaningful block/declaration rather than a single token
        var current: PsiElement = element
        repeat(4) {
            val parent = current.parent ?: return@repeat
            if (parent is PsiFile) return@repeat
            if (parent.textLength <= 4_000) {
                current = parent
            }
        }
        return current
    }

    private fun collectResolvedDeclarations(root: PsiElement, currentFile: PsiFile): List<String> {
        val seen = LinkedHashSet<String>()
        PsiTreeUtil.processElements(root) { elem ->
            val target = elem.reference?.resolve() ?: return@processElements true
            if (target.containingFile != currentFile) {
                val summary = "${target.javaClass.simpleName}: ${target.text.lineSequence().take(5).joinToString(" ")}"
                seen.add(summary.take(500))
            }
            seen.size < 6
        }
        return seen.toList()
    }
}
