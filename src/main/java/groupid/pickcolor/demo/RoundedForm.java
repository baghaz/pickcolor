package groupid.pickcolor.demo;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;



public class RoundedForm extends JFrame {

    public RoundedForm() {
        setUndecorated(true);
        setTitle("Please Reading First");
        setSize(400, 300);
        this.setShape(new java.awt.geom.RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), 50, 50)); // Set the shape to be rounded
        setVisible(true);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new RoundedForm());
    }
}