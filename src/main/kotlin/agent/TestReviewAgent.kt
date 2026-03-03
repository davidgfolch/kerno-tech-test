package agent

import agent.model.TestSuggestionsResult
import agent.util.OutputParser.Companion.cleanOutput
import agent.util.OutputParser.Companion.decode
import ai.koog.agents.core.agent.AIAgent
import ai.koog.agents.core.agent.functionalStrategy
import ai.koog.agents.core.dsl.extension.asAssistantMessage
import ai.koog.agents.core.dsl.extension.requestLLM
import ai.koog.prompt.executor.llms.all.simpleOllamaAIExecutor
import ai.koog.prompt.llm.LLModel
import kotlinx.serialization.json.Json

class TestReviewAgent(val model: LLModel) {

    init {
        println("Using model '${model}' for Review Agent...")
    }

    private val systemPromptMsg = """
        You are an expert QA Software Architect, specializing in Kotlin and backend systems.
        Your task is to review a provided list of test suggestions for a Room Reservation System.
        Your goal is to FILTER, REFINE, and ENRICH these suggestions based on strict quality constraints:
        1. Usefulness: Eliminate trivial tests (e.g., basic getter/setter).
        2. Real Edge Cases: Ensure they address non-trivial scenarios (e.g., concurrency, critical null boundaries, time transitions).
        3. Business Logic Relevance: Ensure they explicitly reference domain invariants rather than technical trivialities.

        Instructions:
        - Analyze the original Kotlin file.
        - Review the provided initial list of test suggestions (in JSON format).
        - Drop any superficial suggestions.
        - Modify, improve, or replace suggestions to heavily focus on core business logic constraints and real edge cases.
        - The resulting list must be a concise set of high-impact test suggestions.
        
        Respond ONLY with a valid JSON object matching this schema, no other text or explanation outside of the JSON. If you return markdown, ensure the valid JSON is inside the markdown code block.
        {
          "testSuggestions": [
            {
              "testName": "String",
              "description": "String",
              "category": "String (strictly one of: happy path, edge case, error handling, boundary condition)",
              "priority": "String ((high | medium | low) with brief justification)",
              "reasoning": "String"
            }
          ]
        }
    """.trimIndent()

    private val strategy = functionalStrategy<Pair<String, TestSuggestionsResult>, String> { input ->
        val code = input.first
        val suggestionsJson = try {
            Json.encodeToString(input.second)
        } catch (e: Exception) {
            "{}"
        }

        val response = requestLLM(
            "${systemPromptMsg}\n\n" +
                    "### SOURCE CODE\n```kotlin\n${code}\n```\n\n" +
                    "### INITIAL TEST SUGGESTIONS\n```json\n${suggestionsJson}\n```\n\n" +
                    "Provide ONLY the final filtered and refined JSON."
        )
        response.asAssistantMessage().content
    }

    suspend fun review(code: String, rawSuggestions: TestSuggestionsResult): TestSuggestionsResult {
        return decode(
            cleanOutput(
                AIAgent(
                    promptExecutor = simpleOllamaAIExecutor(),
                    llmModel = model,
                    strategy = strategy
                ).run(Pair(code, rawSuggestions))
            )
        )
    }

}
