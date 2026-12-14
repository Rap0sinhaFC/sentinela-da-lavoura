# sentinela-da-lavoura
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
