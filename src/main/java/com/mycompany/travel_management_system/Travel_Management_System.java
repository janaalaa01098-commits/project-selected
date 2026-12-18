package com.mycompany.travel_management_system;

import ui.MainFrame;
import javax.swing.SwingUtilities;

public class Travel_Management_System {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new MainFrame().setVisible(true));
    }
}
