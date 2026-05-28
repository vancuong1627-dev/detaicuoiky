package client;

import client.ui.LoginFrame;
import client.ui.component.StyledComponents;

import javax.swing.*;

public class ClientApp {
    public static void main(String[] args) {
        StyledComponents.applyGlobalTheme();
        SwingUtilities.invokeLater(() -> {
            LoginFrame loginFrame = new LoginFrame();
            loginFrame.setVisible(true);
        });
    }
}
