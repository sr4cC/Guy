import javax.swing.*;
import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.awt.image.BufferedImage;
import java.util.*;
import java.util.List;
import javax.swing.Timer;

public class GameWindow extends JFrame {
    private GameCanvas canvas;
    private CardLayout cardLayout;
    private JPanel mainPanel;
    
    public GameWindow(boolean fullscreen) {
        setTitle("Game");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setUndecorated(true);
        
        // Create main panel with CardLayout
        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);
        add(mainPanel);
        
        // Add the game canvas
        canvas = new GameCanvas();
        mainPanel.add(canvas, "game");
        
        // Add component listener
        
        
        // Show the game initially
        cardLayout.show(mainPanel, "game");
        setVisible(true);
    }
    
    // Overloaded constructor to default to fullscreen
    public GameWindow() {
        this(true);
    }
    
    private void maintainAspectRatio() {
        int currentWidth = getWidth();
        int newHeight = (int) (currentWidth / 16.0 * 9);
        if (newHeight != getHeight()) {
            setSize(currentWidth, newHeight);
        }
    }
    
}


class GameCanvas extends JPanel implements KeyListener {
    private int x = 100; 
    private int y = 100; 
    private final int playerSize = 90; 
    private final Set<Integer> pressedKeys = new HashSet<>();
    private Image guy;
    private int animationFrame = 0;
    private final int animationSpeed = 5;
    private int frameCounter = 0;
    private final int windSpeed = 40;
    private int windFrame = 0;
    private final Random random = new Random();
    private int idleFrame = 0; 
    private Timer idleTimer; 
    private long lastMovementTime;
    private int idleFrameCounter = 0; 
    private final int idleAnimationSpeed = 10; 
    private Image backgroundImage;
    private Timer chatTimer;
    private boolean afkChatVisible = false; 
    private int afkChatFrame = 0;
    private Image houseImage;
    private Rectangle houseHitbox;
    private boolean nearHouse = false;
    private Rectangle houseCollisionArea;
    private Image cursor1;
    private Image cursor2;
    private boolean showingCursor1 = true;
    private Timer cursorTimer;
    private Runnable returnToMenuCallback;
    
    private Image[] afkChatAnimation = {
    		new ImageIcon("src/images/afk1.png").getImage(),
    		new ImageIcon("src/images/afk2.png").getImage()
    };
    private Image[] idleAnimation = {
    	    new ImageIcon("src/images/guy(idle1).png").getImage(),
    	    new ImageIcon("src/images/guy(idle2).png").getImage()
    	};
    
    private Image[] tallTreeWind = {
            new ImageIcon("src/images/tallTree1.png").getImage(),
            new ImageIcon("src/images/tallTree2.png").getImage()
    };
    private List<Point> treePositions = new ArrayList<>(); 
    private List<Rectangle> treeCollisionAreas = new ArrayList<>(); 

    private Image[] walkUp = {
            new ImageIcon("src/images/guy(behind1).png").getImage(),
            new ImageIcon("src/images/guy(behind2).png").getImage()
    };
    private Image[] walkDown = {
            new ImageIcon("src/images/guy(front1).png").getImage(),
            new ImageIcon("src/images/guy(front2).png").getImage()
    };
    private Image[] walkLeft = {
            new ImageIcon("src/images/guy(left1).png").getImage(),
            new ImageIcon("src/images/guy(left2).png").getImage()
    };
    private Image[] walkRight = {
            new ImageIcon("src/images/guy(right1).png").getImage(),
            new ImageIcon("src/images/guy(right2).png").getImage()
    };
    
    public GameCanvas() {
    	setLayout(null);
    	backgroundImage = new ImageIcon("src/images/BackGround1.png").getImage();
    	houseImage = new ImageIcon("src/images/house.png").getImage();
    	houseHitbox = new Rectangle(1035, 505, 250, 250);
    	guy = walkDown[0];
    	
    	
    	setFocusable(true);
        setDoubleBuffered(true);

    	cursor1 = new ImageIcon("src/images/cursor1.png").getImage();
        cursor2 = new ImageIcon("src/images/cursor2.png").getImage();
    	
        updateCursor();
        
        cursorTimer = new Timer(1100, e -> {
            showingCursor1 = !showingCursor1;
            updateCursor();
        });
        cursorTimer.start();
        
    	
    	houseCollisionArea = new Rectangle(
                1120, // x position
                535, // y position
                100, // width - adjust based on your house image
                130  // height - adjust based on your house image
            );
    	
        spawnTrees();

        Timer timer = new Timer(16, e -> updatePosition());
        timer.start();

        lastMovementTime = System.currentTimeMillis();

        idleTimer = new Timer(100, e -> {
            long currentTime = System.currentTimeMillis();
            if (currentTime - lastMovementTime > 2000) { 
                idleFrameCounter++;
                if (idleFrameCounter % idleAnimationSpeed == 0) { 
                    idleFrame = (idleFrame + 1) % idleAnimation.length; 
                    guy = idleAnimation[idleFrame];
                }
                repaint();
            }
        });
        idleTimer.start();
        
        chatTimer = new Timer(1000, e -> {
            long currentTime = System.currentTimeMillis();
            if (currentTime - lastMovementTime > 10000) { 
                afkChatVisible = true;
                afkChatFrame = (afkChatFrame + 1) % afkChatAnimation.length; 
            } else {
                afkChatVisible = false;
            }
            repaint(); 
        });
        chatTimer.start();
        
        setFocusable(true);
        
        // Initialize the focus traversal keys
        setFocusTraversalKeys(KeyboardFocusManager.FORWARD_TRAVERSAL_KEYS, Collections.emptySet());
        setFocusTraversalKeys(KeyboardFocusManager.BACKWARD_TRAVERSAL_KEYS, Collections.emptySet());
        requestFocusInWindow();
    }

    public void setReturnToMenuCallback(Runnable callback) {
        this.returnToMenuCallback = callback;
    }

    
    public void updateCursor() {
        Image currentCursor = showingCursor1 ? cursor1 : cursor2;
        
        // Create a buffered image for the cursor
        BufferedImage bufferedCursor = new BufferedImage(32, 32, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2d = bufferedCursor.createGraphics();
        g2d.drawImage(currentCursor, 0, 0, 20, 20, null);
        g2d.dispose();
        
        // Create and set the custom cursor
        Cursor customCursor = Toolkit.getDefaultToolkit().createCustomCursor(
            bufferedCursor,
            new Point(0, 0),
            "CustomCursor"
        );
        setCursor(customCursor);
    }
    
    // Add this method to clean up resources
    public void cleanup() {
        if (cursorTimer != null) {
            cursorTimer.stop();
        }
    }
    

    private void spawnTrees() {

        int[][] predefinedPositions = {
            {200, -20}, {400, 500}, {0, 200}, {600, 120}, {1000, 50},
            {100, 600}, {1200, 750}, {1500, 250}, {1800, 200}, {1300, -50},
            {1400, 800}, {200, 800}, {800, 660}, {1600, 400}, {1200, 300}
        };


        treePositions.clear();
        treeCollisionAreas.clear();

        for (int[] position : predefinedPositions) {
            int treeX = position[0];
            int treeY = position[1];


            treePositions.add(new Point(treeX, treeY));


            int collisionWidth = 30;
            int collisionHeight = 50;
            int collisionOffsetX = 40;
            int collisionOffsetY = 40;

            Rectangle collisionArea = new Rectangle(
                treeX + collisionOffsetX,
                treeY + collisionOffsetY,
                collisionWidth,
                collisionHeight
            );

            treeCollisionAreas.add(collisionArea);
        }
    }
    
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        // Draw the background
        if (backgroundImage != null) {
            g.drawImage(backgroundImage, 0, 0, getWidth(), getHeight(), this);
        } else {
            g.setColor(Color.WHITE);
            g.fillRect(0, 0, getWidth(), getHeight());
        }

        if (houseImage != null) {
            g.drawImage(houseImage, houseHitbox.x, houseHitbox.y, 
                       houseHitbox.width, houseHitbox.height, this);
        }
        
        if (nearHouse) {
            g.setColor(Color.BLACK);
            g.setFont(new Font("Arial", Font.BOLD, 16));
            g.drawString("Get in house (E)", x, y - 20);
        }
        
        for (Point position : treePositions) {
            g.drawImage(tallTreeWind[windFrame], position.x, position.y, 100, 150, this);
        }


        if (guy != null) {
            g.drawImage(guy, x, y, playerSize, playerSize, this);
        } else {
            g.setColor(Color.RED);
            g.drawString("Sprite not found!", x, y);
        }


        if (afkChatVisible) {
            g.drawImage(afkChatAnimation[afkChatFrame], x + 50, y - 50, 200, 100, this);
        }
    }
    
    
    @Override
    public void keyPressed(KeyEvent e) {
        pressedKeys.add(e.getKeyCode());
        
        if (nearHouse && e.getKeyCode() == KeyEvent.VK_E) {
            openHouseWindow();
        }
    }

    private void openHouseWindow() {
        SwingUtilities.invokeLater(() -> {
            // Create a new HouseWindow
            HouseWindow houseWindow = new HouseWindow();

            // Set it to be visible
            houseWindow.setVisible(true);

            // Hide the current game window
            SwingUtilities.getWindowAncestor(this).setVisible(false);
        });
    }
    
    @Override
    public void keyReleased(KeyEvent e) {
        pressedKeys.remove(e.getKeyCode());
    }

    @Override
    public void keyTyped(KeyEvent e) {}

    private void updatePosition() {
        boolean isMoving = false;
        int speed = 3;
        if (pressedKeys.contains(KeyEvent.VK_SHIFT)) speed = 4;

        int newX = x;
        int newY = y;
        
        if (pressedKeys.contains(KeyEvent.VK_UP) || pressedKeys.contains(KeyEvent.VK_W)) {
            isMoving = true;
            newY -= speed;
            guy = walkUp[animationFrame];
        }
        if (pressedKeys.contains(KeyEvent.VK_DOWN) || pressedKeys.contains(KeyEvent.VK_S)) {
            isMoving = true;
            newY += speed;
            guy = walkDown[animationFrame];
        }
        if (pressedKeys.contains(KeyEvent.VK_LEFT) || pressedKeys.contains(KeyEvent.VK_A)) {
            isMoving = true;
            newX -= speed;
            guy = walkLeft[animationFrame];
        }
        if (pressedKeys.contains(KeyEvent.VK_RIGHT) || pressedKeys.contains(KeyEvent.VK_D)) {
            isMoving = true;
            newX += speed;
            guy = walkRight[animationFrame];
        }

        Rectangle playerBounds = new Rectangle(x, y, playerSize, playerSize);
        nearHouse = playerBounds.intersects(new Rectangle(
            houseHitbox.x - 50, houseHitbox.y - 50,
            houseHitbox.width + 100, houseHitbox.height + 100
        ));
        
        Rectangle playerCollisionArea = new Rectangle(newX, newY, playerSize, playerSize);


        boolean hasCollision = treeCollisionAreas.stream()
                .anyMatch(treeCollision -> treeCollision.intersects(playerCollisionArea))
                || houseCollisionArea.intersects(playerCollisionArea);


        if (!hasCollision) {
            x = newX;
            y = newY;
        }

        if (isMoving) {
            lastMovementTime = System.currentTimeMillis();
            idleFrameCounter = 0; 
        }
        
        frameCounter++;
        if (frameCounter % animationSpeed == 0) {
            animationFrame = (animationFrame + 1) % 2;
        }

        if (frameCounter % windSpeed == 0) { 
            windFrame = (windFrame + 1) % tallTreeWind.length; 
        }

        repaint(); 
    }
}