package groupid.pickcolor;

import javax.swing.*;
import java.awt.event.*;

public class AutoCloseDialog {
    // Method static yang bisa dipanggil dari class lain
    public static void showAutoCloseDialog(String message, String title, int durationMs) {
        JOptionPane pane = new JOptionPane(
            message,
            JOptionPane.PLAIN_MESSAGE,
            JOptionPane.DEFAULT_OPTION,
            null,
            new Object[]{},
            null
        );

        JDialog dialog = pane.createDialog(title);
        dialog.setModal(false);

        Timer timer = new Timer(durationMs, e -> dialog.dispose());
        timer.setRepeats(false);

        dialog.addWindowListener(new WindowAdapter() {
            @Override
            public void windowOpened(WindowEvent e) {
                timer.start();
            }
        });

        dialog.setVisible(true);
    }

    // Method main untuk demo
    public static void main(String[] args) {
        showAutoCloseDialog("Pesan default\nurir", "Info", 3000);
    }
}