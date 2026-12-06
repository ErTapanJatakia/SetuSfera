package com.setusfera.app.crawl

/**
 * Small, deterministic robots.txt policy evaluator for crawler scheduling.
 * It intentionally implements the common Allow/Disallow/User-agent/Comment syntax.
 * Unsupported extensions are ignored rather than interpreted permissively as rules.
 */
class RobotsTxtPolicy private constructor(
    private val groups: List<Group>,
    private val unavailable: Boolean,
    val sitemapUrls: List<String>
) {
    private data class Rule(val allow: Boolean, val path: String, val order: Int)
    private data class Group(val agents: List<String>, val rules: List<Rule>)

    fun allows(pathAndQuery: String, userAgent: String = "SetuSfera"): Boolean {
        if (unavailable) return false
        val matching = groups.filter { group ->
            group.agents.any { agent ->
                agent == "*" || userAgent.contains(agent, ignoreCase = true)
            }
        }
        if (matching.isEmpty()) return true
        val specific = matching.filter { group -> group.agents.any { it != "*" && userAgent.contains(it, true) } }
        val selected = if (specific.isNotEmpty()) specific else matching
        val rules = selected.flatMap { it.rules }.filter { rule ->
            rule.path.isNotEmpty() && matches(rule.path, pathAndQuery)
        }
        val winner = rules.maxWithOrNull(compareBy<Rule> { specificity(it.path) }.thenBy { it.allow }.thenBy { -it.order })
        return winner?.allow ?: true
    }

    private fun matches(pattern: String, target: String): Boolean {
        val anchored = pattern.endsWith("$")
        val body = if (anchored) pattern.dropLast(1) else pattern
        val regex = buildString {
            append("^")
            body.forEach { ch ->
                when (ch) {
                    '*' -> append(".*")
                    '.', '(', ')', '[', ']', '{', '}', '+', '?', '^', '$', '|', '\\' -> {
                        append('\\'); append(ch)
                    }
                    else -> append(ch)
                }
            }
            if (anchored) append("$") else append(".*")
        }
        return Regex(regex).matches(target)
    }

    private fun specificity(path: String): Int = path.count { it != '*' && it != '$' }

    companion object {
        fun parse(text: String): RobotsTxtPolicy {
            val groups = mutableListOf<Group>()
            val sitemaps = linkedSetOf<String>()
            var agents = mutableListOf<String>()
            var rules = mutableListOf<Rule>()
            var sawRule = false
            var order = 0
            fun flush() {
                if (agents.isNotEmpty()) groups += Group(agents.toList(), rules.toList())
                agents = mutableListOf()
                rules = mutableListOf()
                sawRule = false
            }
            text.lineSequence().forEach { raw ->
                val line = raw.substringBefore('#').trim()
                if (line.isEmpty() || ':' !in line) return@forEach
                val name = line.substringBefore(':').trim().lowercase()
                val value = line.substringAfter(':').trim()
                when (name) {
                    "user-agent" -> {
                        if (sawRule) flush()
                        if (value.isNotEmpty()) agents += value.lowercase()
                    }
                    "allow", "disallow" -> {
                        if (agents.isNotEmpty()) {
                            rules += Rule(name == "allow", value, order++)
                            sawRule = true
                        }
                    }
                    "sitemap" -> if (value.isNotBlank()) sitemaps += value
                }
            }
            flush()
            return RobotsTxtPolicy(groups, unavailable = false, sitemapUrls = sitemaps.toList())
        }

        /** Fail-closed policy for a robots.txt fetch/parse failure. */
        fun denyAll(): RobotsTxtPolicy = RobotsTxtPolicy(emptyList(), unavailable = true, sitemapUrls = emptyList())
    }
}
