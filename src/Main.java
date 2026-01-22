import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.Timer;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Mini Mario - Java");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setResizable(false);
            frame.add(new GamePanel());
            frame.pack();
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }

    private static final class GamePanel extends JPanel implements KeyListener {
        private static final int WIDTH = 800;
        private static final int HEIGHT = 450;
        private static final int GROUND_Y = 360;

        private static final int PLAYER_W = 32;
        private static final int PLAYER_H = 40;
        private static final int PLAYER_X = 120;

        private static final int OBSTACLE_W = 36;
        private static final int OBSTACLE_H = 40;

        private static final double GRAVITY = 0.9;
        private static final double JUMP_VELOCITY = -14.0;

        private int playerY = GROUND_Y - PLAYER_H;
        private double playerVy = 0;
        private boolean onGround = true;

        private int obstacleX = WIDTH + 200;
        private int obstacleSpeed = 6;

        private int score = 0;
        private boolean gameOver = false;

        private final Timer timer;

        GamePanel() {
            setPreferredSize(new Dimension(WIDTH, HEIGHT));
            setBackground(new Color(140, 210, 255));
            setFocusable(true);
            addKeyListener(this);
            timer = new Timer(16, e -> {
                updateGame();
                repaint();
            });
            timer.start();
        }

        private void updateGame() {
            if (gameOver) {
                return;
            }

            playerVy += GRAVITY;
            playerY += (int) playerVy;

            if (playerY >= GROUND_Y - PLAYER_H) {
                playerY = GROUND_Y - PLAYER_H;
                playerVy = 0;
                onGround = true;
            } else {
                onGround = false;
            }

            obstacleX -= obstacleSpeed;
            if (obstacleX + OBSTACLE_W < 0) {
                obstacleX = WIDTH + 200;
                score += 1;
                if (score % 5 == 0) {
                    obstacleSpeed += 1;
                }
            }

            if (checkCollision()) {
                gameOver = true;
            }
        }

        private boolean checkCollision() {
            int playerLeft = PLAYER_X;
            int playerRight = PLAYER_X + PLAYER_W;
            int playerTop = playerY;
            int playerBottom = playerY + PLAYER_H;

            int obstacleLeft = obstacleX;
            int obstacleRight = obstacleX + OBSTACLE_W;
            int obstacleTop = GROUND_Y - OBSTACLE_H;
            int obstacleBottom = GROUND_Y;

            return playerRight > obstacleLeft
                    && playerLeft < obstacleRight
                    && playerBottom > obstacleTop
                    && playerTop < obstacleBottom;
        }

        private void resetGame() {
            playerY = GROUND_Y - PLAYER_H;
            playerVy = 0;
            onGround = true;
            obstacleX = WIDTH + 200;
            obstacleSpeed = 6;
            score = 0;
            gameOver = false;
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            g2.setColor(new Color(90, 200, 90));
            g2.fillRect(0, GROUND_Y, WIDTH, HEIGHT - GROUND_Y);

            g2.setColor(new Color(230, 50, 50));
            g2.fillRoundRect(PLAYER_X, playerY, PLAYER_W, PLAYER_H, 8, 8);

            g2.setColor(new Color(100, 70, 40));
            g2.fillRect(obstacleX, GROUND_Y - OBSTACLE_H, OBSTACLE_W, OBSTACLE_H);

            g2.setColor(Color.BLACK);
            g2.setFont(new Font("Arial", Font.BOLD, 18));
            g2.drawString("Score: " + score, 14, 24);

            if (gameOver) {
                g2.setFont(new Font("Arial", Font.BOLD, 28));
                g2.drawString("Game Over", 320, 170);
                g2.setFont(new Font("Arial", Font.PLAIN, 18));
                g2.drawString("Press R to restart", 305, 200);
            }
        }

        @Override
        public void keyPressed(KeyEvent e) {
            int key = e.getKeyCode();
            if (key == KeyEvent.VK_SPACE || key == KeyEvent.VK_UP) {
                if (onGround && !gameOver) {
                    playerVy = JUMP_VELOCITY;
                    onGround = false;
                }
            } else if (key == KeyEvent.VK_R) {
                resetGame();
            }
        }

        @Override
        public void keyReleased(KeyEvent e) {
        }

        @Override
        public void keyTyped(KeyEvent e) {
        }
    }
}
