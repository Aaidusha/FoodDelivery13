
package kz.fooddelivery;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.math.BigDecimal;
import java.sql.*;
import java.util.regex.Pattern;
import java.util.StringJoiner;

public class Dashboard extends JFrame {
    private static final Color BG = new Color(255, 247, 250);
    private static final Color WHITE = Color.WHITE;
    private static final Color PINK = new Color(199, 120, 153);
    private static final Color PALE = new Color(250, 229, 238);
    private static final Color DARK = new Color(76, 53, 65);
    private static final Color MUTED = new Color(139, 110, 125);

    private final String[] tables = {
            "restaurants", "dishes", "customers",
            "orders", "deliveries"
    };

    private final String[] names = {
            "Мейрамханалар", "Тағамдар", "Клиенттер",
            "Тапсырыстар", "Жеткізулер"
    };

    private final String[][] fields = {
            {"name", "address"},
            {"restaurant_id", "name", "price"},
            {"full_name", "phone"},
            {"customer_id", "dish_id", "quantity"},
            {"order_id", "delivery_address", "status"}
    };

    private final JComboBox<String> tableBox =
            new JComboBox<>(names);

    private final DefaultTableModel model =
            new DefaultTableModel() {
                @Override
                public boolean isCellEditable(int row, int col) {
                    return false;
                }
            };

    private final JTable dataTable = new JTable(model);
    private final TableRowSorter<DefaultTableModel> sorter =
            new TableRowSorter<>(model);

    private final JTextField searchField = new JTextField(19);
    private final JLabel countLabel = new JLabel("0 жазба");
    private final JLabel summaryCount = new JLabel("0");
    private final JLabel statusLabel =
            new JLabel("PostgreSQL байланысы тексерілуде...");

    public Dashboard() {
        super("Food Delivery | Басқару панелі");

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1080, 710);
        setMinimumSize(new Dimension(850, 570));
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout(0, 18));
        root.setBackground(BG);
        root.setBorder(new EmptyBorder(25, 30, 22, 30));
        setContentPane(root);

        // Тақырып
        JPanel top = new JPanel(new BorderLayout(0, 18));
        top.setOpaque(false);

        JPanel heading = new JPanel(new BorderLayout());
        heading.setOpaque(false);

        JPanel headingText = new JPanel();
        headingText.setOpaque(false);
        headingText.setLayout(
                new BoxLayout(headingText, BoxLayout.Y_AXIS)
        );

        JLabel kicker =
                new JLabel("FOOD DELIVERY  /  DASHBOARD");
        kicker.setFont(new Font("SansSerif", Font.BOLD, 12));
        kicker.setForeground(PINK);

        JLabel title = new JLabel("Тамақ жеткізу қызметі");
        title.setFont(new Font("SansSerif", Font.BOLD, 29));
        title.setForeground(DARK);

        JLabel subtitle =
                new JLabel("Мәліметтерді басқару панелі");
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 13));
        subtitle.setForeground(MUTED);

        headingText.add(kicker);
        headingText.add(Box.createVerticalStrut(5));
        headingText.add(title);
        headingText.add(Box.createVerticalStrut(4));
        headingText.add(subtitle);

        heading.add(headingText, BorderLayout.WEST);

        JLabel icon = new JLabel("  ♡  ", SwingConstants.CENTER);
        icon.setOpaque(true);
        icon.setBackground(PALE);
        icon.setForeground(PINK);
        icon.setFont(new Font("SansSerif", Font.BOLD, 30));
        heading.add(icon, BorderLayout.EAST);

        top.add(heading, BorderLayout.NORTH);

        // Статистика
        JPanel cards = new JPanel(new GridLayout(1, 3, 14, 0));
        cards.setOpaque(false);

        cards.add(statCard("ЖАЗБАЛАР САНЫ", summaryCount));
        cards.add(statCard("КЕСТЕЛЕР", new JLabel("5")));
        cards.add(statCard("ДЕРЕКҚОР", new JLabel("PostgreSQL")));

        top.add(cards, BorderLayout.SOUTH);
        root.add(top, BorderLayout.NORTH);

        // Негізгі кесте
        JPanel center = new JPanel(new BorderLayout(0, 15));
        center.setBackground(WHITE);
        center.setBorder(new CompoundBorder(
                new LineBorder(PALE, 1, true),
                new EmptyBorder(19, 19, 16, 19)
        ));

        JPanel toolbar = new JPanel(new BorderLayout(10, 0));
        toolbar.setOpaque(false);

        JPanel left = new JPanel(
                new FlowLayout(FlowLayout.LEFT, 9, 0)
        );
        left.setOpaque(false);

        JLabel section = new JLabel("Кесте");
        section.setFont(new Font("SansSerif", Font.BOLD, 14));
        section.setForeground(DARK);

        left.add(section);
        tableBox.setPreferredSize(new Dimension(180, 34));
        tableBox.setBackground(WHITE);
        left.add(tableBox);

        toolbar.add(left, BorderLayout.WEST);

        JPanel right = new JPanel(
                new FlowLayout(FlowLayout.RIGHT, 8, 0)
        );
        right.setOpaque(false);

        JLabel searchLabel = new JLabel("Іздеу:");
        searchLabel.setForeground(MUTED);
        right.add(searchLabel);

        searchField.setPreferredSize(new Dimension(210, 34));
        searchField.setBorder(new CompoundBorder(
                new LineBorder(PALE, 2, true),
                new EmptyBorder(4, 10, 4, 10)
        ));

        right.add(searchField);
        toolbar.add(right, BorderLayout.EAST);
        center.add(toolbar, BorderLayout.NORTH);

        // JTable без тікелей өзгерту
        dataTable.setFont(new Font("SansSerif", Font.PLAIN, 13));
        dataTable.setForeground(DARK);
        dataTable.setBackground(WHITE);
        dataTable.setSelectionBackground(PALE);
        dataTable.setSelectionForeground(DARK);
        dataTable.setRowHeight(36);
        dataTable.setShowVerticalLines(false);
        dataTable.setGridColor(new Color(247, 235, 241));
        dataTable.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION
        );
        dataTable.setRowSorter(sorter);

        JTableHeader header = dataTable.getTableHeader();
        header.setFont(new Font("SansSerif", Font.BOLD, 13));
        header.setBackground(PALE);
        header.setForeground(DARK);
        header.setPreferredSize(new Dimension(0, 40));

        JScrollPane scroll = new JScrollPane(dataTable);
        scroll.setBorder(new LineBorder(PALE, 1));
        scroll.getViewport().setBackground(WHITE);
        center.add(scroll, BorderLayout.CENTER);

        // Батырмалар
        JPanel footer = new JPanel(new BorderLayout());
        footer.setOpaque(false);
        countLabel.setForeground(MUTED);
        footer.add(countLabel, BorderLayout.WEST);

        JPanel buttons = new JPanel(
                new FlowLayout(FlowLayout.RIGHT, 9, 0)
        );
        buttons.setOpaque(false);

        JButton addButton = button("+ Қосу", true);
        JButton editButton = button("Өзгерту", false);
        JButton deleteButton = button("Жою", false);
        JButton refreshButton = button("↻ Жаңарту", false);

        buttons.add(addButton);
        buttons.add(editButton);
        buttons.add(deleteButton);
        buttons.add(refreshButton);

        footer.add(buttons, BorderLayout.EAST);
        center.add(footer, BorderLayout.SOUTH);
        root.add(center, BorderLayout.CENTER);

        statusLabel.setForeground(MUTED);
        statusLabel.setFont(
                new Font("SansSerif", Font.PLAIN, 12)
        );
        root.add(statusLabel, BorderLayout.SOUTH);

        // Батырмаларды іске қосу
        tableBox.addActionListener(e -> loadData());
        refreshButton.addActionListener(e -> loadData());
        addButton.addActionListener(e -> showForm(false));
        editButton.addActionListener(e -> showForm(true));
        deleteButton.addActionListener(e -> deleteRecord());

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

        loadData();
    }

    // Статистика карточкасы
    private JPanel statCard(String caption, JLabel value) {
        JPanel card = new JPanel(new BorderLayout(0, 7));
        card.setBackground(WHITE);
        card.setBorder(new CompoundBorder(
                new LineBorder(PALE, 1, true),
                new EmptyBorder(13, 18, 13, 18)
        ));

        JLabel label = new JLabel(caption);
        label.setFont(new Font("SansSerif", Font.BOLD, 11));
        label.setForeground(MUTED);

        value.setFont(new Font("SansSerif", Font.BOLD, 23));
        value.setForeground(PINK);

        card.add(label, BorderLayout.NORTH);
        card.add(value, BorderLayout.CENTER);
        return card;
    }

    // Қызғылт батырмалар
    private JButton button(String text, boolean primary) {
        JButton button = new JButton(text);
        button.setFont(new Font("SansSerif", Font.BOLD, 12));
        button.setBackground(primary ? PINK : PALE);
        button.setForeground(primary ? WHITE : DARK);
        button.setFocusPainted(false);
        button.setOpaque(true);
        button.setBorder(
                new EmptyBorder(10, 15, 10, 15)
        );
        button.setCursor(
                Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
        );
        return button;
    }

    private int selectedTable() {
        return tableBox.getSelectedIndex();
    }

    // Іздеу
    private void search() {
        String value = searchField.getText().trim();

        sorter.setRowFilter(value.isEmpty()
                ? null
                : RowFilter.regexFilter(
                "(?i)" + Pattern.quote(value)
        ));

        countLabel.setText(
                "Көрсетілген жазбалар: " + dataTable.getRowCount()
        );
    }

    // PostgreSQL деректерін оқу
    private void loadData() {
        String table = tables[selectedTable()];

        model.setRowCount(0);
        model.setColumnCount(0);

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(
                     "SELECT * FROM " + table + " ORDER BY id"
             );
             ResultSet rs = stmt.executeQuery()) {

            ResultSetMetaData meta = rs.getMetaData();

            for (int i = 1; i <= meta.getColumnCount(); i++) {
                model.addColumn(meta.getColumnLabel(i));
            }

            int count = 0;

            while (rs.next()) {
                Object[] row =
                        new Object[meta.getColumnCount()];

                for (int i = 1; i <= row.length; i++) {
                    row[i - 1] = rs.getObject(i);
                }

                model.addRow(row);
                count++;
            }

            summaryCount.setText(String.valueOf(count));
            countLabel.setText(
                    "Көрсетілген жазбалар: " +
                            dataTable.getRowCount()
            );

            statusLabel.setText(
                    "● PostgreSQL қосылды  •  " +
                            table + " кестесі жаңартылды"
            );

        } catch (SQLException e) {
            statusLabel.setText("● Дерекқор қатесі");
            error("Дерекқор қатесі: " + e.getMessage());
        }
    }

    // Қосу және өзгерту формасы
    private void showForm(boolean editing) {
        int tableIndex = selectedTable();
        String table = tables[tableIndex];
        String[] columns = fields[tableIndex];

        int selected = dataTable.getSelectedRow();

        if (editing && selected == -1) {
            error("Алдымен жолды таңдаңыз!");
            return;
        }

        int row = editing
                ? dataTable.convertRowIndexToModel(selected)
                : -1;

        int id = editing
                ? Integer.parseInt(
                model.getValueAt(row, 0).toString()
        )
                : 0;

        JPanel panel = new JPanel(
                new GridLayout(columns.length, 2, 12, 12)
        );

        panel.setBorder(
                new EmptyBorder(14, 10, 10, 10)
        );
        panel.setBackground(BG);

        JTextField[] inputs =
                new JTextField[columns.length];

        for (int i = 0; i < columns.length; i++) {
            JLabel label = new JLabel(columns[i] + ":");
            label.setForeground(DARK);
            panel.add(label);

            inputs[i] = new JTextField(22);

            if (editing) {
                Object value = model.getValueAt(row, i + 1);
                inputs[i].setText(
                        value == null ? "" : value.toString()
                );
            }

            panel.add(inputs[i]);
        }

        while (true) {
            int result = JOptionPane.showConfirmDialog(
                    this,
                    panel,
                    editing ? "Жазбаны өзгерту" : "Жаңа жазба қосу",
                    JOptionPane.OK_CANCEL_OPTION,
                    JOptionPane.PLAIN_MESSAGE
            );

            if (result != JOptionPane.OK_OPTION) {
                return;
            }

            Object[] values = new Object[columns.length];
            boolean valid = true;

            for (int i = 0; i < columns.length; i++) {
                String value = inputs[i].getText().trim();

                if (value.isEmpty()) {
                    error(columns[i] + " бос болмауы керек!");
                    valid = false;
                    break;
                }

                try {
                    if (columns[i].endsWith("_id")
                            || columns[i].equals("quantity")) {

                        int n = Integer.parseInt(value);

                        if (n <= 0) {
                            throw new NumberFormatException();
                        }

                        values[i] = n;

                    } else if (columns[i].equals("price")) {
                        BigDecimal p = new BigDecimal(value);

                        if (p.compareTo(BigDecimal.ZERO) <= 0) {
                            throw new NumberFormatException();
                        }

                        values[i] = p;

                    } else {
                        values[i] = value;
                    }

                } catch (NumberFormatException e) {
                    error(columns[i] + ": оң сан енгізіңіз!");
                    valid = false;
                    break;
                }
            }

            if (!valid) {
                continue;
            }

            String sql;

            if (editing) {
                StringJoiner setters =
                        new StringJoiner(", ");

                for (String col : columns) {
                    setters.add(col + "=?");
                }

                sql = "UPDATE " + table +
                        " SET " + setters +
                        " WHERE id=?";

            } else {
                StringJoiner names =
                        new StringJoiner(", ");
                StringJoiner marks =
                        new StringJoiner(", ");

                for (String col : columns) {
                    names.add(col);
                    marks.add("?");
                }

                sql = "INSERT INTO " + table +
                        "(" + names + ") VALUES (" +
                        marks + ")";
            }

            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement stmt =
                         conn.prepareStatement(sql)) {

                for (int i = 0; i < values.length; i++) {
                    stmt.setObject(i + 1, values[i]);
                }

                if (editing) {
                    stmt.setInt(values.length + 1, id);
                }

                int count = stmt.executeUpdate();

                if (count > 0) {
                    JOptionPane.showMessageDialog(
                            this, "Сәтті сақталды!"
                    );
                    loadData();
                } else {
                    error("Жазба табылмады!");
                }

                return;

            } catch (SQLException e) {
                error("SQL қатесі: " + e.getMessage());
                return;
            }
        }
    }

    // Жазбаны жою
    private void deleteRecord() {
        int selected = dataTable.getSelectedRow();

        if (selected == -1) {
            error("Жойылатын жолды таңдаңыз!");
            return;
        }

        int row =
                dataTable.convertRowIndexToModel(selected);

        int id = Integer.parseInt(
                model.getValueAt(row, 0).toString()
        );

        int answer = JOptionPane.showConfirmDialog(
                this,
                "ID " + id + " жазбасын жоясыз ба?",
                "Жоюды растау",
                JOptionPane.YES_NO_OPTION
        );

        if (answer != JOptionPane.YES_OPTION) {
            return;
        }

        String sql = "DELETE FROM " +
                tables[selectedTable()] + " WHERE id=?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt =
                     conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            int count = stmt.executeUpdate();

            if (count > 0) {
                JOptionPane.showMessageDialog(
                        this, "Жазба жойылды!"
                );
                loadData();
            } else {
                error("Жазба табылмады!");
            }

        } catch (SQLException e) {
            error("SQL қатесі: " + e.getMessage());
        }
    }

    // Қате туралы хабарлама
    private void error(String message) {
        JOptionPane.showMessageDialog(
                this,
                message,
                "Қате",
                JOptionPane.ERROR_MESSAGE
        );
    }
}
