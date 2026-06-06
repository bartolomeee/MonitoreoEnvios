# Monitoreo de Envíos - App Android

App móvil nativa Android para monitoreo de envíos en tiempo real.

## Funcionalidades
- Login con autenticación JWT
- Restablecer contraseña
- Mapa con vehículos en tiempo real (marcadores con color, rotación, placa y velocidad)
- Notificaciones de estado de envíos

## Tecnologías
- Kotlin
- Retrofit 2 (consumo de APIs REST)
- Google Maps SDK
- Coroutines
- Material Design

## Credenciales de prueba
- Usuario: admin
- Contraseña: 123456_-2026

## APIs utilizadas
- POST /api/v1/auth/login
- POST /api/v1/auth/forgot
- GET /api/v1/vehicles
- GET /api/v1/notifications
