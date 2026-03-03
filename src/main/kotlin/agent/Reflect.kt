package agent

import ai.koog.prompt.llm.LLModel

fun main() {
    println("--- LLModel properties/methods ---")
    val llmClass = LLModel::class
    println("Is Sealed? ${llmClass.isSealed}")
    llmClass.members.forEach { member ->
        println("${member.name}: ${member.returnType}")
    }
}
