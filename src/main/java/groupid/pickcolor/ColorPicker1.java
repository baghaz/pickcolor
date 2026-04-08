package groupid.pickcolor;

import com.formdev.flatlaf.FlatDarculaLaf;
import com.formdev.flatlaf.FlatDarkLaf;
import com.formdev.flatlaf.FlatLightLaf;
import java.awt.*;
import java.awt.datatransfer.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.net.URL;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.imageio.ImageIO;
import javax.swing.*;

import com.github.kwhat.jnativehook.GlobalScreen;
import com.github.kwhat.jnativehook.NativeHookException;
import com.github.kwhat.jnativehook.keyboard.NativeKeyEvent;
import com.github.kwhat.jnativehook.keyboard.NativeKeyListener;
import com.github.kwhat.jnativehook.mouse.NativeMouseEvent;
import com.github.kwhat.jnativehook.mouse.NativeMouseInputListener;
import com.github.kwhat.jnativehook.mouse.NativeMouseListener;
import java.awt.geom.RoundRectangle2D;
import java.io.InputStream;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class ColorPicker1 extends JFrame implements NativeMouseListener, NativeMouseInputListener, NativeKeyListener {
    private ColorPicker1 cp; 
    private Robot robot;
    private JLabel hexLabel2;
    private JPanel colorPreview;
    private JButton startButton;
    private JButton stopButton;
    private Timer cursorTracker;
    private boolean isPicking = false; // Changed to false by default
    private boolean autoStartEnabled = false; // Flag for autostart feature
    private Rectangle windowBounds = new Rectangle();
    private TrayIcon trayIcon;
    private SystemTray systemTray;
    
    private Point initialClick;
    private String iconx = "/img/ico.png";
    private String iconx1 = "/img/ico1.png";
    private String iconx2 = "/img/min.png";
    private String iconx3 = "/img/close.png";
    private boolean altPressed = false;

    public ColorPicker1() {
        cp = this;
        cp.setUndecorated(true);
        initializeComponents();
        setupRobot();
        setupLayout();
        setupListeners();
        setupCursorTracker();
        registerNativeHook();
        setupSystemTray();
        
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
              JOptionPane optionPane = new JOptionPane("Color code copied: " + hexCode, JOptionPane.INFORMATION_MESSAGE);
                JDialog dialog = optionPane.createDialog(cp, "Info");
                dialog.setAlwaysOnTop(true);

                ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(1);
                scheduler.schedule(new Runnable() {
                    @Override
                    public void run() {
                        System.out.println("Scheduled task executed");
                        SwingUtilities.invokeLater(new Runnable() {
                            public void run() {
                                dialog.dispose(); // Close the dialog
                            }
                        });
                    }
                }, 1, TimeUnit.SECONDS);
                dialog.setVisible(true);
                scheduler.shutdown();
                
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
            GlobalScreen.addNativeKeyListener(this);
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
    
    private void setupLayout() {
       this.setLocation(1450, 100);
cp.setBackground(new Color(0, 0, 0, 0));

// Create a panel for the title bar
JPanel titleBar = new JPanel();
titleBar.setLayout(new BorderLayout());
titleBar.setBackground(Color.LIGHT_GRAY);

// Create minimize and close buttons
JButton minimizeButton = new JButton();
JButton closeButton = new JButton();
JButton info = new JButton();

info.setContentAreaFilled(true);
info.setBorderPainted(false);
info.setFocusPainted(false);
info.setBackground(Color.LIGHT_GRAY);
// Make buttons transparent
minimizeButton.setContentAreaFilled(true);
minimizeButton.setBorderPainted(false);
minimizeButton.setFocusPainted(false);
minimizeButton.setBackground(Color.LIGHT_GRAY);

closeButton.setContentAreaFilled(true);
closeButton.setBorderPainted(false);
closeButton.setFocusPainted(false);
closeButton.setBackground(Color.LIGHT_GRAY);

// Create a panel for the buttons
JPanel buttonPanel1 = new JPanel();
buttonPanel1.setLayout(new FlowLayout(FlowLayout.RIGHT, 0, 0));
buttonPanel1.setBackground(Color.LIGHT_GRAY);
buttonPanel1.add(minimizeButton);
buttonPanel1.add(closeButton);

// Create a panel to hold both info and buttonPanel1
JPanel titleBarEastPanel = new JPanel();
titleBarEastPanel.setLayout(new FlowLayout(FlowLayout.RIGHT, 0, 0));
titleBarEastPanel.setBackground(Color.LIGHT_GRAY);
titleBarEastPanel.add(info);
titleBarEastPanel.add(buttonPanel1);

// Add the titleBarEastPanel to the EAST position of the titleBar
titleBar.add(titleBarEastPanel, BorderLayout.EAST);

Image icon = new CustomWindow1().setImage(iconx2, 32, 32);
Image icon1 = new CustomWindow1().setImage(iconx3, 32, 32);
Image icon2 = new CustomWindow1().setImage("/img/info.png", 32, 32);
closeButton.setIcon(new ImageIcon(icon1));
minimizeButton.setIcon(new ImageIcon(icon));
info.setIcon(new ImageIcon(icon2));

// Batas bawah
JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

JPanel infoPanel = new JPanel(new BorderLayout(10, 10));
JCheckBox cb2 = new JCheckBox("#");
infoPanel.add(colorPreview, BorderLayout.WEST);
infoPanel.add(hexLabel2, BorderLayout.CENTER);
infoPanel.add(cb2, BorderLayout.EAST);

// Panel button start
JPanel cardPanel = new JPanel(new CardLayout());
JPanel buttonPanel = new JPanel(new GridLayout(1, 1, 10, 10));
Dimension buttonSize = new Dimension(60, 30);
startButton.setPreferredSize(buttonSize);
stopButton.setPreferredSize(buttonSize);
cardPanel.add(startButton);
cardPanel.add(stopButton);
buttonPanel.add(cardPanel);

// Menu Utama
this.add(titleBar, BorderLayout.NORTH);
mainPanel.add(infoPanel, BorderLayout.CENTER);
mainPanel.add(buttonPanel, BorderLayout.SOUTH);
this.add(mainPanel);
this.pack();
this.setSize(250, 150);
this.setShape(new java.awt.geom.RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), 40, 40));
        
        // Add hover effects to the buttons
        minimizeButton.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                minimizeButton.setBackground(new Color(222, 0, 0, 100));
            }

            @Override
            public void mouseExited(MouseEvent e) {
                minimizeButton.setBackground(null);
            }
        });

        closeButton.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                closeButton.setBackground(new Color(222, 00, 0, 100));
            }

            @Override
            public void mouseExited(MouseEvent e) {
                closeButton.setBackground(null);
            }
        });
        info.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                info.setBackground(new Color(222, 0, 0, 100));
            }

            @Override
            public void mouseExited(MouseEvent e) {
                info.setBackground(null);
            }
        });
                 minimizeButton.addActionListener(new ActionListener() {
                    @Override
                    public void actionPerformed(ActionEvent e) {
                        cp.setState(JFrame.ICONIFIED);
                    }
                });
                 closeButton.addActionListener(new ActionListener() {
                    @Override
                    public void actionPerformed(ActionEvent e) {
                    int confirm = JOptionPane.showConfirmDialog(
                    cp,
                    "Are you sure you want to exit?",
                    "Exit",
                    JOptionPane.YES_NO_OPTION
                );
                if (confirm == JOptionPane.YES_OPTION) {
                    System.exit(0);
                }
                    }
                });
                 
        titleBar.addMouseListener(new MouseAdapter() {
            public void mousePressed(MouseEvent e) {
                initialClick = e.getPoint();
                setCursor(Cursor.getPredefinedCursor(Cursor.MOVE_CURSOR));
            }

            public void mouseReleased(MouseEvent e) {
                setCursor(Cursor.getDefaultCursor());
            }
        });
        titleBar.addMouseMotionListener(new MouseMotionAdapter() {
            public void mouseDragged(MouseEvent e) {
                int thisX = getLocation().x;
                int thisY = getLocation().y;

                int xMoved = e.getX() - initialClick.x;
                int yMoved = e.getY() - initialClick.y;

                int X = thisX + xMoved;
                int Y = thisY + yMoved;
                setLocation(X, Y);
            }
        });
        ActionListener listener = new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                
                String withoutHash = hexLabel2.getText().replace("#", "");
                String withHash = "#" + withoutHash;
                if (cb2.isSelected()) {
                    System.out.println("Option 1 Selected");
                    hexLabel2.setText(withoutHash);
                } else {
                    System.out.println("Option 2 Selected");
                    hexLabel2.setText(withHash);
                }
            }
        };
        cb2.addActionListener(listener);
        
    }
    @Override
    public void paint(Graphics g) {
        super.paint(g);

        // Enable anti-aliasing
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);

        // Custom painting code here
    }
    
    private void setupListeners() {
        // Start button action - starts the color picking mode
        startButton.addActionListener(e -> startColorPicker());
        // Stop button action - only this button will stop the color picker
        stopButton.addActionListener(e -> stopColorPicker());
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

    private void startColorPicker() {
        isPicking = true;
        startButton.setVisible(false);
        stopButton.setVisible(true);
        
        // Set the cursor to crosshair for your application window
//        this.setCursor(Cursor.getPredefinedCursor(Cursor.CROSSHAIR_CURSOR));
        
        // Create a small floating overlay window that follows the mouse cursor
        JWindow cursorOverlay = new JWindow();
        cursorOverlay.setSize(24, 24);
        cursorOverlay.setBackground(new Color(0, 0, 0, 0)); // Transparent background
        
        JLabel cursorLabel = new JLabel();
        try {
            // jika change color tidak bekerja error image
            URL imageUrl = getClass().getResource("/img/ico1.png");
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
                cursorOverlay.setLocation(mousePos.x - 1, mousePos.y - 20);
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
//        String hexCode = getHexCode(color);
//        copyToClipboard(hexCode);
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
//        hexLabel.setText(hexCode);
        colorPreview.setBackground(color);
        
        // Set text color to be visible based on background brightness
//        if ((color.getRed() + color.getGreen() + color.getBlue()) / 3 < 128) {
//            hexLabel.setForeground(Color.WHITE);
//        } else {
//            hexLabel.setForeground(Color.BLACK);
//        }
    }
    
    private String getHexCode(Color color) {
        return String.format("#%02X%02X%02X", color.getRed(), color.getGreen(), color.getBlue());
    }
    
//    private void copyToClipboard(String text) {
//        StringSelection selection = new StringSelection(text);
//        Clipboard clipboard = Toolkit.getDefaultToolkit().getSystemClipboard();
//        clipboard.setContents(selection, selection);
//        
//        // Flash the hex label to indicate copying
//        Timer flashTimer = new Timer(100, new ActionListener() {
//            private int count = 0;
//            
//            @Override
//            public void actionPerformed(ActionEvent e) {
//                if (count % 2 == 0) {
//                    hexLabel.setFont(new Font("Monospaced", Font.BOLD, 18)); // Slightly larger to show flash effect
//                } else {
//                    hexLabel.setFont(new Font("Monospaced", Font.BOLD, 16));
//                }
//                count++;
//                if (count >= 6) {
//                    ((Timer)e.getSource()).stop();
//                    hexLabel.setFont(new Font("Monospaced", Font.BOLD, 16)); // Reset to normal size
//                }
//            }
//        });
//        flashTimer.start();
//    }
    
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
                InputStream imageUrl = getClass().getResourceAsStream("/img/ico1.png");
                if (imageUrl != null) {
                    trayIconImage = ImageIO.read(imageUrl);
                }
            } catch (Exception e) {
                // Resource not found, create a simple icon
                BufferedImage img = new BufferedImage(24, 24, BufferedImage.TYPE_INT_ARGB);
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
FlatDarculaLaf.setup();
UIManager.put( "Button.arc", 900 );
UIManager.put( "Component.arc", 900 );
UIManager.put( "ProgressBar.arc", 900 );
UIManager.put( "TextComponent.arc", 900 );
//            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        SwingUtilities.invokeLater(() -> {
            ColorPicker1 picker = new ColorPicker1();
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
    public void nativeMouseMoved(NativeMouseEvent nativeEvent) {
        if (isPicking) {
            // Get current cursor position and perform action
            Point mousePosition = new Point(nativeEvent.getX(), nativeEvent.getY());
            System.out.println("Mouse Position: " + mousePosition);
        }
    }
    
        @Override
    public void nativeKeyPressed(NativeKeyEvent e) {
        if (e.getKeyCode() == NativeKeyEvent.VC_ALT) {
            altPressed = true;
        } else if (e.getKeyCode() == NativeKeyEvent.VC_P && altPressed) {
            System.exit(0);
        }
    }

    @Override
    public void nativeKeyReleased(NativeKeyEvent e) {
        if (e.getKeyCode() == NativeKeyEvent.VC_ALT) {
            altPressed = false;
        }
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