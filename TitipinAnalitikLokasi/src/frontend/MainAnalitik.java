package frontend;

import javax.swing.SwingUtilities;

public class MainAnalitik {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            FrmAnalitikLokasi form = new FrmAnalitikLokasi();
            form.setVisible(true);
        });
    }
}   
