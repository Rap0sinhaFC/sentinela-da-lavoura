# 🌱 Sentinela da Lavoura

**Sistema IoT e Aplicativo Mobile de Baixo Custo com Inteligência Artificial para Resiliência Climática na Agricultura Familiar do Cerrado**

![Status](https://img.shields.io/badge/Status-Validado%20em%20Campo-2ea44f?style=flat-square)
![Hardware](https://img.shields.io/badge/Hardware-ESP32-00979D?style=flat-square&logo=espressif)
![Platform](https://img.shields.io/badge/App-Android%20(Tablet)-3DDC84?style=flat-square&logo=android&logoColor=white)
![AI](https://img.shields.io/badge/AI-Google%20AI%20Studio%20(Gemini)-4285F4?style=flat-square&logo=google)
![License](https://img.shields.io/badge/Licença-MIT-blue?style=flat-square)

---

## 📖 Sobre o Projeto

O **Sentinela da Lavoura** é uma tecnologia social de **Agricultura de Precisão (AP)** de baixo custo (~R$ 150,00), projetada para democratizar o manejo hídrico inteligente na agricultura familiar do bioma Cerrado.

O sistema integra uma **estação IoT autônoma alimentada por energia solar** a um **aplicativo mobile Android (otimizado para tablets)**. Por meio da integração com a **API do Google AI Studio (Gemini)** e dados meteorológicos externos, o aplicativo traduz leituras complexas de solo e microclima em recomendações práticas e acessíveis em português, automatizando a irrigação e evitando desperdícios de água e energia.

> Trabalho desenvolvido no **Instituto Federal de Educação, Ciência e Tecnologia do Tocantins (IFTO) – Campus Gurupi** e submetido à **17ª Jornada de Iniciação Científica e Extensão (JICE)**.

---

## 🏗️ Arquitetura do Sistema

```text
┌───────────────────────────┐       HTTP / MQTT        ┌─────────────────────────┐
│     ESTAÇÃO IOT (CAMPO)   │ ───────────────────────► │     NUVEM & APIS        │
│                           │                          │                         │
│ • ESP32 DevKit V1         │                          │ • ThingSpeak (Telemetria)│
│ • Sensor Solo Capacitivo  │                          │ • OpenWeatherMap (Clima) │
│   (10 cm e 20 cm)         │                          │ • Google Gemini API     │
│ • Sensor DHT22 (Ar)       │                          └────────────┬────────────┘
│ • Painel Solar + Bateria  │                                       │
│ • Módulo Relé + Válvula   │ ◄───────── Acionamento ───────────────┘
└───────────────────────────┘            Autônomo                   │
                                                                    ▼
┌───────────────────────────┐                          ┌─────────────────────────┐
│  SENSORIAMENTO REMOTO     │                          │   APP ANDROID (TABLET)  │
│                           │                          │                         │
│ • VANT (Drone) a 15 m     │ ─────── Mapas NDVI ────► │ • Painel em Tempo Real  │
│ • Câmera NIR / VIS        │                          │ • Assistente IA (Texto) │
└───────────────────────────┘                          │ • Histórico Hídrico     │
                                                       └─────────────────────────┘
```

---

## ⚙️ Principais Funcionalidades

* **Monitoramento Microclimático Contínuo:** Leitura em tempo real da umidade do solo em duas profundidades ($10\text{ cm}$ e $20\text{ cm}$), temperatura ambiente e umidade relativa do ar.
* **Irrigação Inteligente Baseada em Regras e Clima:** O sistema cruza a umidade do solo com a previsão de chuva para as próximas 24 horas antes de acionar a eletroválvula, evitando irrigações desnecessárias antes de precipitações.
* **Assistente Virtual de Manejo (Gemini API):** Traduz os dados dos sensores em alertas claros em linguagem natural para o pequeno produtor (ex.: *"Umidade em 28%, mas há 85% de chance de chuva nas próximas 12h. Irrigação suspensa para economizar água."*).
* **Mapeamento de Saúde Vegetacional (NDVI):** Suporte à importação de imagens capturadas por drone (VANT) no espectro infravermelho próximo (NIR) para cálculo do índice de vigor da lavoura:

$$NDVI = \frac{NIR - VIS}{NIR + VIS}$$

---

## 🛠️ Hardware e Lista de Materiais (BOM)

| Componente | Especificação / Função | Custo Estimado |
| :--- | :--- | :---: |
| **Microcontrolador** | ESP32 DevKit V1 (Wi-Fi/Bluetooth integrado) | R$ 40,00 |
| **Umidade do Solo** | 2x Sensor Capacitivo v1.2 (anticorrosão) | R$ 24,00 |
| **Clima Ambiente** | Sensor Digital DHT22 (Temperatura e Umidade) | R$ 22,00 |
| **Atuação** | Módulo Relé Optoacoplado 5V + Eletroválvula | R$ 32,00 |
| **Energia Autônoma** | Mini Painel Solar Fotovoltaico + Bateria Li-ion | R$ 32,00 |
| **Total Estimado** | **Estação Completa de Baixo Custo** | **~R$ 150,00** |

---

## 📊 Validação em Campo (Peixe – Tocantins)

O protótipo foi submetido a um estudo experimental de **62 dias** (agosto e setembro de 2025, durante a estação seca do Cerrado) em canteiros agrícolas na zona rural do município de **Peixe – TO**:

| Parâmetro Avaliado | Método de Teste | Resultado Alcançado |
| :--- | :--- | :--- |
| **Autonomia Energética** | Alimentação solar + bateria em exposição direta | **Autônomo** durante os 62 dias de teste |
| **Economia de Água** | Comparativo canteiro autônomo vs. convencional | **Redução de ~38%** no consumo de água |
| **Assertividade da IA** | Correlação sensores + OpenWeatherMap + Gemini API | **~94% de decisões corretas** nos cenários avaliados |
| **Diagnóstico NDVI** | 3 voos de VANT a $15\text{ m}$ de altitude | Índices entre **0,65 e 0,82**; detecção precoce de entupimento em gotejador |

---

## 📂 Estrutura do Repositório

```text
sentinela-da-lavoura/
├── firmware-esp32/        # Código-fonte em C++ (Arduino IDE) e modelo de credenciais
├── app-android/           # Projeto Android Studio (Dashboard Mobile + Gemini API)
├── sensoriamento-ndvi/    # Fluxo e scripts de cálculo de NDVI a partir de imagens NIR/VIS
├── hardware-docs/         # Diagrama de ligação dos pinos e especificações da estação
├── .gitignore             # Proteção contra versionamento de chaves e arquivos temporários
├── LICENSE                # Licença MIT
└── README.md              # Documentação principal do projeto
```

---

## 🚀 Como Replicar o Projeto

### 1. Configurar o Firmware (ESP32)
1. Acesse a pasta `firmware-esp32/`.
2. Duplique o arquivo `secrets_example.h` e renomeie a cópia para `secrets.h`.
3. Preencha suas credenciais de Wi-Fi, a chave de escrita do **ThingSpeak** e sua API Key do **OpenWeatherMap**.
4. Abra o código principal na **Arduino IDE**, selecione a placa `DOIT ESP32 DEVKIT V1` e faça o upload.

### 2. Configurar o Aplicativo Android
1. Abra a pasta `app-android/` no **Android Studio**.
2. No arquivo `local.properties` (na raiz do projeto Android), adicione sua chave do Google AI Studio:
   ```properties
   GEMINI_API_KEY="SUA_CHAVE_AQUI"
   ```
3. Compile e instale o APK em um dispositivo Android (recomendado para telas de tablet).

---

## 👨‍💻 Autor

**Luíz Gustavo Dantas Holanda**  
Estudante do Curso Técnico em Administração Integrado ao Ensino Médio  
Instituto Federal do Tocantins (IFTO) – *Campus* Gurupi  
📧 Contato: `luiz.holanda@estudante.ifto.edu.br`

---

## 📄 Licença

Este projeto está sob a licença **MIT** — veja o arquivo [LICENSE](LICENSE) para mais detalhes. Livre para uso, estudo e replicação na agricultura familiar.
