package quanly_phongkham;

import java.awt.Color;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import quanly_phongkham.view.auth.LoginFrame;

public final class Main {
    private Main() {
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            UIManager.getLookAndFeelDefaults().remove("Button.gradient");
            UIManager.put("Button.background", Color.WHITE);
            UIManager.put("CheckBox.background", Color.WHITE);
            UIManager.put("ComboBox.background", Color.WHITE);
            UIManager.put("TableHeader.background", new Color(0xE4EDF7));
            UIManager.put("TableHeader.foreground", new Color(0x243448));
            UIManager.put("TableHeader.font", new Font("Segoe UI", Font.BOLD, 13));
            UIManager.put("TableHeader.cellBorder", BorderFactory.createEmptyBorder(6, 10, 6, 10));
            new LoginFrame().setVisible(true);
        });
    }
}
