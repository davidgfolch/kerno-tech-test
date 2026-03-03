package agent

import java.io.File

data class ScannedFile(val name: String, val path: String, val content: String)

object CodeScanner {
    fun scan(path: String): List<ScannedFile> {
        fun isJavaKotlinExtension(f: File): Boolean = f.extension == "kt" || f.extension == "java"
        val root = File(path)
        if (!root.exists()) return emptyList()

        return if (root.isFile) {
            if (isJavaKotlinExtension(root)) {
                listOf(ScannedFile(root.name, root.name, root.readText()))
            } else emptyList()
        } else {
            root.walkTopDown()
                .filter { it.isFile && isJavaKotlinExtension(it) }
                .map { ScannedFile(it.name, root.toPath().relativize(it.toPath()).toString(), it.readText()) }
                .toList()
        }
    }
}
