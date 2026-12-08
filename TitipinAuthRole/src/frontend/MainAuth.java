package frontend;

import javax.swing.SwingUtilities;

public class MainAuth {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            FrmAuthRole form = new FrmAuthRole();
            form.setLocationRelativeTo(null);
            form.setVisible(true);
        });
    }
}
