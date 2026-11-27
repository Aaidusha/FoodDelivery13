package kz.fooddelivery;

import java.sql.*;
import java.util.StringJoiner;
import javax.swing.table.DefaultTableModel;

public class DAO {

    public int load(String table, DefaultTableModel model)
            throws SQLException {

        model.setRowCount(0);
        model.setColumnCount(0);

        String sql = "SELECT * FROM " + table + " ORDER BY id";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            ResultSetMetaData meta = rs.getMetaData();
            int columns = meta.getColumnCount();

            for (int i = 1; i <= columns; i++) {
                model.addColumn(meta.getColumnLabel(i));
            }

            while (rs.next()) {
                Object[] row = new Object[columns];

                for (int i = 0; i < columns; i++) {
                    row[i] = rs.getObject(i + 1);
                }

                model.addRow(row);
            }

            return model.getRowCount();
        }
    }

    public int add(String table, String[] fields,
                   Object[] values) throws SQLException {

        StringJoiner marks = new StringJoiner(", ");

        for (String field : fields) {
            marks.add("?");
        }

        String sql = "INSERT INTO " + table +
                " (" + String.join(", ", fields) +
                ") VALUES (" + marks + ")";

        return execute(sql, values);
    }

    public int edit(String table, String[] fields,
                    Object[] values, int id) throws SQLException {

        StringJoiner setters = new StringJoiner(", ");

        for (String field : fields) {
            setters.add(field + "=?");
        }

        String sql = "UPDATE " + table +
                " SET " + setters + " WHERE id=?";

        Object[] params = new Object[values.length + 1];

        System.arraycopy(values, 0, params, 0, values.length);
        params[values.length] = id;

        return execute(sql, params);
    }

    public int delete(String table, int id)
            throws SQLException {

        return execute(
                "DELETE FROM " + table + " WHERE id=?",
                new Object[]{id}
        );
    }

    private int execute(String sql, Object[] values)
            throws SQLException {

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            for (int i = 0; i < values.length; i++) {
                ps.setObject(i + 1, values[i]);
            }

            return ps.executeUpdate();
        }
    }
}
