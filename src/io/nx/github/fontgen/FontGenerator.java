package io.nx.github.fontgen;

import javax.imageio.ImageIO;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.border.EmptyBorder;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.GraphicsEnvironment;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.awt.event.ActionEvent;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

public class FontGenerator extends JFrame {

	private static final long serialVersionUID = 4614295879310455840L;
	private JComboBox<String> fontComboBox;
    private JSpinner sizeSpinner;
    private JSpinner paddingSpinner;
    private JCheckBox smoothCheckBox;
    private JLabel statusLabel;

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {}

        SwingUtilities.invokeLater(() -> {
            FontGenerator window = new FontGenerator();
            window.setVisible(true);
        });
    }

    public FontGenerator() {
        setTitle("LunaX Font Generator");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(400, 300);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        setResizable(false);

        JPanel formPanel = new JPanel(new GridLayout(0, 2, 10, 10));
        formPanel.setBorder(new EmptyBorder(15, 15, 15, 15));

        formPanel.add(new JLabel("Font:"));
        String[] fonts = GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames();
        fontComboBox = new JComboBox<>(fonts);
        fontComboBox.setSelectedItem("Arial"); 
        formPanel.add(fontComboBox);

        formPanel.add(new JLabel("Size (pt):"));
        sizeSpinner = new JSpinner(new SpinnerNumberModel(12, 5, 120, 1));
        formPanel.add(sizeSpinner);

        formPanel.add(new JLabel("Padding (px):"));
        paddingSpinner = new JSpinner(new SpinnerNumberModel(1, 0, 20, 1)); // Default 1px wie in deinem Code
        formPanel.add(paddingSpinner);

        formPanel.add(new JLabel("Anti-Aliasing:"));
        smoothCheckBox = new JCheckBox("True");
        smoothCheckBox.setSelected(false);
        formPanel.add(smoothCheckBox);

        add(formPanel, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new BorderLayout());
        buttonPanel.setBorder(new EmptyBorder(10, 15, 15, 15));

        JButton generateButton = new JButton("Save font to");
        generateButton.setFont(generateButton.getFont().deriveFont(Font.BOLD));
        generateButton.addActionListener(this::onGenerateClicked);

        statusLabel = new JLabel("Ready.");
        statusLabel.setHorizontalAlignment(SwingConstants.CENTER);
        statusLabel.setForeground(Color.GRAY);

        buttonPanel.add(statusLabel, BorderLayout.NORTH);
        buttonPanel.add(generateButton, BorderLayout.SOUTH);

        add(buttonPanel, BorderLayout.SOUTH);
    }

    private void onGenerateClicked(ActionEvent e) {
        String fontName = (String) fontComboBox.getSelectedItem();
        int fontSize = (int) sizeSpinner.getValue();
        int padding = (int) paddingSpinner.getValue();
        boolean smooth = smoothCheckBox.isSelected();

        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Font Textur speichern");
        fileChooser.setSelectedFile(new File("font_" + fontName.toLowerCase().replace(" ", "_") + ".png"));

        int userSelection = fileChooser.showSaveDialog(this);

        if (userSelection == JFileChooser.APPROVE_OPTION) {
            File fileToSave = fileChooser.getSelectedFile();
            if (!fileToSave.getAbsolutePath().toLowerCase().endsWith(".png")) {
                fileToSave = new File(fileToSave.getAbsolutePath() + ".png");
            }

            try {
                generateAndSaveFont(fontName, fontSize, padding, smooth, fileToSave);
                statusLabel.setText("Saved to: " + fileToSave.getName());
                statusLabel.setForeground(new Color(0, 150, 0));
            } catch (Exception ex) {
                ex.printStackTrace();
                statusLabel.setText("Error: " + ex.getMessage());
                statusLabel.setForeground(Color.RED);
                JOptionPane.showMessageDialog(this, "Error while generating:\n" + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void generateAndSaveFont(String name, int size, int padding, boolean smooth, File outputFile) throws IOException {
        BufferedImage temp = new BufferedImage(1, 1, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2d = temp.createGraphics();
        Font font = new Font(name, Font.PLAIN, size);
        g2d.setFont(font);
        FontMetrics fm = g2d.getFontMetrics();

        int height = fm.getHeight();
        int ascent = fm.getAscent();

        int totalWidth = 0;
        for (int i = 0; i < 256; i++) {
            int w = fm.charWidth((char) i);

            if (w <= 0) w = 3;

            w += (padding * 2);

            totalWidth += w;
        }

        if (totalWidth <= 0) totalWidth = 100;

        BufferedImage img = new BufferedImage(totalWidth, height, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();

        g.setFont(font);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, smooth ? RenderingHints.VALUE_TEXT_ANTIALIAS_ON : RenderingHints.VALUE_TEXT_ANTIALIAS_OFF);
        
        g.setColor(Color.WHITE);

        int blue = 0xFF0000FF;
        int yellow = 0xFFFFFF00;
        int currentX = 0;
        
        for (int i = 0; i < 256; i++) {
            char c = (char) i;
            int rawCharW = fm.charWidth(c);

            if (rawCharW <= 0) rawCharW = 3;

            int boxWidth = rawCharW + (padding * 2);

            img.setRGB(currentX, 0, blue);
            if (currentX + boxWidth - 1 < totalWidth) {
                img.setRGB(currentX + boxWidth - 1, 0, yellow);
            }

            if (fm.charWidth(c) > 0) {
                g.drawString(String.valueOf(c), currentX + padding, ascent);
            }

            currentX += boxWidth;
        }

        g.dispose();

        ImageIO.write(img, "png", outputFile);
        System.out.println("Font generated! File: " + outputFile.getAbsolutePath());
    }
}