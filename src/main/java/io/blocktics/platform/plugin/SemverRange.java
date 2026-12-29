package io.blocktics.platform.plugin;

/**
 * Evaluador liviano de rangos SemVer para validar {@code coreVersionRange} en plugins.
 *
 * Soporta comparadores separados por espacios (AND lógico):
 * - {@code >=1.0.0 <2.0.0}
 * - {@code ^1.0.0} (compatible con la misma versión mayor)
 * - {@code >=1.2.0}, {@code <=2.0.0}, {@code >1.0.0}, {@code <2.0.0}, {@code 1.0.0}
 * - {@code *} o vacío (acepta cualquier versión)
 */
public final class SemverRange {

    private SemverRange() {}

    public static boolean matches(String actualVersion, String range) {
        if (range == null || range.isBlank() || "*".equals(range.trim())) {
            return true;
        }
        int[] actual = parseVersion(actualVersion);
        if (actual == null) {
            return false;
        }
        String[] tokens = range.trim().split("\\s+");
        for (String token : tokens) {
            if (!matchesToken(actual, token)) {
                return false;
            }
        }
        return true;
    }

    private static boolean matchesToken(int[] actual, String token) {
        if (token.startsWith("^")) {
            int[] base = parseVersion(token.substring(1));
            if (base == null) return false;
            int[] upper = new int[]{base[0] + 1, 0, 0};
            return compare(actual, base) >= 0 && compare(actual, upper) < 0;
        }
        if (token.startsWith(">=")) {
            int[] target = parseVersion(token.substring(2));
            return target != null && compare(actual, target) >= 0;
        }
        if (token.startsWith("<=")) {
            int[] target = parseVersion(token.substring(2));
            return target != null && compare(actual, target) <= 0;
        }
        if (token.startsWith(">")) {
            int[] target = parseVersion(token.substring(1));
            return target != null && compare(actual, target) > 0;
        }
        if (token.startsWith("<")) {
            int[] target = parseVersion(token.substring(1));
            return target != null && compare(actual, target) < 0;
        }
        int[] exact = parseVersion(token.startsWith("=") ? token.substring(1) : token);
        return exact != null && compare(actual, exact) == 0;
    }

    static int[] parseVersion(String raw) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        String clean = raw.trim();
        int dash = clean.indexOf('-');
        if (dash >= 0) {
            clean = clean.substring(0, dash);
        }
        int plus = clean.indexOf('+');
        if (plus >= 0) {
            clean = clean.substring(0, plus);
        }
        String[] parts = clean.split("\\.");
        if (parts.length < 1 || parts.length > 3) {
            return null;
        }
        int[] out = new int[]{0, 0, 0};
        try {
            for (int i = 0; i < parts.length; i++) {
                out[i] = Integer.parseInt(parts[i]);
                if (out[i] < 0) return null;
            }
        } catch (NumberFormatException e) {
            return null;
        }
        return out;
    }

    private static int compare(int[] a, int[] b) {
        for (int i = 0; i < 3; i++) {
            if (a[i] != b[i]) {
                return Integer.compare(a[i], b[i]);
            }
        }
        return 0;
    }
}
