# ContextGuard
## A minimal IntelliJ IDEA plugin that:

1. Extracts Program Structure Interface (PSI) context around the caret (enclosing function/class, resolved references, and file path) inside a `ReadAction`, and estimates context size vs. sending the full file.
2. Runs a Fix & Verify loop (using a pluggable `LlmClient` with a deterministic Offline / Mock mode so your demo never breaks on Wi-Fi or API keys, plus a real OpenAI-compatible HTTP hook you can wire up in 10 lines).
3. Verifies the candidate code with a pluggable `Verifier` (checking basic syntax / PSI validity or a project check / command, with 1 automatic retry if verification fails) and logs the trace to a Tool Window.

```
contextguard-plugin/
├── build.gradle.kts
├── settings.gradle.kts
└── src/main/
    ├── kotlin/com/contextguard/plugin/
    │   ├── ContextGuardModels.kt
    │   ├── PsiContextExtractor.kt
    │   ├── AgentRunner.kt
    │   ├── FixWithContextAction.kt
    │   └── AgentTraceToolWindowFactory.kt
    └── resources/META-INF/
        └── plugin.xml
```

Once these files are in place, open a terminal in the project root and run:
> ./gradlew runIde

This builds the plugin and launches a sandboxed IntelliJ IDEA window where you can open any file, press Alt+Shift+G (or right-click -> Fix & Verify with PSI Context), and watch the trace appear in the ContextGuard Trace tool window.

In the project where this plugin is to be used, first confirm the plugin is installed:
> Preferences -> Plugins -> Installed
> Confirm ContextGuard Agent is installed and enabled

Then execute the Action:
```
Command + Shift + A
```
Then enter "Fix & Verify with PSI Context"
