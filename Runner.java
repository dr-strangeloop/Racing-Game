import javax.swing.JFrame;

public class Runner {

    public static void main(String[] arguments) {

        //makes the game window
        JFrame window = new JFrame("Apex Racer");
        window.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        //adds the screen to the window and shows it
        Screen screen = new Screen();
        window.add(screen);
        window.pack();
        window.setVisible(true);
        screen.requestFocusInWindow();

        //starts the game loop
        screen.animate();


    }

}
