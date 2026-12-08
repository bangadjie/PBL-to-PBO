package KatalogPelaporan;

import java.time.LocalDate;

public class LostItem extends CatalogItem {
    private final String storagePost;
    private final String redeemCode;

    public LostItem(String id, String title, String location, LocalDate reportedDate,
                    String status, String storagePost, String redeemCode) {
        super(id, title, location, reportedDate, status);
        this.storagePost = storagePost;
        this.redeemCode = redeemCode;
    }

    public String getStoragePost() {
        return storagePost;
    }

    public String getRedeemCode() {
        return redeemCode;
    }

    @Override
    public String getTypeLabel() {
        return "BARANG TEMUAN";
    }

    @Override
    public String getExtraInfo() {
        return "Pos: " + storagePost + " | Tiket: " + redeemCode;
    }
}
