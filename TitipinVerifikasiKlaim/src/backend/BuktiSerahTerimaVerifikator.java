package backend;

import java.util.Map;

public class BuktiSerahTerimaVerifikator implements VerifikatorKlaim {
    @Override
    public void validasi(Klaim klaim, Map<String, String> konteks) throws VerifikasiKlaimException {
        if (klaim.getBuktiKepemilikan() == null || klaim.getBuktiKepemilikan().trim().isEmpty()) {
            throw new VerifikasiKlaimException("Bukti kepemilikan awal pengklaim tidak ditemukan.");
        }

        String buktiSerah = konteks.get("bukti_serah_terima");
        if (buktiSerah == null || buktiSerah.trim().isEmpty()) {
            throw new VerifikasiKlaimException("Foto bukti serah terima bersama petugas wajib dipilih.");
        }
    }
}