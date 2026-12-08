package backend;

import java.util.ArrayList;

public interface KlaimRepository {
    void expireOverdue();
    Klaim findById(int idKlaim);
    Klaim findByTicket(String kodeTiket);
    ArrayList<Klaim> findPending();
    void simpanPersetujuan(Klaim klaim) throws VerifikasiKlaimException;
    void simpanPenolakan(Klaim klaim) throws VerifikasiKlaimException;
}