package com.fintrack;

import com.fintrack.config.AppContainer;
import com.fintrack.ui.MainFrame;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public class Main {
    public static void main(String[] args) {
        System.setProperty("awt.useSystemAAFontSettings", "on");
        System.setProperty("swing.aatext", "true");

        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
        }

        SwingUtilities.invokeLater(() -> {
            AppContainer container = new AppContainer();
            MainFrame frame = container.createMainFrame();
            frame.setVisible(true);
        });
    }
}
