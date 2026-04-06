package hostel.ui;
import hostel.model.*;
import hostel.dao.*;
import hostel.ui.*;


import javax.swing.*;
import java.awt.*;

/**
 * Utility to persist window state (size, position, maximized) across page
 * transitions.
 */
public class WindowState {
    private static int width = 0;
    private static int height = 0;
    private static int x = -1;
    private static int y = -1;
    private static boolean maximized = false;

    /**
     * Save the current state from a JFrame before disposing it.
     */
    public static void saveFrom(JFrame frame) {
        maximized = (frame.getExtendedState() & JFrame.MAXIMIZED_BOTH) == JFrame.MAXIMIZED_BOTH;
        if (!maximized) {
            width = frame.getWidth();
            height = frame.getHeight();
            x = frame.getX();
            y = frame.getY();
        }
    }

    /**
     * Apply the saved state to a new JFrame.
     * Call this AFTER setSize() and setLocationRelativeTo() in the constructor.
     */
    public static void applyTo(JFrame frame) {
        if (maximized) {
            frame.setExtendedState(JFrame.MAXIMIZED_BOTH);
        } else if (width > 0 && height > 0) {
            frame.setSize(width, height);
            if (x >= 0 && y >= 0) {
                frame.setLocation(x, y);
            }
        }
    }
}
