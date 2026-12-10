package com.monsterarena.main;

import com.monsterarena.ui.GameFrame;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * Application entry point for Monster Arena.
 * Safely initializes and displays the Swing UI on the Event Dispatch Thread (EDT).
 */
public final class Main {

    private Main() {
        // Entry point class
    }

    /**
     * Launches Monster Arena on the Swing Event Dispatch Thread.
     *
     * @param args command-line arguments (unused)
     */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
            } catch (Exception ignored) {
                // Continue with default Swing look-and-feel if cross-platform L&F fails.
            }
            GameFrame frame = new GameFrame();
            frame.setVisible(true);
        });
    }
}
