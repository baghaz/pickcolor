package groupid.pickcolor;

import com.github.kwhat.jnativehook.GlobalScreen;
import com.github.kwhat.jnativehook.mouse.NativeMouseEvent;
import com.github.kwhat.jnativehook.mouse.NativeMouseListener;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class MouseEventExample extends JFrame implements NativeMouseListener {
    public MouseEventExample() {
        setTitle("Mouse Event Example");
        setSize(400, 300);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // Menambahkan MouseListener ke JFrame
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                System.out.println("Mouse clicked inside JFrame");
            }
        });

        // Menampilkan JFrame
        setVisible(true);
        
        // Mendaftarkan listener mouse global
        try {
            GlobalScreen.registerNativeHook();
            GlobalScreen.addNativeMouseListener(this);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void nativeMouseClicked(NativeMouseEvent e) {
        System.out.println("Hello World");
    }

    @Override
    public void nativeMousePressed(NativeMouseEvent e) {
        // Tidak digunakan
    }

    @Override
    public void nativeMouseReleased(NativeMouseEvent e) {
        // Tidak digunakan
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new MouseEventExample();
        });
    }
}