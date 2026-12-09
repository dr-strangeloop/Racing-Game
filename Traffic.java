import java.awt.Graphics;
import java.awt.image.BufferedImage;

public class Traffic {


    private OpponentCar[] cars;

    //save bumps for each player
    private boolean[] p1Bumps;

    private boolean[] p2Bumps;
    private int[] hits;
    public Traffic(int round, BufferedImage[] trafficImages) {

        int carCount = 4;
        int gap = 230;
        if (round == 2) {

            carCount = 7;
            gap = 155;

        } else if (round == 3) {


            carCount = 12;


            gap = 95;


        }

        cars = new OpponentCar[carCount];


        p1Bumps = new boolean[carCount];


        p2Bumps = new boolean[carCount];
        hits = new int[2];


        //stagger traffic across the five lanes


        for (int i = 0; i < cars.length; i++) {
            int lane = (i * 2) % 5;
            int y = -100 - i * gap;
            int speed = 5 + i % 6;


            int laneChangeType = 0;


            if (round == 2) {

                laneChangeType = i % 2;


            } else if (round == 3) {

                laneChangeType = 1;
            }


            cars[i] = new OpponentCar(lane, y, speed, laneChangeType, trafficImages);


        }

    }


    public void draw(Graphics graphics) {
        for (int i = 0; i < cars.length; i++) {
            cars[i].draw(graphics);
        }

    }
    public void update(double roadSpeed, Car[] players) {


        //move each car once per frame

        boolean[] moved = new boolean[cars.length];
        //move the lowest car first

        for (int count = 0; count < cars.length; count++) {

            int next = -1;


            for (int i = 0; i < cars.length; i++) {

                if (!moved[i] && (next == -1 || cars[i].getY() > cars[next].getY())) {


                    next = i;

                }

            }
            cars[next].move(roadSpeed, players, cars);


            moved[next] = true;


        }
        for (int i = 0; i < cars.length; i++) {

            for (int playerNumber = 0; playerNumber < players.length; playerNumber++) {


                checkBumper(i, players[playerNumber], playerNumber);
            }

        }
    }


    //count a new bumper hit


    private void checkBumper(int carIndex, Car player, int playerNumber) {

        OpponentCar opponent = cars[carIndex];

        boolean[] bumps = p1Bumps;

        if (playerNumber == 1) {

            bumps = p2Bumps;


        }


        int x = player.getX();
        int y = player.getY();
        int width = player.getWidth();


        int height = player.getHeight();


        if (opponent.isRightInFrontOf(player)) {

            if (!bumps[carIndex]) {
                hits[playerNumber]++;

            }


            bumps[carIndex] = true;
        } else if (!opponent.overlaps(x - 8, y - 8, width + 16, height + 16)) {


            //count another bump only after the cars are 8 pixels apart

            bumps[carIndex] = false;


        }

    }


    public boolean canMoveTo(Car[] players, int playerNumber, int newX, int newY,


            boolean countHit) {


        Car player = players[playerNumber];
        boolean[] bumps = p1Bumps;

        if (playerNumber == 1) {

            bumps = p2Bumps;
        }
        for (int i = 0; i < cars.length; i++) {


            if (cars[i].overlaps(newX, newY,
                    player.getWidth(), player.getHeight())) {


                //count bumps from steering


                if (countHit && !bumps[i]) {


                    hits[playerNumber]++;
                    bumps[i] = true;

                }


                return false;

            }


        }

        return true;

    }
    //look for a car against the front bumper

    public boolean isPlayerBlocked(Car player) {

        for (OpponentCar opponent : cars) {


            if (opponent.isRightInFrontOf(player)) {


                return true;
            }
        }

        return false;
    }


    public int getHits(int playerNumber) {


        return hits[playerNumber];


    }


}
