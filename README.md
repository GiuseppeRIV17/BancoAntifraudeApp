# BancoAntifraudeApp

Aplicación móvil bancaria desarrollada en **Kotlin** para Android que permite gestionar operaciones financieras (login, consulta de saldo/movimientos y transferencias SPEI) integrando detección de fraude en tiempo real mediante una arquitectura cliente-servidor.

## Arquitectura del Sistema

La app actúa como el cliente móvil dentro de un ecosistema de tres capas:

```text
[ Android App (Kotlin + Retrofit) ] 
              │
              ▼ (HTTP / JSON)
[ Backend Core (Spring Boot :8080) ]
              │
              ▼ (Inferencia en tiempo real)
[ Motor Antifraude IA (Python / FastAPI :8000) ]
