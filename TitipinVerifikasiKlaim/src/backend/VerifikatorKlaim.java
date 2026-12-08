package backend;

import java.util.Map;

public interface VerifikatorKlaim {
    void validasi(Klaim klaim, Map<String, String> konteks) throws VerifikasiKlaimException;
}
