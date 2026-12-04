package kz.fooddelivery;

import javax.swing.*;
import javax.swing.table.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.*;
import java.awt.*;

public class Dashboard extends JFrame {

    private final CardLayout cardLayout = new CardLayout();

    private final JPanel pages =
            AppStyle.panel(cardLayout);

    private final JComboBox<String> tableBox =
            new JComboBox<>(TableConfig.NAMES);

    private final DefaultTableModel model =
            new DefaultTableModel() {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };

    private final JTable table = new JTable(model);

    private final TableRowSorter<DefaultTableModel> sorter =
            new TableRowSorter<>(model);

    private final JTextField searchField =
            new JTextField(18);

    private final JLabel countLabel = new JLabel("0");
    private final JLabel visibleCount = new JLabel("0 жазба");
    private final JLabel statusLabel = new JLabel("PostgreSQL");

    private final Controller controller;

    public Dashboard() {

        super("Food Delivery | Басқару панелі");

        setSize(1150, 750);
        setMinimumSize(new Dimension(900, 600));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        controller = new Controller(
                this,
                table,
                model,
                tableBox,
                countLabel,
                statusLabel,
                new DAO()
        );

        JPanel root = AppStyle.panel(
                new BorderLayout(15, 15)
        );

        root.setBorder(new EmptyBorder(15, 15, 15, 15));
        setContentPane(root);

        // Бүйірлік мәзір
        JPanel sidebar = AppStyle.panel(new BorderLayout());

        sidebar.setBackground(AppStyle.SIDEBAR);
        sidebar.setPreferredSize(new Dimension(190, 0));
        sidebar.setBorder(new EmptyBorder(15, 10, 15, 10));

        JLabel logo = AppStyle.label("FOOD DELIVERY");
        sidebar.add(logo, BorderLayout.NORTH);

        JPanel menu = AppStyle.panel(
                new GridLayout(0, 1, 8, 8)
        );

        menu.setOpaque(false);

        JButton dashboardButton =
                AppStyle.button("Басқару панелі", true);

        JButton componentsButton =
                AppStyle.button("Компоненттер", false);

        menu.add(dashboardButton);
        menu.add(componentsButton);

        JPanel menuWrapper = new JPanel(new BorderLayout());

        menuWrapper.setOpaque(false);
        menuWrapper.setBorder(new EmptyBorder(25, 0, 0, 0));
        menuWrapper.add(menu, BorderLayout.NORTH);

        sidebar.add(menuWrapper, BorderLayout.CENTER);
        root.add(sidebar, BorderLayout.WEST);

        // Беттерді қосу
        pages.add(createDashboard(), "dashboard");
        pages.add(new ComponentsPanel(), "components");

        root.add(pages, BorderLayout.CENTER);

        dashboardButton.addActionListener(
                e -> cardLayout.show(pages, "dashboard")
        );

        componentsButton.addActionListener(
                e -> cardLayout.show(pages, "components")
        );

        model.addTableModelListener(e ->
                SwingUtilities.invokeLater(this::search)
        );

        controller.load();
        search();
    }

    private JPanel createDashboard() {

        JPanel panel = AppStyle.panel(
                new BorderLayout(10, 15)
        );

        JLabel title = AppStyle.label("Тамақ жеткізу қызметі");

        title.setFont(AppStyle.BOLD.deriveFont(28f));

        JPanel top = AppStyle.panel(
                new BorderLayout(0, 15)
        );

        top.add(title, BorderLayout.NORTH);

        // Статистика
        JPanel cards = AppStyle.panel(
                new GridLayout(1, 3, 10, 10)
        );

        cards.add(AppStyle.statCard(
                "ЖАЗБАЛАР САНЫ", countLabel
        ));

        cards.add(AppStyle.statCard(
                "КЕСТЕЛЕР", new JLabel("5")
        ));

        cards.add(AppStyle.statCard(
                "ДЕРЕКҚОР", new JLabel("PostgreSQL")
        ));

        top.add(cards, BorderLayout.CENTER);

        // Кестені таңдау және іздеу
        JPanel toolbar = AppStyle.panel(
                new FlowLayout(FlowLayout.LEFT)
        );

        AppStyle.comboBox(tableBox);
        AppStyle.input(searchField);

        toolbar.add(AppStyle.label("Кесте:"));
        toolbar.add(tableBox);
        toolbar.add(AppStyle.label("Іздеу:"));
        toolbar.add(searchField);

        top.add(toolbar, BorderLayout.SOUTH);
        panel.add(top, BorderLayout.NORTH);

        // Кесте
        AppStyle.table(table);

        table.setRowSorter(sorter);

        table.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION
        );

        panel.add(
                AppStyle.scroll(table),
                BorderLayout.CENTER
        );

        // Батырмалар
        JPanel footer = AppStyle.panel(new BorderLayout());

        JPanel buttons = AppStyle.panel(
                new FlowLayout(FlowLayout.RIGHT)
        );

        JButton add = AppStyle.button("+ Қосу", true);
        JButton edit = AppStyle.button("Өзгерту", false);
        JButton delete = AppStyle.button("Жою", false);
        JButton refresh = AppStyle.button("Жаңарту", false);
        table.addPropertyChangeListener("enabled", e -> {
            boolean enabled = table.isEnabled();

            add.setEnabled(enabled);
            edit.setEnabled(enabled);
            delete.setEnabled(enabled);
        });
        buttons.add(add);
        buttons.add(edit);
        buttons.add(delete);
        buttons.add(refresh);

        footer.add(buttons, BorderLayout.EAST);
        footer.add(visibleCount, BorderLayout.WEST);
        footer.add(statusLabel, BorderLayout.SOUTH);

        panel.add(footer, BorderLayout.SOUTH);

        // Controller әдістерін шақыру
        add.addActionListener(e -> {
            controller.add();
            search();
        });

        edit.addActionListener(e -> {
            controller.edit();
            search();
        });

        delete.addActionListener(e -> {
            controller.delete();
            search();
        });

        refresh.addActionListener(e -> {
            controller.load();
            search();
        });

        tableBox.addActionListener(e -> {
            controller.load();
            search();
        });

        // Іздеу
        searchField.getDocument().addDocumentListener(
                new DocumentListener() {

                    public void insertUpdate(DocumentEvent e) {
                        search();
                    }

                    public void removeUpdate(DocumentEvent e) {
                        search();
                    }

                    public void changedUpdate(DocumentEvent e) {
                        search();
                    }
                }
        );

        return panel;
    }

    private void search() {

        TableSearch.apply(
                searchField,
                sorter,
                table,
                visibleCount
        );
    }
}