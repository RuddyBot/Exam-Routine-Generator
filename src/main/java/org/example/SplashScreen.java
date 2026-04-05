package org.example;

import javax.swing.*;
import java.awt.*;
import java.util.Objects;

public class SplashScreen extends JFrame {

    private static final Color PRIMARY_COLOR = new Color(0x007F3D);
    private static final Color BACKGROUND_COLOR = Color.WHITE;

    public SplashScreen() {
        setTitle("Exam Routine Generator");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(800, 600);
        setLayout(new BorderLayout());
        setLocationRelativeTo(null);
        getContentPane().setBackground(BACKGROUND_COLOR);

        ImageIcon originalIcon = new ImageIcon(Objects.requireNonNull(getClass().getResource("/logo.png")));
        Image scaledImage = originalIcon.getImage().getScaledInstance(250, 250, Image.SCALE_SMOOTH);
        setIconImage(originalIcon.getImage());

        // Create components
        JLabel startMenuLabel = getStartMenuLabel(scaledImage);
        JLabel versionLabel = createCenteredLabel("Version 1.0", "Arial", Font.PLAIN, 20, Color.GRAY);
        JLabel loadingLabel = createCenteredLabel("Loading, please wait...", "Arial", Font.ITALIC, 16, new Color(0x555555));
        JProgressBar progressBar = createProgressBar();

        // Layout setup
        JPanel centerPanel = new JPanel();
        centerPanel.setLayout(new BoxLayout(centerPanel, BoxLayout.Y_AXIS));
        centerPanel.setBackground(BACKGROUND_COLOR);

        // Add components to center panel
        centerPanel.add(Box.createVerticalGlue());
        centerPanel.add(startMenuLabel);
        centerPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        centerPanel.add(versionLabel);
        centerPanel.add(Box.createRigidArea(new Dimension(0, 20)));
        centerPanel.add(loadingLabel);
        centerPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        centerPanel.add(wrapInPanel(progressBar));
        centerPanel.add(Box.createVerticalGlue());

        add(centerPanel, BorderLayout.CENTER);
        setVisible(true);
    }

    private static JLabel getStartMenuLabel(Image scaledImage) {
        ImageIcon resizedIcon = new ImageIcon(scaledImage);
        JLabel label = new JLabel("EXAM ROUTINE GENERATOR", resizedIcon, JLabel.CENTER);
        label.setHorizontalTextPosition(JLabel.CENTER);
        label.setVerticalTextPosition(JLabel.BOTTOM);
        label.setFont(new Font("MV Boli", Font.PLAIN, 40));
        label.setForeground(PRIMARY_COLOR);
        label.setAlignmentX(Component.CENTER_ALIGNMENT);
        return label;
    }

    private static JLabel createCenteredLabel(String text, String fontName, int style, int size, Color color) {
        JLabel label = new JLabel(text);
        label.setFont(new Font(fontName, style, size));
        label.setForeground(color);
        label.setHorizontalAlignment(JLabel.CENTER);
        label.setAlignmentX(Component.CENTER_ALIGNMENT);
        return label;
    }

    private static JProgressBar createProgressBar() {
        JProgressBar progressBar = new JProgressBar();
        progressBar.setIndeterminate(true);
        progressBar.setPreferredSize(new Dimension(300, 20));
        progressBar.setBackground(BACKGROUND_COLOR);
        progressBar.setForeground(PRIMARY_COLOR);
        progressBar.setAlignmentX(Component.CENTER_ALIGNMENT);
        return progressBar;
    }

    private static JPanel wrapInPanel(JComponent component) {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        panel.setOpaque(false);
        panel.setBackground(BACKGROUND_COLOR);
        panel.add(component);
        return panel;
    }
}
