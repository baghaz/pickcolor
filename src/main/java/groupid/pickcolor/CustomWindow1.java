package groupid.pickcolor;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.FlowLayout;
import java.awt.Image;
import java.awt.Point;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionAdapter;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import javax.imageio.ImageIO;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JWindow;

public class CustomWindow1 extends JWindow {
    private Point initialClick;
    private String iconx = "/img/ico.png";
    private String iconx1 = "/img/ico1.png";
    private String iconx2 = "/img/min.png";
    private String iconx3 = "/img/close.png";
    
    public CustomWindow1() {
        // Set the size of the window
        setSize(400, 300);
        setLocation(1450,100);
        setAlwaysOnTop(true);

        // Set the layout manager
        setLayout(new BorderLayout());

        // Create a panel for the title bar
        JPanel titleBar = new JPanel();
        titleBar.setLayout(new BorderLayout());
        titleBar.setBackground(Color.GRAY);

        // Create minimize and close buttons
        JButton minimizeButton = new JButton();
        JButton closeButton = new JButton();

        // Make buttons transparent
        minimizeButton.setOpaque(true);
        minimizeButton.setContentAreaFilled(true);
        minimizeButton.setBorderPainted(false);
        minimizeButton.setFocusPainted(false);
        minimizeButton.setBackground(Color.GRAY);

        closeButton.setOpaque(true);
        closeButton.setContentAreaFilled(true);
        closeButton.setBorderPainted(false);
        closeButton.setFocusPainted(false);
        closeButton.setBackground(Color.GRAY);
        
        Image icon = setImage(iconx2, 32, 32);
        Image icon1 = setImage(iconx3, 32, 32);
        closeButton.setIcon(new ImageIcon(icon1));
        minimizeButton.setIcon(new ImageIcon(icon));

        // Add hover effects to the buttons
        minimizeButton.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                minimizeButton.setBackground(Color.RED);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                minimizeButton.setBackground(null);
            }
        });

        closeButton.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                closeButton.setBackground(Color.RED);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                closeButton.setBackground(null);
            }
        });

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

        // Add action listeners to the buttons
        minimizeButton.addActionListener(e -> setVisible(true));
        closeButton.addActionListener(e -> System.exit(0));

        // Create a panel for the buttons
        JPanel buttonPanel = new JPanel();
        buttonPanel.setLayout(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        buttonPanel.setBackground(Color.GRAY);
        buttonPanel.add(minimizeButton);
        buttonPanel.add(closeButton);
        titleBar.add(buttonPanel, BorderLayout.EAST);

        // Add the title bar to the frame
        add(titleBar, BorderLayout.NORTH);
    }

Image setImage(String iconPath, int width, int height) {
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
    
    public static void main(String[] args) {
        // Create an instance of the CustomWindow class
        CustomWindow1 window = new CustomWindow1();

        // Make the window visible
        window.setVisible(true);
    }
}
