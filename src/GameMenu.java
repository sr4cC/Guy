import javax.swing.*;
import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.KeyEvent;
import java.awt.image.BufferedImage;
import java.awt.event.KeyAdapter;

public class GameMenu extends JFrame {
    private Image buttonSprite1;
    private Image buttonSprite2;
    private Image backgroundImage;
    private boolean showingSprite1 = true;
    private JButton startButton;
    private Timer animationTimer;
    private JLabel logoLabel;
    private JPanel contentPane;
    private boolean isFullscreen = true;
    private Rectangle previousBounds;
    private int previousState;
    private GraphicsDevice device;
    private CardLayout cardLayout;
    private JPanel mainPanel;
    private GameCanvas gameCanvas;
    private boolean isGameView = false;
    private Image cursor1;
    private Image cursor2;
    private boolean showingCursor1 = true;
    private Timer cursorTimer;

    public GameMenu() {
        setTitle("Game");
        
        // Get the graphics device
        device = GraphicsEnvironment.getLocalGraphicsEnvironment().getDefaultScreenDevice();
        
        // Initial window setup
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setUndecorated(true);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        
        // Store initial bounds and state
        previousBounds = new Rectangle(100, 100, 800, 600);
        previousState = getExtendedState();
        
        // Create main panel with CardLayout
        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);
        add(mainPanel);
        
        // Create menu panel
        createMenuPanel();
        
        // Create game panel
        gameCanvas = new GameCanvas();
        mainPanel.add(gameCanvas, "game");
        
        // Set up key listeners
        setupKeyListeners();
        
        setVisible(true);
        resizeComponents();
        
        cursor1 = new ImageIcon("src/images/cursor1.png").getImage();
        cursor2 = new ImageIcon("src/images/cursor2.png").getImage();
    	
        updateCursor();
        
        cursorTimer = new Timer(1100, e -> {
            showingCursor1 = !showingCursor1;
            updateCursor();
        });
        cursorTimer.start();
        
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

    private void createMenuPanel() {
        // Create a custom JPanel for the menu
        contentPane = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (backgroundImage != null) {
                    g.drawImage(backgroundImage, 0, 0, getWidth(), getHeight(), this);
                }
            }
        };
        
        
        contentPane.setLayout(null);
        mainPanel.add(contentPane, "menu");

        // Load the background image
        backgroundImage = new ImageIcon("src/images/background.png").getImage();

        // Add a logo image above the button
        logoLabel = new JLabel(new ImageIcon("src/images/logo.png"));
        logoLabel.setSize(600, 200);
        contentPane.add(logoLabel);

        // Initialize button sprites
        buttonSprite1 = new ImageIcon("src/images/buttonSprite1.png").getImage();
        buttonSprite2 = new ImageIcon("src/images/buttonSprite2.png").getImage();

        // Create the auto-animating "Start Game" button
        startButton = new JButton(new ImageIcon(buttonSprite1));
        startButton.setFocusPainted(false);
        startButton.setBorderPainted(false);
        startButton.setContentAreaFilled(false);
        startButton.setSize(500, 100);
        startButton.addActionListener(e -> switchToGame());
        contentPane.add(startButton);

        // Timer to animate the button
        animationTimer = new Timer(1000, e -> toggleButtonSprite());
        animationTimer.start();
    }

    
    
    private void setupKeyListeners() {
        // Remove the previous key adapter and create a new one
        KeyAdapter keyAdapter = new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ESCAPE) {
                	
                }
                
                // Forward key events to game canvas
                if (gameCanvas != null) {
                    gameCanvas.keyPressed(e);
                }
            }
            
            @Override
            public void keyReleased(KeyEvent e) {
                if (gameCanvas != null) {
                    gameCanvas.keyReleased(e);
                }
            }
        };
        
        // Add the key listener to both the frame and the game canvas
        addKeyListener(keyAdapter);
        gameCanvas.addKeyListener(keyAdapter);
        
        // Ensure focus traversal keys are properly set
        setFocusTraversalKeysEnabled(false);
        gameCanvas.setFocusTraversalKeysEnabled(false);
    }

    private void switchToGame() {
        cardLayout.show(mainPanel, "game");
        isGameView = true;
        gameCanvas.setFocusable(true);
        gameCanvas.requestFocusInWindow();

        // Ensure the frame can still receive key events
        setFocusable(true);
        requestFocus();

        // Set callback for returning to the menu
        gameCanvas.setReturnToMenuCallback(() -> {
            cardLayout.show(mainPanel, "menu");
            isGameView = false;
            requestFocus();
        });
    }


    private void switchToMenu() {
        cardLayout.show(mainPanel, "menu");
        isGameView = false;
        requestFocus();
    }

    private void toggleFullscreen() {
        dispose();
        
        if (isFullscreen) {
            setUndecorated(false);
            setBounds(previousBounds);
            setExtendedState(JFrame.NORMAL);
        } else {
            previousBounds = getBounds();
            setUndecorated(true);
            setExtendedState(JFrame.MAXIMIZED_BOTH);
        }
        
        isFullscreen = !isFullscreen;
        setVisible(true);
        
        SwingUtilities.invokeLater(() -> {
            requestFocus();
            revalidate();
            repaint();
            resizeComponents();
        });
    }

    private void toggleButtonSprite() {
        showingSprite1 = !showingSprite1;
        startButton.setIcon(new ImageIcon(showingSprite1 ? buttonSprite1 : buttonSprite2));
    }

    private void resizeComponents() {
        int frameWidth = getWidth();
        int frameHeight = getHeight();

        if (logoLabel != null) {
            int logoWidth = logoLabel.getWidth();
            int logoHeight = logoLabel.getHeight();
            logoLabel.setLocation((frameWidth - logoWidth) / 2, frameHeight / 4 - logoHeight / 2);
        }

        if (startButton != null) {
            int buttonWidth = startButton.getWidth();
            int buttonHeight = startButton.getHeight();
            startButton.setLocation((frameWidth - buttonWidth) / 2, frameHeight / 2);
        }

        if (contentPane != null) {
            contentPane.setSize(frameWidth, frameHeight);
            contentPane.repaint();
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new GameMenu());
    }
}

