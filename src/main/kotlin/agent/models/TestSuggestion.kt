package agent.models

import kotlinx.serialization.Serializable

@Serializable
data class TestSuggestion(
    val testName: String,
    val description: String,
    val category: String,
    val priority: String
)

@Serializable
data class TestSuggestionsResult(
    val testSuggestions: List<TestSuggestion>
)
