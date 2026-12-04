package kz.fooddelivery;

import java.sql.*;
import java.util.StringJoiner;


public class DAO implements DataRepository {
    private void validateTable(String table) throws SQLException {
        if (!TableConfig.isValidTable(table)) {
            throw new SQLException("Кесте табылмады!");
        }
    }

    @Override
    public TableData load(String table) throws SQLException {

        validateTable(table);

        TableData data = new TableData();

        String sql = "SELECT * FROM " + table + " ORDER BY id";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            ResultSetMetaData meta = rs.getMetaData();
            int columns = meta.getColumnCount();

            for (int i = 1; i <= columns; i++) {
                data.addColumn(meta.getColumnLabel(i));
            }

            while (rs.next()) {

                Object[] row = new Object[columns];

                for (int i = 0; i < columns; i++) {
                    row[i] = rs.getObject(i + 1);
                }

                data.addRow(row);
            }

            return data;
        }
    }
    public int add(String table, String[] fields,
                   Object[] values) throws SQLException {
        validateTable(table);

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
        validateTable(table);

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
        validateTable(table);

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
