package backend;

import java.util.ArrayList;

public abstract class KeputusanKlaim {
    protected String adminNim;

    public KeputusanKlaim(String adminNim) {
        this.adminNim = adminNim;
    }

    public abstract void proses(
        Klaim klaim,
        KlaimRepository repository,
        ArrayList<VerifikatorKlaim> verifikators
    ) throws VerifikasiKlaimException;

    public abstract String pesanSukses(Klaim klaim);
}