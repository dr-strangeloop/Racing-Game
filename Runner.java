import javax.swing.JFrame;

public class Runner {

    public static void main(String[] args) {

        JFrame frame = new JFrame("Apex Racer");


        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        Screen panel = new Screen();

        frame.add(panel);
        frame.pack();
        frame.setVisible(true);

        panel.requestFocusInWindow();



        panel.animate();
    }
}
