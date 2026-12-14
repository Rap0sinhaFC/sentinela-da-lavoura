# Esquema de Ligação e Montagem - Estação IoT

Guia de conexões entre o microcontrolador **ESP32 DevKit V1**, os sensores ambientais e o módulo de atuação.

## Mapa de Pinos (Pinout)

| Componente | Pino no Módulo | Pino no ESP32 | Observação Técnica |
| :--- | :---: | :---: | :--- |
| **Sensor Capacitivo Solo 1 (10 cm)** | `AOUT` | `GPIO 34` | Canal ADC1 (sem conflito com Wi-Fi) |
| **Sensor Capacitivo Solo 2 (20 cm)** | `AOUT` | `GPIO 35` | Canal ADC1 (sem conflito com Wi-Fi) |
| **Sensor Microclimático DHT22** | `DATA` | `GPIO 4` | Usar resistor pull-up de 10 kΩ entre DATA e 3.3V |
| **Módulo Relé Optoacoplado 5V** | `IN` | `GPIO 26` | Aciona a eletroválvula de irrigação |
| **Barramento Positivo Sensores** | `VCC` | `3V3` | Alimentação regulada de 3,3V |
| **Barramento Positivo Relé** | `VCC` | `VIN (5V)` | Alimentação de 5V para bobina do relé |
| **Referência Comum** | `GND` | `GND` | Terra compartilhado entre placa, sensores e fonte |

## Notas de Montagem em Campo

1. **Proteção contra Umidade:** A placa ESP32, o controlador de carga solar e o módulo relé devem ser alojados em caixa hermética (IP65) fixada acima do nível de respingos da irrigação.
2. **Isolamento dos Sensores Capacitivos:** Recomenda-se aplicar verniz isolante ou tubo termo-retrátil apenas na borda superior eletrônica do sensor capacitivo, mantendo a haste de leitura livre em contato com o solo.
3. **Alimentação Fotovoltaica:** O painel solar alimenta o módulo carregador (TP4056 / controlador MPPT de pequeno porte) conectado à bateria Li-ion 18650, garantindo operação contínua sem rede elétrica.
