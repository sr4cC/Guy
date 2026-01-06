import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class HouseWindow extends JFrame {

    private JPanel interiorPanel;
    private JPanel modalOverlay;

    public HouseWindow() {
        setTitle("House");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setUndecorated(true);

        // Create the house interior panel
        interiorPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                // Draw house interior background
                g.setColor(new Color(245, 245, 220)); // Beige background
                g.fillRect(0, 0, getWidth(), getHeight());

                // Draw some basic furniture
                g.setColor(new Color(139, 69, 19)); // Brown for furniture
                g.fillRect(300, 250, 200, 100); // Table
                g.fillRect(250, 270, 40, 40); // Chair 1
                g.fillRect(510, 270, 40, 40); // Chair 2
            }
        };
        interiorPanel.setLayout(null); // Use absolute positioning for the modal

        // Create the modal overlay (initially hidden)
        modalOverlay = createModalOverlay();
        modalOverlay.setVisible(false); // Hidden until triggered
        interiorPanel.add(modalOverlay);

        // Add a KeyListener to detect "ESC" for showing the modal
        addKeyListener(new java.awt.event.KeyAdapter() {
            @Override
            public void keyPressed(java.awt.event.KeyEvent e) {
                if (e.getKeyCode() == java.awt.event.KeyEvent.VK_ESCAPE) {
                    toggleModalVisibility(); // Show/hide the modal
                }
            }
        });

        setFocusable(true);
        setFocusTraversalKeysEnabled(false); // Ensure focus stays on the JFrame

        // Add the initial interior panel to the frame
        add(interiorPanel);
        setLocationRelativeTo(null); // Center on screen
    }

    private JPanel createModalOverlay() {
        JPanel modal = new JPanel();
        modal.setAlignmentX(Component.CENTER_ALIGNMENT);
        modal.setBounds(500, 200, 400, 300); // Centered rectangle
        modal.setBackground(new Color(0, 0, 0, 150)); // Semi-transparent background
        modal.setLayout(new BoxLayout(modal, BoxLayout.Y_AXIS));
        modal.setBorder(BorderFactory.createLineBorder(Color.WHITE, 2));

        // Title
        JLabel title = new JLabel("Game Paused", SwingConstants.CENTER);
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Arial", Font.BOLD, 24));
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        modal.add(Box.createRigidArea(new Dimension(0, 20))); // Add spacing
        modal.add(title);

        // Resume Button
        JButton resumeButton = new JButton(new ImageIcon("src/images/resume_button.png")); // Replace with your image
        resumeButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        resumeButton.addActionListener(e -> toggleModalVisibility());
        resumeButton.setContentAreaFilled(false); // Make the button background transparent
        resumeButton.setBorderPainted(false); // Remove the button border
        resumeButton.setFocusPainted(false); // Remove the focus highlight
        resumeButton.setOpaque(false);
        resumeButton.setRolloverEnabled(false);
        modal.add(Box.createRigidArea(new Dimension(0, 20))); // Add spacing
        modal.add(resumeButton);

        // Return to Menu Button
        JButton menuButton = new JButton(new ImageIcon("src/images/menu_button.png")); // Replace with your image
        menuButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        menuButton.addActionListener(e -> {
        	SwingUtilities.invokeLater(() -> {
                GameMenu gameMenu = new GameMenu();
                gameMenu.setVisible(true);
                dispose();
            });
        });
        modal.add(Box.createRigidArea(new Dimension(0, 20))); // Add spacing
        modal.add(menuButton);
        menuButton.setContentAreaFilled(false); // Make the button background transparent
        menuButton.setBorderPainted(false); // Remove the button border
        menuButton.setFocusPainted(false); // Remove the focus highlight
        menuButton.setOpaque(false);
        menuButton.setRolloverEnabled(false);
        return modal;
    }
    
    private void toggleModalVisibility() {
        modalOverlay.setVisible(!modalOverlay.isVisible());
        interiorPanel.repaint(); // Repaint to ensure the modal updates correctly
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            HouseWindow houseWindow = new HouseWindow();
            houseWindow.setVisible(true);
        });
    }
}
