import ai.koog.prompt.executor.clients.openai.OpenAILLMClient
import ai.koog.prompt.executor.clients.openai.OpenAIClientSettings
import ai.koog.prompt.dsl.Prompt

fun main() {
    println("--- OpenAILLMClient Constructors ---")
    OpenAILLMClient::class.constructors.forEach {
        println(it.parameters.joinToString(", ") { p -> "${p.name}: ${p.type}" })
    }
    println("--- OpenAIClientSettings Constructors ---")
    OpenAIClientSettings::class.constructors.forEach {
        println(it.parameters.joinToString(", ") { p -> "${p.name}: ${p.type}" })
    }
}
