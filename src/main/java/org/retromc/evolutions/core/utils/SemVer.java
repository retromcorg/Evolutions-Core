package org.retromc.evolutions.core.utils;

public final class SemVer {

    public enum Result {
        NEWER,
        SAME,
        OLDER,
        UNKNOWN
    }

    public static Result compare(String v1, String v2) {
        if (v1 == null || v2 == null) {
            return Result.UNKNOWN;
        }

        String[] a = stripMetadata(v1).split("\\.");
        String[] b = stripMetadata(v2).split("\\.");

        // Require strict x.x.x
        if (a.length != 3 || b.length != 3) {
            return Result.UNKNOWN;
        }

        try {
            for (int i = 0; i < 3; i++) {
                int ai = Integer.parseInt(a[i]);
                int bi = Integer.parseInt(b[i]);

                if (ai > bi) return Result.NEWER;
                if (ai < bi) return Result.OLDER;
            }
            return Result.SAME;
        } catch (NumberFormatException e) {
            return Result.UNKNOWN;
        }
    }

    private static String stripMetadata(String version) {
        String trimmed = version.trim();
        int dash = trimmed.indexOf('-');
        return dash >= 0 ? trimmed.substring(0, dash) : trimmed;
    }
}
