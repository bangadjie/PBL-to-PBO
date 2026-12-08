package backend;

import java.util.ArrayList;

public class ClaimVerificationService {
    private KlaimRepository repository;
    private ArrayList<VerifikatorKlaim> verifikators;

    public ClaimVerificationService(KlaimRepository repository, ArrayList<VerifikatorKlaim> verifikators) {
        this.repository = repository;
        this.verifikators = verifikators;
    }

    public ArrayList<Klaim> daftarPending() {
        repository.expireOverdue();
        return repository.findPending();
    }

    public Klaim cariTiket(String kodeTiket) throws VerifikasiKlaimException {
        repository.expireOverdue();
        if (kodeTiket == null || kodeTiket.trim().isEmpty()) {
            throw new VerifikasiKlaimException("Masukkan kode tiket terlebih dahulu.");
        }
        return repository.findByTicket(kodeTiket);
    }

    public String verifikasi(int idKlaim, KeputusanKlaim keputusan) throws VerifikasiKlaimException {
        repository.expireOverdue();

        Klaim klaim = repository.findById(idKlaim);
        if (klaim == null) {
            throw new VerifikasiKlaimException("Tiket klaim tidak ditemukan.");
        }

        keputusan.proses(klaim, repository, verifikators);
        return keputusan.pesanSukses(klaim);
    }
}