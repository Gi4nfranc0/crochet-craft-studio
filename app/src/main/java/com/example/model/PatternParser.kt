package com.example.model

/**
 * Local, offline-only parsing utilities.
 *
 * IMPORTANT: These functions must never invent or default-fill data that
 * wasn't actually detected in the source text. If nothing is found, return
 * an empty result — the caller is responsible for deciding what "no data
 * detected" means for the UI (e.g. showing "No se detectaron materiales
 * explícitos"), rather than this parser silently fabricating plausible
 * values.
 *
 * This is only used as a last-resort local fallback when the real Gemini
 * multimodal analysis (see GeminiVideoAnalyzer) is unavailable or fails —
 * it must never be presented as if it were AI-verified content.
 */
object PatternParser {

    fun parseRawText(rawText: String): Map<String, List<Pair<String, String>>> {
        val lines = rawText.lines().map { it.trim() }.filter { it.isNotEmpty() }
        if (lines.isEmpty()) {
            // No fabricated placeholder steps — genuinely nothing to show.
            return emptyMap()
        }

        val result = mutableMapOf<String, MutableList<Pair<String, String>>>()
        var currentSection = "general"
        result[currentSection] = mutableListOf()

        val sectionKeywords = listOf("cabeza", "cuerpo", "brazos", "piernas", "orejas", "petalos", "centro", "base", "cuadro", "seccion", "ronda", "parte")

        for (line in lines) {
            val lower = line.lowercase()

            // Skip material headers if inline in raw text
            if (lower.startsWith("material") || lower.startsWith("ganchillo:") || lower.startsWith("lana:") || lower.startsWith("colores:")) {
                continue
            }

            val matchedKeyword = sectionKeywords.find { lower.startsWith(it) || lower.contains(":$it") }

            if (matchedKeyword != null && (line.endsWith(":") || line.startsWith("#") || line.length < 25)) {
                currentSection = line.replace(":", "").replace("#", "").trim().lowercase()
                if (!result.containsKey(currentSection)) {
                    result[currentSection] = mutableListOf()
                }
            } else {
                val code = detectStitchCode(lower)
                result[currentSection]?.add(line to code)
            }
        }

        // Clean empty sections
        return result.filterValues { it.isNotEmpty() }
    }

    /**
     * Extracts ONLY materials/specs that are explicitly present in the text.
     * Returns an empty list if nothing was detected — never fills in
     * "recommended" or "default" values, since those aren't real data from
     * the source content.
     */
    fun extractMaterialsAndSpecs(rawText: String): List<String> {
        val extracted = mutableListOf<String>()
        val lower = rawText.lowercase()

        // 1. Hook Size Detection — only add if an explicit mm size is found
        val hookRegex = Regex("""(?i)(ganchillo|crochet|hook|aguja)\b.*?\b(\d+(\.\d+)?\s*mm)""")
        val hookMatch = hookRegex.find(rawText)
        if (hookMatch != null) {
            extracted.add("📐 Ganchillo: ${hookMatch.groupValues[2]}")
        }

        // 2. Yarn Colors Detection — only add if a color word actually appears
        val colorKeywords = listOf("rosa", "blanco", "negro", "amarillo", "verde", "celeste", "azul", "rojo", "morado", "lila", "cafe", "marrón", "gris", "beige")
        val foundColors = colorKeywords.filter { lower.contains(it) }
        if (foundColors.isNotEmpty()) {
            extracted.add("🎨 Colores de Lana: ${foundColors.joinToString(", ") { it.replaceFirstChar { c -> c.uppercase() } }}")
        }

        // 3. Yarn Type Detection — only add if a known fiber word is present
        when {
            lower.contains("algodon") || lower.contains("cotton") -> extracted.add("🧵 Tipo: Algodón")
            lower.contains("acrilic") || lower.contains("acrilico") -> extracted.add("🧵 Tipo: Lana Acrílica")
            lower.contains("chenille") || lower.contains("terciopelo") -> extracted.add("🧵 Tipo: Hilo Velvet / Chenille")
        }

        // 4. Other Materials — only add if explicitly mentioned
        if (lower.contains("ojos") || lower.contains("eyes")) {
            extracted.add("👀 Ojos de seguridad")
        }
        if (lower.contains("relleno") || lower.contains("stuffing") || lower.contains("algodon sintetico")) {
            extracted.add("☁️ Relleno")
        }
        if (lower.contains("aguja lanera") || lower.contains("yarn needle") || lower.contains("tapestry needle")) {
            extracted.add("🪡 Aguja lanera")
        }

        return extracted
    }

    fun detectStitchCode(text: String): String {
        return when {
            text.contains("anillo") || text.contains("magic") || text.contains("am") -> "am"
            text.contains("aum") || text.contains("aumento") || text.contains("inc") -> "aum"
            text.contains("dism") || text.contains("disminucion") || text.contains("dec") -> "dism"
            text.contains("mpb") || text.contains("medio punto alto") || text.contains("hdc") -> "mpb"
            text.contains("pa") || text.contains("punto alto") || text.contains("dc") -> "pa"
            text.contains("pe") || text.contains("deslizado") || text.contains("raso") || text.contains("sl st") -> "pe"
            text.contains("cad") || text.contains("cadena") || text.contains("ch") -> "cad"
            text.contains("pb") || text.contains("punto bajo") || text.contains("sc") -> "pb"
            else -> "pb"
        }
    }
}
