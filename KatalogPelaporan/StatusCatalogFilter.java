package KatalogPelaporan;

import java.util.Locale;

public class StatusCatalogFilter implements CatalogFilter {
    private final String status;

    public StatusCatalogFilter(String status) {
        this.status = status == null ? "" : status.trim().toLowerCase(Locale.ROOT);
    }

    @Override
    public boolean matches(CatalogItem item) {
        if (status.isEmpty()) {
            return true;
        }
        return item.getStatus().toLowerCase(Locale.ROOT).equals(status);
    }
}
