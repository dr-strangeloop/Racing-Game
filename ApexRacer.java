import java.awt.Color;

import java.awt.Font;

import java.awt.Graphics;
import java.awt.image.BufferedImage;

public class ApexRacer {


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


    private boolean[] accelerating = new boolean[2];
    private boolean[] braking = new boolean[2];

    private boolean[] steeringLeft = new boolean[2];


    private boolean[] steeringRight = new boolean[2];
    private double[] speed = new double[2];
    private double[] distance = new double[2];
    private int[] boostsLeft = new int[2];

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


    private int raceState; //mode 0 = start, 1 = race, 2 = results

    private int winner;


    private int frames;


    private Color yellow = new Color(255, 255, 0);

    private Color white = new Color(255, 255, 255);


    private Color cyan = new Color(0, 255, 255);

    private Color black = new Color(0, 0, 0);


    private Color darkGray = new Color(64, 64, 64);

    public ApexRacer() {
        resetRound();


    }


    //put both players back on the starting line

    private void resetRound() {

        raceLength = 900;
        if (round == 2) {
            raceLength = 1300;
        } else if (round == 3) {


            raceLength = 1800;

        }


        cars[0] = new Car(376, 400, lamborghiniImage);

        cars[1] = new Car(456, 400, ferrariImage);
        traffic = new Traffic(round, trafficImages);


        for (int p = 0; p < cars.length; p++) {


            speed[p] = 7;

            distance[p] = 0;

            boostsLeft[p] = 1;
            boostTime[p] = 0;

            cooldown[p] = 0;


            lastHits[p] = 0;

            accelerating[p] = false;

            braking[p] = false;
            steeringLeft[p] = false;


            steeringRight[p] = false;

        }
        roadOffset = 0;


        sceneryOffset = 0;

        padY = -150;
        padLane = 1;
        frames = 0;
        winner = -1;

    }
    public void drawGame(Graphics g) {


        drawBackground(g);


        drawRoad(g);

        traffic.draw(g);

        if (round < 3) {
            drawPad(g);

        }


        drawCars(g);


        drawStats(g);

        if (raceState == 0) {


            drawStart(g);


        } else if (raceState == 2) {

            drawResults(g);

        }

    }


    private void drawCars(Graphics g) {


        for (int p = 0; p < cars.length; p++) {
            Car car = cars[p];
            if (boostTime[p] > 0) {


                //draw exhaust while boosting
                g.setColor(yellow);


                g.fillRect(car.getX() + 12, car.getY() + 80, 7, 15);
                g.fillRect(car.getX() + 29, car.getY() + 80, 7, 15);
            }


            car.draw(g);
        }


    }

    private void drawRoad(Graphics g) {


        g.setColor(white);

        g.fillRect(200, 0, 5, 600);

        g.fillRect(595, 0, 5, 600);
        for (int y = -60 + (int)roadOffset; y < 600; y += 60) {

            for (int lane = 1; lane < 5; lane++) {


                g.fillRect(200 + lane * 80, y, 4, 30);

            }


        }

    }

    private void drawBackground(Graphics g) {
        int image = round - 1;

        for (int y = (int)sceneryOffset - sceneryLength; y < 600; y += sceneryLength) {

            g.drawImage(roadsideImages[image], 0, y, null);
            g.drawImage(roadImages[image], 200, y, null);

        }
    }


    private String roundName() {


        if (round == 1) {

            return "Countryside";


        }


        if (round == 2) {

            return "Desert";

        }
        return "Night City";
    }
    private void drawPad(Graphics g) {


        int x = 216 + padLane * 80;

        g.setColor(cyan);
        g.fillRect(x, padY, 48, 36);

        g.setColor(black);


        g.drawString("B", x + 19, padY + 24);
    }
    //one stats box per player

    private void drawStats(Graphics g) {

        g.setColor(black);

        g.fillRect(286, 10, 228, 32);
        g.setColor(white);


        g.setFont(new Font("Arial", Font.BOLD, 16));
        String title = "Round " + round + "/3   " + roundName();


        int titleWidth = g.getFontMetrics().stringWidth(title);

        g.drawString(title, 400 - titleWidth / 2, 31);


        for (int p = 0; p < cars.length; p++) {
            int x = 10;

            if (p == 1) {


                x = 610;

            }

            g.setColor(black);


            g.fillRect(x, 10, 180, 126);
            g.setColor(white);

            g.setFont(new Font("Arial", Font.BOLD, 14));
            g.drawString("PLAYER " + (p + 1), x + 10, 30);

            g.drawString("Speed: " + (int)(speed[p] * 20), x + 10, 50);


            g.drawString("Distance: " + (int)distance[p] + "/" + raceLength, x + 10, 70);
            g.drawString("Hits: " + traffic.getHits(p), x + 10, 90);

            if (boostTime[p] > 0) {
                g.drawString("BOOSTING", x + 10, 110);


            } else if (cooldown[p] > 0) {
                g.drawString("Cooling: " + cooldown[p], x + 10, 110);


            } else {
                g.drawString("Boosts: " + boostsLeft[p], x + 10, 110);

            }

            g.drawString("Round wins: " + roundWins[p], x + 10, 129);
        }

    }
    private void drawStart(Graphics g) {

        g.setColor(darkGray);

        g.fillRect(130, 160, 540, 300);
        g.setColor(white);

        g.setFont(new Font("Arial", Font.BOLD, 40));
        g.drawString("APEX RACER", 260, 220);
        g.setFont(new Font("Arial", Font.PLAIN, 19));

        g.drawString("Win two rounds to win the match.", 260, 265);
        g.drawString("Player 1: arrow keys and M to boost", 245, 304);
        g.drawString("Player 2: WASD and Space to boost", 245, 332);
        g.drawString("Collect B pads to refill boost.", 245, 368);


        g.drawString("Enter to start     9 to skip a round", 250, 425);
    }
    private void drawResults(Graphics g) {


        g.setColor(darkGray);
        g.fillRect(130, 160, 540, 300);

        g.setColor(white);


        g.setFont(new Font("Arial", Font.BOLD, 30));
        if (winner == -1) {


            g.drawString("ROUND " + round + " TIED", 253, 222);
        } else if (matchWon()) {
            g.drawString("PLAYER " + (winner + 1) + " WINS THE MATCH", 161, 222);

        } else {

            g.drawString("PLAYER " + (winner + 1) + " WINS ROUND " + round, 186, 222);


        }
        g.setFont(new Font("Arial", Font.PLAIN, 20));
        g.drawString("Time: " + frames / 60 + " seconds", 300, 274);

        g.drawString("P1: " + (int)distance[0] + " m, " + traffic.getHits(0) + " hits", 270, 311);
        g.drawString("P2: " + (int)distance[1] + " m, " + traffic.getHits(1) + " hits", 270, 343);


        if (matchWon() || (round == 3 && winner != -1)) {

            g.drawString("Press Enter for a new match", 272, 410);
        } else if (winner == -1) {

            g.drawString("Press Enter to replay this round", 255, 410);

        } else {


            g.drawString("Press Enter for round " + (round + 1), 281, 410);
        }
    }

    public void update() {

        if (raceState != 1) {


            return;
        }
        frames++;


        changeSpeed(0, accelerating[0], braking[0]);
        changeSpeed(1, accelerating[1], braking[1]);
        steerCar(0, steeringLeft[0], steeringRight[0]);
        steerCar(1, steeringLeft[1], steeringRight[1]);


        showLead();
        moveTraffic();


        if (round < 3) {
            updateBoostPad();


        }

        updateDistance();


    }
    private void showLead() {
        //limit the lead to 70 pixels

        int leadPixels = (int)((distance[0] - distance[1]) * 0.3);

        if (leadPixels > 70) {

            leadPixels = 70;


        }
        if (leadPixels < -70) {


            leadPixels = -70;

        }


        slideY(0, 400 - leadPixels);
        slideY(1, 400 + leadPixels);
    }


    private void slideY(int player, int targetY) {


        Car car = cars[player];
        int x = car.getX();


        int y = car.getY();

        int direction = 0;


        if (targetY < y) {

            direction = -1;


        } else if (targetY > y) {
            direction = 1;
        }


        //stay behind traffic as the lead changes


        if (direction > 0 && traffic.isPlayerBlocked(car)) {


            return;
        }
        //check one pixel at a time

        for (int pixels = 0; pixels < car.getSpeed() && y != targetY; pixels++) {
            int nextY = y + direction;
            if (!canMoveCar(player, x, nextY, false)) {
                break;

            }


            y = nextY;
        }

        car.setPosition(x, y);

    }


    private void moveTraffic() {


        double roadSpeed = (speed[0] + speed[1]) / 2;

        double scrollStep = roadSpeed * 0.4;
        roadOffset += scrollStep;
        sceneryOffset += scrollStep;

        //loop the lane markings and scenery


        if (roadOffset >= 60) {
            roadOffset -= 60;
        }

        if (sceneryOffset >= sceneryLength) {
            sceneryOffset -= sceneryLength;

        }
        traffic.update(roadSpeed, cars);
        for (int p = 0; p < cars.length; p++) {


            int hits = traffic.getHits(p);

            if (hits > lastHits[p]) {


                speed[p] *= 0.5;

                lastHits[p] = hits;
            }


            if (traffic.isPlayerBlocked(cars[p])) {


                speed[p] = Math.min(speed[p], stuckSpeed);

            }


        }


        for (int p = 0; p < cars.length; p++) {

            int otherP = 1 - p;

            Car car = cars[p];


            Car other = cars[otherP];

            if (car.getY() == other.getY() + other.getHeight() && wouldOverlap(car, other, car.getX(), car.getY() - 1)) {

                speed[p] = Math.min(speed[p], speed[otherP]);


            }

        }


    }
    private void updateBoostPad() {
        padY += 3; //slower than the traffic cars
        int padX = 216 + padLane * 80;

        for (int p = 0; p < cars.length; p++) {

            Car car = cars[p];
            boolean crossesPadX = car.getX() < padX + 48 && car.getX() + car.getWidth() > padX;


            boolean crossesPadY = car.getY() < padY + 36 && car.getY() + car.getHeight() > padY;

            if (crossesPadX && crossesPadY) {
                if (boostsLeft[p] < 2) {


                    boostsLeft[p]++;


                }

                resetPad();
                break;
            }

        }
        if (padY > 600) {


            resetPad();


        }


    }
    private void resetPad() {

        padY = -200;

        padLane = (int)(Math.random() * 5);


    }
    //check who reached the finish


    private void updateDistance() {

        for (int p = 0; p < cars.length; p++) {

            distance[p] += speed[p] * 0.09;

        }
        if (distance[0] >= raceLength || distance[1] >= raceLength) {


            if (distance[0] > distance[1]) {


                winner = 0;
            } else if (distance[1] > distance[0]) {
                winner = 1;


            }

            if (winner != -1) {

                roundWins[winner]++;


            }

            raceState = 2;
        }
    }


    private void changeSpeed(int player, boolean accelerate, boolean brake) {

        if (accelerate) {

            speed[player] += 0.15;

        } else if (brake) {
            speed[player] -= 0.3;
        } else {
            speed[player] -= 0.03;
        }
        if (boostTime[player] > 0) {
            boostTime[player]--;
            //start cooldown when boost ends


            if (boostTime[player] == 0) {

                cooldown[player] = 100;


            }


        } else if (cooldown[player] > 0) {
            cooldown[player]--;
        }
        int maxSpeed = 25;

        if (boostTime[player] > 0) {

            maxSpeed = 30;


        }


        if (speed[player] > maxSpeed) {

            speed[player] = maxSpeed;
        }
        if (speed[player] < 0) {

            speed[player] = 0;
        }

    }

    private void steerCar(int player, boolean goLeft, boolean goRight) {

        Car car = cars[player];
        if (goLeft) {


            int x = car.getX() - car.getSpeed();


            if (canMoveCar(player, x, car.getY(), true)) {

                car.moveLeft();
            }

        }

        if (goRight) {

            int x = car.getX() + car.getSpeed();

            if (canMoveCar(player, x, car.getY(), true)) {

                car.moveRight();


            }
        }


    }
    private boolean canMoveCar(int player, int x, int y, boolean countHit) {


        Car car = cars[player];


        Car other = cars[1 - player];

        //only traffic adds to the hit count
        if (wouldOverlap(car, other, x, y)) {


            return false;
        }

        return traffic.canMoveTo(cars, player, x, y, countHit);


    }


    private boolean wouldOverlap(Car car, Car other, int x, int y) {

        boolean overlapsX = x < other.getX() + other.getWidth() && x + car.getWidth() > other.getX();
        boolean overlapsY = y < other.getY() + other.getHeight() && y + car.getHeight() > other.getY();


        return overlapsX && overlapsY;
    }

    public void useBoost(int player) {

        if (raceState == 1 && boostsLeft[player] > 0 && boostTime[player] == 0 && cooldown[player] == 0) {


            boostsLeft[player]--;
            boostTime[player] = 120;

            speed[player] += 5;


        }


    }
    private boolean matchWon() {
        return roundWins[0] == 2 || roundWins[1] == 2;

    }
    private void resetMatch() {
        round = 1;
        roundWins[0] = 0;

        roundWins[1] = 0;
        resetRound();
    }
    public void startGame() {


        if (raceState == 2) {
            if (matchWon() || (round == 3 && winner != -1)) {


                resetMatch();
            } else {

                if (winner != -1) {


                    round++;

                }
                resetRound();

            }


        }

        raceState = 1;

    }

    public void skipRound() {

        if (round == 3 || matchWon()) {


            resetMatch();


        } else {


            round++;

            resetRound();


        }
        raceState = 1;
    }


    public void setAccelerating(int player, boolean held) {


        accelerating[player] = held && raceState == 1;

    }

    public void setBraking(int player, boolean held) {
        braking[player] = held && raceState == 1;
    }
    public void setSteeringLeft(int player, boolean held) {
        steeringLeft[player] = held && raceState == 1;


    }

    public void setSteeringRight(int player, boolean held) {

        steeringRight[player] = held && raceState == 1;


    }

}
