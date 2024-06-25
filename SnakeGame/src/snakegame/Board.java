package snakegame;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class Board extends JPanel implements ActionListener {

    private Image head;
    private Image body;
    private Image apple;
    
    private final int DOT_SIZE = 50; 
    private final int BOARD_WIDTH = 800;
    private final int BOARD_HEIGHT = 600;
    private final int ALL_DOTS = (BOARD_WIDTH * BOARD_HEIGHT) / (DOT_SIZE * DOT_SIZE);
    private final int RANDOM_POSITION_X = BOARD_WIDTH / DOT_SIZE;
    private final int RANDOM_POSITION_Y = BOARD_HEIGHT / DOT_SIZE;
    
    private int appleX;
    private int appleY;
    
    private final int x[] = new int[ALL_DOTS];
    private final int y[] = new int[ALL_DOTS];
    
    private boolean leftDirection = false;
    private boolean rightDirection = true;
    private boolean upDirection = false;
    private boolean downDirection = false;
    
    private boolean inGame = true;
    
    private int dots;
    private int countScore = 0;
    
    private Timer timer;
    
    private JButton restartButton;
    private JButton exitButton;

    Board() {
        addKeyListener(new TAdapter());
        setBackground(new java.awt.Color(71, 84, 31));
        setPreferredSize(new Dimension(800, 600));
        setFocusable(true);
        
        loadImages();
        initializeGame();
        
        setupButtons();
    }
    
    public void loadImages() {
        ImageIcon i1 = new ImageIcon(ClassLoader.getSystemResource("snakegame/Icons/head.png"));
        head = i1.getImage();
        
        ImageIcon i2 = new ImageIcon(ClassLoader.getSystemResource("snakegame/Icons/body.png"));
        body = i2.getImage();
        
        ImageIcon i3 = new ImageIcon(ClassLoader.getSystemResource("snakegame/Icons/apple.png"));
        apple = i3.getImage();
    }
    
    public void initializeGame() {
        dots = 3;
        for (int i = 0; i < dots; i++) {
            y[i] = 50;
            x[i] = 50 - i * DOT_SIZE;
        }
        locateApple();
        timer = new Timer(200, this);
        timer.start();
    }
    
    public void locateApple() {
        int r = (int)(Math.random() * RANDOM_POSITION_X);
        appleX = r * DOT_SIZE;
        
        r = (int)(Math.random() * RANDOM_POSITION_Y);
        appleY = r * DOT_SIZE;
    }

    @Override
    public void paintComponent(Graphics g) {
        super.paintComponent(g);
        draw(g);
    }
    
    public void draw(Graphics g) {
        if (inGame) {
            g.drawImage(apple, appleX, appleY, this);

            for (int i = 0; i < dots; i++) {
                if (i == 0) {
                    g.drawImage(head, x[i], y[i], this); // Draw snake head
                } else {
                    g.drawImage(body, x[i], y[i], this); // Draw snake body
                }
            }

            String msg = "Score: " + countScore;
            Font font = new Font("SAN_SERIF", Font.BOLD, 20);
            FontMetrics metrics = getFontMetrics(font);

            g.setColor(Color.YELLOW);
            g.setFont(font);
            g.drawString(msg, (300 - metrics.stringWidth(msg)) / 12, g.getFont().getSize());

        } else {
            gameOver(g); 
        }
    }
    
    public void gameOver(Graphics g) {
        String gameOverMsg = "Game Over!";
        String scoreMsg = "Your Score: " + countScore;
        Font font = new Font("SAN_SERIF", Font.BOLD, 50);
        
        g.setColor(Color.YELLOW);
        g.setFont(font);
        g.drawString(gameOverMsg, (BOARD_WIDTH/2) - 150, (BOARD_HEIGHT/2) - 50);
        g.drawString(scoreMsg, (BOARD_WIDTH/2) - 200, (BOARD_HEIGHT/2) + 20);
        
        restartButton.setVisible(true);
        exitButton.setVisible(true);
    }
    
    public void move() {
        for (int i = dots; i > 0; i--) {
            x[i] = x[i - 1];
            y[i] = y[i - 1];
        }
        
        if (leftDirection) {
            x[0] = x[0] - DOT_SIZE;
        }
        
        if (rightDirection) {
            x[0] = x[0] + DOT_SIZE;
        }
        
        if (upDirection) {
            y[0] = y[0] - DOT_SIZE;
        }
        
        if (downDirection) {
            y[0] = y[0] + DOT_SIZE;
        }
    }
    
    public void checkApple() {
        if ((x[0] == appleX) && (y[0] == appleY)) {
            dots++;
            countScore += 10;
            locateApple();
        }
    }
    
    public void checkCollision() {
        for (int i = dots; i > 0; i--) {
            if ((i >= 4) && (x[0] == x[i]) && (y[0] == y[i])) {
                inGame = false;
            }
        }
        
        if (x[0] >= BOARD_WIDTH) {
            inGame = false;
        }
        
        if (y[0] >= BOARD_HEIGHT) {
            inGame = false;
        }
        
        if (x[0] < 0) {
            inGame = false;
        }
        
        if (y[0] < 0) {
            inGame = false;
        }
        
        if (!inGame) {
            timer.stop();
        }
    }
    
    @Override
    public void actionPerformed(ActionEvent e) {
        if (inGame) {
            checkApple();
            checkCollision();
            move();
        }
        
        repaint();
    }
    
    public class TAdapter extends KeyAdapter {
        @Override
        public void keyPressed(KeyEvent e) {
            int key = e.getKeyCode();
            
            if (key == KeyEvent.VK_LEFT && (!rightDirection)) {
                leftDirection = true;
                upDirection = false;
                downDirection = false;
            }
            
            if (key == KeyEvent.VK_RIGHT && (!leftDirection)) {
                rightDirection = true;
                upDirection = false;
                downDirection = false;
            }
            
            if (key == KeyEvent.VK_UP && (!downDirection)) {
                upDirection = true;
                rightDirection = false;
                leftDirection = false;
            }
            
            if (key == KeyEvent.VK_DOWN && (!upDirection)) {
                downDirection = true;
                rightDirection = false;
                leftDirection = false;
            }
        }
    }
    
    private void setupButtons() {
        restartButton = new JButton("Restart");
        exitButton = new JButton("Exit");
        
        restartButton.setFocusable(false);
        exitButton.setFocusable(false);
        
        restartButton.setBounds((BOARD_WIDTH / 2) - 200, (BOARD_HEIGHT / 2) + 100, 150, 50);
        exitButton.setBounds((BOARD_WIDTH / 2) + 20, (BOARD_HEIGHT / 2) + 100, 150, 50);

        restartButton.setFont(new Font("Poppins", Font.BOLD, 30));
        exitButton.setFont(new Font("Poppins", Font.BOLD, 30));

        restartButton.setBackground(Color.GREEN);
        restartButton.setForeground(Color.BLACK);

        exitButton.setBackground(Color.RED);
        exitButton.setForeground(Color.WHITE);
        
        restartButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                restartGame();
            }
        });
        
        exitButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                System.exit(0);
            }
        });
        
        setLayout(null);
        add(restartButton);
        add(exitButton);
        repaint();
        
        restartButton.setVisible(false);
        exitButton.setVisible(false);
    }
    
    private void restartGame() {
        inGame = true;
        dots = 3;
        countScore = 0;
        
        for (int i = 0; i < dots; i++) {
            y[i] = 50;
            x[i] = 50 - i * DOT_SIZE;
        }
        
        locateApple();
        
        leftDirection = false;
        rightDirection = true;
        upDirection = false;
        downDirection = false;
        
        timer.start();
        
        restartButton.setVisible(false);
        exitButton.setVisible(false);
    }
}
