package kz.fooddelivery;

import java.util.*;

public class TableConfig {

    public static final String[] TABLES = {
            "restaurants",
            "dishes",
            "customers",
            "orders",
            "deliveries"
    };

    public static final String[] NAMES = {
            "Мейрамханалар",
            "Тағамдар",
            "Клиенттер",
            "Тапсырыстар",
            "Жеткізулер"
    };

    public static final String[][] FIELDS = {
            {"name", "address"},
            {"restaurant_id", "name", "price"},
            {"full_name", "phone"},
            {"customer_id", "dish_id", "quantity"},
            {"order_id", "delivery_address", "status"}
    };

    public static final List<String> tableList =
            new ArrayList<>(Arrays.asList(TABLES));

    public static final Map<String, String[]> fieldMap =
            new HashMap<>();

    public static final Set<String> tableSet =
            new HashSet<>(tableList);

    static {
        for (int i = 0; i < TABLES.length; i++) {
            fieldMap.put(TABLES[i], FIELDS[i]);
        }
    }

    public static String getTable(int index) {
        return tableList.get(index);
    }

    public static String[] getFields(String table) {
        return fieldMap.get(table);
    }

    public static boolean isValidTable(String table) {
        return tableSet.contains(table);
    }
}