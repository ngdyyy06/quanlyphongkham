package quanly_phongkham.view.customer;

import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

/** Shared visual treatment for customer pages, following the Admin screens. */
final class CustomerStyle {
    static final Color PAGE = new Color(0xedf1f6);
    static final Color INK = new Color(0x243448);
    static final Color MUTED = new Color(0x61748a);
    static final Color LINE = new Color(0xd0dae6);
    static final Color STRIP = new Color(0xf5f8fc);
    static final Color BLUE = new Color(0x286bb3);

    private CustomerStyle() { }

    static void page(JPanel page, JPanel header, JLabel title, JScrollPane scroll,
            JPanel content, String description) {
        page.setBackground(PAGE);
        header.setBackground(PAGE);
        header.setBorder(BorderFactory.createEmptyBorder(16, 20, 14, 20));
        title.setFont(new Font("Segoe UI", Font.BOLD, 29));
        title.setForeground(INK);
        JLabel subtitle = new JLabel(description);
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subtitle.setForeground(MUTED);
        subtitle.setBorder(BorderFactory.createEmptyBorder(5, 0, 0, 0));
        header.add(subtitle, java.awt.BorderLayout.SOUTH);

        scroll.setBorder(BorderFactory.createEmptyBorder(0, 20, 16, 20));
        scroll.getViewport().setBackground(PAGE);
        scroll.setBackground(PAGE);
        content.setBackground(Color.WHITE);
        content.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(LINE),
                BorderFactory.createEmptyBorder(16, 16, 18, 16)));
        if (content.getLayout() instanceof java.awt.GridBagLayout layout) {
            int lastRow = 0;
            for (Component child : content.getComponents()) {
                lastRow = Math.max(lastRow, layout.getConstraints(child).gridy);
            }
            JPanel spacer = new JPanel();
            spacer.setOpaque(false);
            java.awt.GridBagConstraints constraints = new java.awt.GridBagConstraints();
            constraints.gridx = 0;
            constraints.gridy = lastRow + 1;
            constraints.weighty = 1;
            constraints.fill = java.awt.GridBagConstraints.VERTICAL;
            content.add(spacer, constraints);
        }
        styleChildren(content);
    }

    private static void styleChildren(Container container) {
        for (Component component : container.getComponents()) {
            if (component instanceof JButton button) {
                button.setFont(new Font("Segoe UI", Font.BOLD, 13));
                button.setFocusPainted(false);
                button.setPreferredSize(new java.awt.Dimension(
                        Math.max(button.getPreferredSize().width, 112), 38));
                if (button.getBackground().getBlue() > button.getBackground().getRed() + 25) {
                    button.setBackground(BLUE);
                    button.setForeground(Color.WHITE);
                } else {
                    button.setBackground(Color.WHITE);
                    button.setForeground(INK);
                    button.setBorder(BorderFactory.createCompoundBorder(
                            BorderFactory.createLineBorder(LINE),
                            BorderFactory.createEmptyBorder(7, 14, 7, 14)));
                }
            } else if (component instanceof JTable table) {
                table.setRowHeight(34);
                table.setGridColor(LINE);
                table.setSelectionBackground(new Color(0xdceaf8));
                table.setSelectionForeground(INK);
                table.getTableHeader().setBackground(new Color(0xe4edf7));
                table.getTableHeader().setForeground(INK);
                table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
            } else if (component instanceof JTextField field) {
                field.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(LINE),
                        BorderFactory.createEmptyBorder(5, 9, 5, 9)));
            }
            if (component instanceof Container child) styleChildren(child);
        }
    }

    static JPanel section(String title) {
        JPanel card = new JPanel(new java.awt.BorderLayout(0, 12));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createLineBorder(LINE));
        JLabel heading = new JLabel(title, SwingConstants.LEFT);
        heading.setOpaque(true);
        heading.setBackground(STRIP);
        heading.setForeground(INK);
        heading.setFont(new Font("Segoe UI", Font.BOLD, 15));
        heading.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));
        card.add(heading, java.awt.BorderLayout.NORTH);
        return card;
    }
}
