package kz.fooddelivery;

import javax.swing.*;
import javax.swing.table.*;
import java.util.regex.Pattern;

public class TableSearch {

    public static void apply(
            JTextField field,
            TableRowSorter<DefaultTableModel> sorter,
            JTable table,
            JLabel count) {

        String value = field.getText().trim();

        sorter.setRowFilter(
                value.isEmpty()
                        ? null
                        : RowFilter.regexFilter(
                        "(?i)" + Pattern.quote(value))
        );

        count.setText(
                "Көрсетілген жазбалар: " + table.getRowCount()
        );
    }
}