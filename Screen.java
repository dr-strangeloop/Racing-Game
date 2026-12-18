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

    //setkeys for controls for the user
    private void setKey(KeyEvent e, boolean held){
        if (e.getKeyCode() == 38){ // Up arrow
            game.setForward(0, held);
        } else if (e.getKeyCode() == 40){ // Down arrow
            game.setBrake(0, held);
        } else if (e.getKeyCode() == 37){ // Left arrow
            game.setLeft(0, held);
        } else if (e.getKeyCode() == 39){ // Right arrow
            game.setRight(0, held);
        } else if (e.getKeyCode() == 87){ // W
            game.setForward(1, held);
        } else if (e.getKeyCode() == 83){ // S
            game.setBrake(1, held);
        } else if (e.getKeyCode() == 65){ // A
            game.setLeft(1, held);
        } else if (e.getKeyCode() == 68){ // D
            game.setRight(1, held);
        }
    }

    @Override
    public void keyPressed(KeyEvent e){
        if (e.getKeyCode() == 77){ // M
            game.useBoost(0);
        } else if (e.getKeyCode() == 32){ // Space
            game.useBoost(1);
        } else{
            setKey(e, true);
        }
    }

    @Override
    //key released
    public void keyReleased(KeyEvent e){
        if (e.getKeyCode() == 57){ // 9 or Numpad 9
            game.skipRound();
        }else if (e.getKeyCode() == 10){ // Enter
            game.startGame();
        }else{
            setKey(e, false);
        }
    }

    @Override
    public void keyTyped(KeyEvent e){}

    //updates and redraws screen
    public void animate(){
        while (true){
            try{
                Thread.sleep(16);
            } catch (InterruptedException e){
                return;
            }
            //game logic and redraw
            game.update();
            repaint();
        }
    }
}
