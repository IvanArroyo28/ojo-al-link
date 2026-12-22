# Ojo al Link para Android

App en Kotlin y Jetpack Compose que usa la API de Ojo al Link. Pegas un enlace, o lo compartes desde WhatsApp, el correo o el navegador, y te dice si parece seguro, sospechoso o peligroso, con su puntaje y las razones.

## Cómo está hecha

Sigue Clean Architecture, en tres capas dentro de `app/src/main/java/io/github/ivanarroyo28/ojoallink/`:

- `domain/`: los modelos (`AnalysisResult`, `Verdict`, `AnalysisError`), el contrato `UrlAnalysisRepository` y el caso de uso `AnalyzeUrlUseCase`. Es Kotlin puro: no conoce Android ni Retrofit.
- `data/`: `RemoteUrlAnalysisRepository` llama a `POST /api/analyze` con Retrofit y kotlinx.serialization, y convierte los errores de red en errores del dominio.
- `presentation/`: `AnalyzeViewModel` guarda el estado en un `StateFlow` y `AnalyzeScreen` lo dibuja con Compose. `share/` saca el enlace de un texto compartido.
- `di/`: módulos de Hilt que conectan las capas.

## Cómo correrla

1. Levanta la API en tu PC (desde `api/`):

   ```powershell
   .\mvnw spring-boot:run
   ```

   Queda en `http://localhost:8080`.

2. Abre la carpeta `android/` en Android Studio y corre la app en un emulador. El emulador ve tu PC en `10.0.2.2`, que es la dirección que la app usa por defecto.

### En un teléfono de verdad

El teléfono no ve `10.0.2.2`. Usa la IP de tu PC en la red wifi (en PowerShell, `ipconfig`, línea "Dirección IPv4") y ponla en `android/gradle.properties`:

```properties
ojoallink.apiUrl=http://192.168.1.10:8080/
```

El teléfono y el PC deben estar en la misma red, y el firewall de Windows debe dejar pasar el puerto 8080. La dirección tiene que terminar en `/`.

### La versión release

La versión release siempre usa la API publicada, `https://ojo-al-link.onrender.com/`. No necesita tu PC ni estar en la misma red.

### Por qué funciona con http

Android bloquea las conexiones `http` sin cifrar. La versión debug las permite con `src/debug/res/xml/network_security_config.xml` para que puedas usar la API de tu PC. La versión release usa el archivo de `src/main`, que solo acepta HTTPS.

## Pruebas

Las pruebas son de JVM y no necesitan emulador. Desde `android/`:

```powershell
.\gradlew testDebugUnitTest
```

Cubren el caso de uso, el repositorio contra un servidor falso (MockWebServer), el ViewModel y la lectura de enlaces compartidos.
