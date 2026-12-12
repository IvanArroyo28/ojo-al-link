package io.github.ivanarroyo28.ojoallink.analysis.rule;

/**
 * Distancia de Levenshtein: cuántos cambios de UNA letra (cambiar, agregar o quitar)
 * hacen falta para pasar de un texto a otro.
 *   paypal  → paypa1       = 1 (cambiar "l" por "1")
 *   nequi   → nequii       = 1 (agregar una "i")
 *   bancolombia → bancolmbia = 1 (quitar una "o")
 */
final class Levenshtein {

    private Levenshtein() {
    }

    static int distance(String a, String b) {
        // previous[j] = distancia entre las primeras i-1 letras de a y las primeras j de b
        int[] previous = new int[b.length() + 1];
        int[] current = new int[b.length() + 1];
        for (int j = 0; j <= b.length(); j++) {
            previous[j] = j; // de "" a j letras: j inserciones
        }

        for (int i = 1; i <= a.length(); i++) {
            current[0] = i; // de i letras a "": i borrados
            for (int j = 1; j <= b.length(); j++) {
                int change = a.charAt(i - 1) == b.charAt(j - 1) ? 0 : 1;
                current[j] = Math.min(
                        Math.min(current[j - 1] + 1,   // agregar
                                previous[j] + 1),      // quitar
                        previous[j - 1] + change);     // cambiar (o nada si son iguales)
            }
            int[] swap = previous;
            previous = current;
            current = swap;
        }
        return previous[b.length()];
    }
}
