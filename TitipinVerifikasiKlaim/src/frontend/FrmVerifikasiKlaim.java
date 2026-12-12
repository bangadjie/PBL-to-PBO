package frontend;

import backend.*;
import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.File;
import java.util.ArrayList;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

public class FrmVerifikasiKlaim extends JFrame {
    private ClaimVerificationService service;
    private String adminNim;
    private int selectedClaimId = -1;

    private JTextField txtCariTiket;
    private JTextField txtRedeemCode;
    private JTextField txtFotoSerah;
    private JTextField txtAlasanTolak;
    private JLabel lblDetailTiket;
    private JLabel lblCiriKhusus;
    private JButton btnCari;
    private JButton btnPilihFoto;
    private JButton btnSetujui;
    private JButton btnTolak;
    private JTable tblPending;

    public FrmVerifikasiKlaim(String adminNim) {
        this.adminNim = adminNim;

        ArrayList<VerifikatorKlaim> daftarVerifikator = new ArrayList<>();
        daftarVerifikator.add(new KodeRedeemVerifikator());
        daftarVerifikator.add(new BuktiSerahTerimaVerifikator());

        this.service = new ClaimVerificationService(
            new PostgresKlaimRepository(),
            daftarVerifikator
        );

        initComponents();
        setLocationRelativeTo(null);
        tampilkanData();
        kosongkanForm();
    }

    private void initComponents() {
        setTitle("TITIPIN - Verifikasi Klaim Petugas (" + adminNim + ")");
        setSize(850, 560);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        JPanel pnlForm = new JPanel(new GridLayout(7, 2, 8, 8));
        pnlForm.setBorder(BorderFactory.createEmptyBorder(12, 12, 6, 12));

        txtCariTiket = new JTextField();
        btnCari = new JButton("Cari Tiket");
        JPanel pnlCari = new JPanel(new BorderLayout(5, 0));
        pnlCari.add(txtCariTiket, BorderLayout.CENTER);
        pnlCari.add(btnCari, BorderLayout.EAST);

        lblDetailTiket = new JLabel("Klik baris pada tabel di bawah atau cari kode tiket.");
        lblDetailTiket.setFont(lblDetailTiket.getFont().deriveFont(Font.BOLD));
        lblCiriKhusus = new JLabel("-");

        txtRedeemCode = new JTextField();
        txtFotoSerah = new JTextField();
        txtFotoSerah.setEnabled(false);
        btnPilihFoto = new JButton("Pilih Foto...");
        JPanel pnlFoto = new JPanel(new BorderLayout(5, 0));
        pnlFoto.add(txtFotoSerah, BorderLayout.CENTER);
        pnlFoto.add(btnPilihFoto, BorderLayout.EAST);

        txtAlasanTolak = new JTextField();

        btnSetujui = new JButton("Setujui & Serah Terima");
        btnTolak = new JButton("Tolak Klaim");

        pnlForm.add(new JLabel("Kode Tiket (KLM-...):"));
        pnlForm.add(pnlCari);
        pnlForm.add(new JLabel("Detail Tiket Terpilih:"));
        pnlForm.add(lblDetailTiket);
        pnlForm.add(new JLabel("Ciri Khusus dari Pengklaim:"));
        pnlForm.add(lblCiriKhusus);
        pnlForm.add(new JLabel("Kode Redeem (5 Karakter):"));
        pnlForm.add(txtRedeemCode);
        pnlForm.add(new JLabel("Foto Bukti Serah Terima:"));
        pnlForm.add(pnlFoto);
        pnlForm.add(new JLabel("Alasan Penolakan (Jika Ditolak):"));
        pnlForm.add(txtAlasanTolak);
        pnlForm.add(btnTolak);
        pnlForm.add(btnSetujui);

        add(pnlForm, BorderLayout.NORTH);

        tblPending = new JTable();
        add(new JScrollPane(tblPending), BorderLayout.CENTER);

        btnCari.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent evt) {
                btnCariActionPerformed(evt);
            }
        });

        btnPilihFoto.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent evt) {
                btnPilihFotoActionPerformed(evt);
            }
        });

        btnSetujui.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent evt) {
                btnSetujuiActionPerformed(evt);
            }
        });

        btnTolak.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent evt) {
                btnTolakActionPerformed(evt);
            }
        });

        tblPending.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent evt) {
                tblPendingMouseClicked(evt);
            }
        });
    }

    public void kosongkanForm() {
        selectedClaimId = -1;
        txtCariTiket.setText("");
        txtRedeemCode.setText("");
        txtFotoSerah.setText("");
        txtAlasanTolak.setText("");
        lblDetailTiket.setText("Klik baris pada tabel di bawah atau cari kode tiket.");
        lblCiriKhusus.setText("-");
    }

    private void tampilkan(ArrayList<Klaim> list) {
        String[] kolom = {"ID", "Kode Tiket", "Nama Barang", "Pengklaim", "Batas Berlaku"};
        DefaultTableModel model = new DefaultTableModel(kolom, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        for (Klaim k : list) {
            model.addRow(new Object[]{
                k.getIdKlaim(),
                k.getKodeTiket(),
                k.getNamaBarang(),
                k.getNamaClaimer(),
                k.getRedeemExpiresAt()
            });
        }
        tblPending.setModel(model);
    }

    public void tampilkanData() {
        try {
            tampilkan(service.daftarPending());
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(this, "Gagal memuat data database: " + ex.getMessage());
        }
    }

    private void btnCariActionPerformed(ActionEvent evt) {
        try {
            Klaim k = service.cariTiket(txtCariTiket.getText());
            if (k == null) {
                JOptionPane.showMessageDialog(this, "Tiket tidak ditemukan.");
                return;
            }
            selectedClaimId = k.getIdKlaim();
            lblDetailTiket.setText(k.getKodeTiket() + " | " + k.getNamaBarang() + " — " + k.getNamaClaimer() + " [" + k.getStatusKlaim() + "]");
            lblCiriKhusus.setText(k.getCiriKhusus() == null ? "-" : k.getCiriKhusus());
        } catch (VerifikasiKlaimException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(this, "Terjadi kesalahan database: " + ex.getMessage());
        }
    }

    private void btnPilihFotoActionPerformed(ActionEvent evt) {
        JFileChooser chooser = new JFileChooser();
        int hasil = chooser.showOpenDialog(this);
        if (hasil == JFileChooser.APPROVE_OPTION) {
            File file = chooser.getSelectedFile();
            txtFotoSerah.setText(file.getAbsolutePath());
        }
    }

    private void btnSetujuiActionPerformed(ActionEvent evt) {
        KeputusanKlaim keputusan = new KlaimDisetujui(
            adminNim,
            txtRedeemCode.getText(),
            txtFotoSerah.getText()
        );
        prosesKeputusan(keputusan);
    }

    private void btnTolakActionPerformed(ActionEvent evt) {
        KeputusanKlaim keputusan = new KlaimDitolak(
            adminNim,
            txtAlasanTolak.getText()
        );
        prosesKeputusan(keputusan);
    }

    private void prosesKeputusan(KeputusanKlaim keputusan) {
        if (selectedClaimId < 0) {
            JOptionPane.showMessageDialog(this, "Pilih atau cari tiket klaim terlebih dahulu.");
            return;
        }
        try {
            String pesan = service.verifikasi(selectedClaimId, keputusan);
            JOptionPane.showMessageDialog(this, pesan);
            kosongkanForm();
            tampilkanData();
        } catch (VerifikasiKlaimException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(this, "Gagal memproses ke database: " + ex.getMessage());
        }
    }

    private void tblPendingMouseClicked(MouseEvent evt) {
        int row = tblPending.getSelectedRow();
        if (row < 0) {
            return;
        }
        String tiket = tblPending.getValueAt(row, 1).toString();
        txtCariTiket.setText(tiket);
        btnCariActionPerformed(null);
    }
}