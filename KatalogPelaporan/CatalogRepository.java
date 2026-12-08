package KatalogPelaporan;

import java.util.List;

public interface CatalogRepository {
    List<CatalogItem> findAll();
    void save(CatalogItem item);
    void updateStatus(String id, String status);
}
