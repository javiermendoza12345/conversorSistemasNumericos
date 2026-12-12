package com.example.conversor;

import com.example.conversor.ui.MainWindow;

import javax.swing.SwingUtilities;

/**
 * Entry point of the number base converter.
 */
public final class MainApp {
    private MainApp() {}

    /**
     * Opens the main window on the event dispatch thread.
     *
     * @param args ignored
     */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(MainWindow::open);
    }
}
