package de.stubebox.tv.core.metadata

/** Provider decorations are removed for TMDB only, before normalizing the query or extracting a year. */
data class TmdbTitleRules(val prefixes: String = "", val suffixes: String = "") {
    private val leading = tokens(prefixes)
    private val trailing = tokens(suffixes)

    internal val matchScope: String by lazy {
        if (leading.isEmpty() && trailing.isEmpty()) "" else {
            val input = listOf(leading, trailing).joinToString("|") { group ->
                group.joinToString("") { "${it.length}:$it" }
            }
            val digest = java.security.MessageDigest.getInstance("SHA-256").digest(input.toByteArray(Charsets.UTF_8))
            ":tmdb-rules:" + digest.take(12).joinToString("") { "%02x".format(it.toInt() and 0xff) }
        }
    }

    fun normalize(raw: String): TitleNormalizer.Normalized = TitleNormalizer.normalize(clean(raw))

    internal fun clean(raw: String): String {
        var title = raw.trim()
        while (true) {
            val before = title
            leading.firstOrNull { tag ->
                title.startsWith(tag, ignoreCase = true) &&
                    (tag.length == title.length || !tag.last().isLetterOrDigit() || !title[tag.length].isLetterOrDigit())
            }?.let { title = title.drop(it.length).trimStart() }
            trailing.firstOrNull { tag ->
                title.endsWith(tag, ignoreCase = true) &&
                    (tag.length == title.length || !tag.first().isLetterOrDigit() || !title[title.length - tag.length - 1].isLetterOrDigit())
            }?.let { title = title.dropLast(it.length).trimEnd() }
            title = pipeId.replace(title, "").trimEnd()
            if (title.isBlank()) return raw.trim()
            if (title == before) return title
        }
    }

    companion object {
        private val pipeId = Regex("""\|\s*\|\s*[0-9]+\s*$""")
        private fun tokens(text: String): List<String> = text.split(';')
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .distinct()
            .sortedWith(compareByDescending<String> { it.length }.thenBy { it })
    }
}
