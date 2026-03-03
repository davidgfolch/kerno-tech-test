package agent.model

data class SuggestionRow(
    val fileName: String,
    val filePath: String,
    val testName: String,
    val priority: String,
    val category: String,
    val description: String,
    val reasoning: String
) {
    companion object {
        fun from(fileName: String, path: String, testSuggestion: TestSuggestion): agent.model.SuggestionRow {
            return SuggestionRow(
                fileName = fileName.normalize(),
                filePath = path.normalize(),
                testName = testSuggestion.testName.normalize(),
                priority = testSuggestion.priority.normalize(),
                category = testSuggestion.category.normalize(),
                description = testSuggestion.description.normalize(),
                reasoning = testSuggestion.reasoning.normalize()
            )
        }

        private fun String.normalize(): String {
            return this.replace("|", "\\|").replace("\n", " ")
        }

    }
}
