import java.awt.Color;
import java.awt.Graphics;

// One car that drives down the road.
public class OpponentCar {
    private Car car;
    private int y;
    private int lane;
    private int speed;
    private Color color;
    private int behavior;
    private boolean changedLane;

    public OpponentCar(int lane, int y, int speed, Color color, int behavior) {
        this.lane = lane;
        this.y = y;
        this.speed = speed;
        this.color = color;
        this.behavior = behavior;
        car = new Car(216 + lane * 80, y, color);
    }



    public void move(double roadSpeed, Car[] players) {
        // Faster opponents take longer to pass.
        int amount = (int)(roadSpeed * 0.5) + 3 - speed / 4;
        if (amount < 1) amount = 1;
        int nextY = y + amount;

        // Some cars change lanes once as they approach the players.
        if (behavior == 1 && !changedLane && nextY > 150) {
            lane = (lane + 1) % 5;
            changedLane = true;
        }


        if (nextY > 650) {
            nextY = -200 - (int)(Math.random() * 300);
            lane = (int)(Math.random() * 5);
            changedLane = false;
        }
        int x = 216 + lane * 80;
        for (Car player : players) {
            int bumperY = player.getY() - car.getHeight();
            if (x < player.getX() + player.getWidth() && x + car.getWidth() > player.getX() &&
                    y <= bumperY && nextY > bumperY) {
                nextY = bumperY;
            }
        }
        y = nextY;
        car.setPosition(x, y);
    }

    public boolean blocksForward(Car player) {
        return y + car.getHeight() == player.getY() &&
               overlaps(player.getX(), player.getY() - 1, player.getWidth(), 1);
    }

    public void draw(Graphics g) {
        car.draw(g);
    }

    public boolean overlaps(int x, int y, int width, int height) {
        return x < car.getX() + car.getWidth() &&
               x + width > car.getX() &&
               y < car.getY() + car.getHeight() &&
               y + height > car.getY();
    }
}
