package groupid.pickcolor;

import com.github.kwhat.jnativehook.GlobalScreen;
import com.github.kwhat.jnativehook.NativeHookException;
import com.github.kwhat.jnativehook.mouse.NativeMouseEvent;
import com.github.kwhat.jnativehook.mouse.NativeMouseInputListener;
import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.net.URL;

public class ColorPickerFrame extends JFrame implements NativeMouseInputListener {

    private JButton startButton = new JButton("Start");
    private JButton stopButton = new JButton("Stop");
    private boolean isPicking = false;
    private Cursor customCursor;
    private Robot robot;

    public ColorPickerFrame() {
        try {
            robot = new Robot();
        } catch (AWTException e) {
            e.printStackTrace();
        }

        initializeUI();

        try {
            GlobalScreen.registerNativeHook();
            GlobalScreen.addNativeMouseListener(this);
            GlobalScreen.addNativeMouseMotionListener(this);
        } catch (NativeHookException ex) {
            System.err.println("Gagal mendaftar hook native: " + ex.getMessage());
            System.exit(1);
        }
    }

    private void initializeUI() {
        setTitle("Color Picker");
        setSize(300, 100);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new FlowLayout());

        startButton.addActionListener(e -> startColorPicker());
        stopButton.addActionListener(e -> stopColorPicker());
        stopButton.setVisible(false);

        add(startButton);
        add(stopButton);

        // Persiapkan custom cursor
        try {
            URL imageUrl = ColorPickerFrame.class.getResource("/img/ico.png");
            if (imageUrl != null) {
                BufferedImage cursorImg = ImageIO.read(imageUrl);
                customCursor = Toolkit.getDefaultToolkit().createCustomCursor(
                        cursorImg,
                        new Point(16, 16),
                        "Custom Cursor"
                );
            } else {
                customCursor = Cursor.getPredefinedCursor(Cursor.CROSSHAIR_CURSOR);
            }
        } catch (Exception e) {
            customCursor = Cursor.getDefaultCursor();
            e.printStackTrace();
        }
    }

    private void startColorPicker() {
        isPicking = true;
        startButton.setVisible(false);
        stopButton.setVisible(true);
        
        // Ganti kursor global
        try {
            // Metode untuk mengubah kursor global
            setGlobalCursor(customCursor);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void setGlobalCursor(Cursor cursor) {
        // Metode untuk mengatur kursor global
        Toolkit toolkit = Toolkit.getDefaultToolkit();
        toolkit.setDynamicLayout(true);
        
        // Cara alternatif untuk mengatur kursor global
        try {
            // Gunakan Robot untuk memindahkan kursor
            Point currentLocation = MouseInfo.getPointerInfo().getLocation();
            robot.mouseMove(currentLocation.x, currentLocation.y);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void stopColorPicker() {
        isPicking = false;
        startButton.setVisible(true);
        stopButton.setVisible(false);
        
        // Kembalikan ke kursor default
        Toolkit.getDefaultToolkit().setDynamicLayout(false);
        this.setCursor(Cursor.getDefaultCursor());
    }

    @Override
    public void nativeMouseMoved(NativeMouseEvent e) {
        if (isPicking) {
            Point mousePosition = new Point(e.getX(), e.getY());
            Color pixelColor = robot.getPixelColor(mousePosition.x, mousePosition.y);
            System.out.println("Posisi mouse: " + mousePosition + ", Warna: " + pixelColor);
        }
    }

    // Implementasi method lainnya...

    @Override
    protected void finalize() throws Throwable {
        try {
            GlobalScreen.unregisterNativeHook();
        } catch (NativeHookException ex) {
            System.err.println("Gagal menghapus hook native: " + ex.getMessage());
        }
        super.finalize();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            ColorPickerFrame frame = new ColorPickerFrame();
            frame.setVisible(true);
        });
    }
}