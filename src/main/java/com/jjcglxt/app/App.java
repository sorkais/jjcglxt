package com.jjcglxt.app;

import com.formdev.flatlaf.FlatLightLaf;
import com.jjcglxt.db.Database;
import com.jjcglxt.ui.LoginFrame;
import javax.swing.SwingUtilities;

public class App {
    public static void main(String[] args) {
        FlatLightLaf.setup();
        Database.init();
        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}

