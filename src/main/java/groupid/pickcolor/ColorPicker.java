package groupid.pickcolor;

import java.awt.*;
import java.awt.datatransfer.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.imageio.ImageIO;
import javax.swing.*;

import com.github.kwhat.jnativehook.GlobalScreen;
import com.github.kwhat.jnativehook.NativeHookException;
import com.github.kwhat.jnativehook.mouse.NativeMouseEvent;
import com.github.kwhat.jnativehook.mouse.NativeMouseListener;

public class ColorPicker extends JWindow implements NativeMouseListener {
    private Robot robot;
    private JLabel hexLabel, hexLabel2;
    private JPanel colorPreview;
    private JButton startButton;
    private JButton stopButton;
    private Timer cursorTracker;
    private boolean isPicking = true; // Start in picking mode by default
    private Cursor pickerCursor;
    private Rectangle windowBounds = new Rectangle();
    private TrayIcon trayIcon;
    private SystemTray systemTray;
    private JWindow mouseTrackerWindow;
    private JLabel trackerLabel;

    public ColorPicker() {
        initializeComponents();
        setupRobot();
        setupLayout();
        setupListeners();
        setupCursorTracker();
        loadCustomCursor();
        setupSystemTray();
        setupMouseTrackerWindow();
        
        // Modified the mouse listener to copy actual hex code
        hexLabel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                // Copy the hex code displayed in hexLabel
                String hexCode = hexLabel.getText();
                
                // Create StringSelection with the hex code
                StringSelection stringSelection = new StringSelection(hexCode);
                
                // Get system clipboard
                Clipboard clipboard = Toolkit.getDefaultToolkit().getSystemClipboard();
                
                // Set clipboard contents
                clipboard.setContents(stringSelection, null);
                
                // Show confirmation message
                JOptionPane.showMessageDialog(null, "Color code copied to clipboard: " + hexCode);
            }
        });
        
        // Start in color picking mode by default
        startColorPicker();
        
        // Add a window listener to update our bounds when the window moves or resizes
        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentMoved(ComponentEvent e) {
                updateWindowBounds();
            }
            
            @Override
            public void componentResized(ComponentEvent e) {
                updateWindowBounds();
            }
        });
    }

    private void setupMouseTrackerWindow() {
        mouseTrackerWindow = new JWindow();
        mouseTrackerWindow.setBackground(new Color(0, 0, 0, 0)); // Transparent background
        
        trackerLabel = new JLabel();
        trackerLabel.setPreferredSize(new Dimension(40, 40));
        
        // Create custom tracker icon
        BufferedImage trackerImg = new BufferedImage(40, 40, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = trackerImg.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        
        // Draw outer ring
        g.setColor(new Color(0, 0, 0, 180));
        g.fillOval(0, 0, 39, 39);
        
        // Draw inner ring
        g.setColor(new Color(255, 255, 255, 180));
        g.fillOval(5, 5, 29, 29);
        
        // Draw crosshair
        g.setColor(new Color(0, 0, 0, 200));
        g.drawLine(20, 0, 20, 40);
        g.drawLine(0, 20, 40, 20);
        g.dispose();
        
        // Set tracker icon image
        ImageIcon trackerIcon = new ImageIcon(trackerImg);
        trackerLabel.setIcon(trackerIcon);
        
        mouseTrackerWindow.add(trackerLabel);
        mouseTrackerWindow.pack();
        mouseTrackerWindow.setAlwaysOnTop(true);
        
        // Start a timer to update tracker position
        Timer trackerPosTimer = new Timer(16, e -> {
            if (isPicking) {
                Point mousePos = MouseInfo.getPointerInfo().getLocation();
                mouseTrackerWindow.setLocation(mousePos.x - 20, mousePos.y - 20);
                
                if (!mouseTrackerWindow.isVisible()) {
                    mouseTrackerWindow.setVisible(true);
                }
            } else {
                if (mouseTrackerWindow.isVisible()) {
                    mouseTrackerWindow.setVisible(false);
                }
            }
        });
        trackerPosTimer.start();
    }

    private void setupSystemTray() {
        if (!SystemTray.isSupported()) {
            System.out.println("SystemTray is not supported");
            return;
        }
        
        systemTray = SystemTray.getSystemTray();
        
        // Create popup menu
        PopupMenu popup = new PopupMenu();
        
        // Create menu items
        MenuItem openItem = new MenuItem("Open App");
        openItem.addActionListener(e -> {
            setVisible(true);
            toFront();
        });
        
        MenuItem exitItem = new MenuItem("Exit");
        exitItem.addActionListener(e -> {
            cleanup();
            System.exit(-1);
        });
        
        MenuItem togglePickerItem = new MenuItem("Start/Stop Picker");
        togglePickerItem.addActionListener(e -> {
            if (isPicking) {
                stopColorPicker();
            } else {
                startColorPicker();
            }
        });
        
        // Add items to popup menu
        popup.add(openItem);
        popup.add(togglePickerItem);
        popup.addSeparator();
        popup.add(exitItem);
        
        // Create tray icon
        try {
            // Try to create an icon from resources
            Image trayIconImage = null;
            
            try {
                URL imageUrl = ColorPicker.class.getResource("/img/ico.png");
                if (imageUrl != null) {
                    trayIconImage = ImageIO.read(imageUrl);
                }
            } catch (Exception e) {
                // Resource not found, create a simple icon
                BufferedImage img = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
                Graphics2D g = img.createGraphics();
                g.setColor(Color.RED);
                g.fillRect(0, 0, 16, 16);
                g.setColor(Color.WHITE);
                g.drawLine(4, 8, 12, 8);
                g.drawLine(8, 4, 8, 12);
                g.dispose();
                trayIconImage = img;
            }
            
            trayIcon = new TrayIcon(trayIconImage, "Color Picker", popup);
            trayIcon.setImageAutoSize(true);
            
            // Add TrayIcon to SystemTray
            systemTray.add(trayIcon);
            
            // Add double-click behavior
            trayIcon.addActionListener(e -> {
                setVisible(true);
                toFront();
            });
            
        } catch (AWTException e) {
            System.out.println("TrayIcon could not be added.");
            e.printStackTrace();
        }
    }

    private void updateWindowBounds() {
        if (isVisible()) {
            windowBounds = getBounds();
        }
    }


  

    private void initializeComponents() {
        hexLabel = new JLabel("#FFFFFF");
        hexLabel.setFont(new Font("Monospaced", Font.BOLD, 16));
        hexLabel2 = new JLabel("#FFFFFF");
        hexLabel2.setFont(new Font("Monospaced", Font.BOLD, 16));
        
        colorPreview = new JPanel();
        colorPreview.setPreferredSize(new Dimension(50, 50));
        colorPreview.setBorder(BorderFactory.createLineBorder(Color.BLACK));
        colorPreview.setBackground(Color.WHITE);
        
        startButton = new JButton("Start Color Picker");
        stopButton = new JButton("Stop Picking");
        stopButton.setVisible(false);
    }
    
    private void setupRobot() {
        try {
            robot = new Robot();
        } catch (AWTException e) {
            JOptionPane.showMessageDialog(this, "Error creating robot: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
            System.exit(1);
        }
    }
    
    private void loadCustomCursor() {
        try {
            // First try to load from file - this assumes the cursor.png is in the same directory as the JAR
            try {
                URL cursorUrl = ColorPicker.class.getResource("/img/ico.png");
                BufferedImage cursorImg = ImageIO.read(cursorUrl);
                pickerCursor = Toolkit.getDefaultToolkit().createCustomCursor(
                    cursorImg, new Point(cursorImg.getWidth() / 2, cursorImg.getHeight() / 2), "color_picker_cursor");
            } catch (IOException e) {
                // If file not found, fall back to drawing a simple cursor
                BufferedImage cursorImg = new BufferedImage(32, 32, BufferedImage.TYPE_INT_ARGB);
                Graphics2D g = cursorImg.createGraphics();
                
                // Draw a more visible crosshair cursor
                g.setColor(Color.BLACK);
                g.drawOval(4, 4, 24, 24);
                g.setColor(Color.WHITE);
                g.drawOval(5, 5, 22, 22);
                g.setColor(Color.BLACK);
                g.drawLine(16, 0, 16, 32);
                g.drawLine(0, 16, 32, 16);
                g.setColor(Color.WHITE);
                g.drawLine(17, 0, 17, 32);
                g.drawLine(0, 17, 32, 17);
                g.dispose();
                
                pickerCursor = Toolkit.getDefaultToolkit().createCustomCursor(
                    cursorImg, new Point(16, 16), "color_picker_cursor");
            }
        } catch (Exception ex) {
            // If all else fails, use the crosshair cursor
            pickerCursor = new Cursor(Cursor.CROSSHAIR_CURSOR);
        }
    }
    
    private void setupLayout() {
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        JPanel infoPanel = new JPanel(new BorderLayout(10, 10));
        infoPanel.add(colorPreview, BorderLayout.WEST);
        infoPanel.add(hexLabel, BorderLayout.CENTER);
        infoPanel.add(hexLabel2, BorderLayout.SOUTH);
        
        JPanel buttonPanel = new JPanel(new CardLayout());
        buttonPanel.add(startButton, "start");
        buttonPanel.add(stopButton, "stop");
        
        mainPanel.add(infoPanel, BorderLayout.CENTER);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);
        
        add(mainPanel);
        pack();
        setLocationRelativeTo(null);
        
        // Initialize our bounds
        updateWindowBounds();
    }
    
    private void setupListeners() {
        // Start button action - starts the color picking mode
        startButton.addActionListener(e -> startColorPicker());
        
        // Stop button action - only this button will stop the color picker
        stopButton.addActionListener(e -> stopColorPicker());
        
        // Alt+P keyboard shortcut for toggling the color picker
        getRootPane().registerKeyboardAction(
            e -> {
                if (isPicking) {
                    stopColorPicker();
                } else {
                    startColorPicker();
                }
            },
            KeyStroke.getKeyStroke(KeyEvent.VK_P, InputEvent.ALT_DOWN_MASK),
            JComponent.WHEN_IN_FOCUSED_WINDOW
        );
        
        // Add a close window listener to minimize to tray instead of closing
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowIconified(WindowEvent e) {
                setVisible(false);
                if (trayIcon != null) {
                    trayIcon.displayMessage("Color Picker", 
                                          "Color Picker is still running in the system tray",
                                          TrayIcon.MessageType.INFO);
                }
            }
        });
    }

    private void setupCursorTracker() {
        cursorTracker = new Timer(50, e -> {
            if (isPicking) {
                Point mousePos = MouseInfo.getPointerInfo().getLocation();

                // Update color info with the color under the cursor
                Color color = robot.getPixelColor(mousePos.x, mousePos.y);
                updateColorInfo(color);
                
                // Update tracker color
                if (trackerLabel != null && mouseTrackerWindow != null) {
                    // Update tracker color to show the current color
                    BufferedImage trackerImg = new BufferedImage(40, 40, BufferedImage.TYPE_INT_ARGB);
                    Graphics2D g = trackerImg.createGraphics();
                    g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    
                    // Draw outer ring
                    g.setColor(new Color(0, 0, 0, 180));
                    g.fillOval(0, 0, 39, 39);
                    
                    // Draw inner ring - use the current color
                    g.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), 220));
                    g.fillOval(5, 5, 29, 29);
                    
                    // Draw crosshair
                    if ((color.getRed() + color.getGreen() + color.getBlue()) / 3 < 128) {
                        g.setColor(new Color(255, 255, 255, 200));
                    } else {
                        g.setColor(new Color(0, 0, 0, 200));
                    }
                    g.drawLine(20, 0, 20, 40);
                    g.drawLine(0, 20, 40, 20);
                    g.dispose();
                    
                    trackerLabel.setIcon(new ImageIcon(trackerImg));
                }
            }
        });
    }

    private synchronized void startColorPicker() {
        isPicking = true;
        startButton.setVisible(false);
        stopButton.setVisible(true);
        
        try {
            // Load the icon image
            URL imageUrl = ColorPicker.class.getResource("/img/ico.png");
            if (imageUrl != null) {
                BufferedImage cursorImg = ImageIO.read(imageUrl);
                // Create a custom cursor with the icon
                Cursor customCursor = Toolkit.getDefaultToolkit().createCustomCursor(
                        cursorImg,
                        new Point(16, 16), // Set the hotspot to middle of the image
                        "Custom Cursor"
                );
                
                // Set the custom cursor
                this.setCursor(customCursor);
            } else {
                // Fall back to pickerCursor if resource not found
                this.setCursor(pickerCursor);
            }
        } catch (Exception e) {
            // Fallback to a predefined cursor if icon loading fails
            this.setCursor(Cursor.getPredefinedCursor(Cursor.CROSSHAIR_CURSOR));
            e.printStackTrace();
        }

        // Start tracking
        cursorTracker.start();
        
        // Show mouse tracker
        if (mouseTrackerWindow != null) {
            mouseTrackerWindow.setVisible(true);
        }
        
        // Update tray icon tooltip
        if (trayIcon != null) {
            trayIcon.setToolTip("Color Picker (Active)");
        }
        
//        // Keep the window visible but make it always on top
//        JLabel cursorLabel = new JLabel();
//        setAlwaysOnTop(true);
//        cursorOverlay.add(cursorLabel);
//    cursorOverlay.setAlwaysOnTop(true);
//    cursorOverlay.setVisible(true);
//    
//    // Update the overlay position to follow the mouse
//    Timer overlayTracker = new Timer(10, e -> {
//        if (isPicking) {
//            Point mousePos = MouseInfo.getPointerInfo().getLocation();
//            cursorOverlay.setLocation(mousePos.x - 16, mousePos.y - 16);
//        } else {
//            cursorOverlay.dispose();
//            ((Timer)e.getSource()).stop();
//        }
//    });
//    overlayTracker.start();
    
    // Start color tracking
//    cursorTracker.start();
    
    setAlwaysOnTop(true);
    }
    
    private synchronized void stopColorPicker() {
        try {
            isPicking = false;
            startButton.setVisible(true);
            stopButton.setVisible(false);
            cursorTracker.stop();
            setCursor(Cursor.getDefaultCursor());
            
            // Hide mouse tracker
            if (mouseTrackerWindow != null) {
                mouseTrackerWindow.setVisible(false);
            }
            
            // Update tray icon tooltip
            if (trayIcon != null) {
                trayIcon.setToolTip("Color Picker (Inactive)");
            }
            
            setAlwaysOnTop(false);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    // Helper method to capture color at a point
    private void captureColorAtPoint(Point point) {
        // Skip if click is inside our window
        if (windowBounds.contains(point)) {
            return;
        }
        
        // Skip if click is inside the tracker window
        if (mouseTrackerWindow != null && mouseTrackerWindow.isVisible()) {
            Rectangle trackerBounds = new Rectangle(
                mouseTrackerWindow.getLocation(), 
                mouseTrackerWindow.getSize()
            );
            if (trackerBounds.contains(point)) {
                return;
            }
        }
        
        Color color = robot.getPixelColor(point.x, point.y);
        updateColorInfo(color);
        updateColorInfo2(color);
        
        // Copy the hex code to clipboard
        String hexCode = getHexCode(color);
        copyToClipboard(hexCode);
        
        // Make sure main window is visible when capturing a color
        if (!isVisible()) {
            setVisible(true);
            toFront();
        }
    }
    
    private void captureColorAt(int x, int y) {
        Color color = robot.getPixelColor(x, y);
        updateColorInfo(color);
    }
    
    private void captureColorAt2(int x, int y) {
        Color color = robot.getPixelColor(x, y);
        updateColorInfo2(color);
    }
    
    private void updateColorInfo2(Color color) {
        String hexCode = getHexCode(color);
        hexLabel2.setText(hexCode);
    }
    
    private void updateColorInfo(Color color) {
        String hexCode = getHexCode(color);
        hexLabel.setText(hexCode);
        colorPreview.setBackground(color);
        
        // Set text color to be visible based on background brightness
        if ((color.getRed() + color.getGreen() + color.getBlue()) / 3 < 128) {
            hexLabel.setForeground(Color.WHITE);
        } else {
            hexLabel.setForeground(Color.BLACK);
        }
    }
    
    private String getHexCode(Color color) {
        return String.format("#%02X%02X%02X", color.getRed(), color.getGreen(), color.getBlue());
    }
    
    private void copyToClipboard(String text) {
        StringSelection selection = new StringSelection(text);
        Clipboard clipboard = Toolkit.getDefaultToolkit().getSystemClipboard();
        clipboard.setContents(selection, selection);
        
        // Flash the hex label to indicate copying
        Timer flashTimer = new Timer(100, new ActionListener() {
            private int count = 0;
            
            @Override
            public void actionPerformed(ActionEvent e) {
                if (count % 2 == 0) {
                    hexLabel.setFont(new Font("Monospaced", Font.BOLD, 18)); // Slightly larger to show flash effect
                } else {
                    hexLabel.setFont(new Font("Monospaced", Font.BOLD, 16));
                }
                count++;
                if (count >= 6) {
                    ((Timer)e.getSource()).stop();
                    hexLabel.setFont(new Font("Monospaced", Font.BOLD, 16)); // Reset to normal size
                }
            }
        });
        flashTimer.start();
        
        // Show a tray notification when copying in background
        if (!isVisible() && trayIcon != null) {
            trayIcon.displayMessage("Color Copied", 
                                  "Color " + text + " has been copied to clipboard", 
                                  TrayIcon.MessageType.INFO);
        }
    }
    
    // NativeMouseListener implementation
    @Override
    public void nativeMouseClicked(NativeMouseEvent e) {
        // Not used
    }

    @Override
    public void nativeMousePressed(NativeMouseEvent e) {
        if (isPicking) {
            // Convert native coordinates to screen coordinates
            Point point = new Point(e.getX(), e.getY());
            
            // Skip if click is inside our window
            if (windowBounds.contains(point)) {
                return;
            }
            
            // Process the click on EDT to avoid threading issues
            SwingUtilities.invokeLater(() -> captureColorAtPoint(point));
        }
    }

    @Override
    public void nativeMouseReleased(NativeMouseEvent e) {
        // Not used
    }
    
    // Clean up JNativeHook and system tray when the application closes
    public void cleanup() {
        try {
            // Clean up the mouse tracker window
            if (mouseTrackerWindow != null) {
                mouseTrackerWindow.dispose();
            }
            
            // Remove the tray icon
            if (trayIcon != null && systemTray != null) {
                systemTray.remove(trayIcon);
            }
            
            // Unregister native hook
            GlobalScreen.removeNativeMouseListener(this);
            GlobalScreen.unregisterNativeHook();
        } catch (Exception ex) {
            System.err.println("Error during cleanup");
            ex.printStackTrace();
        }
    }
    
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        SwingUtilities.invokeLater(() -> {
            ColorPicker picker = new ColorPicker();
            picker.setVisible(true);
            
            // Add a shutdown hook to ensure cleanup happens
            Runtime.getRuntime().addShutdownHook(new Thread(picker::cleanup));
        });
    }
}