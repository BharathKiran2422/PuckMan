import java.awt.*;
import java.awt.event.*;
import java.util.HashSet;
import java.util.Random;
import javax.swing.*;

public class PuckMan extends JPanel implements ActionListener, KeyListener {
    class Block {
        int x, y;
        int width, height;
        Image image;

        int startx, starty;
        char direction = 'U'; // U D L R
        int velocityX = 0;
        int velocityY = 0;

        Block(Image image, int x, int y, int width, int height) {
            this.image = image;
            this.x = x;
            this.y = y;
            this.width = width;
            this.height = height;
            this.startx = x;
            this.starty = y;
        }

        void updateDirection(char direction) {
            char prevDirection = this.direction;
            this.direction = direction;
            updateVelocity();
            this.x += this.velocityX;
            this.y += this.velocityY;
            for (Block wall : walls) {
                if (collision(this, wall)) {
                    this.x -= this.velocityX;
                    this.y -= this.velocityY;
                    this.direction = prevDirection;
                    updateVelocity();
                }
            }
        }

        void updateVelocity() {
            if (this.direction == 'U') {
                this.velocityX = 0;
                this.velocityY = -tileSize/4;
            } else if (this.direction == 'D') {
                this.velocityX = 0;
                this.velocityY = tileSize/4;
            } else if (this.direction == 'L') {
                this.velocityX = -tileSize/4;
                this.velocityY = 0;
            } else if (this.direction == 'R') {
                this.velocityX = tileSize/4;
                this.velocityY = 0;
            }
        }

        void reset() {
            this.x = this.startx;
            this.y = this.starty;
        }
    }
    private int rowCount = 21;
    private int columnCount = 19;
    private int tileSize = 32;
    private int boardWidth = columnCount * tileSize;
    private int boardHeight = rowCount * tileSize;

    private Image wallImage;
    private Image blueGhostImage;
    private Image orangeGhostImage;
    private Image pinkGhostImage;
    private Image redGhostImage;
    
    private Image puckmanUpImage;
    private Image puckmanDownImage;
    private Image puckmanLeftImage;
    private Image puckmanRightImage;

    //X = wall, O = skip, P = pac man, ' ' = food
    //Ghosts: b = blue, o = orange, p = pink, r = red
    private String[] tileMap = {
        "XXXXXXXXXXXXXXXXXXX",
        "X        X        X",
        "X XX XXX X XXX XX X",
        "X                 X",
        "X XX X XXXXX X XX X",
        "X    X       X    X",
        "XXXX XXXX XXXX XXXX",
        "OOOX X       X XOOO",
        "XXXX X XXrXX X XXXX",
        "O       bpo       O",
        "XXXX X XXXXX X XXXX",
        "OOOX X       X XOOO",
        "XXXX X XXXXX X XXXX",
        "X        X        X",
        "X XX XXX X XXX XX X",
        "X  X     P     X  X",
        "XX X X XXXXX X X XX",
        "X    X   X   X    X",
        "X XXXXXX X XXXXXX X",
        "X                 X",
        "XXXXXXXXXXXXXXXXXXX" 
    };

    HashSet<Block> walls;
    HashSet<Block> foods;
    HashSet<Block> ghosts;
    Block puckman;

    Timer gameLoop;
    char[] directions = {'U', 'D', 'L', 'R'}; //up, down, left, right
    Random random = new Random();
    int score = 0;
    int lives = 3;
    boolean gameOver = false;

    PuckMan() {
        setPreferredSize(new Dimension(boardWidth, boardHeight));
        setBackground(Color.BLACK);
        addKeyListener(this);
        setFocusable(true);

        //load images
        wallImage = new ImageIcon(getClass().getResource("/public/wall.png")).getImage();
        blueGhostImage = new ImageIcon(getClass().getResource("/public/blueGhost.png")).getImage();
        orangeGhostImage = new ImageIcon(getClass().getResource("/public/orangeGhost.png")).getImage();
        pinkGhostImage = new ImageIcon(getClass().getResource("/public/pinkGhost.png")).getImage();
        redGhostImage = new ImageIcon(getClass().getResource("/public/redGhost.png")).getImage();

        puckmanUpImage = new ImageIcon(getClass().getResource("/public/puckmanUp.png")).getImage();
        puckmanDownImage = new ImageIcon(getClass().getResource("/public/puckmanDown.png")).getImage();
        puckmanLeftImage = new ImageIcon(getClass().getResource("/public/puckmanLeft.png")).getImage();
        puckmanRightImage = new ImageIcon(getClass().getResource("/public/puckmanRight.png")).getImage();

        
        loadMap();
        for (Block ghost : ghosts) {
            char newDirection = directions[random.nextInt(4)];
            ghost.updateDirection(newDirection);
        }    
        //how long it take to start timer, milliseconds gone between frames
        gameLoop = new Timer(50, this); //20fps (1000/50 = 20)
        gameLoop.start();
        System.out.println("Walls: " + walls.size());
        System.out.println("Foods: " + foods.size());
        System.out.println("Ghosts: " + ghosts.size());
        System.out.println("PuckMan Lives: " + lives);
    }

    public void loadMap() {
        walls = new HashSet<Block>();
        foods = new HashSet<Block>();
        ghosts = new HashSet<Block>();

        for (int r = 0; r < rowCount; r++) {
            for (int c = 0; c < columnCount; c++) {
                String row = tileMap[r];
                char tileMapChar = row.charAt(c);
                
                int x = c * tileSize;
                int y = r * tileSize;

                if( tileMapChar == 'X' ) { //block wall
                    Block wall = new Block(wallImage, x, y, tileSize, tileSize);
                    walls.add(wall);
                } else if( tileMapChar == 'b' ) { //blue ghost
                    Block ghost = new Block(blueGhostImage, x, y, tileSize, tileSize);
                    ghosts.add(ghost);
                } else if( tileMapChar == 'o' ) { //orange ghost
                    Block ghost = new Block(orangeGhostImage, x, y, tileSize, tileSize);
                    ghosts.add(ghost);
                } else if( tileMapChar == 'p' ) { //pink ghost
                    Block ghost = new Block(pinkGhostImage, x, y, tileSize, tileSize);
                    ghosts.add(ghost);
                } else if( tileMapChar == 'r' ) { //red ghost
                    Block ghost = new Block(redGhostImage, x, y, tileSize, tileSize);
                    ghosts.add(ghost);
                } else if( tileMapChar == 'P' ) { //puckman
                    puckman = new Block(puckmanRightImage, x, y, tileSize, tileSize);
                } else if( tileMapChar == ' ' ) { //food
                    Block food = new Block(null, x + 14 , y + 14 , 4 , 4 );
                    foods.add(food);
                }
            }
        }
    }

    
    public void paintComponent(Graphics g) {
        super.paintComponent(g);
        draw(g);
    }

    public void draw(Graphics g) {
        g.drawImage(puckman.image, puckman.x, puckman.y, puckman.width, puckman.height,null);

        for (Block ghost : ghosts) {
            g.drawImage(ghost.image, ghost.x, ghost.y, ghost.width, ghost.height,null);
        }

        for (Block wall : walls) {
            g.drawImage(wall.image, wall.x, wall.y, wall.width, wall.height,null);
        }

        g.setColor(Color.WHITE);
        for (Block food : foods) {
            g.fillRect(food.x, food.y, food.width, food.height);
        }

        //score
        g.setFont(new Font("Arial", Font.PLAIN, 18));
        if (gameOver) {
            g.drawString("Game Over! " + String.valueOf(score), tileSize/2, tileSize/2);
        } else {
            g.drawString("x" + String.valueOf(lives) + "  Score: " + String.valueOf(score), tileSize/2, tileSize/2);
        }
    }

    public void move() {
        puckman.x += puckman.velocityX;
        puckman.y += puckman.velocityY;

        //check wall collision
        for (Block wall : walls) {
            if (collision(puckman, wall)) {
                //move back
                puckman.x -= puckman.velocityX;
                puckman.y -= puckman.velocityY;
                break;
            }
        }

        //check ghost collision
        for (Block ghost : ghosts) {
            if (collision(ghost, puckman)) {
                lives -= 1;
                if (lives == 0) {
                    gameOver = true;
                    return;
                }
                resetPositions();
            }
            if (ghost.y == tileSize * 9 && ghost.direction != 'U' && ghost.direction != 'D'){
                ghost.updateDirection('U');
            }
            ghost.x += ghost.velocityX;
            ghost.y += ghost.velocityY;
            for (Block wall : walls) {
                if (collision(ghost, wall) || ghost.x <= 0 || ghost.x + ghost.width >= boardWidth) {
                    ghost.x -= ghost.velocityX;
                    ghost.y -= ghost.velocityY;
                    char newDirection = directions[random.nextInt(4)];
                    ghost.updateDirection(newDirection);
                    break;
                }
            }
        }

        //check food collision
        Block foodEaten = null;
        for (Block food : foods) {
            if (collision(puckman, food)) {
                foodEaten = food;
                score += 10;
            }
        }
        foods.remove(foodEaten);

        if (foods.isEmpty()) {
            loadMap();
            resetPositions();
        }
    }

    public boolean collision(Block a, Block b) {
        return (a.x < b.x + b.width &&
                a.x + a.width > b.x &&
                a.y < b.y + b.height &&
                a.y + a.height > b.y);
    }        

    public void resetPositions() {
        puckman.reset();
        puckman.velocityX = 0;
        puckman.velocityY = 0;
        for (Block ghost : ghosts) {
            ghost.reset();
            char newDirection = directions[random.nextInt(4)];
            ghost.updateDirection(newDirection);
        }
    }
        
    @Override
    public void actionPerformed(ActionEvent e) {
        move();
        repaint();
        if (gameOver) {
            gameLoop.stop();
        }
    }

    @Override
    public void keyTyped(KeyEvent e) {}

    @Override
    public void keyPressed(KeyEvent e) {}

    @Override
    public void keyReleased(KeyEvent e) {
        if (gameOver) {
            loadMap();
            resetPositions();
            lives = 3;
            score = 0;
            gameOver = false;
            gameLoop.start();
        }
        //System.out.println("KeyEvent: " + e.getKeyCode());
        if (e.getKeyCode() == KeyEvent.VK_UP) {
            puckman.updateDirection('U');
        } else if (e.getKeyCode() == KeyEvent.VK_DOWN) {
            puckman.updateDirection('D');
        } else if (e.getKeyCode() == KeyEvent.VK_LEFT) {
            puckman.updateDirection('L');
        } else if (e.getKeyCode() == KeyEvent.VK_RIGHT) {
            puckman.updateDirection('R');
        }

        if (puckman.direction == 'U') {
            puckman.image = puckmanUpImage;
        } else if (puckman.direction == 'D') {
            puckman.image = puckmanDownImage;
        } else if (puckman.direction == 'L') {
            puckman.image = puckmanLeftImage;
        } else if (puckman.direction == 'R') {
            puckman.image = puckmanRightImage;
        }
    }
}