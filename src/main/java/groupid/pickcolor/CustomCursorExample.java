package groupid.pickcolor;

import javax.swing.*;
import java.awt.*;

public class CustomCursorExample {
    public static void main(String[] args) {
        // Membuat frame
        JFrame frame = new JFrame("Custom Cursor Example");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(400, 300);
        
        // Membuat panel
        JPanel panel = new JPanel();
        
        // Mengubah cursor
        // Anda bisa menggunakan cursor default atau membuat cursor kustom
        Cursor customCursor = Toolkit.getDefaultToolkit().createCustomCursor(
                new ImageIcon("path/to/your/cursor/image.png").getImage(),
                new Point(0, 0), "Custom Cursor");
        
        panel.setCursor(customCursor);
        
        // Menambahkan panel ke frame
        frame.add(panel);
        frame.setVisible(true);
    }
}