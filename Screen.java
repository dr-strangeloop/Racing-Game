//all required imports
import javax.swing.JPanel;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;

public class Screen extends JPanel implements KeyListener{

    //instance variables for game
    private ApexRacer game;

    //screen constructor
    public Screen(){
        setFocusable(true);
        game = new ApexRacer();
        addKeyListener(this);
    }

    //creating the space for the game
    @Override
    public Dimension getPreferredSize(){
        return new Dimension(800, 600);
    }

    //paint component
    @Override
    public void paintComponent(Graphics g){
        super.paintComponent(g);
        game.drawGame(g, this);
    }

    private void setKey(int key, boolean held){
        if (key == 38){ // Up arrow
            game.setForward(0, held);
        } else if (key == 40){ // Down arrow
            game.setBrake(0, held);
        } else if (key == 37){ // Left arrow
            game.setLeft(0, held);
        } else if (key == 39){ // Right arrow
            game.setRight(0, held);
        } else if (key == 87){ // W
            game.setForward(1, held);
        } else if (key == 83){ // S
            game.setBrake(1, held);
        } else if (key == 65){ // A
            game.setLeft(1, held);
        } else if (key == 68){ // D
            game.setRight(1, held);
        }
    }

    @Override
    public void keyPressed(KeyEvent e){
        int key = e.getKeyCode();
        if (key == 77){ // M
            game.useBoost(0);
        } else if (key == 32){ // Space
            game.useBoost(1);
        } else{
            setKey(key, true);
        }
    }

    @Override
    //key released
    public void keyReleased(KeyEvent e){
        int key = e.getKeyCode();
        if (key == 57){ // 9 or Numpad 9
            game.skipRound();
        } else if (key == 10){ // Enter
            game.startGame();
        } else{
            setKey(key, false);
        }
    }

    @Override
    public void keyTyped(KeyEvent e){}

    public void animate(){
        while (true){
            try{
                Thread.sleep(16);
            } catch (InterruptedException e){
                return;
            }
            game.update();
            repaint();
        }
    }
}
