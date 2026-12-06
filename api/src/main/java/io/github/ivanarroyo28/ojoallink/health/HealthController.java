package io.github.ivanarroyo28.ojoallink.health;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Endpoint de salud ("health check"): permite saber si la API está corriendo.
 * GET /api/health  →  {"status":"ok","app":"Ojo al Link"}
 */
@RestController
public class HealthController {

	static final String APP_NAME = "Ojo al Link";

	@GetMapping("/api/health")
	public HealthResponse health() {
		return new HealthResponse("ok", APP_NAME);
	}

}
