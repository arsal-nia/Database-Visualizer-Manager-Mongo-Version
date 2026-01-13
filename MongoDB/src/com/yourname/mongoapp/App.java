package com.yourname.mongoapp;

import com.yourname.mongoapp.ui.MainFrame;

public class App {
    public static void main(String[] args) {
        try {
            // Launch MainFrame
            MainFrame frame = new MainFrame();
            frame.setVisible(true);
        } catch (Exception e) {
            e.printStackTrace();
            System.err.println("Failed to launch app: " + e.getMessage());
        }
    }
}
