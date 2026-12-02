import java.awt.Color;
import java.awt.Graphics;

public class Traffic {
    // The classwork uses arrays of objects in the same way.
    private OpponentCar[] opponents;
    private boolean[] touchingP1;
    private boolean[] touchingP2;
    private int[] playerCollisions;

    public Traffic() {
        opponents = new OpponentCar[6];
        touchingP1 = new boolean[6];
        touchingP2 = new boolean[6];
        playerCollisions = new int[2];

        opponents[0] = new OpponentCar(0, -100, 6, new Color(255, 255, 0), 0);
        opponents[1] = new OpponentCar(2, -280, 8, new Color(0, 255, 0), 1);
        opponents[2] = new OpponentCar(4, -460, 5, new Color(255, 200, 0), 0);

        opponents[3] = new OpponentCar(1, -640, 9, new Color(0, 255, 255), 1);
        opponents[4] = new OpponentCar(3, -820, 7, new Color(255, 255, 255), 0);
        opponents[5] = new OpponentCar(0, -1000, 10, new Color(255, 0, 255), 1);
    }

    public void draw(Graphics g) {
        for (int i = 0; i < opponents.length; i++) {
            opponents[i].draw(g);
        }
    }



    public void update(double roadSpeed, Car[] players) {
        for (int opponentIndex = 0; opponentIndex < opponents.length; opponentIndex++) {
            opponents[opponentIndex].move(roadSpeed, players);

            for (int playerNumber = 0; playerNumber < players.length; playerNumber++) {
                checkContact(opponentIndex, players[playerNumber], playerNumber);
            }
        }
    }

    private void checkContact(int opponentIndex, Car player, int playerNumber) {
        OpponentCar opponent = opponents[opponentIndex];
        boolean[] touching = touchingP1;
        if (playerNumber == 1) {
            touching = touchingP2;
        }

        int x = player.getX();
        int y = player.getY();
        int width = player.getWidth();
        int height = player.getHeight();

        if (opponent.blocksForward(player)) {
            if (!touching[opponentIndex]) {
                playerCollisions[playerNumber]++;
            }
            touching[opponentIndex] = true;
        } else if (!opponent.overlaps(x - 8, y - 8, width + 16, height + 16)) {
            // Leave a little space before another hit can count.
            touching[opponentIndex] = false;
        }
    }

    public boolean canMoveTo(Car[] players, int playerNumber, int newX, int newY) {
        Car player = players[playerNumber];
        boolean[] touching = touchingP1;
        if (playerNumber == 1) touching = touchingP2;


        for (int i = 0; i < opponents.length; i++) {
            if (opponents[i].overlaps(newX, newY,
                    player.getWidth(), player.getHeight())) {
                if (!touching[i]) {
                    playerCollisions[playerNumber]++;
                    touching[i] = true;
                }
                return false;
            }
        }
        return true;
    }

    public boolean blocksForward(Car player) {
        for (OpponentCar opponent : opponents) {
            if (opponent.blocksForward(player)) {
                return true;
            }
        }
        return false;
    }

    public int getPlayerCollisions(int playerNumber) {
        return playerCollisions[playerNumber];
    }
}
