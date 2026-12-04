package kz.fooddelivery;

import java.util.ArrayList;
import java.util.List;

public class TableData {

    private final List<String> columns = new ArrayList<>();

    private final List<Object[]> rows = new ArrayList<>();

    public List<String> getColumns() {
        return columns;
    }

    public List<Object[]> getRows() {
        return rows;
    }

    public void addColumn(String column) {
        columns.add(column);
    }

    public void addRow(Object[] row) {
        rows.add(row);
    }

    public int getCount() {
        return rows.size();
    }
}
