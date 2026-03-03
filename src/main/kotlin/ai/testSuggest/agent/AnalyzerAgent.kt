package ai.testSuggest.agent

import ai.testSuggest.model.Analyses
import ai.testSuggest.util.OutputParser.Companion.cleanOutput
import ai.testSuggest.util.OutputParser.Companion.decode
import ai.koog.agents.core.agent.AIAgent
import ai.koog.agents.core.agent.functionalStrategy
import ai.koog.agents.core.dsl.extension.asAssistantMessage
import ai.koog.agents.core.dsl.extension.requestLLM
import ai.koog.prompt.executor.llms.all.simpleOllamaAIExecutor
import ai.koog.prompt.llm.LLModel

class AnalyzerAgent(val model: LLModel, projectContext: String) {

    init {
        println("Using model '$model'...")
    }

    private val systemPromptMsg = """
        You are an expert software test engineer, specializing in Kotlin and backend systems. 
        Your task is to analyze source code for a Room Reservation System and suggest meaningful test cases.
        The quality of suggestions matters more than quantity. Focus on real edge cases, domain invariants, and business logic.
        Do NOT suggest trivial tests like simple null checks or basic getter/setter tests unless they have specific business implications.

        Here is the overall directory structure to give you context on the project:
        ```text
        $projectContext
        ```
        
        Respond ONLY with a valid JSON object matching this schema, no other text or explanation outside of the JSON. If you return markdown, ensure the valid JSON is inside the markdown code block.
        {
          "testSuggestions": [
            {
              "testName": "String (descriptive, following common convention e.g., 'should fail when reservation overlaps' or 'calculatePrice_withStackableDiscounts_appliesCorrectly')",
              "description": "String (what the test verifies and why it matters)",
              "category": "String (strictly one of: happy path, edge case, error handling, boundary condition)",
              "priority": "String ((high | medium | low) with brief justification)",
              "reasoning": "String (explain the specific business rule or domain logic this test targets based on the code)"
            }
          ]
        }
    """.trimIndent()

    private val strategy = functionalStrategy<String, String> { input ->
        requestLLM(
            "$systemPromptMsg\n\n" +
                    "Now analyze the following Kotlin file and provide test suggestions based strictly on its contents. " +
                    "Consider how it interacts with the rest of the Room Reservation System.\n\n" +
                    "```kotlin\n$input\n```\n\n" +
                    "Provide the test suggestions in JSON."
        ).asAssistantMessage().content
    }

    suspend fun analyze(code: String): Analyses {
        return decode(
            cleanOutput(
                AIAgent(
                    promptExecutor = simpleOllamaAIExecutor(),
                    llmModel = model,
                    strategy = strategy
                ).run(code)
            )
        )
    }

}
