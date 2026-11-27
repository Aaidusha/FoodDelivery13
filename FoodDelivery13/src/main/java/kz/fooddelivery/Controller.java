package kz.fooddelivery;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.sql.SQLException;

public class Controller {

    private final DAO dao = new DAO();

    private final JFrame owner;
    private final JTable table;
    private final DefaultTableModel model;
    private final JComboBox<String> tableBox;
    private final JLabel countLabel;
    private final JLabel statusLabel;

    public Controller(JFrame owner,
                      JTable table,
                      DefaultTableModel model,
                      JComboBox<String> tableBox,
                      JLabel countLabel,
                      JLabel statusLabel) {

        this.owner = owner;
        this.table = table;
        this.model = model;
        this.tableBox = tableBox;
        this.countLabel = countLabel;
        this.statusLabel = statusLabel;
    }

    private String tableName() {
        return TableConfig.TABLES[tableBox.getSelectedIndex()];
    }

    // Деректерді жүктеу
    public void load() {

        try {
            int count = dao.load(tableName(), model);

            countLabel.setText(String.valueOf(count));
            statusLabel.setText("PostgreSQL қосылды");

        } catch (SQLException e) {
            statusLabel.setText("Дерекқор қатесі");
            error(e.getMessage());
        }
    }

    // Қосу
    public void add() {
        showForm(false);
    }

    // Өзгерту
    public void edit() {
        showForm(true);
    }

    private void showForm(boolean editing) {

        int selected = table.getSelectedRow();

        if (editing && selected == -1) {
            error("Алдымен жолды таңдаңыз!");
            return;
        }

        int row = editing
                ? table.convertRowIndexToModel(selected)
                : -1;

        int id = editing
                ? Integer.parseInt(model.getValueAt(row, 0).toString())
                : 0;

        String[] fields =
                TableConfig.FIELDS[tableBox.getSelectedIndex()];

        JPanel panel = AppStyle.panel(
                new GridLayout(fields.length, 2, 10, 10)
        );

        JTextField[] inputs = new JTextField[fields.length];

        for (int i = 0; i < fields.length; i++) {

            panel.add(AppStyle.label(fields[i]));

            inputs[i] = new JTextField(20);
            AppStyle.input(inputs[i]);

            if (editing) {
                Object value = model.getValueAt(row, i + 1);
                inputs[i].setText(value == null ? "" : value.toString());
            }

            panel.add(inputs[i]);
        }

        while (true) {

            int result = JOptionPane.showConfirmDialog(
                    owner,
                    panel,
                    editing ? "Өзгерту" : "Қосу",
                    JOptionPane.OK_CANCEL_OPTION
            );

            if (result != JOptionPane.OK_OPTION) {
                return;
            }

            Object[] values = new Object[fields.length];

            try {

                for (int i = 0; i < fields.length; i++) {

                    String value = inputs[i].getText().trim();

                    if (value.isEmpty()) {
                        throw new IllegalArgumentException(
                                fields[i] + " бос болмауы керек!"
                        );
                    }

                    if (fields[i].endsWith("_id")
                            || fields[i].equals("quantity")) {

                        int number = Integer.parseInt(value);

                        if (number <= 0) {
                            throw new NumberFormatException();
                        }

                        values[i] = number;

                    } else if (fields[i].equals("price")) {

                        BigDecimal price = new BigDecimal(value);

                        if (price.signum() <= 0) {
                            throw new NumberFormatException();
                        }

                        values[i] = price;

                    } else {
                        values[i] = value;
                    }
                }

                int count;

                if (editing) {
                    count = dao.edit(tableName(), fields, values, id);
                } else {
                    count = dao.add(tableName(), fields, values);
                }

                if (count > 0) {
                    JOptionPane.showMessageDialog(owner, "Сәтті сақталды!");
                } else {
                    error("Жазба табылмады!");
                }

                load();
                return;

            } catch (NumberFormatException e) {
                error("Дұрыс оң сан енгізіңіз!");

            } catch (IllegalArgumentException e) {
                error(e.getMessage());

            } catch (SQLException e) {
                error(e.getMessage());
            }
        }
    }

    // Жою
    public void delete() {

        int selected = table.getSelectedRow();

        if (selected == -1) {
            error("Жолды таңдаңыз!");
            return;
        }

        int row = table.convertRowIndexToModel(selected);

        int id = Integer.parseInt(
                model.getValueAt(row, 0).toString()
        );

        int answer = JOptionPane.showConfirmDialog(
                owner,
                "Жазбаны жоясыз ба?",
                "Растау",
                JOptionPane.YES_NO_OPTION
        );

        if (answer != JOptionPane.YES_OPTION) {
            return;
        }

        try {

            int count = dao.delete(tableName(), id);

            if (count > 0) {
                JOptionPane.showMessageDialog(owner, "Жазба жойылды!");
            } else {
                error("Жазба табылмады!");
            }

            load();

        } catch (SQLException e) {
            error(e.getMessage());
        }
    }

    private void error(String message) {

        JOptionPane.showMessageDialog(
                owner,
                message,
                "Қате",
                JOptionPane.ERROR_MESSAGE
        );
    }
}