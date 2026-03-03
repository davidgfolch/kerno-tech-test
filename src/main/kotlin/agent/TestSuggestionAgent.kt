package agent

import agent.models.TestSuggestionsResult
import ai.koog.agents.core.agent.AIAgent
import ai.koog.agents.core.agent.functionalStrategy
import ai.koog.agents.core.dsl.extension.asAssistantMessage
import ai.koog.agents.core.dsl.extension.requestLLM
import ai.koog.prompt.executor.llms.all.simpleOllamaAIExecutor
import ai.koog.prompt.llm.OllamaModels
import kotlinx.serialization.json.Json

class TestSuggestionAgent() {

    private val systemPromptMsg = """
        You are an expert software test engineer. 
        Your task is to analyze source code and suggest meaningful test cases.
        The quality of suggestions matters more than quantity. Focus on real edge cases and business logic.
        
        Respond ONLY with a valid JSON object matching this schema, no other text:
        {
          "testSuggestions": [
            {
              "testName": "String",
              "description": "String",
              "category": "String (happy path | edge case | error handling | boundary condition)",
              "priority": "String (high | medium | low)"
            }
          ]
        }
    """.trimIndent()

    // Using the functionalStrategy as per docs
    private val strategy = functionalStrategy<String, String> { input ->
        // Instruct the agent using system prompt context implicitly or just prepend it to the user input
        // since functionalStrategy is high-level. 
        // We'll pass the full context in the input for simplicity:
        val response = requestLLM("$systemPromptMsg\n\nCode to analyze:\n\n```kotlin\n$input\n```\n\nProvide the test suggestions in JSON.")
        response.asAssistantMessage().content
    }

    suspend fun analyze(code: String): TestSuggestionsResult {
        println("Analyzing code with model 'OllamaModels.Meta.LLAMA_3_2'...")
        
        val agent = AIAgent(
            promptExecutor = simpleOllamaAIExecutor(),
            llmModel = OllamaModels.Meta.LLAMA_3_2,
            strategy = strategy
        )
        val responseString = agent.run(code)
        var cleanJson = responseString.trim()
        val startBrace = cleanJson.indexOf('{')
        val endBrace = cleanJson.lastIndexOf('}')
        if (startBrace != -1 && endBrace != -1 && startBrace < endBrace) {
            cleanJson = cleanJson.substring(startBrace, endBrace + 1)
        } else {
            return TestSuggestionsResult(emptyList())
        }
        return decode(cleanJson, responseString)
    }

    private fun decode(cleanJson: String, responseString: String): TestSuggestionsResult {
        return try {
            val format = Json { ignoreUnknownKeys = true; coerceInputValues = true }
            format.decodeFromString(TestSuggestionsResult.serializer(), cleanJson)
        } catch (e: Exception) {
            println("Failed to parse JSON. Raw response: $responseString")
            TestSuggestionsResult(emptyList())
        }
    }

    companion object {
        val MODEL = OllamaModels.Meta.LLAMA_3_2
    }
}
