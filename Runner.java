import javax.swing.JFrame;

public class Runner {

    public static void main(String[] arguments) {

        JFrame window = new JFrame("Apex Racer");


        window.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        Screen screen = new Screen();

        window.add(screen);
        window.pack();
        window.setVisible(true);

        screen.requestFocusInWindow();



        screen.animate();
    }
}
