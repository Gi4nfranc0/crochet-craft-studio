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
 * Instruction unit from Gemini.
 */
data class GeminiInstruction(val text: String, val code: String)

/**
 * Result of a Gemini analysis attempt.
 */
data class VideoAnalysisResult(
    val title: String,
    val materials: List<String>,
    val sections: Map<String, List<GeminiInstruction>>,
    val sourceUrl: String,
    val success: Boolean,
    val errorMessage: String? = null
)

object GeminiVideoAnalyzer {

    private const val TAG = "GeminiVideoAnalyzer"
    private const val MODEL = "gemini-3.6-flash"
    private const val APP_VERSION = "v1.1.0"

    private const val MAX_INLINE_BYTES = 15 * 1024 * 1024 // 15 MB

    private val SYSTEM_INSTRUCTIONS = """
        Eres un motor de Inteligencia Artificial especializado en RECONOCIMIENTO Y EXTRACCIÓN MULTIMODAL DE ALTA FIDELIDAD para patrones de crochet y amigurumi en ESPAÑOL.

        REGLAS ABSOLUTAS Y CRÍTICAS:
        1. PROHIBIDO INVENTAR O ADIVINAR: Extrae ÚNICAMENTE la información verdaderamente presente.
        2. DETECCIÓN MULTIMODAL AVANZADA: Examina texto en pantalla (OCR), audio, voz y subtítulos.
        3. TRADUCCIÓN TÉCNICA AL ESPAÑOL: Traduce fielmente todo el contenido detectado al español técnico estándar.

        FORMATO DE SALIDA (EXCLUSIVAMENTE JSON VÁLIDO):
        {
          "success": true|false,
          "title": "Título corto del proyecto",
          "detectedLanguage": "Idioma detectado",
          "materials": ["🧶 Lana amarilla", "📍 Marcador de puntos", "✂️ Tijeras"],
          "sections": {
            "Nombre de Pieza (ej: Cabeza)": [
              { "text": "Ronda 1: 6 pb en AM", "code": "AM" },
              { "text": "Ronda 2: 6 aum (12)", "code": "AUM" }
            ]
          },
          "errorMessage": "Si success es false, explica por qué"
        }

        REGLAS DE MATERIALES:
        - Incluye siempre un emoji descriptivo al inicio de cada material detectado (ej: 🧶 para lanas, 🪡 para agujas, 👀 para ojos de seguridad, ☁️ para relleno).

        REGLAS DE SECCIONES:
        - Detecta palabras clave entre guiones (ej: -cuerpo-, -brazos-, -CABEZA-) o con mayúsculas/negrita como títulos de SECCIONES.
        - Estas palabras clave NUNCA deben ser instrucciones de una sola línea, sino el nombre de una nueva sección.
        - Si detectas un encabezado de pieza, inicia una nueva llave en el objeto "sections" y agrupa todas las rondas siguientes allí hasta encontrar otro encabezado.

        Códigos permitidos para "code": "AM", "PB", "AUM", "DISM", "CAD", "PMA", "PA", "PR".

        REGLAS DE EMOJIS:
        - Cada instrucción en "sections" debe comenzar con un emoji que represente la acción (ej: 🌀 para AM, 🧶 para PB, ➕ para AUM, ➖ para DISM, 🔗 para CAD, 📍 para marcar).
        Si no hay información suficiente, responde con success: false.
    """.trimIndent()

    private fun getApiKey(): String = try {
        val field = BuildConfig::class.java.getField("GEMINI_API_KEY")
        (field.get(null) as? String) ?: ""
    } catch (e: Throwable) {
        ""
    }

    private fun isYouTubeUrl(input: String) =
        input.contains("youtube.com", ignoreCase = true) || input.contains("youtu.be", ignoreCase = true)

    suspend fun analyzeVideoInput(
        inputUrlOrText: String,
        additionalNotes: String
    ): VideoAnalysisResult = withContext(Dispatchers.IO) {
        val apiKey = getApiKey()
        if (apiKey.isBlank()) return@withContext honestFailure(inputUrlOrText, "No API key configured.")

        val parts = JSONArray()
        if (isYouTubeUrl(inputUrlOrText)) {
            parts.put(JSONObject().apply {
                put("fileData", JSONObject().apply {
                    put("fileUri", inputUrlOrText)
                })
            })
            parts.put(textPart("[ANÁLISIS NATIVO DE VIDEO DE YOUTUBE - $inputUrlOrText] Reconstruye el patrón completo en español."))
        } else {
            parts.put(textPart("TEXTO O ENLACE: $inputUrlOrText"))
        }
        parts.put(textPart("NOTAS ADICIONALES: $additionalNotes"))

        var errorMsg: String? = null
        val jsonResult = callGeminiApi(apiKey, parts) { errorMsg = it }
        parseGeminiJson(jsonResult, inputUrlOrText, errorMsg)
    }

    suspend fun analyzeFile(
        bytes: ByteArray,
        mimeType: String,
        fileName: String,
        additionalNotes: String
    ): VideoAnalysisResult = withContext(Dispatchers.IO) {
        val apiKey = getApiKey()
        if (apiKey.isBlank()) return@withContext honestFailure(fileName, "No API key configured.")

        if (bytes.size > MAX_INLINE_BYTES) {
            return@withContext honestFailure(fileName, "Archivo demasiado grande (>15MB).")
        }

        val base64Data = Base64.encodeToString(bytes, Base64.NO_WRAP)
        val parts = JSONArray().apply {
            put(JSONObject().apply {
                put("inlineData", JSONObject().apply {
                    put("mimeType", mimeType)
                    put("data", base64Data)
                })
            })
            put(textPart("[ANÁLISIS MULTIMODAL DE ARCHIVO - $fileName] Realiza OCR y traducción al español."))
            put(textPart("NOTAS: $additionalNotes"))
        }

        var errorMsg: String? = null
        val jsonResult = callGeminiApi(apiKey, parts) { errorMsg = it }
        parseGeminiJson(jsonResult, fileName, errorMsg)
    }

    suspend fun analyzeText(
        rawText: String,
        sourceName: String,
        additionalNotes: String
    ): VideoAnalysisResult = withContext(Dispatchers.IO) {
        val apiKey = getApiKey()
        if (apiKey.isBlank()) return@withContext honestFailure(sourceName, "No API key configured.")

        val parts = JSONArray().apply {
            put(textPart("CONTENIDO: $rawText\nNOTAS: $additionalNotes"))
        }

        var errorMsg: String? = null
        val jsonResult = callGeminiApi(apiKey, parts) { errorMsg = it }
        parseGeminiJson(jsonResult, sourceName, errorMsg)
    }

    private fun textPart(text: String): JSONObject = JSONObject().apply { put("text", text) }

    private fun parseGeminiJson(jsonResult: JSONObject?, source: String, lastError: String?): VideoAnalysisResult {
        if (jsonResult == null) {
            return honestFailure(source, "[$APP_VERSION] " + (lastError ?: "Gemini no devolvió una respuesta válida."))
        }
        val success = jsonResult.optBoolean("success", true)
        if (!success) {
            return honestFailure(source, "[$APP_VERSION] " + jsonResult.optString("errorMessage", "Error en el análisis."))
        }

        val materials = mutableListOf<String>()
        val materialsJson = jsonResult.optJSONArray("materials")
        if (materialsJson != null) {
            for (i in 0 until materialsJson.length()) {
                materials.add(materialsJson.optString(i))
            }
        }

        val sections = mutableMapOf<String, List<GeminiInstruction>>()
        val sectionsJson = jsonResult.optJSONObject("sections")
        if (sectionsJson != null) {
            val keys = sectionsJson.keys()
            while (keys.hasNext()) {
                val key = keys.next()
                val instructionsJson = sectionsJson.optJSONArray(key)
                if (instructionsJson != null) {
                    val instructions = mutableListOf<GeminiInstruction>()
                    for (i in 0 until instructionsJson.length()) {
                        val inst = instructionsJson.optJSONObject(i)
                        if (inst != null) {
                            instructions.add(GeminiInstruction(
                                text = inst.optString("text"),
                                code = inst.optString("code", "PB")
                            ))
                        }
                    }
                    sections[key] = instructions
                }
            }
        }

        return VideoAnalysisResult(
            title = jsonResult.optString("title", "Patrón Analizado"),
            materials = materials,
            sections = sections,
            sourceUrl = source,
            success = true
        )
    }

    private fun honestFailure(source: String, message: String): VideoAnalysisResult = VideoAnalysisResult(
        title = "No se pudo extraer",
        materials = emptyList(),
        sections = emptyMap(),
        sourceUrl = source,
        success = false,
        errorMessage = message
    )

    private fun callGeminiApi(apiKey: String, parts: JSONArray, onError: (String) -> Unit): JSONObject? {
        val apiVersion = "v1beta" 
        val endpoint = "https://generativelanguage.googleapis.com/$apiVersion/models/$MODEL:generateContent?key=$apiKey"
        
        try {
            val url = URL(endpoint)
            val connection = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                setRequestProperty("Content-Type", "application/json; charset=utf-8")
                doOutput = true
                connectTimeout = 45000
                readTimeout = 45000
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
                    put("temperature", 0.1)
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
                    val firstCandidate = candidates.getJSONObject(0)
                    val content = firstCandidate.optJSONObject("content")
                    val responseParts = content?.optJSONArray("parts")
                    if (responseParts != null && responseParts.length() > 0) {
                        val rawText = responseParts.getJSONObject(0).optString("text", "")
                        val cleanJson = rawText.trim().removePrefix("```json").removePrefix("```").removeSuffix("```").trim()
                        return JSONObject(cleanJson)
                    }
                }
                onError("Sin respuesta válida.")
            } else {
                val errorBody = try {
                    connection.errorStream?.bufferedReader()?.use { it.readText() }
                } catch (e: Exception) { null }
                Log.w(TAG, "HTTP $responseCode: $errorBody")
                
                val errorJson = errorBody?.let { try { JSONObject(it) } catch(e: Exception) { null } }
                val message = errorJson?.optJSONObject("error")?.optString("message") ?: "Error $responseCode"
                onError("[$MODEL $apiVersion] $message")
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error: ${e.message}", e)
            onError(e.message ?: "Network error")
        }
        return null
    }
}
