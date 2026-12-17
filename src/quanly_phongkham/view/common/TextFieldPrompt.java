package quanly_phongkham.view.common;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Rectangle;
import javax.swing.JTextField;
import javax.swing.plaf.basic.BasicTextFieldUI;

/** Vẽ gợi ý khi ô trống; không đưa gợi ý vào dữ liệu JTextField. */
public final class TextFieldPrompt {
    private TextFieldPrompt() { }
    public static void install(JTextField field, String prompt) {
        field.setUI(new BasicTextFieldUI() {
            @Override protected void paintSafely(Graphics graphics) {
                super.paintSafely(graphics);
                if (field.getDocument().getLength() != 0) return;
                Rectangle area = getVisibleEditorRect();
                if (area == null) return;
                Graphics copy = graphics.create();
                try {
                    copy.setFont(field.getFont());
                    copy.setColor(new Color(0x62758B));
                    copy.clipRect(area.x, area.y, area.width, area.height);
                    int baseline = area.y + (area.height - copy.getFontMetrics().getHeight()) / 2
                            + copy.getFontMetrics().getAscent();
                    copy.drawString(prompt, area.x + 2, baseline);
                } finally { copy.dispose(); }
            }
        });
    }
}
