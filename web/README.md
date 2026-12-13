# Ojo al Link: web

Pantalla en Angular para revisar si un enlace parece phishing. Le pregunta a la API de `../api`.

## Qué necesitas

- Node.js 24 LTS (sirve 22.22 o más nuevo). Revisa con `node -v`.
- La API corriendo en el puerto 8080.

## Cómo correrla

En una terminal, la API:

```
cd api
.\mvnw.cmd spring-boot:run
```

En otra terminal, la web:

```
cd web
npm install
npm start
```

Abre http://localhost:4200. El archivo `src/proxy.conf.json` manda las llamadas a `/api` al puerto 8080, así que no hace falta configurar nada más.

## Pruebas

```
npm test
```

Usa Vitest. Las pruebas no necesitan la API encendida: usan respuestas falsas.

## Cómo está organizada

- `src/app/models/`: los tipos que copian la respuesta de la API.
- `src/app/core/analysis.service.ts`: el único que llama a la API.
- `src/app/features/analyzer/`: la pantalla con el formulario y los ejemplos.
- `src/app/features/result-card/`: la tarjeta del resultado.
- `src/app/shared/`: el veredicto y la barra del puntaje.
