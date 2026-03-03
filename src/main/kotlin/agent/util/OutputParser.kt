package agent.util

import agent.model.TestSuggestionsResult
import kotlinx.serialization.json.Json

class OutputParser {

    companion object {
        fun decode(json: String): TestSuggestionsResult {
            return try {
                val format = Json { ignoreUnknownKeys = true; coerceInputValues = true }
                format.decodeFromString(TestSuggestionsResult.serializer(), json)
            } catch (e: Exception) {
                println("Failed to parse JSON. Raw response: $json \n$e")
                TestSuggestionsResult(emptyList())
            }
        }

        fun cleanOutput(s: String): String {
            val output = removeCodeBlock(s)
            return removeAnythingOutsideCurlyBraces(output)
        }

        private fun removeAnythingOutsideCurlyBraces(s: String): String {
            val start = s.indexOf('{')
            val end = s.lastIndexOf('}')
            if (start <= 0 || end == -1 || end == s.length-1 || start > end)
                return s
            return s.substring(start, end + 1).trim()
        }

        private fun removeCodeBlock(s: String): String {
            val regex = "```(?:json)?\\s*(\\{.*})\\s*```".toRegex(RegexOption.DOT_MATCHES_ALL)
            val match = regex.find(s)
            if (match != null) {
                return match.groupValues[1].trim()
            }
            return s
        }
    }
}