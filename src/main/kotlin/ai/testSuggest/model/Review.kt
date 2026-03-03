package ai.testSuggest.model

data class Review(
    val fileName: String,
    val filePath: String,
    val testName: String,
    val priority: String,
    val category: String,
    val description: String,
    val reasoning: String
) {
    companion object {
        fun from(fileName: String, path: String, analysis: Analysis): Review {
            return Review(
                fileName = fileName.normalize(),
                filePath = path.normalize(),
                testName = analysis.testName.normalize(),
                priority = analysis.priority.normalize(),
                category = analysis.category.normalize(),
                description = analysis.description.normalize(),
                reasoning = analysis.reasoning.normalize()
            )
        }

        private fun String.normalize(): String {
            return this.replace("|", "\\|").replace("\n", " ")
        }

    }
}
