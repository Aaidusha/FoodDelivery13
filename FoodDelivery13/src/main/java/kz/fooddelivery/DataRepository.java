package kz.fooddelivery;

import java.sql.SQLException;

public interface DataRepository {

    TableData load(String table)
            throws SQLException;

    int add(String table, String[] fields, Object[] values)
            throws SQLException;

    int edit(String table, String[] fields, Object[] values, int id)
            throws SQLException;

    int delete(String table, int id)
            throws SQLException;
}