package bin;
import javax.swing.*;

import bin.dao.DBConnection;
import bin.ui.MainMenu;

import java.awt.*;

public class Main {
    public static void main(String[] args) {
        // Font tiếng Việt toàn app
        UIManager.put("Label.font", new Font("Tahoma", Font.PLAIN, 14));
        UIManager.put("Button.font", new Font("Tahoma", Font.PLAIN, 14));
        UIManager.put("TextField.font", new Font("Tahoma", Font.PLAIN, 14));
        UIManager.put("TextArea.font", new Font("Tahoma", Font.PLAIN, 14));
        UIManager.put("Table.font", new Font("Tahoma", Font.PLAIN, 13));
        UIManager.put("ComboBox.font", new Font("Tahoma", Font.PLAIN, 13));

        // Tạo DB nếu chưa có
        DBConnection.initDB();

        // Mở menu chính
        SwingUtilities.invokeLater(() -> {
            MainMenu menu = new MainMenu();
            menu.setVisible(true);
        });
    }
}
