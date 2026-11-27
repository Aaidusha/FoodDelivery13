package kz.fooddelivery;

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
}