package kz.fooddelivery;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;

public class AppStyle {

    public static final Color BG = new Color(255, 247, 250);
    public static final Color WHITE = Color.WHITE;
    public static final Color PINK = new Color(199, 120, 153);
    public static final Color PALE = new Color(250, 229, 238);
    public static final Color DARK = new Color(76, 53, 65);
    public static final Color MUTED = new Color(139, 110, 125);
    public static final Color SIDEBAR = new Color(245, 218, 231);

    public static final Font FONT =
            new Font("SansSerif", Font.PLAIN, 14);

    public static final Font BOLD =
            new Font("SansSerif", Font.BOLD, 14);

    // Ортақ стиль
    public static void style(JComponent component) {
        component.setFont(FONT);
        component.setForeground(DARK);
        component.setBackground(WHITE);
    }

    // Батырмалар
    public static JButton button(String text, boolean primary) {

        JButton button = new JButton(text);

        style(button);

        button.setFont(BOLD);
        button.setBackground(primary ? PINK : PALE);
        button.setForeground(primary ? WHITE : DARK);
        button.setFocusPainted(false);
        button.setOpaque(true);
        button.setBorder(new EmptyBorder(12, 18, 12, 18));

        button.setCursor(
                Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
        );

        return button;
    }

    // Панель
    public static JPanel panel(LayoutManager layout) {
        JPanel panel = new JPanel(layout);
        panel.setBackground(BG);
        return panel;
    }

    // Мәтін
    public static JLabel label(String text) {
        JLabel label = new JLabel(text);
        label.setFont(BOLD);
        label.setForeground(DARK);
        return label;
    }

    // Кесте
    public static void table(JTable table) {

        style(table);

        table.setRowHeight(35);
        table.setSelectionBackground(PALE);
        table.setSelectionForeground(DARK);
        table.setGridColor(PALE);
        table.setShowVerticalLines(false);

        JTableHeader header = table.getTableHeader();

        header.setFont(BOLD);
        header.setBackground(PALE);
        header.setForeground(DARK);
        header.setPreferredSize(new Dimension(0, 40));
    }

    // Мәтін енгізу өрісі
    public static void input(JTextField field) {

        style(field);

        field.setBorder(new CompoundBorder(
                new LineBorder(PINK),
                new EmptyBorder(6, 10, 6, 10)
        ));
    }

    // Ашылмалы тізім
    public static void comboBox(JComboBox<?> combo) {
        style(combo);
    }

    // Белгілеу
    public static void checkBox(JCheckBox box) {
        style(box);
        box.setBackground(BG);
    }

    // Бір нұсқаны таңдау
    public static void radioButton(JRadioButton radio) {
        style(radio);
        radio.setBackground(BG);
    }

    // Сан таңдау
    public static void spinner(JSpinner spinner) {

        style(spinner);

        if (spinner.getEditor() instanceof JSpinner.DefaultEditor) {

            JSpinner.DefaultEditor editor =
                    (JSpinner.DefaultEditor) spinner.getEditor();

            input(editor.getTextField());
        }
    }

    // Мәтін аймағы
    public static void textArea(JTextArea area) {

        style(area);

        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setBorder(new EmptyBorder(8, 8, 8, 8));
    }

    // Прогресс жолағы
    public static void progressBar(JProgressBar bar) {

        style(bar);

        bar.setForeground(PINK);
        bar.setBackground(PALE);
        bar.setStringPainted(true);
    }

    // Қойындылар
    public static void tabs(JTabbedPane tabs) {
        style(tabs);
        tabs.setBackground(PALE);
    }

    // Айналдыру аймағы
    public static JScrollPane scroll(Component component) {

        JScrollPane scroll = new JScrollPane(component);

        scroll.setBorder(new LineBorder(PALE));
        scroll.getViewport().setBackground(WHITE);

        return scroll;
    }

    // Статистика карточкалары
    public static JPanel statCard(String text, JLabel value) {

        JPanel card = new JPanel(new BorderLayout(0, 10));

        card.setBackground(WHITE);

        card.setBorder(new CompoundBorder(
                new LineBorder(PALE),
                new EmptyBorder(15, 18, 15, 18)
        ));

        value.setFont(new Font("SansSerif", Font.BOLD, 24));
        value.setForeground(PINK);

        card.add(label(text), BorderLayout.NORTH);
        card.add(value, BorderLayout.CENTER);

        return card;
    }
}