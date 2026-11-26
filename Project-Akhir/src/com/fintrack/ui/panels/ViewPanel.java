package com.fintrack.ui.panels;

import com.fintrack.service.TransactionObserver;
import com.fintrack.ui.theme.AppTheme;

import javax.swing.JPanel;

/**
 * LSP: Common contract for all switchable main views.
 */
public abstract class ViewPanel extends JPanel implements TransactionObserver {
    protected ViewPanel() {
        setBackground(AppTheme.BG_APP);
    }

    public abstract void refreshData();

    @Override
    public void onDataChanged() {
        refreshData();
    }
}
