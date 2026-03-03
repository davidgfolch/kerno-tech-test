package ai.testSuggest.util

import java.io.File

data class ScannedFile(val name: String, val path: String, val content: String)

object CodeScanner {

    fun isValidExtension(f: File): Boolean = f.extension == "kt" || f.extension == "java"

    fun scanFiles(targetPath: String): List<ScannedFile> {
        println("Scanning files...")
        val files = scan(targetPath)
        println(if (files.isEmpty()) "No Kotlin/Java files found at $targetPath" else "Found ${files.size} files to analyze.")
        return files
    }

    fun scan(path: String): List<ScannedFile> {
        val root = File(path)
        if (!root.exists()) return emptyList()

        return if (root.isFile) {
            if (isValidExtension(root)) {
                listOf(ScannedFile(root.name, root.name, root.readText()))
            } else emptyList()
        } else {
            root.walkTopDown()
                .filter { it.isFile && isValidExtension(it) }
                .map { ScannedFile(it.name, root.toPath().relativize(it.toPath()).toString(), it.readText()) }
                .toList()
        }
    }

    fun buildProjectContext(files: List<ScannedFile>): String {
        val builder = StringBuilder()
        files.forEach { f -> builder.appendLine(f.path) }
        return builder.toString()
    }

}
