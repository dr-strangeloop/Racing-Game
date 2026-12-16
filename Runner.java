import javax.swing.JFrame;

public class Runner{

    public static void main(String[] arguments){

        //makes the game window, EXIT_ON_CLOSE stops the program when the window is closed
        JFrame window = new JFrame("Apex Racer");
        window.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        //adds the screen to the window, pack sizes the window to fit the screen
        Screen screen = new Screen();
        window.add(screen);
        window.pack();
        window.setVisible(true);

        //starts the game loop, this runs forever so it has to be last
        screen.animate();
    }

}
