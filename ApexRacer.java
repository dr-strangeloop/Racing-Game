import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
// The following imports allow use of imported images
import java.io.File;
import java.io.IOException;
import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;

public class ApexRacer{
    //game states
    private int start;
    private int racing;
    private int results;
    private int gameOver;
    private int state;

    //round info
    private int round;
    private String roundName;
    private int raceLength;
    private int frames;

    //who won the round: 1 is player 1, 2 is player 2, 0 is a tie
    private int winner;

    //max speed when stuck behind traffic
    private double stuckSpeed;

    //road and roadside pictures for each round
    private BufferedImage[] roadImages;
    private BufferedImage[] sideImages;

    //the two player cars and the traffic
    private Car p1Car;
    private Car p2Car;
    private Traffic traffic;

    //player 1 info
    private boolean p1Forward;
    private boolean p1Brake;
    private boolean p1Left;
    private boolean p1Right;
    private double p1Speed;
    private double p1Distance;
    private int p1Boosts;
    private int p1BoostTime;
    private int p1Cooldown;
    private int p1Hits;
    private int p1Wins;

    //player 2 info
    private boolean p2Forward;
    private boolean p2Brake;
    private boolean p2Left;
    private boolean p2Right;
    private double p2Speed;
    private double p2Distance;
    private int p2Boosts;
    private int p2BoostTime;
    private int p2Cooldown;
    private int p2Hits;
    private int p2Wins;

    //how far the lane lines and scenery have scrolled
    private int roadY;
    private int sceneryY;

    //boost pad position
    private int boostPadX;
    private int boostPadY;

    //colors
    private Color yellow;
    private Color white;
    private Color blueish;
    private Color black;
    private Color gray;

    //sends the boost pad to the top in a random lane
    private void resetBoostPad(){
        boostPadY = -200;
        boostPadX = 216 + (int) (Math.random() * 5) * 80;
    }

    //put both players back on the starting line
    private void resetRound(){
        //each round has its own name and length
        if (round == 1){
            roundName = "Countryside";
            raceLength = 900;
        } else if (round == 2){
            roundName = "Desert";
            raceLength = 1300;
        } else{
            roundName = "Night City";
            raceLength = 1800;
        }

        frames = 0;
        winner = 0;
        roadY = 0;
        sceneryY = 0;
        resetBoostPad();

        p1Car = new Car(376, 400, "lamborghini-temerario-yellow.png");
        p2Car = new Car(456, 400, "car.png");
        traffic = new Traffic(round);

        p1Forward = false;
        p1Brake = false;
        p1Left = false;
        p1Right = false;
        p1Speed = 140;
        p1Distance = 0;
        p1Boosts = 1;
        p1BoostTime = 0;
        p1Cooldown = 0;
        p1Hits = 0;

        p2Forward = false;
        p2Brake = false;
        p2Left = false;
        p2Right = false;
        p2Speed = 140;
        p2Distance = 0;
        p2Boosts = 1;
        p2BoostTime = 0;
        p2Cooldown = 0;
        p2Hits = 0;
    }

    //constructor
    public ApexRacer(){
        //game states: start screen, racing, round results, and the end screen
        start = 0;
        racing = 1;
        results = 2;
        gameOver = 3;
        state = start;

        round = 1;
        stuckSpeed = 70;

        yellow = new Color(255, 255, 0);
        white = new Color(255, 255, 255);
        blueish = new Color(0, 255, 255);
        black = new Color(0, 0, 0);
        gray = new Color(64, 64, 64);

        roadImages = new BufferedImage[3];
        sideImages = new BufferedImage[3];

        //instantiate the image objects
        try {
            roadImages[0] = ImageIO.read(new File("Images/countryside-road.png"));
            roadImages[1] = ImageIO.read(new File("Images/desert-road.png"));
            roadImages[2] = ImageIO.read(new File("Images/night-city-road.png"));

            sideImages[0] = ImageIO.read(new File("Images/countryside-roadside.png"));
            sideImages[1] = ImageIO.read(new File("Images/desert-roadside.png"));
            sideImages[2] = ImageIO.read(new File("Images/night-city-roadside.png"));
        } catch (IOException e) {
            e.printStackTrace();
        }

        resetRound();
    }

    //draws the stats boxes for both players
    private void drawStats(Graphics g){
        g.setFont(new Font("Arial", Font.BOLD, 14));

        //player 1 box on the left
        g.setColor(black);
        g.fillRect(10, 10, 180, 126);
        g.setColor(white);
        g.drawString("PLAYER 1", 20, 30);
        g.drawString("Speed: " + (int) p1Speed, 20, 50);
        g.drawString("Distance: " + (int) p1Distance + "/" + raceLength, 20, 70);
        g.drawString("Hits: " + p1Hits, 20, 90);
        if (p1BoostTime > 0){
            g.drawString("BOOSTING", 20, 110);
        } else if (p1Cooldown > 0){
            g.drawString("Cooling: " + p1Cooldown, 20, 110);
        } else{
            g.drawString("Boosts: " + p1Boosts, 20, 110);
        }
        g.drawString("Round wins: " + p1Wins, 20, 129);

        //player 2 box on the right
        g.setColor(black);
        g.fillRect(610, 10, 180, 126);
        g.setColor(white);
        g.drawString("PLAYER 2", 620, 30);
        g.drawString("Speed: " + (int) p2Speed, 620, 50);
        g.drawString("Distance: " + (int) p2Distance + "/" + raceLength, 620, 70);
        g.drawString("Hits: " + p2Hits, 620, 90);
        if (p2BoostTime > 0){
            g.drawString("BOOSTING", 620, 110);
        } else if (p2Cooldown > 0){
            g.drawString("Cooling: " + p2Cooldown, 620, 110);
        } else{
            g.drawString("Boosts: " + p2Boosts, 620, 110);
        }
        g.drawString("Round wins: " + p2Wins, 620, 129);
    }

    //draws the gray box with the start screen, the round results, or the end screen
    private void drawPanel(Graphics g){
        g.setColor(gray);
        g.fillRect(130, 160, 540, 300);
        g.setColor(white);

        if (state == start){
            g.setFont(new Font("Arial", Font.BOLD, 40));
            g.drawString("APEX RACER", 260, 220);
            g.setFont(new Font("Arial", Font.PLAIN, 19));
            g.drawString("First to win 2 of 3 rounds wins the match.", 225, 265);
            g.drawString("Player 1: arrow keys and M to boost", 245, 304);
            g.drawString("Player 2: WASD and Space to boost", 245, 332);
            g.drawString("Collect B pads to refill boost.", 245, 368);
            g.drawString("Enter to start     9 to skip a round", 250, 425);
        } else if (state == gameOver){
            //end screen with the match winner
            g.setFont(new Font("Arial", Font.BOLD, 30));
            if (p1Wins > p2Wins){
                g.drawString("PLAYER 1 WINS THE MATCH", 161, 222);
            } else if (p2Wins > p1Wins){
                g.drawString("PLAYER 2 WINS THE MATCH", 161, 222);
            } else{
                g.drawString("THE MATCH IS TIED", 245, 222);
            }

            g.setFont(new Font("Arial", Font.PLAIN, 20));
            g.drawString("Round wins: P1 " + p1Wins + "   P2 " + p2Wins, 265, 274);
            g.drawString("Last round P1: " + (int) p1Distance + " m, " + p1Hits + " hits", 240, 311);
            g.drawString("Last round P2: " + (int) p2Distance + " m, " + p2Hits + " hits", 240, 343);
            g.drawString("Press Enter for a new match", 272, 410);
        } else{
            //results after each round
            g.setFont(new Font("Arial", Font.BOLD, 30));
            if (winner == 0){
                g.drawString("ROUND " + round + " TIED", 253, 222);
            } else{
                g.drawString("PLAYER " + winner + " WINS ROUND " + round, 186, 222);
            }

            g.setFont(new Font("Arial", Font.PLAIN, 20));
            g.drawString("Time: " + frames / 60 + " seconds", 300, 274);
            g.drawString("P1: " + (int) p1Distance + " m, " + p1Hits + " hits", 270, 311);
            g.drawString("P2: " + (int) p2Distance + " m, " + p2Hits + " hits", 270, 343);

            //tells the player what Enter does next
            if (winner == 0){
                g.drawString("Press Enter to replay this round", 255, 410);
            } else if (round == 3){
                g.drawString("Press Enter to see who won", 272, 410);
            } else{
                g.drawString("Press Enter for round " + (round + 1), 281, 410);
            }
        }
    }

    //draws everything in order
    public void drawGame(Graphics g, Screen screen){
        //scenery is 960 pixels tall, draw it twice so there is no gap while it scrolls
        g.drawImage(sideImages[round - 1], 0, sceneryY - 960, screen);
        g.drawImage(sideImages[round - 1], 0, sceneryY, screen);
        g.drawImage(roadImages[round - 1], 200, sceneryY - 960, screen);
        g.drawImage(roadImages[round - 1], 200, sceneryY, screen);

        //road edges and lane lines
        g.setColor(white);
        g.fillRect(200, 0, 5, 600);
        g.fillRect(595, 0, 5, 600);
        for (int y = roadY - 60; y < 600; y = y + 60){
            for (int lane = 1; lane < 5; lane++){
                g.fillRect(200 + lane * 80, y, 4, 30);
            }
        }

        traffic.draw(g, screen);

        //boost pad with a B on it, no boost pads in round 3
        if (round < 3){
            g.setColor(blueish);
            g.fillRect(boostPadX, boostPadY, 48, 36);
            g.setColor(black);
            g.drawString("B", boostPadX + 19, boostPadY + 24);
        }

        //yellow flames behind a car that is boosting
        g.setColor(yellow);
        if (p1BoostTime > 0){
            g.fillRect(p1Car.getX() + 12, p1Car.getY() + 80, 7, 15);
            g.fillRect(p1Car.getX() + 29, p1Car.getY() + 80, 7, 15);
        }
        if (p2BoostTime > 0){
            g.fillRect(p2Car.getX() + 12, p2Car.getY() + 80, 7, 15);
            g.fillRect(p2Car.getX() + 29, p2Car.getY() + 80, 7, 15);
        }
        p1Car.draw(g, screen);
        p2Car.draw(g, screen);

        //round name at the top
        g.setColor(black);
        g.fillRect(286, 10, 228, 32);
        g.setColor(white);
        g.setFont(new Font("Arial", Font.BOLD, 16));
        g.drawString("Round " + round + "/3   " + roundName, 296, 31);

        drawStats(g);

        if (state != racing){
            drawPanel(g);
        }
    }

    //returns the new speed after speeding up, braking, or slowing down
    private double changeSpeed(double speed, boolean forward, boolean brake, int boostTime){
        if (forward){
            speed = speed + 3;
        } else if (brake){
            speed = speed - 6;
        } else{
            speed = speed - 0.6;
        }

        //max speed is 500, or 600 while boosting
        if (boostTime > 0 && speed > 600){
            speed = 600;
        }
        if (boostTime == 0 && speed > 500){
            speed = 500;
        }
        if (speed < 0){
            speed = 0;
        }
        return speed;
    }

    //boosts, speed, and steering
    private void movePlayers(){
        //boost counts down, then the cooldown counts down
        if (p1BoostTime > 0){
            p1BoostTime--;
            if (p1BoostTime == 0){
                p1Cooldown = 100;
            }
        } else if (p1Cooldown > 0){
            p1Cooldown--;
        }
        if (p2BoostTime > 0){
            p2BoostTime--;
            if (p2BoostTime == 0){
                p2Cooldown = 100;
            }
        } else if (p2Cooldown > 0){
            p2Cooldown--;
        }

        p1Speed = changeSpeed(p1Speed, p1Forward, p1Brake, p1BoostTime);
        p2Speed = changeSpeed(p2Speed, p2Forward, p2Brake, p2BoostTime);

        //steer 4 pixels, but move back if it runs into the other player or traffic
        if (p1Left){
            p1Car.moveLeft();
            if (p1Car.touches(p2Car.getX(), p2Car.getY(), p2Car.getWidth(), p2Car.getHeight()) || traffic.touchesPlayer(p1Car)){
                p1Car.moveRight();
            }
        }
        if (p1Right){
            p1Car.moveRight();
            if (p1Car.touches(p2Car.getX(), p2Car.getY(), p2Car.getWidth(), p2Car.getHeight()) || traffic.touchesPlayer(p1Car)){
                p1Car.moveLeft();
            }
        }
        if (p2Left){
            p2Car.moveLeft();
            if (p2Car.touches(p1Car.getX(), p1Car.getY(), p1Car.getWidth(), p1Car.getHeight()) || traffic.touchesPlayer(p2Car)){
                p2Car.moveRight();
            }
        }
        if (p2Right){
            p2Car.moveRight();
            if (p2Car.touches(p1Car.getX(), p1Car.getY(), p1Car.getWidth(), p1Car.getHeight()) || traffic.touchesPlayer(p2Car)){
                p2Car.moveLeft();
            }
        }
    }

    //scrolls the road, moves the traffic, and checks for hits
    private void moveTraffic(){
        //the road scrolls faster when the players go faster (top speed scrolls about 12 pixels)
        int step = (int) ((p1Speed + p2Speed) / 80);

        //lane lines repeat every 60 pixels and scenery every 960 pixels
        roadY = roadY + step;
        if (roadY >= 60){
            roadY = roadY - 60;
        }
        sceneryY = sceneryY + step;
        if (sceneryY >= 960){
            sceneryY = sceneryY - 960;
        }

        //traffic comes down a little faster than the road
        int down = step + 1;

        //a car about to run into the front of a player is a hit and cuts speed in half
        if (traffic.hitPlayer(p1Car, down)){
            p1Hits++;
            p1Speed = p1Speed / 2;
        }
        if (traffic.hitPlayer(p2Car, down)){
            p2Hits++;
            p2Speed = p2Speed / 2;
        }

        //moves the traffic, cars stop behind players and other cars
        traffic.moveCars(down, p1Car, p2Car);

        //slow down while stuck behind traffic
        if (traffic.isBlocked(p1Car) && p1Speed > stuckSpeed){
            p1Speed = stuckSpeed;
        }
        if (traffic.isBlocked(p2Car) && p2Speed > stuckSpeed){
            p2Speed = stuckSpeed;
        }
    }

    //moves the boost pad and gives a boost if a player drives over it
    private void moveBoostPad(){
        boostPadY = boostPadY + 3;

        //can only hold 2 boosts
        if (p1Car.touches(boostPadX, boostPadY, 48, 36)){
            if (p1Boosts < 2){
                p1Boosts++;
            }
            resetBoostPad();
        } else if (p2Car.touches(boostPadX, boostPadY, 48, 36)){
            if (p2Boosts < 2){
                p2Boosts++;
            }
            resetBoostPad();
        } else if (boostPadY > 600){
            resetBoostPad();
        }
    }

    //adds distance and checks who reached the finish
    private void checkFinish(){
        p1Distance = p1Distance + p1Speed / 200;
        p2Distance = p2Distance + p2Speed / 200;

        //whoever went farther wins
        if (p1Distance >= raceLength || p2Distance >= raceLength){
            if (p1Distance > p2Distance){
                winner = 1;
                p1Wins++;
            } else if (p2Distance > p1Distance){
                winner = 2;
                p2Wins++;
            }

            //the first player to win 2 rounds wins the match
            if (p1Wins == 2 || p2Wins == 2){
                state = gameOver;
            } else{
                state = results;
            }
        }
    }

    //runs every frame
    public void update(){
        if (state == racing){
            frames++;
            movePlayers();
            moveTraffic();
            if (round < 3){
                moveBoostPad();
            }
            checkFinish();
        }
    }

    //the screen sends 0 for player 1 and 1 for player 2

    //uses a boost if the player has one and it is not cooling down
    public void useBoost(int player){
        if (state == racing && player == 0 && p1Boosts > 0 && p1BoostTime == 0 && p1Cooldown == 0){
            p1Boosts--;
            p1BoostTime = 120;
            p1Speed = p1Speed + 100;
        }
        if (state == racing && player == 1 && p2Boosts > 0 && p2BoostTime == 0 && p2Cooldown == 0){
            p2Boosts--;
            p2BoostTime = 120;
            p2Speed = p2Speed + 100;
        }
    }

    //testing key 9: start screen -> round 1 -> round 2 -> round 3 -> end screen
    public void skipRound(){
        if (state == start){
            state = racing;
        } else if (state != gameOver && round == 3){
            state = gameOver;
        } else if (state != gameOver){
            round++;
            resetRound();
            state = racing;
        }
    }

    //called when Enter is pressed
    public void startGame(){
        if (state == start){
            state = racing;
        } else if (state == results && winner == 0){
            //a tie replays the same round
            resetRound();
            state = racing;
        } else if (state == results){
            //next round, or the end screen after round 3
            skipRound();
        } else if (state == gameOver){
            //starts a new match from round 1
            round = 1;
            p1Wins = 0;
            p2Wins = 0;
            resetRound();
            state = racing;
        }
    }

    //key methods, keys only work while racing
    public void setForward(int player, boolean held){
        if (player == 0){
            if (held && state == racing){
                p1Forward = true;
            } else{
                p1Forward = false;
            }
        } else{
            if (held && state == racing){
                p2Forward = true;
            } else{
                p2Forward = false;
            }
        }
    }

    public void setBrake(int player, boolean held){
        if (player == 0){
            if (held && state == racing){
                p1Brake = true;
            } else{
                p1Brake = false;
            }
        } else{
            if (held && state == racing){
                p2Brake = true;
            } else{
                p2Brake = false;
            }
        }
    }

    public void setLeft(int player, boolean held){
        if (player == 0){
            if (held && state == racing){
                p1Left = true;
            } else{
                p1Left = false;
            }
        } else{
            if (held && state == racing){
                p2Left = true;
            } else{
                p2Left = false;
            }
        }
    }

    public void setRight(int player, boolean held){
        if (player == 0){
            if (held && state == racing){
                p1Right = true;
            } else{
                p1Right = false;
            }
        } else{
            if (held && state == racing){
                p2Right = true;
            } else{
                p2Right = false;
            }
        }
    }
}
