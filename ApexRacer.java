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
    private int start = 0;
    private int racing = 1;
    private int results = 2;
    private int state = start;

    //round info
    private int round = 1;
    private String[] roundNames = {"Countryside", "Desert", "Night City"};
    private int[] roundLengths = {900, 1300, 1800};
    private int raceLength;
    private int frames;

    //who won the round: 1 is player 1, 2 is player 2, 0 is a tie
    private int winner;


    //max speed when behind traffic
    private double stuckSpeed = 70;

    //player car pictures
    private BufferedImage p1Image;
    private BufferedImage p2Image;

    //road and roadside pictures for each round
    private BufferedImage[] roadImages;
    private BufferedImage[] sideImages;

    //traffic car pictures, the first two are the bigger trucks
    private BufferedImage[] trafficImages;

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
    private int p1LastHits;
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
    private int p2LastHits;
    private int p2Wins;

    //how far the lane lines and scenery have scrolled
    private int roadY;
    private int sceneryY;

    //boost pad position
    private int boostPadX;
    private int boostPadY;

    //colors
    private Color yellow = new Color(255, 255, 0);
    private Color white = new Color(255, 255, 255);
    private Color blueish = new Color(0, 255, 255);
    private Color black = new Color(0, 0, 0);
    private Color gray = new Color(64, 64, 64);

    //sends the boost pad to the top in a random lane
    private void resetBoostPad(){
        boostPadY = -200;
        boostPadX = 216 + (int) (Math.random() * 5) * 80;
    }

    //put both players back on the starting line
    private void resetRound(){
        raceLength = roundLengths[round - 1];
        frames = 0;
        winner = 0;
        roadY = 0;
        sceneryY = 0;
        resetBoostPad();

        p1Car = new Car(376, 400, p1Image);
        p2Car = new Car(456, 400, p2Image);
        traffic = new Traffic(round, trafficImages);

        p1Forward = false;
        p1Brake = false;
        p1Left = false;
        p1Right = false;
        p1Speed = 140;
        p1Distance = 0;
        p1Boosts = 1;
        p1BoostTime = 0;
        p1Cooldown = 0;
        p1LastHits = 0;

        p2Forward = false;
        p2Brake = false;
        p2Left = false;
        p2Right = false;
        p2Speed = 140;
        p2Distance = 0;
        p2Boosts = 1;
        p2BoostTime = 0;
        p2Cooldown = 0;
        p2LastHits = 0;
    }

    //constructor
    public ApexRacer(){
        roadImages = new BufferedImage[3];
        sideImages = new BufferedImage[3];
        trafficImages = new BufferedImage[7];

        //instantiate the image objects
        try {
            p1Image = ImageIO.read(new File("Images/lamborghini-temerario-yellow.png"));
            p2Image = ImageIO.read(new File("Images/car.png"));

            roadImages[0] = ImageIO.read(new File("Images/countryside-road.png"));
            roadImages[1] = ImageIO.read(new File("Images/desert-road.png"));
            roadImages[2] = ImageIO.read(new File("Images/night-city-road.png"));

            sideImages[0] = ImageIO.read(new File("Images/countryside-roadside.png"));
            sideImages[1] = ImageIO.read(new File("Images/desert-roadside.png"));
            sideImages[2] = ImageIO.read(new File("Images/night-city-roadside.png"));

            trafficImages[0] = ImageIO.read(new File("Images/pickup-truck-graphite.png"));
            trafficImages[1] = ImageIO.read(new File("Images/box-truck-white.png"));
            trafficImages[2] = ImageIO.read(new File("Images/sedan-black.png"));
            trafficImages[3] = ImageIO.read(new File("Images/wagon-white.png"));
            trafficImages[4] = ImageIO.read(new File("Images/hatchback-white.png"));
            trafficImages[5] = ImageIO.read(new File("Images/minivan-black.png"));
            trafficImages[6] = ImageIO.read(new File("Images/suv-black.png"));
        } catch (IOException e) {
            e.printStackTrace();
        }

        resetRound();
    }

    //draws the stats box for one player
    private void drawPlayerBox(Graphics g, int x, int player, double speed, double distance, int boostTime, int cooldown, int boosts, int wins){
        g.setColor(black);
        g.fillRect(x, 10, 180, 126);
        g.setColor(white);
        g.setFont(new Font("Arial", Font.BOLD, 14));
        g.drawString("PLAYER " + player, x + 10, 30);
        g.drawString("Speed: " + (int) speed, x + 10, 50);
        g.drawString("Distance: " + (int) distance + "/" + raceLength, x + 10, 70);
        g.drawString("Hits: " + traffic.getHits(player), x + 10, 90);

        if (boostTime > 0){
            g.drawString("BOOSTING", x + 10, 110);
        } else if (cooldown > 0){
            g.drawString("Cooling: " + cooldown, x + 10, 110);
        } else{
            g.drawString("Boosts: " + boosts, x + 10, 110);
        }

        g.drawString("Round wins: " + wins, x + 10, 129);
    }

    //draws the gray box with the start screen or the results screen
    private void drawPanel(Graphics g){
        g.setColor(gray);
        g.fillRect(130, 160, 540, 300);
        g.setColor(white);

        if (state == start){
            g.setFont(new Font("Arial", Font.BOLD, 40));
            g.drawString("APEX RACER", 260, 220);
            g.setFont(new Font("Arial", Font.PLAIN, 19));
            g.drawString("Win the most rounds to win the match.", 260, 265);
            g.drawString("Player 1: arrow keys and M to boost", 245, 304);
            g.drawString("Player 2: WASD and Space to boost", 245, 332);
            g.drawString("Collect B pads to refill boost.", 245, 368);
            g.drawString("Enter to start     9 to skip a round", 250, 425);
        } else{
            g.setFont(new Font("Arial", Font.BOLD, 30));
            if (winner == 0){
                g.drawString("ROUND " + round + " TIED", 253, 222);
            } else if (round == 3 && p1Wins > p2Wins){
                g.drawString("PLAYER 1 WINS THE MATCH", 161, 222);
            } else if (round == 3){
                g.drawString("PLAYER 2 WINS THE MATCH", 161, 222);
            } else{
                g.drawString("PLAYER " + winner + " WINS ROUND " + round, 186, 222);
            }

            g.setFont(new Font("Arial", Font.PLAIN, 20));
            g.drawString("Time: " + frames / 60 + " seconds", 300, 274);
            g.drawString("P1: " + (int) p1Distance + " m, " + traffic.getHits(1) + " hits", 270, 311);
            g.drawString("P2: " + (int) p2Distance + " m, " + traffic.getHits(2) + " hits", 270, 343);

            //tells the player what Enter does next
            if (winner == 0){
                g.drawString("Press Enter to replay this round", 255, 410);
            } else if (round == 3){
                g.drawString("Press Enter for a new match", 272, 410);
            } else{
                g.drawString("Press Enter for round " + (round + 1), 281, 410);
            }
        }
    }

    //draws everything in order
    public void drawGame(Graphics g, Screen screen){
        //scenery is 960 pixels tall, draw it twice so there is no gap while it scrolls
        BufferedImage side = sideImages[round - 1];
        BufferedImage road = roadImages[round - 1];
        g.drawImage(side, 0, sceneryY - 960, screen);
        g.drawImage(side, 0, sceneryY, screen);
        g.drawImage(road, 200, sceneryY - 960, screen);
        g.drawImage(road, 200, sceneryY, screen);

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

        //round name at the top, player 1 stats on the left, player 2 on the right
        g.setColor(black);
        g.fillRect(286, 10, 228, 32);
        g.setColor(white);
        g.setFont(new Font("Arial", Font.BOLD, 16));
        g.drawString("Round " + round + "/3   " + roundNames[round - 1], 296, 31);
        drawPlayerBox(g, 10, 1, p1Speed, p1Distance, p1BoostTime, p1Cooldown, p1Boosts, p1Wins);
        drawPlayerBox(g, 610, 2, p2Speed, p2Distance, p2BoostTime, p2Cooldown, p2Boosts, p2Wins);

        if (state != racing){
            drawPanel(g);
        }
    }

    //checks if a car can move to a spot without hitting the other player or traffic
    private boolean canMove(Car car, Car other, int x, int y){
        if (other.touches(x, y, car.getWidth(), car.getHeight())){
            return false;
        }
        return traffic.canMove(car, x, y);
    }

    //slides a car up or down toward targetY, up to 4 pixels
    private void slide(Car car, Car other, int targetY){
        for (int i = 0; i < 4; i++){
            int x = car.getX();
            int y = car.getY();
            //moving down, but not into traffic that is right in front
            if (y < targetY && !traffic.isBlocked(car) && canMove(car, other, x, y + 1)){
                car.setPosition(x, y + 1);
            }
            //moving up
            if (y > targetY && canMove(car, other, x, y - 1)){
                car.setPosition(x, y - 1);
            }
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

        //max speed is 25, or 30 while boosting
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

    //boosts, speed, steering, and showing who is ahead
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

        //steer 4 pixels left or right if there is room
        if (p1Left && canMove(p1Car, p2Car, p1Car.getX() - 4, p1Car.getY())){
            p1Car.moveLeft();
        }
        if (p1Right && canMove(p1Car, p2Car, p1Car.getX() + 4, p1Car.getY())){
            p1Car.moveRight();
        }
        if (p2Left && canMove(p2Car, p1Car, p2Car.getX() - 4, p2Car.getY())){
            p2Car.moveLeft();
        }
        if (p2Right && canMove(p2Car, p1Car, p2Car.getX() + 4, p2Car.getY())){
            p2Car.moveRight();
        }

        //the player ahead moves up the screen, up to 70 pixels
        int lead = (int) (p1Distance - p2Distance) / 3;
        if (lead > 70){
            lead = 70;
        }
        if (lead < -70){
            lead = -70;
        }
        slide(p1Car, p2Car, 400 - lead);
        slide(p2Car, p1Car, 400 + lead);
    }

    //scrolls the road and moves the traffic
    private void moveTraffic(){
        double roadSpeed = (p1Speed + p2Speed) / 40;

        //lane lines repeat every 60 pixels and scenery every 960 pixels
        int step = (int) (roadSpeed / 40);
        roadY = roadY + step;
        if (roadY >= 60){
            roadY = roadY - 60;
        }
        sceneryY = sceneryY + step;
        if (sceneryY >= 960){
            sceneryY = sceneryY - 960;
        }

        traffic.moveCars(roadSpeed, p1Car, p2Car);

        //a new hit cuts speed in half
        if (traffic.getHits(1) > p1LastHits){
            p1Speed = p1Speed / 2;
            p1LastHits = traffic.getHits(1);
        }
        if (traffic.getHits(2) > p2LastHits){
            p2Speed = p2Speed / 2;
            p2LastHits = traffic.getHits(2);
        }

        //slow down when stuck behind traffic
        if (traffic.isBlocked(p1Car) && p1Speed > stuckSpeed){
            p1Speed = stuckSpeed;
        }
        if (traffic.isBlocked(p2Car) && p2Speed > stuckSpeed){
            p2Speed = stuckSpeed;
        }

        //can't go faster than the player right in front
        if (p2Car.isBlocking(p1Car) && p1Speed > p2Speed){
            p1Speed = p2Speed;
        }
        if (p1Car.isBlocking(p2Car) && p2Speed > p1Speed){
            p2Speed = p1Speed;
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
            state = results;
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

    //goes to the next round, or back to round 1 after round 3
    public void skipRound(){
        if (round == 3){
            round = 1;
            p1Wins = 0;
            p2Wins = 0;
        } else{
            round++;
        }
        resetRound();
        state = racing;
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
            skipRound();
        }
    }

    //key methods, keys only work while racing
    public void setForward(int player, boolean held){
        if (player == 0){
            p1Forward = held && state == racing;
        } else{
            p2Forward = held && state == racing;
        }
    }

    public void setBrake(int player, boolean held){
        if (player == 0){
            p1Brake = held && state == racing;
        } else{
            p2Brake = held && state == racing;
        }
    }

    public void setLeft(int player, boolean held){
        if (player == 0){
            p1Left = held && state == racing;
        } else{
            p2Left = held && state == racing;
        }
    }

    public void setRight(int player, boolean held){
        if (player == 0){
            p1Right = held && state == racing;
        } else{
            p2Right = held && state == racing;
        }
    }
}
