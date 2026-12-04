package kz.fooddelivery;

import java.math.BigDecimal;

public class DataValidator {

    public static Object validate(String field, String value) {

        value = value.trim();

        if (value.isEmpty()) {
            throw new IllegalArgumentException(
                    field + " бос болмауы керек!"
            );
        }

        if (field.endsWith("_id") || field.equals("quantity")) {

            int number = Integer.parseInt(value);

            if (number <= 0) {
                throw new NumberFormatException();
            }

            return number;
        }

        if (field.equals("price")) {

            BigDecimal price = new BigDecimal(value);

            if (price.signum() <= 0) {
                throw new NumberFormatException();
            }

            return price;
        }

        return value;
    }
}
