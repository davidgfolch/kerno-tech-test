package agent

import agent.model.SuggestionRow
import agent.model.TestSuggestion
import agent.model.TestSuggestionsResult
import agent.util.CodeScanner.buildProjectContext
import agent.util.CodeScanner.scanFiles
import agent.util.MarkdownBuilder
import agent.util.ScannedFile
import ai.koog.prompt.llm.OllamaModels
import com.github.ajalt.clikt.core.CliktCommand
import com.github.ajalt.clikt.parameters.arguments.argument
import com.github.ajalt.clikt.parameters.options.default
import com.github.ajalt.clikt.parameters.options.option
import kotlinx.coroutines.runBlocking
import java.util.*

class TestSuggestionCli : CliktCommand(name = "test-suggestion-agent") {
    val targetPath by argument(help = "File or directory path to analyze")
    val output by option("-o", "--output", help = "Output markdown file path").default("test-suggestions-report.md")

    companion object {
        val MODEL = OllamaModels.Meta.LLAMA_3_2
    }

    private val rows = mutableListOf<SuggestionRow>()

    override fun run() {
        val files = scanFiles(targetPath)
        if (files.isEmpty())
            return
        val suggestAgent = TestSuggestionAgent(MODEL, buildProjectContext(files))
        val reviewAgent = TestReviewAgent(MODEL)
        runBlocking {
            files.forEach { file ->
                processFile(suggestAgent, reviewAgent, file).ifPresent { res ->
                    logSuggestions(file, res.testSuggestions)
                    res.testSuggestions
                        .map { SuggestionRow.from(file.name, file.path, it) }
                        .forEach { rows.add(it) }
                }
            }
        }
        MarkdownBuilder.build(MODEL.toString(), output, rows)
    }

    fun logSuggestions(file: ScannedFile, testSuggestions: List<TestSuggestion>) =
        println("Suggestions for ${file.path}: ${testSuggestions.map { it.log() }}")

    suspend fun processFile(
        agent: TestSuggestionAgent,
        reviewAgent: TestReviewAgent,
        file: ScannedFile
    ): Optional<TestSuggestionsResult> {
        try {
            println("Analyzing ${file.path}...")
            val result = agent.analyze(file.content)
            if (result.testSuggestions.isEmpty()) {
                println("No suggestions found for ${file.path}")
                return Optional.empty()
            }
            println("Reviewing suggestions for ${file.path}...")
            val refinedRes = reviewAgent.review(file.content, result)
            if (refinedRes.testSuggestions.isEmpty()) {
                println("No suggestions passed review for ${file.path}")
                return Optional.empty()
            }
            return Optional.of(refinedRes)
        } catch (e: Exception) {
            println("❌ Failed to analyze ${file.path}: ${e.message}")
        }
        return Optional.empty()
    }

}

fun main(args: Array<String>) = TestSuggestionCli().main(args)
