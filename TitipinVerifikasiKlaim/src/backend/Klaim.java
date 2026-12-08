package backend;

    import java.sql.Timestamp;

public class Klaim {
    private int idKlaim;
    private String kodeTiket; 
    private int itemId;
    private String claimerNim;
    private String adminNim;
    private String buktiKepemilikan;
    private String buktiSerahTerima;
    private String ciriKhusus;
    private String statusKlaim;
    private String redeemCodeHash;
    private Timestamp redeemExpiresAt;
    private Timestamp redeemUsedAt;
    private String alasanPenolakan;
    private String namaBarang;
    private String namaClaimer;
    private String statusBarang;

    public Klaim(){
    }

    public Klaim(int idKlaim, String kodeTiket, int itemId, String claimerNim,
                 String buktiKepemilikan, String statusKlaim) {
        this.idKlaim = idKlaim;
        this.kodeTiket = kodeTiket;
        this.itemId = itemId;
        this.claimerNim = claimerNim;
        this.buktiKepemilikan = buktiKepemilikan;
        this.statusKlaim = statusKlaim;
    }

    public int getIdKlaim() { return idKlaim; }
    public String getKodeTiket() { return kodeTiket; }
    public int getItemId() { return itemId; }
    public String getClaimerNim() { return claimerNim; }
    public String getAdminNim() { return adminNim; }
    public String getBuktiKepemilikan() { return buktiKepemilikan; }
    public String getBuktiSerahTerima() { return buktiSerahTerima; }
    public String getCiriKhusus() { return ciriKhusus; }
    public String getStatusKlaim() { return statusKlaim; }
    public String getRedeemCodeHash() { return redeemCodeHash; }
    public Timestamp getRedeemExpiresAt() { return redeemExpiresAt; }
    public Timestamp getRedeemUsedAt() { return redeemUsedAt; }
    public String getAlasanPenolakan() { return alasanPenolakan; }
    public String getNamaBarang() { return namaBarang; }
    public String getNamaClaimer() { return namaClaimer; }
    public String getStatusBarang() { return statusBarang; }

    public void setIdKlaim(int idKlaim) { this.idKlaim = idKlaim; }
    public void setKodeTiket(String kodeTiket) { this.kodeTiket = kodeTiket; }
    public void setItemId(int itemId) { this.itemId = itemId; }
    public void setClaimerNim(String claimerNim) { this.claimerNim = claimerNim; }
    public void setAdminNim(String adminNim) { this.adminNim = adminNim; }
    public void setBuktiKepemilikan(String buktiKepemilikan) { this.buktiKepemilikan = buktiKepemilikan; }
    public void setBuktiSerahTerima(String buktiSerahTerima) { this.buktiSerahTerima = buktiSerahTerima; }
    public void setCiriKhusus(String ciriKhusus) { this.ciriKhusus = ciriKhusus; }
    public void setStatusKlaim(String statusKlaim) { this.statusKlaim = statusKlaim; }
    public void setRedeemCodeHash(String redeemCodeHash) { this.redeemCodeHash = redeemCodeHash; }
    public void setRedeemExpiresAt(Timestamp redeemExpiresAt) { this.redeemExpiresAt = redeemExpiresAt; }
    public void setRedeemUsedAt(Timestamp redeemUsedAt) { this.redeemUsedAt = redeemUsedAt; }
    public void setAlasanPenolakan(String alasanPenolakan) { this.alasanPenolakan = alasanPenolakan; }
    public void setNamaBarang(String namaBarang) { this.namaBarang = namaBarang; }
    public void setNamaClaimer(String namaClaimer) { this.namaClaimer = namaClaimer; }
    public void setStatusBarang(String statusBarang) { this.statusBarang = statusBarang; }

    public boolean isPending() {
        return "Diajukan".equals(this.statusKlaim);
    }

    public boolean isExpired() {
        if (this.redeemExpiresAt == null) {
            return true;
        }
        return this.redeemExpiresAt.before(new Timestamp(System.currentTimeMillis()));
    }

    public void setujui(String adminNim, String buktiSerahPath) {
        this.statusKlaim = "Disetujui";
        this.adminNim = adminNim;
        this.buktiSerahTerima = buktiSerahPath;
        this.redeemUsedAt = new Timestamp(System.currentTimeMillis());
        this.alasanPenolakan = null;
        this.statusBarang = "Selesai";
    }

    public void tolak(String adminNim, String alasan) {
        this.statusKlaim = "Ditolak";
        this.adminNim = adminNim;
        this.alasanPenolakan = alasan;
    }
}