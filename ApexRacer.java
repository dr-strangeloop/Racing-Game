/*
paste weird code here




*/
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.image.BufferedImage;

public class ApexRacer{
    //game states
    private int start = 0;
    private int racing = 1;
    private int results = 2;

    //name and length of each round
    private String[] roundNames = {"Countryside", "Desert", "Night City"};
    private int[] roundLengths = {900, 1300, 1800};

    //max speed when behind traffic
    private double stuckSpeed = 3.5;

    //player car pictures
    private BufferedImage p1Image = Car.loadImage("lamborghini-temerario-yellow.png");
    private BufferedImage p2Image = Car.loadImage("car.png");

    //road and roadside pictures for each round
    private BufferedImage[] roadImages = {
        Car.loadImage("countryside-road.png"), Car.loadImage("desert-road.png"), Car.loadImage("night-city-road.png")
    };

    private BufferedImage[] sideImages = {
        Car.loadImage("countryside-roadside.png"), Car.loadImage("desert-roadside.png"), Car.loadImage("night-city-roadside.png")
    };

    private BufferedImage[] trafficImages = {
        //the first two pictures are the bigger trucks
        Car.loadImage("pickup-truck-graphite.png"), Car.loadImage("box-truck-white.png"), Car.loadImage("sedan-black.png"), Car.loadImage("wagon-white.png"), Car.loadImage("hatchback-white.png"), Car.loadImage("minivan-black.png"), Car.loadImage("suv-black.png")
    };

    //the two player cars and the traffic
    private Car[] cars = new Car[2];
    private Traffic traffic;

    //which keys each player is holding
    private boolean[] moveForward = new boolean[2];
    private boolean[] brake = new boolean[2];
    private boolean[] moveLeft = new boolean[2];
    private boolean[] moveRight = new boolean[2];

    //speed and distance for each player
    private double[] speed = new double[2];
    private double[] distance = new double[2];

    //boost info and hits for each player
    private int[] boosts = new int[2];
    private int[] boostTime = new int[2];
    private int[] cooldown = new int[2];
    private int[] lastHits = new int[2];

    //round info
    private int round = 1;
    private int[] roundWins = new int[2];
    private int raceLength;

    //scrolling road, scenery, and boost pad
    private double roadY;
    private int sceneryHeight = 960;
    private double sceneryY;
    private int boostPadY;
    private int boostPadLane;

    //current state and who won the round (-1 means tie)
    private int state = start;
    private int winner;

    //counts frames to get the time
    private int frames;

    //colors
    private Color yellow = new Color(255, 255, 0);
    private Color white = new Color(255, 255, 255);
    private Color blueish = new Color(0, 255, 255);
    private Color black = new Color(0, 0, 0);
    private Color gray = new Color(64, 64, 64);

    //put both players back on the starting line
    private void resetRound(){
        raceLength = roundLengths[round - 1];

        cars[0] = new Car(376, 400, p1Image);
        cars[1] = new Car(456, 400, p2Image);
        traffic = new Traffic(round, trafficImages);

        for (int player = 0; player < cars.length; player++){
            speed[player] = 7;
            distance[player] = 0;
            boosts[player] = 1;
            boostTime[player] = 0;
            cooldown[player] = 0;
            lastHits[player] = 0;
            moveForward[player] = false;
            brake[player] = false;
            moveLeft[player] = false;
            moveRight[player] = false;
        }
        roadY = 0;
        sceneryY = 0;
        boostPadY = -150;
        boostPadLane = 1;
        frames = 0;
        winner = -1;
    }

    //constructor
    public ApexRacer(){
        resetRound();
    }

    //puts the boost pad in the middle of its lane
    private int getBoostPadX(){
        return 216 + boostPadLane * 80;
    }

    //draws the scenery and repeats it down the screen
    private void drawBackground(Graphics g, Screen screen){
        int image = round - 1;
        for (int y = (int)sceneryY - sceneryHeight; y < 600; y += sceneryHeight){
            g.drawImage(sideImages[image], 0, y, screen);
            g.drawImage(roadImages[image], 200, y, screen);
        }
    }

    //draws the road edges and lane lines
    private void drawRoad(Graphics g){
        g.setColor(white);
        g.fillRect(200, 0, 5, 600);
        g.fillRect(595, 0, 5, 600);
        for (int y = -60 + (int)roadY; y < 600; y += 60){
            for (int lane = 1; lane < 5; lane++){
                g.fillRect(200 + lane * 80, y, 4, 30);
            }
        }
    }

    //draws the boost pad with a B on it
    private void drawBoostPad(Graphics g){
        int x = getBoostPadX();
        g.setColor(blueish);
        g.fillRect(x, boostPadY, 48, 36);
        g.setColor(black);
        g.drawString("B", x + 19, boostPadY + 24);
    }

    //draws both player cars
    private void drawCars(Graphics g, Screen screen){
        for (int player = 0; player < cars.length; player++){
            Car car = cars[player];
            if (boostTime[player] > 0){
                //draw exhaust while boosting
                g.setColor(yellow);
                g.fillRect(car.getX() + 12, car.getY() + 80, 7, 15);
                g.fillRect(car.getX() + 29, car.getY() + 80, 7, 15);
            }
            car.draw(g, screen);
        }
    }

    //one stats box per player
    private void drawStats(Graphics g){
        g.setColor(black);
        g.fillRect(286, 10, 228, 32);
        g.setColor(white);
        g.setFont(new Font("Arial", Font.BOLD, 16));
        String title = "Round " + round + "/3   " + roundNames[round - 1];
        int titleWidth = g.getFontMetrics().stringWidth(title);
        g.drawString(title, 400 - titleWidth / 2, 31);

        for (int player = 0; player < cars.length; player++){
            //player 1 on the left, player 2 on the right
            int x = player == 0 ? 10 : 610;

            g.setColor(black);
            g.fillRect(x, 10, 180, 126);
            g.setColor(white);
            g.setFont(new Font("Arial", Font.BOLD, 14));
            g.drawString("PLAYER " + (player + 1), x + 10, 30);
            g.drawString("Speed: " + (int)(speed[player] * 20), x + 10, 50);
            g.drawString("Distance: " + (int)distance[player] + "/" + raceLength, x + 10, 70);
            g.drawString("Hits: " + traffic.getHits(player), x + 10, 90);

            if (boostTime[player] > 0){
                g.drawString("BOOSTING", x + 10, 110);
            } else if (cooldown[player] > 0){
                g.drawString("Cooling: " + cooldown[player], x + 10, 110);
            } else{
                g.drawString("Boosts: " + boosts[player], x + 10, 110);
            }

            g.drawString("Round wins: " + roundWins[player], x + 10, 129);
        }
    }

    //gray box for the start and results screens
    private void drawPanel(Graphics g){
        g.setColor(gray);
        g.fillRect(130, 160, 540, 300);
        g.setColor(white);
    }

    //start screen with the controls
    private void drawStart(Graphics g){
        drawPanel(g);
        g.setFont(new Font("Arial", Font.BOLD, 40));
        g.drawString("APEX RACER", 260, 220);
        g.setFont(new Font("Arial", Font.PLAIN, 19));
        g.drawString("Win the most rounds to win the match.", 260, 265);
        g.drawString("Player 1: arrow keys and M to boost", 245, 304);
        g.drawString("Player 2: WASD and Space to boost", 245, 332);
        g.drawString("Collect B pads to refill boost.", 245, 368);
        g.drawString("Enter to start     9 to skip a round", 250, 425);
    }

    //results screen after a round
    private void drawResults(Graphics g){
        drawPanel(g);
        g.setFont(new Font("Arial", Font.BOLD, 30));
        if (winner == -1){
            g.drawString("ROUND " + round + " TIED", 253, 222);
        } else if (round == 3 && roundWins[0] > roundWins[1]){
            g.drawString("PLAYER 1 WINS THE MATCH", 161, 222);
        } else if (round == 3){
            g.drawString("PLAYER 2 WINS THE MATCH", 161, 222);
        } else{
            g.drawString("PLAYER " + (winner + 1) + " WINS ROUND " + round, 186, 222);
        }
        g.setFont(new Font("Arial", Font.PLAIN, 20));
        g.drawString("Time: " + frames / 60 + " seconds", 300, 274);
        g.drawString("P1: " + (int)distance[0] + " m, " + traffic.getHits(0) + " hits", 270, 311);
        g.drawString("P2: " + (int)distance[1] + " m, " + traffic.getHits(1) + " hits", 270, 343);

        //tells the player what Enter does next
        if (round == 3 && winner != -1){
            g.drawString("Press Enter for a new match", 272, 410);
        } else if (winner == -1){
            g.drawString("Press Enter to replay this round", 255, 410);
        } else{
            g.drawString("Press Enter for round " + (round + 1), 281, 410);
        }
    }

    //draws everything in order
    public void drawGame(Graphics g, Screen screen){
        drawBackground(g, screen);
        drawRoad(g);
        traffic.draw(g, screen);
        if (round < 3){
            drawBoostPad(g);
        }
        drawCars(g, screen);
        drawStats(g);
        if (state == start){
            drawStart(g);
        } else if (state == results){
            drawResults(g);
        }
    }

    //checks if a player can move to a spot without hitting anything
    private boolean canMove(int player, int x, int y, boolean countHit){
        Car car = cars[player];
        Car other = cars[1 - player];
        //can't drive into the other player
        if (other.touches(x, y, car.getWidth(), car.getHeight())){
            return false;
        }
        //only traffic adds to the hit count
        if (!traffic.canMove(car, x, y)){
            if (countHit){
                traffic.addHit(player);
            }
            return false;
        }
        return true;
    }

    //slides a player up or down toward targetY
    private void slide(int player, int targetY){
        Car car = cars[player];
        int x = car.getX();
        int y = car.getY();
        //1 means down, -1 means up, 0 means stay
        int direction = Integer.compare(targetY, y);

        //stay behind traffic as the lead changes
        if (direction > 0 && traffic.isBlocked(car)){
            return;
        }

        //check one pixel at a time
        for (int i = 0; i < 4 && y != targetY; i++){
            int nextY = y + direction;
            if (!canMove(player, x, nextY, false)){
                break;
            }
            y = nextY;
        }
        car.setPosition(x, y);
    }

    //the player ahead moves up the screen
    private void showLead(){
        //limit the lead to 70 pixels
        int lead = (int)((distance[0] - distance[1]) * 0.3);
        lead = Math.max(-70, Math.min(70, lead));
        slide(0, 400 - lead);
        slide(1, 400 + lead);
    }

    //moves the player left or right if there is room
    private void steer(int player){
        Car car = cars[player];
        if (moveLeft[player]){
            int x = car.getX() - 4;
            if (canMove(player, x, car.getY(), true)){
                car.moveLeft();
            }
        }
        if (moveRight[player]){
            int x = car.getX() + 4;
            if (canMove(player, x, car.getY(), true)){
                car.moveRight();
            }
        }
    }

    //speeds up, brakes, or slows down
    private void changeSpeed(int player){
        if (moveForward[player]){
            speed[player] += 0.15;
        } else if (brake[player]){
            speed[player] -= 0.3;
        } else{
            speed[player] -= 0.03;
        }
        if (boostTime[player] > 0){
            boostTime[player]--;
            //start cooldown when boost ends
            if (boostTime[player] == 0){
                cooldown[player] = 100;
            }
        } else if (cooldown[player] > 0){
            cooldown[player]--;
        }
        //keeps speed between 0 and the max
        int max = boostTime[player] > 0 ? 30 : 25;
        speed[player] = Math.max(0, Math.min(max, speed[player]));
    }

    //scrolls the road and moves the traffic
    private void moveTraffic(){
        double roadSpeed = (speed[0] + speed[1]) / 2;
        double step = roadSpeed * 0.4;
        //wrap the lane lines and scenery as they scroll
        roadY = (roadY + step) % 60;
        sceneryY = (sceneryY + step) % sceneryHeight;

        traffic.moveCars(roadSpeed, cars);
        for (int player = 0; player < cars.length; player++){
            int hits = traffic.getHits(player);
            //a new hit cuts speed in half
            if (hits > lastHits[player]){
                speed[player] *= 0.5;
                lastHits[player] = hits;
            }
            //slow down when stuck behind traffic
            if (traffic.isBlocked(cars[player])){
                speed[player] = Math.min(speed[player], stuckSpeed);
            }
        }

        //can't go faster than the player right in front
        for (int player = 0; player < cars.length; player++){
            Car car = cars[player];
            Car other = cars[1 - player];
            if (car.getY() == other.getY() + other.getHeight() && other.touches(car.getX(), car.getY() - 1, car.getWidth(), 1)){
                speed[player] = Math.min(speed[player], speed[1 - player]);
            }
        }
    }

    //sends the boost pad back to the top in a random lane
    private void resetBoostPad(){
        boostPadY = -200;
        boostPadLane = (int)(Math.random() * 5);
    }

    //moves the boost pad and gives a boost if a player drives over it
    private void moveBoostPad(){
        boostPadY += 3; //slower than the traffic cars
        int x = getBoostPadX();
        for (int player = 0; player < cars.length; player++){
            if (cars[player].touches(x, boostPadY, 48, 36)){
                boosts[player] = Math.min(2, boosts[player] + 1);
                resetBoostPad();
                return;
            }
        }
        if (boostPadY > 600){
            resetBoostPad();
        }
    }

    //check who reached the finish
    private void addDistance(){
        for (int player = 0; player < cars.length; player++){
            distance[player] += speed[player] * 0.09;
        }
        if (distance[0] < raceLength && distance[1] < raceLength){
            return;
        }

        //whoever went farther wins
        if (distance[0] > distance[1]){
            winner = 0;
        } else if (distance[1] > distance[0]){
            winner = 1;
        }
        if (winner != -1){
            roundWins[winner]++;
        }
        state = results;
    }

    //runs every frame
    public void update(){
        if (state != racing){
            return;
        }
        frames++;
        for (int player = 0; player < cars.length; player++){
            changeSpeed(player);
            steer(player);
        }
        showLead();
        moveTraffic();
        if (round < 3){
            moveBoostPad();
        }
        addDistance();
    }

    //uses a boost if the player has one and it is not cooling down
    public void useBoost(int player){
        if (state == racing && boosts[player] > 0 && boostTime[player] == 0 && cooldown[player] == 0){
            boosts[player]--;
            boostTime[player] = 120;
            speed[player] += 5;
        }
    }

    //goes to the next round, or back to round 1 after round 3
    public void skipRound(){
        if (round == 3){
            round = 1;
            roundWins[0] = 0;
            roundWins[1] = 0;
        } else{
            round++;
        }
        resetRound();
        state = racing;
    }

    //called when Enter is pressed
    public void startGame(){
        if (state == results && winner != -1){
            skipRound();
            return;
        }
        if (state == results){
            resetRound();
        }
        state = racing;
    }

    //key methods, only work while racing
    public void setForward(int player, boolean held){
        moveForward[player] = held && state == racing;
    }

    public void setBrake(int player, boolean held){
        brake[player] = held && state == racing;
    }

    public void setLeft(int player, boolean held){
        moveLeft[player] = held && state == racing;
    }

    public void setRight(int player, boolean held){
        moveRight[player] = held && state == racing;
    }
}
