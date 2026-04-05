package org.example;

import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        SplashScreen splash = new SplashScreen();
        Timer timer = new Timer(4000, e -> {
            splash.dispose();
            new MainFrame();
        });
        timer.setRepeats(false);
        timer.start();
    }
}
