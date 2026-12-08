package KatalogPelaporan;

import java.util.Locale;

public class KeywordCatalogFilter implements CatalogFilter {
    private final String keyword;

    public KeywordCatalogFilter(String keyword) {
        this.keyword = keyword == null ? "" : keyword.trim().toLowerCase(Locale.ROOT);
    }

    @Override
    public boolean matches(CatalogItem item) {
        if (keyword.isEmpty()) {
            return true;
        }
        return item.getTitle().toLowerCase(Locale.ROOT).contains(keyword)
                || item.getLocation().toLowerCase(Locale.ROOT).contains(keyword)
                || item.getTypeLabel().toLowerCase(Locale.ROOT).contains(keyword);
    }
}
