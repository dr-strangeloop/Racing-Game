//all required imports
import javax.swing.JPanel;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;

public class Screen extends JPanel implements KeyListener{

    //instance variable for game
    private ApexRacer game;

    //screen constructor
    public Screen(){
        setFocusable(true);
        setLayout(null);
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
        synchronized (game){
            game.drawGame(g);
        }
    }

    @Override
    public void keyPressed(KeyEvent e){
        synchronized (game){
            if (e.getKeyCode() == 77){ // M
                game.useBoost(0);
            }else if (e.getKeyCode() == 32){ //Space
                game.useBoost(1);
            }else{
                setDrivingControl(e, true);
            }
        }
    }

    @Override
    //key released
    public void keyReleased(KeyEvent e){
            if (e.getKeyCode() == 57 ){ //9 to skip a round
                game.skipRound();
            }else if (e.getKeyCode() == 10){ // Enter
                game.startGame();
            }else{
                setDrivingControl(e, false);
            }
    }

    @Override
    public void keyTyped(KeyEvent e){}

    //driving controls pretty self - explanatory
    private void setDrivingControl(KeyEvent e, boolean held){
        if (e.getKeyCode() == 38){ // Up arrow
            game.setAccelerating(0, held);
        }else if (e.getKeyCode() == 40){ //down arrow
            game.setBraking(0, held);
        }else if (e.getKeyCode() == 37){ //left arrow
            game.setSteeringLeft(0, held);
        } else if (e.getKeyCode() == 39){ //right arrow
            game.setSteeringRight(0, held);
        } else if (e.getKeyCode() == 87){ //W
            game.setAccelerating(1, held);
        } else if (e.getKeyCode() == 83){ //S
            game.setBraking(1, held);
        }else if (e.getKeyCode() == 65){ //A
            game.setSteeringLeft(1, held);
        }else if (e.getKeyCode() == 68){ //D
            game.setSteeringRight(1, held);
        }
    }

    public void animate(){
        while (true){
            try{
                Thread.sleep(16);
            } catch (InterruptedException e){
                Thread.currentThread().interrupt();
                return;
            }
                game.update();
                repaint();
            }

        }
    }