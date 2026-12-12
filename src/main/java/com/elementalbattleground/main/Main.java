package com.elementalbattleground.main;

import com.elementalbattleground.ui.GameFrame;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * Application entry point for Elemental Battleground.
 * Safely initializes and displays the Swing UI on the Event Dispatch Thread (EDT).
 */
public final class Main {

    private Main() {
    }

    /**
     * Launches Elemental Battleground on the Swing Event Dispatch Thread.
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
