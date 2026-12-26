/**
 * Sample service used to test ContextGuard PSI context extraction
 * and the verify-and-retry loop in the sandbox IDE.
 *
 * Two functions:
 * one that triggers the plugin's fail → retry → pass loop
 * (wait until you see the TODO:
 * marker in the DemoDeterministicLlmClient!)
 *
 * and one clean function so you can see the difference in PSI context size vs. the full file.
 */
data class UserProfile(val id: String, val name: String, val email: String)

class SampleService {

        private val cache = mutableMapOf<String, UserProfile>()

        fun findUserOrPlaceholder(id: String): UserProfile {
            val cached = cache[id]
            if (cached != null) {
                return cached
            }
            return UserProfile(id = id, name = "Guest", email = "guest@example.com")
        }

        fun formatGreeting(user: UserProfile): String {
            val display = user.name.trim().ifEmpty { "Developer" }
            return "Hello, $display!"
        }

        fun helperPaddingOne(): Int = 1 + 2 + 3
        fun helperPaddingTwo(): Int = 4 + 5 + 6
        fun helperPaddingThree(): Int = 7 + 8 + 9
}