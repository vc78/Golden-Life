package com.goldenlife.backend.modules.catalog.validation;

import java.text.Normalizer;
import java.util.Locale;
import java.util.regex.Pattern;

public final class CatalogSlugHelper {

    private static final Pattern NON_ALPHANUM = Pattern.compile("[^a-z0-9]+");
    private static final Pattern EDGE_DASHES = Pattern.compile("^-+|-+$");

    private CatalogSlugHelper() {
    }

    public static String toSlug(String explicitSlug, String fallbackName, int maxLength) {
        String source = (explicitSlug != null && !explicitSlug.isBlank()) ? explicitSlug : fallbackName;
        if (source == null || source.isBlank()) {
            return "";
        }
        String normalized = Normalizer.normalize(source.trim(), Normalizer.Form.NFD)
                .replaceAll("\\p{InCombiningDiacriticalMarks}+", "")
                .toLowerCase(Locale.ROOT);
        String slug = NON_ALPHANUM.matcher(normalized).replaceAll("-");
        slug = EDGE_DASHES.matcher(slug).replaceAll("");
        if (slug.length() > maxLength) {
            slug = EDGE_DASHES.matcher(slug.substring(0, maxLength)).replaceAll("");
        }
        return slug;
    }

    public static String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
