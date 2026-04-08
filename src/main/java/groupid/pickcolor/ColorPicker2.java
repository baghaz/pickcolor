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
import com.github.kwhat.jnativehook.mouse.NativeMouseInputListener;
import com.github.kwhat.jnativehook.mouse.NativeMouseListener;

public class ColorPicker2 extends JWindow implements NativeMouseListener, NativeMouseInputListener {
    private Robot robot;
    private JLabel hexLabel, hexLabel2;
    private JPanel colorPreview;
    private JButton startButton;
    private JButton stopButton;
    private JButton autoStartButton; // New autostart button
    private JCheckBox autoStartCheckBox; // New checkbox for autostart
    private Timer cursorTracker;
    private boolean isPicking = false; // Changed to false by default
    private boolean autoStartEnabled = false; // Flag for autostart feature
    private Cursor pickerCursor;
    private Rectangle windowBounds = new Rectangle();

    public ColorPicker2() {
        initializeComponents();
        setupRobot();
        setupLayout();
        setupListeners();
        setupCursorTracker();
        loadCustomCursor();
        registerNativeHook();
        
        // Modified the mouse listener to copy actual hex code
        hexLabel2.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                // Copy the hex code displayed in hexLabel
                String hexCode = hexLabel2.getText();
                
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
        
        // Start in color picking mode automatically if autostart is enabled
        if (autoStartEnabled) {
            startColorPicker();
        }
        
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

    private void updateWindowBounds() {
        if (isVisible()) {
            windowBounds = getBounds();
        }
    }

    private void registerNativeHook() {
        // Disable JNativeHook logging
        Logger logger = Logger.getLogger(GlobalScreen.class.getPackage().getName());
        logger.setLevel(Level.OFF);
        logger.setUseParentHandlers(false);
        
        try {
            GlobalScreen.registerNativeHook();
            GlobalScreen.addNativeMouseListener(this);
        } catch (NativeHookException ex) {
            System.err.println("There was a problem registering the native hook.");
            System.err.println(ex.getMessage());
            
            // Fall back to AWT event listener if JNativeHook fails
            setupAWTEventListener();
        }
    }
    
    private void setupAWTEventListener() {
        // Set up AWT event listener as fallback
        Toolkit.getDefaultToolkit().addAWTEventListener(event -> {
            if (isPicking && event instanceof MouseEvent) {
                MouseEvent mouseEvent = (MouseEvent) event;
                
                if (mouseEvent.getID() == MouseEvent.MOUSE_PRESSED) {
                    Point mousePos = mouseEvent.getLocationOnScreen();
                    
                    // Skip if click is inside our window
                    if (windowBounds.contains(mousePos)) {
                        return;
                    }
                    
                    captureColorAtPoint(mousePos);
                }
            }
        }, AWTEvent.MOUSE_EVENT_MASK);
    }

    private void initializeComponents() {
        hexLabel = new JLabel("#FFFFFF");
        hexLabel.setFont(new Font("Monospaced", Font.PLAIN, 16));
        hexLabel2 = new JLabel("#FFFFFF");
        hexLabel2.setFont(new Font("Monospaced", Font.BOLD, 16));
        
        colorPreview = new JPanel();
        colorPreview.setPreferredSize(new Dimension(50, 50));
        colorPreview.setBorder(BorderFactory.createLineBorder(Color.BLACK));
        colorPreview.setBackground(Color.WHITE);
        
        startButton = new JButton("Start Color Picker");
        stopButton = new JButton("Stop Picking");
                startButton.setVisible(true);
        stopButton.setVisible(false);
        
        // Initialize autostart components
        autoStartButton = new JButton("Enable AutoStart");
        autoStartCheckBox = new JCheckBox("Auto Start on Launch", autoStartEnabled);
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
                BufferedImage cursorImg = ImageIO.read(new File("cursor.png"));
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
        
        // Updated button panel to include autostart components
        JPanel buttonPanel = new JPanel(new GridLayout(2, 2, 5, 5));
        buttonPanel.add(startButton);
        buttonPanel.add(stopButton);
        buttonPanel.add(autoStartCheckBox);
        buttonPanel.add(autoStartButton);
        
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
        
        // AutoStart button action - toggles autostart feature
        autoStartButton.addActionListener(e -> toggleAutoStart());
        
        // AutoStart checkbox listener
        autoStartCheckBox.addActionListener(e -> {
            autoStartEnabled = autoStartCheckBox.isSelected();
            updateAutoStartButton();
        });
        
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
        
        // Alt+A keyboard shortcut for toggling autostart
        getRootPane().registerKeyboardAction(
            e -> toggleAutoStart(),
            KeyStroke.getKeyStroke(KeyEvent.VK_A, InputEvent.ALT_DOWN_MASK),
            JComponent.WHEN_IN_FOCUSED_WINDOW
        );
    }
    
    private void toggleAutoStart() {
        autoStartEnabled = !autoStartEnabled;
        autoStartCheckBox.setSelected(autoStartEnabled);
        updateAutoStartButton();
        
        // Save preference (you might want to implement proper settings storage)
        JOptionPane.showMessageDialog(this, 
            "AutoStart is now " + (autoStartEnabled ? "enabled" : "disabled") + 
            ". Application will " + (autoStartEnabled ? "" : "not ") + 
            "start color picking automatically on next launch.");
    }
    
    private void updateAutoStartButton() {
        if (autoStartEnabled) {
            autoStartButton.setText("Disable AutoStart");
        } else {
            autoStartButton.setText("Enable AutoStart");
        }
    }

    private void setupCursorTracker() {
        cursorTracker = new Timer(50, e -> {
            if (isPicking) {
                Point mousePos = MouseInfo.getPointerInfo().getLocation();

                // Update color info with the color under the cursor
                Color color = robot.getPixelColor(mousePos.x, mousePos.y);
                updateColorInfo(color);
            }
        });
    }

    void startColorPicker() {
        isPicking = true;
        startButton.setVisible(false);
        stopButton.setVisible(true);
        
        // Set the cursor to crosshair for your application window
//        this.setCursor(Cursor.getPredefinedCursor(Cursor.CROSSHAIR_CURSOR));
        
        // Create a small floating overlay window that follows the mouse cursor
        JWindow cursorOverlay = new JWindow();
        cursorOverlay.setSize(32, 32);
        cursorOverlay.setBackground(new Color(0, 0, 0, 0)); // Transparent background
        
        JLabel cursorLabel = new JLabel();
        try {
            // Load your cursor image
            URL imageUrl = getClass().getResource("/img/ico.png");
            if (imageUrl != null) {
                ImageIcon icon = new ImageIcon(imageUrl);
                cursorLabel.setIcon(icon);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        cursorOverlay.add(cursorLabel);
        cursorOverlay.setAlwaysOnTop(true);
        cursorOverlay.setVisible(true);
        
        // Update the overlay position to follow the mouse
        Timer overlayTracker = new Timer(10, e -> {
            if (isPicking) {
                Point mousePos = MouseInfo.getPointerInfo().getLocation();
                cursorOverlay.setLocation(mousePos.x - 16, mousePos.y - 16);
            } else {
                cursorOverlay.dispose();
                ((Timer)e.getSource()).stop();
            }
        });
        overlayTracker.start();
        
        // Start color tracking
        cursorTracker.start();
        
        setAlwaysOnTop(true);
    }
    
    private synchronized void stopColorPicker() {
        try {
            isPicking = false;
            startButton.setVisible(true);
            stopButton.setVisible(false);
            cursorTracker.stop();
            setCursor(Cursor.getDefaultCursor());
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
        
        Color color = robot.getPixelColor(point.x, point.y);
        updateColorInfo(color);
        updateColorInfo2(color);
        
        // Copy the hex code to clipboard
        String hexCode = getHexCode(color);
        copyToClipboard(hexCode);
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
    
    // Clean up JNativeHook when the application closes
    public void cleanup() {
        try {
            GlobalScreen.removeNativeMouseListener(this);
            GlobalScreen.unregisterNativeHook();
        } catch (NativeHookException ex) {
            System.err.println("Error unregistering native hook");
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
            ColorPicker2 picker = new ColorPicker2();
            picker.setVisible(true);
            
            // Check if autostart is enabled and start color picker
            
                picker.startColorPicker();
            
            
            // Add window listener to clean up JNativeHook when the window closes
            picker.addWindowListener(new WindowAdapter() {
                @Override
                public void windowClosing(WindowEvent e) {
                    picker.cleanup();
                    System.exit(0);
                }
            });
        });
    }
    
    @Override
    public void nativeMouseMoved(NativeMouseEvent nativeEvent) {
        if (isPicking) {
            // Get current cursor position and perform action
            Point mousePosition = new Point(nativeEvent.getX(), nativeEvent.getY());
            System.out.println("Mouse Position: " + mousePosition);
        }
    }

    @Override
    public void nativeMouseDragged(NativeMouseEvent nativeEvent) {
        // You can handle mouse drags here if needed
    }

    @Override
    protected void finalize() throws Throwable {
        try {
            // Unregister native hook
            GlobalScreen.unregisterNativeHook();
        } catch (NativeHookException ex) {
            System.err.println("There was a problem unregistering the native hook.");
            System.err.println(ex.getMessage());
        }
        super.finalize();
    }
}