package br.edu.ifto.sentinela

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import br.edu.ifto.sentinela.data.DadosLavoura
import br.edu.ifto.sentinela.data.GeminiAdvisorService
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(
                colorScheme = lightColorScheme(
                    primary = Color(0xFF2E7D32),
                    secondary = Color(0xFF558B2F),
                    background = Color(0xFFF4F7F2)
                )
            ) {
                Surface(modifier = Modifier.fillMaxSize()) {
                    SentinelaDashboardScreen()
                }
            }
        }
    }
}

@Composable
fun SentinelaDashboardScreen() {
    val advisorService = remember { GeminiAdvisorService() }
    val scope = rememberCoroutineScope()

    // Dados telemétricos de exemplo (sincronizados via ThingSpeak em operação)
    var dadosAtuais by remember {
        mutableStateOf(
            DadosLavoura(
                umidadeSolo10cm = 26.5f,
                umidadeSolo20cm = 29.5f,
                temperaturaAr = 33.4f,
                umidadeAr = 24.0f,
                previsaoChuva24hMm = 28.0f,
                irrigacaoAtiva = false
            )
        )
    }

    var mensagemIA by remember {
        mutableStateOf(
            "Atenção: A umidade média do solo está em 28,0%, mas a previsão indica chuva acumulada de 28 mm nas próximas 24 horas. A irrigação foi suspensa automaticamente para economizar água e energia."
        )
    }
    var carregandoIA by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Cabeçalho
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "🌱 Sentinela da Lavoura",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1B5E20)
                )
                Text(
                    text = "Estação IoT • Peixe – Tocantins | IFTO Campus Gurupi",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.DarkGray
                )
            }

            AssistChip(
                onClick = { },
                label = {
                    Text(if (dadosAtuais.irrigacaoAtiva) "Válvula: ABERTA" else "Válvula: FECHADA")
                }
            )
        }

        // Linha de Cartões Telemétricos
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            MetricCard(
                titulo = "Solo (10 cm / 20 cm)",
                valor = "${dadosAtuais.umidadeSolo10cm}% / ${dadosAtuais.umidadeSolo20cm}%",
                subtitulo = "Sensores capacitivos",
                modifier = Modifier.weight(1f)
            )
            MetricCard(
                titulo = "Microclima (Ar)",
                valor = "${dadosAtuais.temperaturaAr}°C • ${dadosAtuais.umidadeAr}%",
                subtitulo = "Sensor DHT22",
                modifier = Modifier.weight(1f)
            )
            MetricCard(
                titulo = "Chuva Prevista (24h)",
                valor = "${dadosAtuais.previsaoChuva24hMm} mm",
                subtitulo = "API OpenWeatherMap",
                modifier = Modifier.weight(1f)
            )
        }

        // Card do Assistente Virtual de Manejo (Gemini API)
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9))
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "🤖 Assistente Virtual de Manejo (Gemini API)",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1B5E20)
                )
                Text(
                    text = if (carregandoIA) "Analisando sensores e previsão climática..." else mensagemIA,
                    style = MaterialTheme.typography.bodyLarge
                )
                Button(
                    onClick = {
                        scope.launch {
                            carregandoIA = true
                            mensagemIA = advisorService.gerarRecomendacaoManejo(dadosAtuais)
                            carregandoIA = false
                        }
                    },
                    enabled = !carregandoIA
                ) {
                    Text("Atualizar Diagnóstico com IA")
                }
            }
        }

        // Módulo NDVI e Economia Hídrica
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            MetricCard(
                titulo = "Saúde Vegetacional (NDVI)",
                valor = "0,65 – 0,82",
                subtitulo = "Vigor alto • VANT a 15 m",
                modifier = Modifier.weight(1f)
            )
            MetricCard(
                titulo = "Economia Hídrica Acumulada",
                valor = "~38%",
                subtitulo = "Comparado à rega convencional",
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
fun MetricCard(
    titulo: String,
    valor: String,
    subtitulo: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = titulo, style = MaterialTheme.typography.labelLarge, color = Color.Gray)
            Spacer(modifier = Modifier.height(6.dp))
            Text(text = valor, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = subtitulo, style = MaterialTheme.typography.bodySmall, color = Color(0xFF2E7D32))
        }
    }
}
