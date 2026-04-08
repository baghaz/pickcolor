package groupid.pickcolor;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import static java.util.Arrays.stream;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.imageio.ImageIO;

public class CustomJWindow extends JWindow {
    private JPanel titleBar;
    private JButton minimizeButton,closeButton;
    private Point initialClick;
    private TrayIcon trayIcon;
    private String iconx = "/img/ico.png";
    private String iconx1 = "/img/ico1.png";
    private String iconx2 = "/img/min.png";
    private String iconx3 = "/img/ext.png";

    public CustomJWindow() {
        setSize(400, 300);
        setLocationRelativeTo(null);
        
        setLayout(new BorderLayout());

        // Create custom title bar
        titleBar = new JPanel();
        titleBar.setBackground(new Color(211, 211, 211, 128));
        titleBar.setPreferredSize(new Dimension(getWidth(), 38));
        titleBar.setLayout(new BorderLayout());
        
        //jpanel
        JPanel buttonPanel = new JPanel();
        buttonPanel.setLayout(new FlowLayout(FlowLayout.RIGHT, 5, 0)); 
        
        // Add minimize button
        minimizeButton = new JButton("");
        closeButton = new JButton("");
        
        minimizeButton.setPreferredSize(new Dimension(38, 38));
        minimizeButton.setContentAreaFilled(false);
        minimizeButton.setBorderPainted(false);
        
        closeButton.setPreferredSize(new Dimension(38, 38));
        closeButton.setContentAreaFilled(false);
        closeButton.setBorderPainted(false);
        
        Image icon = setImage(iconx2, 32, 32);
        Image icon1 = setImage(iconx3, 32, 32);
        closeButton.setIcon(new ImageIcon(icon1));
        minimizeButton.setIcon(new ImageIcon(icon));
        
        minimizeButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                setVisible(false); // Hide the window
                showTrayIcon();
            }
        });

        addHoverEffect(closeButton);
        addHoverEffect(minimizeButton);
        
        buttonPanel.add(minimizeButton);
        buttonPanel.add(closeButton);

        // Add drag functionality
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

        titleBar.add(buttonPanel, BorderLayout.EAST);
        add(titleBar, BorderLayout.NORTH);

        // Add content pane
        JPanel contentPane = new JPanel();
        contentPane.setBackground(Color.WHITE);
        add(contentPane, BorderLayout.CENTER);
    }

    private void showTrayIcon() {
        if (!SystemTray.isSupported()) {
            return;
        }

        final PopupMenu popup = new PopupMenu();
        MenuItem restoreItem = new MenuItem("Restore");
        MenuItem menu2 = new MenuItem("Exit");
        restoreItem.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                setVisible(true);
                SystemTray.getSystemTray().remove(trayIcon);
            }
        });
        menu2.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                    System.exit(0);
            }
        });
        popup.add(restoreItem);
        popup.add(menu2);

        trayIcon = new TrayIcon(createImage(iconx));
        trayIcon.setPopupMenu(popup);
        trayIcon.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    setVisible(true);
                    SystemTray.getSystemTray().remove(trayIcon);
                }
            }
        });

        try {
            SystemTray.getSystemTray().add(trayIcon);
        } catch (AWTException e) {
            e.printStackTrace();
        }
    }

    private Image setImage(String iconPath, int width, int height) {
        try (InputStream stream = getClass().getResourceAsStream(iconPath)) {
            if (stream != null) {
                BufferedImage originalImage = ImageIO.read(stream);
                return originalImage.getScaledInstance(width, height, Image.SCALE_SMOOTH);

            } else {

                System.err.println("Image not found: " + iconPath);
            }

        } catch (IOException e) {

            e.printStackTrace();
        }
        return null; // Return null if the image could not be loaded
    }
    
protected static BufferedImage createImage(String path) {
        try {
            // Load the image as a BufferedImage
            BufferedImage image = ImageIO.read(CustomJWindow.class.getResourceAsStream(path));
            // Example: Set a specific pixel using RGBA values
            int x = 10; // X coordinate of the pixel
            int y = 10; // Y coordinate of the pixel
            // RGBA values (0-255)
            int red = 255;   // Red component
            int green = 0;   // Green component
            int blue = 0;    // Blue component
            int alpha = 255; // Alpha component (255 is fully opaque)
            // Convert RGBA to ARGB

            int pixel = (alpha << 24) | (red << 16) | (green << 8) | blue;
            image.setRGB(x, y, pixel);
            return image;
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }

    }


private void addHoverEffect(JButton button) {
        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                button.setBackground(new Color(255, 0, 0, 50)); // Example hover effect
                button.setOpaque(true);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                button.setBackground(null); // Revert to original state
                button.setOpaque(false);
            }

            @Override
            public void mousePressed(MouseEvent e) {
                button.setBackground(new Color(0, 0, 255, 50)); // Example pressed effect
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                button.setBackground(null); // Revert to original state
            }
        });
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                CustomJWindow window = new CustomJWindow();
                window.setVisible(true);
            }
        });
    }
}
