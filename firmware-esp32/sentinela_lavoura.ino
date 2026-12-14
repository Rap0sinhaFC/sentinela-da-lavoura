#include <WiFi.h>
#include <HTTPClient.h>
#include <ArduinoJson.h>
#include <DHT.h>
#include "secrets.h"

// Definição dos pinos (ADC1 usados para não conflitar com o Wi-Fi)
#define PIN_SOLO_10CM 34
#define PIN_SOLO_20CM 35
#define PIN_DHT       4
#define PIN_RELE      26

#define DHTTYPE DHT22
DHT dht(PIN_DHT, DHTTYPE);

// Calibração do sensor capacitivo (ajustar conforme o solo local)
const int VALOR_SECO    = 3200; // Leitura analógica no ar / solo seco
const int VALOR_MOLHADO = 1400; // Leitura analógica na água / solo saturado

// Parâmetros do Sistema Especialista de Irrigação
const float LIMIAR_UMIDADE_SOLO = 30.0; // Aciona abaixo de 30%
const float LIMITE_CHUVA_24H    = 5.0;  // Suspende se previsão >= 5 mm
const unsigned long INTERVALO_ENVIO_MS = 900000; // 15 minutos (900.000 ms)

unsigned long ultimoEnvio = 0;

void conectarWiFi() {
  if (WiFi.status() == WL_CONNECTED) return;

  Serial.print("Conectando ao Wi-Fi");
  WiFi.begin(WIFI_SSID, WIFI_PASSWORD);

  int tentativas = 0;
  while (WiFi.status() != WL_CONNECTED && tentativas < 20) {
    delay(500);
    Serial.print(".");
    tentativas++;
  }

  if (WiFi.status() == WL_CONNECTED) {
    Serial.println("\nWi-Fi conectado! IP: " + WiFi.localIP().toString());
  } else {
    Serial.println("\nFalha na conexão Wi-Fi. Operando em modo offline.");
  }
}

float lerUmidadeSoloPercentual(int pino) {
  int leituraBruta = analogRead(pino);
  float percentual = map(leituraBruta, VALOR_SECO, VALOR_MOLHADO, 0, 100);
  return constrain(percentual, 0.0, 100.0);
}

float obterPrevisaoChuva24h() {
  if (WiFi.status() != WL_CONNECTED) return 0.0;

  HTTPClient http;
  // Consulta previsão de 3h em 3h (8 blocos = 24 horas)
  String url = "http://api.openweathermap.org/data/2.5/forecast?lat=" + String(OWM_LAT) +
               "&lon=" + String(OWM_LON) + "&cnt=8&units=metric&appid=" + String(OWM_API_KEY);

  http.begin(url);
  int httpCode = http.GET();
  float chuvaAcumulada24h = 0.0;

  if (httpCode == 200) {
    String payload = http.getString();
    DynamicJsonDocument doc(8192);
    DeserializationError erro = deserializeJson(doc, payload);

    if (!erro) {
      JsonArray lista = doc["list"].as<JsonArray>();
      for (JsonObject previsao : lista) {
        if (previsao.containsKey("rain") && previsao["rain"].containsKey("3h")) {
          chuvaAcumulada24h += previsao["rain"]["3h"].as<float>();
        }
      }
    }
  } else {
    Serial.println("Erro ao consultar OpenWeatherMap. Código HTTP: " + String(httpCode));
  }

  http.end();
  return chuvaAcumulada24h;
}

void enviarTelemetriaThingSpeak(float solo10, float solo20, float temp, float umidAr, int estadoRele) {
  if (WiFi.status() != WL_CONNECTED) return;

  HTTPClient http;
  String url = "http://api.thingspeak.com/update?api_key=" + String(THINGSPEAK_API_KEY) +
               "&field1=" + String(solo10, 1) +
               "&field2=" + String(solo20, 1) +
               "&field3=" + String(temp, 1) +
               "&field4=" + String(umidAr, 1) +
               "&field5=" + String(estadoRele);

  http.begin(url);
  int httpCode = http.GET();
  if (httpCode > 0) {
    Serial.println("Telemetria enviada ao ThingSpeak com sucesso.");
  }
  http.end();
}

void setup() {
  Serial.begin(115200);
  pinMode(PIN_RELE, OUTPUT);
  digitalWrite(PIN_RELE, LOW); // Inicia com a irrigação desligada

  dht.begin();
  conectarWiFi();
}

void loop() {
  conectarWiFi();

  // 1. Aquisição dos sensores
  float solo10cm = lerUmidadeSoloPercentual(PIN_SOLO_10CM);
  float solo20cm = lerUmidadeSoloPercentual(PIN_SOLO_20CM);
  float umidadeMediaSolo = (solo10cm + solo20cm) / 2.0;

  float temperaturaAr = dht.readTemperature();
  float umidadeAr     = dht.readHumidity();

  if (isnan(temperaturaAr) || isnan(umidadeAr)) {
    Serial.println("Aviso: Falha na leitura do sensor DHT22.");
    temperaturaAr = 0.0;
    umidadeAr = 0.0;
  }

  // 2. Consulta meteorológica externa
  float chuva24h = obterPrevisaoChuva24h();

  // 3. Sistema Especialista de Decisão
  bool irrigar = (umidadeMediaSolo < LIMIAR_UMIDADE_SOLO) && (chuva24h < LIMITE_CHUVA_24H);
  digitalWrite(PIN_RELE, irrigar ? HIGH : LOW);

  // Log no Monitor Serial
  Serial.println("--- Ciclo Sentinela da Lavoura ---");
  Serial.printf("Solo 10cm: %.1f%% | Solo 20cm: %.1f%% | Média: %.1f%%\n", solo10cm, solo20cm, umidadeMediaSolo);
  Serial.printf("Ar: %.1f°C | Umidade Relativa: %.1f%%\n", temperaturaAr, umidadeAr);
  Serial.printf("Previsão de Chuva (24h): %.1f mm\n", chuva24h);
  Serial.println(irrigar ? "Decisão: IRRIGAÇÃO LIGADA" : "Decisão: IRRIGAÇÃO DESLIGADA");

  // 4. Envio periódico para nuvem
  if (millis() - ultimoEnvio >= INTERVALO_ENVIO_MS || ultimoEnvio == 0) {
    enviarTelemetriaThingSpeak(solo10cm, solo20cm, temperaturaAr, umidadeAr, irrigar ? 1 : 0);
    ultimoEnvio = millis();
  }

  delay(10000); // Aguarda 10s entre ciclos locais
}
