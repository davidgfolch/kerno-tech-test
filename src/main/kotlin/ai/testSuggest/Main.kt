package ai.testSuggest

import ai.testSuggest.model.Review
import ai.testSuggest.model.Analysis
import ai.testSuggest.model.Analyses
import ai.testSuggest.util.CodeScanner.scanFiles
import ai.testSuggest.util.MarkdownBuilder
import ai.testSuggest.util.ScannedFile
import ai.koog.prompt.llm.OllamaModels
import ai.testSuggest.agent.AnalyzerAgent
import ai.testSuggest.agent.ReviewerAgent
import ai.testSuggest.util.CodeScanner.buildProjectContext
import com.github.ajalt.clikt.core.CliktCommand
import com.github.ajalt.clikt.parameters.arguments.argument
import com.github.ajalt.clikt.parameters.options.default
import com.github.ajalt.clikt.parameters.options.option
import kotlinx.coroutines.runBlocking
import java.util.*
import kotlin.system.exitProcess

class TestSuggestionCli : CliktCommand(name = "test-suggestion-agent") {
    private val targetPath by argument(help = "File or directory path to analyze")
    private val output by option("-o", "--output", help = "Output markdown file path").default("test-suggestions-report.md")

    private val files = scanFiles(targetPath)
    init {
        if (files.isEmpty())
            exitProcess(-1)
    }

    private val model = OllamaModels.Meta.LLAMA_3_2
    private val analyzerAgent = AnalyzerAgent(model, buildProjectContext(files))
    private val reviewerAgent = ReviewerAgent(model)

    override fun run() {
        val rows = mutableListOf<Review>()
        runBlocking {
            files.forEach { file ->
                processFile(file).ifPresent { result ->
                    logSuggestions(file, result.analyses)
                    addRow(rows, file, result)
                }
            }
        }
        MarkdownBuilder.build(model.toString(), output, rows)
    }

    private suspend fun processFile(file: ScannedFile): Optional<Analyses> {
        try {
            val analysis = analyze(file)
            return if (analysis.isPresent) review(file, analysis.get()) else analysis
        } catch (e: Exception) {
            println("❌ Failed to analyze ${file.path}: ${e.message}")
        }
        return Optional.empty()
    }

    private suspend fun analyze(file: ScannedFile): Optional<Analyses> {
        println("Analyzing ${file.path}...")
        val result = analyzerAgent.analyze(file.content)
        return Optional.ofNullable(if (result.analyses.isEmpty()) {
            println("No suggestions found for ${file.path}")
            null
        } else result)
    }

    private suspend fun review(file: ScannedFile, result: Analyses): Optional<Analyses> {
        println("Reviewing suggestions for ${file.path}...")
        val refinedRes = reviewerAgent.review(file.content, result)
        return Optional.ofNullable(if (refinedRes.analyses.isEmpty()) {
            println("No suggestions passed review for ${file.path}")
            null
        } else refinedRes)
    }

    private fun addRow(rows: MutableList<Review>, file: ScannedFile, res: Analyses) {
        res.analyses.map {
            Review.from(file.name, file.path, it)
        }.forEach { rows.add(it) }
    }

    private fun logSuggestions(file: ScannedFile, analyses: List<Analysis>) =
        println("Suggestions for ${file.path}: ${analyses.map { it.log() }}")

}

fun main(args: Array<String>) = TestSuggestionCli().main(args)
