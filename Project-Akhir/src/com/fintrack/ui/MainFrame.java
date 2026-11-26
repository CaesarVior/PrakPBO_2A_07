package com.fintrack.ui;

import com.fintrack.ui.panels.SidebarPanel;
import com.fintrack.ui.panels.ViewPanel;

import javax.swing.BoxLayout;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.plaf.DimensionUIResource;
import java.util.Map;

public class MainFrame extends JFrame {
    private final JPanel contentDeck = new JPanel();

    public MainFrame(Map<String, ViewPanel> views) {
        super("FinTrack Studio — Personal Finance & Cashflow Analytics");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1240, 780);
        setMinimumSize(new DimensionUIResource(1020, 660));
        setLocationRelativeTo(null);

        JPanel root = new JPanel();
        root.setLayout(new BoxLayout(root, BoxLayout.X_AXIS));

        contentDeck.setLayout(new BoxLayout(contentDeck, BoxLayout.Y_AXIS));

        SidebarPanel sidebar = new SidebarPanel(key -> showView(views, key));
        sidebar.setMaximumSize(new DimensionUIResource(230, Integer.MAX_VALUE));

        root.add(sidebar);
        root.add(contentDeck);
        setContentPane(root);

        showView(views, "dashboard");
    }

    private void showView(Map<String, ViewPanel> views, String key) {
        ViewPanel target = views.get(key);
        if (target != null) {
            target.refreshData();
            contentDeck.removeAll();
            contentDeck.add(target);
            contentDeck.revalidate();
            contentDeck.repaint();
        }
    }
}
