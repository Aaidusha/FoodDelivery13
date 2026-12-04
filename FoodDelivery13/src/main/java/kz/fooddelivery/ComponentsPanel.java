package kz.fooddelivery;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class ComponentsPanel extends JPanel {

    private final JComboBox<String> food =
            new JComboBox<>(new String[]{
                    "Пицца", "Бургер", "Суши", "Салат"
            });

    private final JCheckBox sauce =
            new JCheckBox("Қосымша соус");

    private final JRadioButton delivery =
            new JRadioButton("Жеткізу", true);

    private final JRadioButton pickup =
            new JRadioButton("Өзі алып кету");

    private final JSpinner quantity =
            new JSpinner(new SpinnerNumberModel(1, 1, 20, 1));

    private final JTextArea comment =
            new JTextArea(4, 20);

    private final JProgressBar progress =
            new JProgressBar(0, 100);

    public ComponentsPanel() {

        setLayout(new BorderLayout(10, 15));
        setBackground(AppStyle.BG);
        setBorder(new EmptyBorder(20, 20, 20, 20));

        JLabel title = AppStyle.label("Тапсырыс параметрлері");
        title.setFont(AppStyle.BOLD.deriveFont(25f));

        add(title, BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        AppStyle.tabs(tabs);


        JPanel form = AppStyle.panel(
                new GridLayout(0, 1, 8, 8)
        );

        form.setBorder(new EmptyBorder(15, 15, 15, 15));

        // Компоненттерге стиль беру
        AppStyle.comboBox(food);
        AppStyle.checkBox(sauce);
        AppStyle.radioButton(delivery);
        AppStyle.radioButton(pickup);
        AppStyle.spinner(quantity);
        AppStyle.textArea(comment);
        AppStyle.progressBar(progress);

        // Бір нұсқаны таңдау
        ButtonGroup group = new ButtonGroup();
        group.add(delivery);
        group.add(pickup);

        form.add(AppStyle.label("Тағам түрі:"));
        form.add(food);
        form.add(sauce);

        JPanel radios = AppStyle.panel(
                new FlowLayout(FlowLayout.LEFT)
        );

        radios.add(delivery);
        radios.add(pickup);

        form.add(radios);
        form.add(AppStyle.label("Тағам саны:"));
        form.add(quantity);
        form.add(AppStyle.label("Қосымша пікір:"));
        form.add(AppStyle.scroll(comment));

        progress.setValue(0);
        form.add(progress);

        JButton submit = AppStyle.button("Submit", true);

        submit.addActionListener(e -> submit());

        form.add(submit);

        JPanel info = AppStyle.panel(new BorderLayout());

        JTextArea details = new JTextArea(
                "FOOD DELIVERY\n\n" +
                        "Жоба: Тамақ жеткізу қызметін басқару жүйесі\n\n" +
                        "1. Collections — ArrayList, HashMap, HashSet\n\n" +
                        "2. Multithreading — Thread, Runnable\n\n" +
                        "3. Design Pattern — Singleton\n\n" +
                        "4. SOLID — SRP, DIP\n\n" +
                        "5. Database — PostgreSQL, JDBC\n\n" +
                        "6. CRUD — Create, Read, Update, Delete\n\n" +
                        "7. GUI — Java Swing\n\n" +
                        "8. Interface — DataRepository\n\n" +
                        "9. Version Control — GitHub"
        );

        details.setEditable(false);
        AppStyle.textArea(details);

        info.add(AppStyle.scroll(details), BorderLayout.CENTER);

        tabs.addTab("Тапсырыс", AppStyle.scroll(form));
        tabs.addTab("Ақпарат", info);

        add(tabs, BorderLayout.CENTER);
    }

    // Енгізілген ақпаратты көрсету
    private void submit() {

        String message =
                "Тағам: " + food.getSelectedItem() +
                        "\nСоус: " + (sauce.isSelected() ? "Иә" : "Жоқ") +
                        "\nАлу түрі: " +
                        (delivery.isSelected() ? "Жеткізу" : "Өзі алып кету") +
                        "\nСаны: " + quantity.getValue() +
                        "\nПікір: " + comment.getText().trim();

        progress.setValue(100);

        JOptionPane.showMessageDialog(
                this,
                message,
                "Тапсырыс ақпараты",
                JOptionPane.INFORMATION_MESSAGE
        );
    }
}