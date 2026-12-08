package backend;

import java.util.ArrayList;

public class KlaimDitolak extends KeputusanKlaim {
    private String alasan;

    public KlaimDitolak(String adminNim, String alasan) {
        super(adminNim);
        this.alasan = (alasan == null) ? "" : alasan.trim();
    }

    @Override
    public void proses(Klaim klaim, KlaimRepository repository, ArrayList<VerifikatorKlaim> verifikators)
            throws VerifikasiKlaimException {
        if (!klaim.isPending()) {
            throw new VerifikasiKlaimException("Klaim berstatus " + klaim.getStatusKlaim() + " tidak dapat ditolak.");
        }
        if (this.alasan.isEmpty()) {
            throw new VerifikasiKlaimException("Alasan penolakan wajib diisi.");
        }

        klaim.tolak(this.adminNim, this.alasan);
        repository.simpanPenolakan(klaim);
    }

    @Override
    public String pesanSukses(Klaim klaim) {
        return "Klaim " + klaim.getKodeTiket() + " ditolak. Barang tetap Tersedia untuk pengklaim lain.";
    }
}