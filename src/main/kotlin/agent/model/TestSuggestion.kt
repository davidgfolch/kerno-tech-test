package agent.model

import kotlinx.serialization.Serializable

@Serializable
data class TestSuggestion(
    val testName: String,
    val description: String,
    val category: String,
    val priority: String,
    val reasoning: String
) {
    fun log(): String {
        return """
        - [$priority] $testName ($category)
            $description
           Reasoning: $reasoning"""
    }
}

@Serializable
data class TestSuggestionsResult(
    val testSuggestions: List<TestSuggestion>
)
