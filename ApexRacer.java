import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.image.BufferedImage;

public class ApexRacer{
    private static final int START = 0;
    private static final int RACING = 1;
    private static final int RESULTS = 2;

    private String[] roundNames = {"Countryside", "Desert", "Night City"};
    private int[] roundLengths = {900, 1300, 1800};

    // Maximum speed when stuck behind traffic
    private double stuckSpeed = 3.5;

    private BufferedImage lamborghiniImage = Car.loadImage("lamborghini-temerario-yellow.png");
    private BufferedImage ferrariImage = Car.loadImage("car.png");

    private BufferedImage[] roadImages = {
        Car.loadImage("countryside-road.png"),
        Car.loadImage("desert-road.png"),
        Car.loadImage("night-city-road.png")
    };

    private BufferedImage[] roadsideImages = {
        Car.loadImage("countryside-roadside.png"),
        Car.loadImage("desert-roadside.png"),
        Car.loadImage("night-city-roadside.png")
    };

    private BufferedImage[] trafficImages = {
        // The first two images are the larger trucks.
        Car.loadImage("pickup-truck-graphite.png"),
        Car.loadImage("box-truck-white.png"),
        Car.loadImage("sedan-black.png"),
        Car.loadImage("wagon-white.png"),
        Car.loadImage("hatchback-white.png"),
        Car.loadImage("minivan-black.png"),
        Car.loadImage("suv-black.png")
    };

    private Car[] cars = new Car[2];
    private Traffic traffic;

    //which keys each player is holding
    private boolean[] accel = new boolean[2];
    private boolean[] brake = new boolean[2];
    private boolean[] steerLeft = new boolean[2];
    private boolean[] steerRight = new boolean[2];

    private double[] speed = new double[2];
    private double[] dist = new double[2];

    private int[] boostLeft = new int[2];
    private int[] boostTime = new int[2];
    private int[] cooldown = new int[2];
    private int[] lastHits = new int[2];

    private int round = 1;
    private int[] roundWins = new int[2];
    private int raceLength;

    private double roadOffset;
    private int sceneryLength = 960;
    private double sceneryOffset;
    private int padY;
    private int padLane;

    private int raceState = START;
    private int winner;

    private int frames;

    private Color yellow = new Color(255, 255, 0);
    private Color white = new Color(255, 255, 255);
    private Color cyan = new Color(0, 255, 255);
    private Color black = new Color(0, 0, 0);
    private Color darkGray = new Color(64, 64, 64);

    public ApexRacer(){
        resetRound();
    }

    //put both players back on the starting line
    private void resetRound(){
        raceLength = roundLengths[round - 1];

        cars[0] = new Car(376, 400, lamborghiniImage);
        cars[1] = new Car(456, 400, ferrariImage);
        traffic = new Traffic(round, trafficImages);

        for (int p = 0; p < cars.length; p++){
            speed[p] = 7;
            dist[p] = 0;
            boostLeft[p] = 1;
            boostTime[p] = 0;
            cooldown[p] = 0;
            lastHits[p] = 0;
            accel[p] = false;
            brake[p] = false;
            steerLeft[p] = false;
            steerRight[p] = false;
        }
        roadOffset = 0;
        sceneryOffset = 0;
        padY = -150;
        padLane = 1;
        frames = 0;
        winner = -1;
    }

    public void drawGame(Graphics g){
        drawBackground(g);
        drawRoad(g);
        traffic.draw(g);
        if (round < 3){
            drawPad(g);
        }
        drawCars(g);
        drawStats(g);
        if (raceState == START){
            drawStart(g);
        } else if (raceState == RESULTS){
            drawResults(g);
        }
    }

    private void drawCars(Graphics g){
        for (int p = 0; p < cars.length; p++){
            Car car = cars[p];
            if (boostTime[p] > 0){
                //draw exhaust while boosting
                g.setColor(yellow);
                g.fillRect(car.getX() + 12, car.getY() + 80, 7, 15);
                g.fillRect(car.getX() + 29, car.getY() + 80, 7, 15);
            }
            car.draw(g);
        }
    }

    private void drawRoad(Graphics g){
        g.setColor(white);
        g.fillRect(200, 0, 5, 600);
        g.fillRect(595, 0, 5, 600);
        for (int y = -60 + (int)roadOffset; y < 600; y += 60){
            for (int lane = 1; lane < 5; lane++){
                g.fillRect(200 + lane * 80, y, 4, 30);
            }
        }
    }

    private void drawBackground(Graphics g){
        int image = round - 1;
        for (int y = (int)sceneryOffset - sceneryLength; y < 600; y += sceneryLength){
            g.drawImage(roadsideImages[image], 0, y, null);
            g.drawImage(roadImages[image], 200, y, null);
        }
    }

    private int getPadX(){
        return 216 + padLane * 80;
    }

    private void drawPad(Graphics g){
        int x = getPadX();
        g.setColor(cyan);
        g.fillRect(x, padY, 48, 36);
        g.setColor(black);
        g.drawString("B", x + 19, padY + 24);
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

        for (int p = 0; p < cars.length; p++){
            int x = p == 0 ? 10 : 610;

            g.setColor(black);
            g.fillRect(x, 10, 180, 126);
            g.setColor(white);
            g.setFont(new Font("Arial", Font.BOLD, 14));
            g.drawString("PLAYER " + (p + 1), x + 10, 30);
            g.drawString("Speed: " + (int)(speed[p] * 20), x + 10, 50);
            g.drawString("Distance: " + (int)dist[p] + "/" + raceLength, x + 10, 70);
            g.drawString("Hits: " + traffic.getHits(p), x + 10, 90);

            if (boostTime[p] > 0){
                g.drawString("BOOSTING", x + 10, 110);
            } else if (cooldown[p] > 0){
                g.drawString("Cooling: " + cooldown[p], x + 10, 110);
            } else{
                g.drawString("Boosts: " + boostLeft[p], x + 10, 110);
            }

            g.drawString("Round wins: " + roundWins[p], x + 10, 129);
        }
    }

    private void drawPanel(Graphics g){
        g.setColor(darkGray);
        g.fillRect(130, 160, 540, 300);
        g.setColor(white);
    }

    private void drawStart(Graphics g){
        drawPanel(g);
        g.setFont(new Font("Arial", Font.BOLD, 40));
        g.drawString("APEX RACER", 260, 220);
        g.setFont(new Font("Arial", Font.PLAIN, 19));
        g.drawString("Win two rounds to win the match.", 260, 265);
        g.drawString("Player 1: arrow keys and M to boost", 245, 304);
        g.drawString("Player 2: WASD and Space to boost", 245, 332);
        g.drawString("Collect B pads to refill boost.", 245, 368);
        g.drawString("Enter to start     9 to skip a round", 250, 425);
    }

    private void drawResults(Graphics g){
        drawPanel(g);
        g.setFont(new Font("Arial", Font.BOLD, 30));
        if (winner == -1){
            g.drawString("ROUND " + round + " TIED", 253, 222);
        } else if (matchWon()){
            g.drawString("PLAYER " + (winner + 1) + " WINS THE MATCH", 161, 222);
        } else{
            g.drawString("PLAYER " + (winner + 1) + " WINS ROUND " + round, 186, 222);
        }
        g.setFont(new Font("Arial", Font.PLAIN, 20));
        g.drawString("Time: " + frames / 60 + " seconds", 300, 274);
        g.drawString("P1: " + (int)dist[0] + " m, " + traffic.getHits(0) + " hits", 270, 311);
        g.drawString("P2: " + (int)dist[1] + " m, " + traffic.getHits(1) + " hits", 270, 343);

        if (matchWon() || (round == 3 && winner != -1)){
            g.drawString("Press Enter for a new match", 272, 410);
        } else if (winner == -1){
            g.drawString("Press Enter to replay this round", 255, 410);
        } else{
            g.drawString("Press Enter for round " + (round + 1), 281, 410);
        }
    }

    public void update(){
        if (raceState != RACING){
            return;
        }
        frames++;
        for (int p = 0; p < cars.length; p++){
            changeSpeed(p);
            steerCar(p);
        }
        showLead();
        moveTraffic();
        if (round < 3){
            updateBoostPad();
        }
        updateDistance();
    }

    private void showLead(){
        //limit the lead to 70 pixels
        int leadPixels = (int)((dist[0] - dist[1]) * 0.3);
        leadPixels = Math.max(-70, Math.min(70, leadPixels));
        slideY(0, 400 - leadPixels);
        slideY(1, 400 + leadPixels);
    }

    private void slideY(int player, int targetY){
        Car car = cars[player];
        int x = car.getX();
        int y = car.getY();
        int direction = Integer.compare(targetY, y);

        //stay behind traffic as the lead changes
        if (direction > 0 && traffic.isPlayerBlocked(car)){
            return;
        }

        //check one pixel at a time
        for (int pixels = 0; pixels < car.getSpeed() && y != targetY; pixels++){
            int nextY = y + direction;
            if (!canMoveCar(player, x, nextY, false)){
                break;
            }
            y = nextY;
        }
        car.setPosition(x, y);
    }

    private void moveTraffic(){
        double roadSpeed = (speed[0] + speed[1]) / 2;
        double scrollStep = roadSpeed * 0.4;
        // Wrap the lane markings and scenery as they scroll.
        roadOffset = (roadOffset + scrollStep) % 60;
        sceneryOffset = (sceneryOffset + scrollStep) % sceneryLength;

        traffic.update(roadSpeed, cars);
        for (int p = 0; p < cars.length; p++){
            int hits = traffic.getHits(p);
            if (hits > lastHits[p]){
                speed[p] *= 0.5;
                lastHits[p] = hits;
            }
            if (traffic.isPlayerBlocked(cars[p])){
                speed[p] = Math.min(speed[p], stuckSpeed);
            }
        }

        for (int p = 0; p < cars.length; p++){
            int otherP = 1 - p;
            Car car = cars[p];
            Car other = cars[otherP];
            if (car.getY() == other.getY() + other.getHeight()
                    && other.overlaps(car.getX(), car.getY() - 1, car.getWidth(), 1)){
                speed[p] = Math.min(speed[p], speed[otherP]);
            }
        }
    }

    private void updateBoostPad(){
        padY += 3; //slower than the traffic cars
        int padX = getPadX();
        for (int p = 0; p < cars.length; p++){
            if (cars[p].overlaps(padX, padY, 48, 36)){
                boostLeft[p] = Math.min(2, boostLeft[p] + 1);
                resetPad();
                return;
            }
        }
        if (padY > 600){
            resetPad();
        }
    }

    private void resetPad(){
        padY = -200;
        padLane = (int)(Math.random() * 5);
    }

    //check who reached the finish
    private void updateDistance(){
        for (int p = 0; p < cars.length; p++){
            dist[p] += speed[p] * 0.09;
        }
        if (dist[0] < raceLength && dist[1] < raceLength){
            return;
        }

        if (dist[0] > dist[1]){
            winner = 0;
        } else if (dist[1] > dist[0]){
            winner = 1;
        }
        if (winner != -1){
            roundWins[winner]++;
        }
        raceState = RESULTS;
    }

    private void changeSpeed(int player){
        if (accel[player]){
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
        int maxSpeed = boostTime[player] > 0 ? 30 : 25;
        speed[player] = Math.max(0, Math.min(maxSpeed, speed[player]));
    }

    private void steerCar(int player){
        Car car = cars[player];
        if (steerLeft[player]){
            int x = car.getX() - car.getSpeed();
            if (canMoveCar(player, x, car.getY(), true)){
                car.moveLeft();
            }
        }
        if (steerRight[player]){
            int x = car.getX() + car.getSpeed();
            if (canMoveCar(player, x, car.getY(), true)){
                car.moveRight();
            }
        }
    }

    private boolean canMoveCar(int player, int x, int y, boolean countHit){
        Car car = cars[player];
        Car other = cars[1 - player];
        //only traffic adds to the hit count
        if (other.overlaps(x, y, car.getWidth(), car.getHeight())){
            return false;
        }
        return traffic.canMoveTo(cars, player, x, y, countHit);
    }

    public void useBoost(int player){
        if (raceState == RACING && boostLeft[player] > 0 && boostTime[player] == 0 && cooldown[player] == 0){
            boostLeft[player]--;
            boostTime[player] = 120;
            speed[player] += 5;
        }
    }

    private boolean matchWon(){
        return roundWins[0] == 2 || roundWins[1] == 2;
    }

    public void startGame(){
        if (raceState == RESULTS && winner != -1){
            skipRound();
            return;
        }
        if (raceState == RESULTS){
            resetRound();
        }
        raceState = RACING;
    }

    public void skipRound(){
        if (round == 3 || matchWon()){
            round = 1;
            roundWins[0] = 0;
            roundWins[1] = 0;
        } else{
            round++;
        }
        resetRound();
        raceState = RACING;
    }

    public void setAccelerating(int player, boolean held){
        accel[player] = held && raceState == RACING;
    }

    public void setBraking(int player, boolean held){
        brake[player] = held && raceState == RACING;
    }

    public void setSteeringLeft(int player, boolean held){
        steerLeft[player] = held && raceState == RACING;
    }

    public void setSteeringRight(int player, boolean held){
        steerRight[player] = held && raceState == RACING;
    }
}
