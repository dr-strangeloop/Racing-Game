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

        opponents[0] = new OpponentCar(0, -100, 6, Color.YELLOW, 0);
        opponents[1] = new OpponentCar(2, -280, 8, Color.GREEN, 1);
        opponents[2] = new OpponentCar(4, -460, 5, Color.ORANGE, 0);
        opponents[3] = new OpponentCar(1, -640, 9, Color.CYAN, 1);
        opponents[4] = new OpponentCar(3, -820, 7, Color.WHITE, 0);
        opponents[5] = new OpponentCar(0, -1000, 10, Color.MAGENTA, 1);
    }

    public void draw(Graphics g) {
        for (int i = 0; i < opponents.length; i++) {
            opponents[i].draw(g);
        }
    }

    public void update(double roadSpeed, Car[] players) {
        for (int i = 0; i < opponents.length; i++) {
            opponents[i].move(roadSpeed);
            for (int p = 0; p < players.length; p++) {
                Car player = players[p];
                boolean[] touching = touchingP1;
                if (p == 1) touching = touchingP2;
                boolean hit = opponents[i].overlaps(player.getX(), player.getY(),
                        player.getWidth(), player.getHeight());
                if (hit && !touching[i]) {
                    playerCollisions[p]++;
                }
                if (hit) {
                    touching[i] = true;
                }
                else if (!opponents[i].overlaps(player.getX() - 8,
                        player.getY() - 8, player.getWidth() + 16,
                        player.getHeight() + 16)) {
                    touching[i] = false;
                }
            }
        }
    }

    // Stop a player from steering through another car.
    public boolean canMoveTo(Car player, Car[] players, int newX) {
        int playerNumber = 0;
        if (player == players[1]) playerNumber = 1;
        boolean[] touching = touchingP1;
        if (playerNumber == 1) touching = touchingP2;

        for (int i = 0; i < opponents.length; i++) {
            if (opponents[i].overlaps(newX, player.getY(),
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

    public int getPlayerCollisions(int playerNumber) {
        return playerCollisions[playerNumber];
    }
}
