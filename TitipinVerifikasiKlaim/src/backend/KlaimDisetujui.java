package backend;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class KlaimDisetujui extends KeputusanKlaim {
    private String redeemCode;
    private String buktiSerahPath;

    public KlaimDisetujui(String adminNim, String redeemCode, String buktiSerahPath) {
        super(adminNim);
        this.redeemCode = redeemCode;
        this.buktiSerahPath = buktiSerahPath;
    }

    @Override
    public void proses(Klaim klaim, KlaimRepository repository, ArrayList<VerifikatorKlaim> verifikators)
            throws VerifikasiKlaimException {
        if (!klaim.isPending()) {
            throw new VerifikasiKlaimException("Klaim ini sudah berstatus: " + klaim.getStatusKlaim());
        }
        if (!"Tersedia".equals(klaim.getStatusBarang())) {
            throw new VerifikasiKlaimException("Barang sudah tidak tersedia (Status: " + klaim.getStatusBarang() + ").");
        }

        Map<String, String> konteks = new HashMap<>();
        konteks.put("redeem_code", this.redeemCode);
        konteks.put("bukti_serah_terima", this.buktiSerahPath);

        for (VerifikatorKlaim verifikator : verifikators) {
            verifikator.validasi(klaim, konteks);
        }

        klaim.setujui(this.adminNim, this.buktiSerahPath);
        repository.simpanPersetujuan(klaim);
    }

    @Override
    public String pesanSukses(Klaim klaim) {
        return "Klaim " + klaim.getKodeTiket() + " disetujui. Barang \"" + klaim.getNamaBarang() + "\" ditandai Selesai.";
    }
}