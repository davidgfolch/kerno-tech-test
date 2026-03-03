package ai.testSuggest.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Analysis(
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
data class Analyses(
    @SerialName("testSuggestions")
    val analyses: List<Analysis>
)
