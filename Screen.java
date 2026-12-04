import javax.swing.JPanel;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;

public class Screen extends JPanel implements KeyListener {
    private ApexRacer game;


    public Screen() {
        setFocusable(true);
        setLayout(null);
        game = new ApexRacer();
        addKeyListener(this);
    }

    @Override
    public Dimension getPreferredSize() {
        return new Dimension(800, 600);
    }


    @Override
    public void paintComponent(Graphics g) {
        super.paintComponent(g);
        game.drawGame(g);
    }

    @Override
    public void keyPressed(KeyEvent event) {
        int keyCode = event.getKeyCode();
        if (keyCode == 10) { // enter
            game.startGame();
        } else if (keyCode == 77) { // M
            game.useBoost(0);
        } else if (keyCode == 32) { // Space
            game.useBoost(1);
        } else {
            setDrivingControl(keyCode, true);
        }
    }

    @Override
    public void keyReleased(KeyEvent event) {
        setDrivingControl(event.getKeyCode(), false);
    }

    @Override
    public void keyTyped(KeyEvent event) {}


    private void setDrivingControl(int keyCode, boolean held) {
        if (keyCode == 38) { // Up arrow
            game.setAccelerating(0, held);
        } else if (keyCode == 40) { // down arrow
            game.setBraking(0, held);
        } else if (keyCode == 37) { // left arrow
            game.setSteeringLeft(0, held);
        } else if (keyCode == 39) { // Right arrow
            game.setSteeringRight(0, held);

        } else if (keyCode == 87) { // W
            game.setAccelerating(1, held);
        } else if (keyCode == 83) { // S
            game.setBraking(1, held);
        } else if (keyCode == 65) { // a
            game.setSteeringLeft(1, held);
        } else if (keyCode == 68) { // D
            game.setSteeringRight(1, held);
        }
    }

    public void animate() {
        while (true) {
            try {
                Thread.sleep(16);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            }

            game.update();
            repaint();
        }
    }
}
