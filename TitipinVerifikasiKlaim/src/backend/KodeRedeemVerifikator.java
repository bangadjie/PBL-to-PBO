package backend;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Map;

public class KodeRedeemVerifikator implements VerifikatorKlaim {
    private static final String ALPHABET = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
    private static final int LENGTH = 5;

    @Override
    public void validasi(Klaim klaim, Map<String, String> konteks) throws VerifikasiKlaimException {
        String raw = konteks.get("redeem_code");
        if (raw == null) {
            raw = "";
        }
        String clean = raw.trim().toUpperCase();

        if (clean.length() != LENGTH) {
            throw new VerifikasiKlaimException("Kode redeem harus tepat 5 karakter.");
        }

        for (int i = 0; i < clean.length(); i++) {
            char c = clean.charAt(i);
            if (ALPHABET.indexOf(c) < 0) {
                throw new VerifikasiKlaimException("Kode redeem mengandung karakter yang tidak valid.");
            }
        }

        if (klaim.isExpired()) {
            throw new VerifikasiKlaimException("Kode redeem sudah kedaluwarsa (batas 24 jam).");
        }

        String inputHash = hashSha256(clean);
        if (klaim.getRedeemCodeHash() == null || !klaim.getRedeemCodeHash().equals(inputHash)) {
            throw new VerifikasiKlaimException("Kode redeem tidak cocok dengan tiket klaim.");
        }
    }

    private String hashSha256(String rawCode) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(rawCode.getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder();
            for (byte b : hash) {
                hex.append(String.format("%02x", b));
            }
            return hex.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("Algoritma SHA-256 tidak tersedia", e);
        }
    }
}