package KatalogPelaporan;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class CatalogService {
    private final CatalogRepository repository;

    public CatalogService(CatalogRepository repository) {
        this.repository = Objects.requireNonNull(repository, "CatalogRepository wajib diisi");
    }

    public List<CatalogItem> getCatalog(CatalogFilter filter) {
        List<CatalogItem> all = repository.findAll();
        if (filter == null) {
            return all;
        }
        List<CatalogItem> result = new ArrayList<>();
        for (CatalogItem item : all) {
            if (filter.matches(item)) {
                result.add(item);
            }
        }
        return result;
    }

    public void addCatalogItem(CatalogItem item) {
        repository.save(item);
    }

    public void changeStatus(String id, String newStatus) {
        repository.updateStatus(id, newStatus);
    }
}
