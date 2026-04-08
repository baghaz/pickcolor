/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package newpackage;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class AppWithSystemTray extends JFrame {
    private JButton startButton;
    private JButton stopButton;
    private JLabel statusLabel;
    
    private SystemTray systemTray;
    private TrayIcon trayIcon;
    private MenuItem statusItem; // Tambahkan referensi untuk statusItem
    private boolean isStarted = false;
    
    public AppWithSystemTray() {
        initializeGUI();
        initializeSystemTray();
    }
    
    private void initializeGUI() {
        setTitle("Application dengan System Tray");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(300, 150);
        setLocationRelativeTo(null);
        
        // Panel utama
        JPanel mainPanel = new JPanel(new BorderLayout());
        
        // Panel untuk status
        JPanel statusPanel = new JPanel();
        statusLabel = new JLabel("Status: Stopped");
        statusLabel.setFont(new Font("Arial", Font.BOLD, 14));
        statusPanel.add(statusLabel);
        
        // Panel untuk tombol
        JPanel buttonPanel = new JPanel(new FlowLayout());
        
        startButton = new JButton("Start");
        stopButton = new JButton("Stop");
        
        // Awalnya tombol stop disabled
        stopButton.setEnabled(false);
        
        // Action listener untuk start button
        startButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                startApplication();
            }
        });
        
        // Action listener untuk stop button
        stopButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                stopApplication();
            }
        });
        
        buttonPanel.add(startButton);
        buttonPanel.add(stopButton);
        
        mainPanel.add(statusPanel, BorderLayout.CENTER);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);
        
        add(mainPanel);
    }
    
    private void initializeSystemTray() {
        // Check apakah system tray didukung
        if (!SystemTray.isSupported()) {
            System.out.println("SystemTray tidak didukung!");
            return;
        }
        
        systemTray = SystemTray.getSystemTray();
        
        // Buat icon untuk system tray (menggunakan icon default)
        Image image = createTrayIcon();
        
        // Buat popup menu untuk system tray
        PopupMenu popup = new PopupMenu();
        
        MenuItem startItem = new MenuItem("Start");
        MenuItem stopItem = new MenuItem("Stop");
        MenuItem showItem = new MenuItem("Show Window");
        statusItem = new MenuItem("Status: Stopped");
        MenuItem exitItem = new MenuItem("Exit");
        
        // Status item tidak bisa diklik (disabled)
        statusItem.setEnabled(false);
        
        // Action listeners untuk menu items
        startItem.addActionListener(e -> {
            startApplication();
            updateMenuItems(startItem, stopItem);
        });
        stopItem.addActionListener(e -> {
            stopApplication();
            updateMenuItems(startItem, stopItem);
        });
        showItem.addActionListener(e -> {
            setVisible(true);
            setExtendedState(JFrame.NORMAL);
            toFront();
        });
        exitItem.addActionListener(e -> System.exit(0));
        
        popup.add(startItem);
        popup.add(stopItem);
        popup.addSeparator();
        popup.add(showItem);
        popup.add(statusItem);
        popup.add(exitItem);
        
        // Buat tray icon
        trayIcon = new TrayIcon(image, "Application - Stopped", popup);
        trayIcon.setImageAutoSize(true);
        
        // Double click untuk show/hide window
        trayIcon.addActionListener(e -> {
            if (isVisible()) {
                setVisible(false);
            } else {
                setVisible(true);
                setExtendedState(JFrame.NORMAL);
                toFront();
            }
        });
        
        try {
            systemTray.add(trayIcon);
        } catch (AWTException e) {
            System.err.println("Error menambahkan tray icon: " + e.getMessage());
        }
        
        // Override window closing untuk minimize ke system tray
        setDefaultCloseOperation(JFrame.HIDE_ON_CLOSE);
    }
    
    private Image createTrayIcon() {
        // Membuat icon sederhana menggunakan BufferedImage
        int size = 16;
        java.awt.image.BufferedImage image = new java.awt.image.BufferedImage(
            size, size, java.awt.image.BufferedImage.TYPE_INT_ARGB);
        
        Graphics2D g2d = image.createGraphics();
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        
        // Gambar lingkaran merah untuk status stopped
        g2d.setColor(Color.RED);
        g2d.fillOval(2, 2, size-4, size-4);
        g2d.setColor(Color.BLACK);
        g2d.drawOval(2, 2, size-4, size-4);
        
        g2d.dispose();
        
        return image;
    }
    
    private Image createStartedIcon() {
        // Icon hijau untuk status started
        int size = 16;
        java.awt.image.BufferedImage image = new java.awt.image.BufferedImage(
            size, size, java.awt.image.BufferedImage.TYPE_INT_ARGB);
        
        Graphics2D g2d = image.createGraphics();
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        
        g2d.setColor(Color.GREEN);
        g2d.fillOval(2, 2, size-4, size-4);
        g2d.setColor(Color.BLACK);
        g2d.drawOval(2, 2, size-4, size-4);
        
        g2d.dispose();
        
        return image;
    }
    
    private void startApplication() {
        isStarted = true;
        
        // Update GUI
        statusLabel.setText("Status: Started");
        statusLabel.setForeground(Color.GREEN);
        startButton.setEnabled(false);
        stopButton.setEnabled(true);
        
        // Update System Tray
        if (trayIcon != null) {
            trayIcon.setToolTip("Application - Started");
            trayIcon.setImage(createStartedIcon());
            
            // Update status menu dengan cara menghapus dan membuat ulang
            updateStatusMenu();
            
            trayIcon.displayMessage("Application", "Service berhasil dimulai!", 
                                  TrayIcon.MessageType.INFO);
        }
        
        System.out.println("Application started!");
    }
    
    private void stopApplication() {
        isStarted = false;
        
        // Update GUI
        statusLabel.setText("Status: Stopped");
        statusLabel.setForeground(Color.RED);
        startButton.setEnabled(true);
        stopButton.setEnabled(false);
        
        // Update System Tray
        if (trayIcon != null) {
            trayIcon.setToolTip("Application - Stopped");
            trayIcon.setImage(createTrayIcon());
            
            // Update status menu dengan cara menghapus dan membuat ulang
            updateStatusMenu();
            
            trayIcon.displayMessage("Application", "Service berhasil dihentikan!", 
                                  TrayIcon.MessageType.INFO);
        }
        
        System.out.println("Application stopped!");
    }
    
    private void updateMenuItems(MenuItem startItem, MenuItem stopItem) {
        if (isStarted) {
            startItem.setEnabled(false);
            stopItem.setEnabled(true);
        } else {
            startItem.setEnabled(true);
            stopItem.setEnabled(false);
        }
    }
    
    private void updateStatusMenu() {
        if (trayIcon != null) {
            PopupMenu popup = trayIcon.getPopupMenu();
            
            // Hapus menu lama dan buat ulang
            popup.removeAll();
            
            MenuItem startItem = new MenuItem("Start");
            MenuItem stopItem = new MenuItem("Stop");
            MenuItem showItem = new MenuItem("Show Window");
            statusItem = new MenuItem(isStarted ? "Status: Started" : "Status: Stopped");
            MenuItem exitItem = new MenuItem("Exit");
            
            // Set enable/disable berdasarkan status
            startItem.setEnabled(!isStarted);
            stopItem.setEnabled(isStarted);
            statusItem.setEnabled(false);
            
            // Action listeners
            startItem.addActionListener(e -> {
                startApplication();
            });
            stopItem.addActionListener(e -> {
                stopApplication();
            });
            showItem.addActionListener(e -> {
                setVisible(true);
                setExtendedState(JFrame.NORMAL);
                toFront();
            });
            exitItem.addActionListener(e -> System.exit(0));
            
            // Tambahkan ke popup menu
            popup.add(startItem);
            popup.add(stopItem);
            popup.addSeparator();
            popup.add(showItem);
            popup.add(statusItem);
            popup.add(exitItem);
        }
    }
    
    public static void main(String[] args) {
        // Set look and feel
        try {
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        SwingUtilities.invokeLater(() -> {
            new AppWithSystemTray().setVisible(true);
        });
    }
}