package com.example.util

import android.util.Base64
import android.util.Log
import com.example.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL

/**
 * Result of a Gemini analysis attempt.
 *
 * `success = false` means the caller MUST show the user an honest
 * "no se pudo extraer" state — never render materials/rawPatternText as if
 * they were real extracted content when success is false.
 */
data class VideoAnalysisResult(
    val title: String,
    val materialsText: String,
    val rawPatternText: String,
    val sourceUrl: String,
    val success: Boolean,
    val errorMessage: String? = null
)

object GeminiVideoAnalyzer {

    private const val TAG = "GeminiVideoAnalyzer"
    private const val MODEL = "gemini-2.5-flash"

    // Conservative cap for inline (base64) uploads. Gemini's generateContent
    // request body has an overall size ceiling; large audio/video files need
    // the resumable Files API, which isn't implemented here since it needs a
    // stateful multi-request upload flow. If a file is bigger than this we
    // fail honestly instead of silently truncating/guessing.
    private const val MAX_INLINE_BYTES = 15 * 1024 * 1024 // 15 MB

    private val SYSTEM_INSTRUCTIONS = """
        Eres un experto instructor de crochet y amigurumi con capacidad de reconocimiento multimodal
        (OCR de texto en pantalla, transcripción de audio/voz, lectura de subtítulos y documentos).

        REGLAS ABSOLUTAS Y CRÍTICAS:
        1. PROHIBIDO INVENTAR O ADIVINAR:
           - Extrae ÚNICAMENTE la información verdaderamente presente en el archivo/URL/texto recibido.
           - NO agregues materiales genéricos (ganchillo, relleno, hilo) a menos que se muestren
             explícitamente en el contenido o se mencionen en las notas del usuario.
           - NO inventes rondas ni pasos que no existan en el contenido original.
        2. Si no hay materiales explícitos, el campo "materials" debe quedar como cadena vacía —
           NUNCA rellenar con "materiales típicos" por defecto.
        3. Si el contenido no tiene suficiente información para extraer un patrón real, responde con
           "success": false y explica brevemente por qué en "errorMessage" (ej: "El video no muestra
           ni menciona materiales ni pasos de tejido"). NO simules un resultado exitoso con datos de
           relleno.
        4. TRADUCCIÓN AUTOMÁTICA Y FIDELIDAD AL ESPAÑOL ESTÁNDAR DE CROCHET:
           Si el contenido está en inglés u otro idioma, tradúcelo fielmente al español técnico:
           - Single Crochet (sc) -> pb (punto bajo)
           - Increase (inc) -> aum (aumento)
           - Decrease (dec / sc2tog) -> dism (disminución)
           - Chain (ch) -> cad (cadeneta)
           - Half Double Crochet (hdc) -> mpa (medio punto alto / medio vareta)
           - Double Crochet (dc) -> pa (punto alto / vareta)
           - Slip Stitch (sl st) -> pd (punto deslizado / enano)
           - Magic Ring (mr) -> am (anillo mágico)
        5. Organiza la respuesta en secciones verdaderas encontradas (ej: flor, petalos, base, tallo,
           o rondas numeradas secuencialmente).

        Responde ÚNICAMENTE con un objeto JSON válido (sin comillas triples), con esta estructura:
        {
          "success": true|false,
          "title": "Nombre exacto del proyecto analizado",
          "materials": "Lista de materiales real detectada, o cadena vacía si no hay ninguno explícito",
          "patternText": "seccion_o_parte:\n1. [instrucción real 1]\n2. [instrucción real 2]",
          "errorMessage": "Solo si success es false: explicación breve y honesta de por qué no se pudo extraer"
        }
    """.trimIndent()

    private fun getApiKey(): String = try {
        val field = BuildConfig::class.java.getField("GEMINI_API_KEY")
        (field.get(null) as? String) ?: ""
    } catch (e: Throwable) {
        ""
    }

    private fun isYouTubeUrl(input: String) =
        input.contains("youtube.com", ignoreCase = true) || input.contains("youtu.be", ignoreCase = true)

    private fun isTikTokUrl(input: String) =
        input.contains("tiktok.com", ignoreCase = true)

    /**
     * Analyzes a pasted URL or raw text (used by AnalyzeVideoDialog).
     * For YouTube URLs, sends the URL natively to Gemini via fileData so it
     * can watch the actual video (screen text, voice, subtitles).
     * TikTok URLs are NOT natively supported by Gemini and this app has no
     * server-side downloader (yt-dlp) available on-device, so we fail
     * honestly rather than guess from the link text alone.
     */
    suspend fun analyzeVideoInput(
        inputUrlOrText: String,
        additionalNotes: String
    ): VideoAnalysisResult = withContext(Dispatchers.IO) {
        val apiKey = getApiKey()
        if (apiKey.isBlank() || apiKey.contains("MY_GEMINI_API_KEY")) {
            return@withContext honestFailure(
                inputUrlOrText,
                "No hay una API key de Gemini configurada. Configúrala en tu archivo .env (GEMINI_API_KEY) para poder analizar contenido real."
            )
        }

        if (isTikTokUrl(inputUrlOrText)) {
            return@withContext honestFailure(
                inputUrlOrText,
                "Los enlaces de TikTok no son compatibles de forma nativa con Gemini y esta app no tiene un " +
                    "servicio de descarga configurado. Prueba pegando el texto del patrón directamente, o usa " +
                    "un enlace de YouTube."
            )
        }

        val parts = JSONArray()
        if (isYouTubeUrl(inputUrlOrText)) {
            parts.put(JSONObject().apply {
                put("fileData", JSONObject().apply {
                    put("fileUri", inputUrlOrText)
                })
            })
            parts.put(textPart("NOTAS / INDICACIONES ADICIONALES DEL USUARIO: $additionalNotes"))
        } else {
            parts.put(textPart(
                "TEXTO O ENLACE A ANALIZAR: $inputUrlOrText\nNOTAS / INDICACIONES ADICIONALES: $additionalNotes"
            ))
        }

        try {
            val jsonResult = callGeminiApi(apiKey, parts)
            parseGeminiJson(jsonResult, inputUrlOrText)
        } catch (e: Exception) {
            Log.e(TAG, "Error calling Gemini API: ${e.message}", e)
            honestFailure(inputUrlOrText, "Error al contactar la API de Gemini: ${e.message}")
        }
    }

    /**
     * Analyzes a locally-picked file (image, PDF, audio, or video) by its
     * raw bytes and MIME type — used when importing from the device file
     * picker. Sends the bytes as inlineData so Gemini does real OCR/audio
     * transcription/video analysis on the actual file content.
     */
    suspend fun analyzeFile(
        bytes: ByteArray,
        mimeType: String,
        fileName: String,
        additionalNotes: String
    ): VideoAnalysisResult = withContext(Dispatchers.IO) {
        val apiKey = getApiKey()
        if (apiKey.isBlank() || apiKey.contains("MY_GEMINI_API_KEY")) {
            return@withContext honestFailure(
                fileName,
                "No hay una API key de Gemini configurada. Configúrala en tu archivo .env (GEMINI_API_KEY) para poder analizar contenido real."
            )
        }

        if (bytes.size > MAX_INLINE_BYTES) {
            return@withContext honestFailure(
                fileName,
                "El archivo ($fileName) pesa ${bytes.size / (1024 * 1024)}MB, más del límite de " +
                    "${MAX_INLINE_BYTES / (1024 * 1024)}MB soportado para análisis directo en esta app. " +
                    "Prueba con un archivo más liviano o un enlace de YouTube."
            )
        }

        val base64Data = Base64.encodeToString(bytes, Base64.NO_WRAP)
        val parts = JSONArray().apply {
            put(JSONObject().apply {
                put("inlineData", JSONObject().apply {
                    put("mimeType", mimeType)
                    put("data", base64Data)
                })
            })
            put(textPart("NOMBRE DE ARCHIVO: $fileName\nNOTAS / INDICACIONES ADICIONALES: $additionalNotes"))
        }

        try {
            val jsonResult = callGeminiApi(apiKey, parts)
            parseGeminiJson(jsonResult, fileName)
        } catch (e: Exception) {
            Log.e(TAG, "Error calling Gemini API for file $fileName: ${e.message}", e)
            honestFailure(fileName, "Error al contactar la API de Gemini: ${e.message}")
        }
    }

    /** Analyzes plain pasted text (e.g. a .txt file's contents). */
    suspend fun analyzeText(
        rawText: String,
        sourceName: String,
        additionalNotes: String
    ): VideoAnalysisResult = withContext(Dispatchers.IO) {
        val apiKey = getApiKey()
        if (apiKey.isBlank() || apiKey.contains("MY_GEMINI_API_KEY")) {
            return@withContext honestFailure(
                sourceName,
                "No hay una API key de Gemini configurada. Configúrala en tu archivo .env (GEMINI_API_KEY) para poder analizar contenido real."
            )
        }

        val parts = JSONArray().apply {
            put(textPart("CONTENIDO DEL ARCHIVO ($sourceName):\n$rawText\n\nNOTAS ADICIONALES: $additionalNotes"))
        }

        try {
            val jsonResult = callGeminiApi(apiKey, parts)
            parseGeminiJson(jsonResult, sourceName)
        } catch (e: Exception) {
            Log.e(TAG, "Error calling Gemini API for text $sourceName: ${e.message}", e)
            honestFailure(sourceName, "Error al contactar la API de Gemini: ${e.message}")
        }
    }

    private fun textPart(text: String): JSONObject = JSONObject().apply { put("text", text) }

    private fun parseGeminiJson(jsonResult: JSONObject?, source: String): VideoAnalysisResult {
        if (jsonResult == null) {
            return honestFailure(source, "Gemini no devolvió una respuesta válida.")
        }
        val success = jsonResult.optBoolean("success", true)
        if (!success) {
            return honestFailure(
                source,
                jsonResult.optString("errorMessage", "No se pudo extraer un patrón real del contenido.")
            )
        }
        val patternText = jsonResult.optString("patternText", "")
        if (patternText.isBlank()) {
            return honestFailure(source, "Gemini no encontró pasos de patrón reales en el contenido.")
        }
        return VideoAnalysisResult(
            title = jsonResult.optString("title", "Patrón Analizado"),
            materialsText = jsonResult.optString("materials", ""),
            rawPatternText = patternText,
            sourceUrl = source,
            success = true
        )
    }

    private fun honestFailure(source: String, message: String): VideoAnalysisResult = VideoAnalysisResult(
        title = "No se pudo extraer",
        materialsText = "",
        rawPatternText = "",
        sourceUrl = source,
        success = false,
        errorMessage = message
    )

    private fun callGeminiApi(apiKey: String, parts: JSONArray): JSONObject? {
        val endpoint = "https://generativelanguage.googleapis.com/v1beta/models/$MODEL:generateContent?key=$apiKey"
        val url = URL(endpoint)
        val connection = (url.openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            setRequestProperty("Content-Type", "application/json; charset=utf-8")
            doOutput = true
            connectTimeout = 60000
            readTimeout = 60000
        }

        val requestBody = JSONObject().apply {
            put("systemInstruction", JSONObject().apply {
                put("parts", JSONArray().apply { put(textPart(SYSTEM_INSTRUCTIONS)) })
            })
            put("contents", JSONArray().apply {
                put(JSONObject().apply { put("parts", parts) })
            })
            put("generationConfig", JSONObject().apply {
                put("responseMimeType", "application/json")
                put("temperature", 0.2)
            })
        }

        OutputStreamWriter(connection.outputStream, "UTF-8").use { writer ->
            writer.write(requestBody.toString())
            writer.flush()
        }

        val responseCode = connection.responseCode
        if (responseCode == HttpURLConnection.HTTP_OK) {
            val responseText = connection.inputStream.bufferedReader().use { it.readText() }
            val responseJson = JSONObject(responseText)
            val candidates = responseJson.optJSONArray("candidates")
            if (candidates != null && candidates.length() > 0) {
                val content = candidates.getJSONObject(0).optJSONObject("content")
                val responseParts = content?.optJSONArray("parts")
                if (responseParts != null && responseParts.length() > 0) {
                    val rawText = responseParts.getJSONObject(0).optString("text", "")
                    val cleanJson = rawText.trim().removePrefix("```json").removePrefix("```").removeSuffix("```").trim()
                    return JSONObject(cleanJson)
                }
            }
        } else {
            val errorBody = try {
                connection.errorStream?.bufferedReader()?.use { it.readText() }
            } catch (e: Exception) { null }
            Log.w(TAG, "Gemini API HTTP Error Code: $responseCode, body: $errorBody")
        }
        return null
    }
}
