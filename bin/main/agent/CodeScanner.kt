package agent

import java.io.File

object CodeScanner {
    fun scan(path: String): List<Pair<String, String>> {
        val root = File(path)
        if (!root.exists()) return emptyList()

        return if (root.isFile) {
            if (root.extension == "kt" || root.extension == "java") {
                listOf(root.name to root.readText())
            } else emptyList()
        } else {
            root.walkTopDown()
                .filter { it.isFile && (it.extension == "kt" || it.extension == "java") }
                .map { it.name to root.toPath().relativize(it.toPath()).toString() to it.readText() }
                .map { it.first.toString() to it.second }
                .toList()
        }
    }
}
