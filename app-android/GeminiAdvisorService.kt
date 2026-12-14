package br.edu.ifto.sentinela.data

import br.edu.ifto.sentinela.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL

data class DadosLavoura(
    val umidadeSolo10cm: Float,
    val umidadeSolo20cm: Float,
    val temperaturaAr: Float,
    val umidadeAr: Float,
    val previsaoChuva24hMm: Float,
    val irrigacaoAtiva: Boolean
)

class GeminiAdvisorService {

    private val apiKey = BuildConfig.GEMINI_API_KEY
    private val endpoint =
        "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent?key=$apiKey"

    suspend fun gerarRecomendacaoManejo(dados: DadosLavoura): String = withContext(Dispatchers.IO) {
        if (apiKey.isBlank()) {
            return@withContext "Configure sua GEMINI_API_KEY no arquivo local.properties para ativar o assistente."
        }

        val mediaSolo = (dados.umidadeSolo10cm + dados.umidadeSolo20cm) / 2f
        val statusBomba = if (dados.irrigacaoAtiva) "LIGADA" else "DESLIGADA"

        val prompt = """
            Você é o assistente agronômico do sistema 'Sentinela da Lavoura', voltado para agricultores familiares do Cerrado tocantinense.
            Analise os dados telemétricos abaixo e escreva uma recomendação curta (máximo 3 linhas), clara e em português acessível, sem jargões técnicos complexos:
            - Umidade média do solo: ${"%.1f".format(mediaSolo)}% (10cm: ${dados.umidadeSolo10cm}%, 20cm: ${dados.umidadeSolo20cm}%)
            - Temperatura ambiente: ${dados.temperaturaAr}°C | Umidade do ar: ${dados.umidadeAr}%
            - Previsão de chuva nas próximas 24h: ${dados.previsaoChuva24hMm} mm
            - Estado atual da eletroválvula de irrigação: $statusBomba
        """.trimIndent()

        try {
            val url = URL(endpoint)
            val connection = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                setRequestProperty("Content-Type", "application/json; charset=UTF-8")
                doOutput = true
                connectTimeout = 10000
                readTimeout = 15000
            }

            val bodyJson = JSONObject().apply {
                put("contents", JSONArray().apply {
                    put(JSONObject().apply {
                        put("parts", JSONArray().apply {
                            put(JSONObject().put("text", prompt))
                        })
                    })
                })
            }

            OutputStreamWriter(connection.outputStream, "UTF-8").use { writer ->
                writer.write(bodyJson.toString())
            }

            if (connection.responseCode == HttpURLConnection.HTTP_OK) {
                val responseText = connection.inputStream.bufferedReader().use { it.readText() }
                val jsonResponse = JSONObject(responseText)
                return@withContext jsonResponse
                    .getJSONArray("candidates")
                    .getJSONObject(0)
                    .getJSONObject("content")
                    .getJSONArray("parts")
                    .getJSONObject(0)
                    .getString("text")
                    .trim()
            } else {
                return@withContext "Não foi possível consultar o assistente agora (HTTP ${connection.responseCode}). Operando via regras locais do ESP32."
            }
        } catch (e: Exception) {
            return@withContext "Modo offline ativo: o ESP32 segue gerenciando a irrigação automaticamente pelos sensores locais."
        }
    }
}
