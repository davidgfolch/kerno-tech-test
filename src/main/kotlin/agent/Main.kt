package agent

import agent.models.TestSuggestion
import com.github.ajalt.clikt.core.CliktCommand
import com.github.ajalt.clikt.parameters.arguments.argument
import com.github.ajalt.clikt.parameters.options.default
import com.github.ajalt.clikt.parameters.options.option
import kotlinx.coroutines.runBlocking

class TestSuggestionCli : CliktCommand(name = "test-suggestion-agent") {
    val targetPath by argument(help = "File or directory path to analyze")
    val output by option("-o", "--output", help = "Output markdown file path").default("test-suggestions-report.md")

    override fun run() {
        println("Initializing agent...")
        val files = scanFiles(targetPath)
        if (files.isEmpty())
            return
        val agent = TestSuggestionAgent(buildProjectContext(files))
        val mdBuilder = MarkdownBuilder(TestSuggestionAgent.MODEL.toString(), output)
        runBlocking {
            for (file in files) {
                processFile(agent, file, mdBuilder)
            }
        }
        mdBuilder.save()
    }

    suspend fun processFile(agent: TestSuggestionAgent, file: ScannedFile, mdBuilder: MarkdownBuilder) {
        try {
            println("Analyzing ${file.path}...")
            val agentRes = agent.analyze(file.content)
            if (agentRes.testSuggestions.isEmpty()) {
                println("No suggestions found for ${file.path}")
                return
            }
            logSuggestions(file, agentRes.testSuggestions)
            mdBuilder.addSuggestions(file.name, file.path, agentRes.testSuggestions)
        } catch (e: Exception) {
            println("❌ Failed to analyze ${file.path}: ${e.message}")
        }
    }


    private fun logSuggestions(file: ScannedFile, testSuggestions: List<TestSuggestion>) {
        println("Suggestions for ${file.path}:")
        for (s in testSuggestions) {
            println("  - [${s.priority}] ${s.testName} (${s.category})")
            println("    ${s.description}")
            println("    Reasoning: ${s.reasoning}")
        }
    }

    private fun scanFiles(targetPath: String): List<ScannedFile> {
        val files = CodeScanner.scan(targetPath)
        println(if (files.isEmpty()) "No Kotlin/Java files found at $targetPath" else "Found ${files.size} files to analyze.")
        return files
    }

    private fun buildProjectContext(files: List<ScannedFile>): String {
        val builder = StringBuilder()
        files.forEach { f -> builder.appendLine(f.path) }
        return builder.toString()
    }


}

fun main(args: Array<String>) = TestSuggestionCli().main(args)
