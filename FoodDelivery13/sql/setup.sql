-- Run this script in a PostgreSQL database named food_delivery_db.
CREATE TABLE IF NOT EXISTS restaurants (id SERIAL PRIMARY KEY, name VARCHAR(120) NOT NULL, address VARCHAR(200) NOT NULL);
CREATE TABLE IF NOT EXISTS customers (id SERIAL PRIMARY KEY, full_name VARCHAR(120) NOT NULL, phone VARCHAR(30) NOT NULL);
CREATE TABLE IF NOT EXISTS dishes (id SERIAL PRIMARY KEY, restaurant_id INT NOT NULL REFERENCES restaurants(id), name VARCHAR(120) NOT NULL, price NUMERIC(10,2) NOT NULL CHECK (price >= 0));
CREATE TABLE IF NOT EXISTS orders (id SERIAL PRIMARY KEY, customer_id INT NOT NULL REFERENCES customers(id), dish_id INT NOT NULL REFERENCES dishes(id), quantity INT NOT NULL CHECK (quantity > 0), created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP);
CREATE TABLE IF NOT EXISTS deliveries (id SERIAL PRIMARY KEY, order_id INT NOT NULL UNIQUE REFERENCES orders(id), delivery_address VARCHAR(200) NOT NULL, status VARCHAR(30) NOT NULL DEFAULT 'Жаңа');
INSERT INTO restaurants(name,address) VALUES ('Алматы Асханасы','Алматы, Абая 10'),('Burger House','Алматы, Толе би 55');
INSERT INTO customers(full_name,phone) VALUES ('Айзере Ергеш','87011234567'),('Медина Нур','87029876543');
INSERT INTO dishes(restaurant_id,name,price) VALUES (1,'Палау',2500),(1,'Манты',2200),(2,'Бургер',3200);
INSERT INTO orders(customer_id,dish_id,quantity) VALUES (1,1,2),(2,3,1);
INSERT INTO deliveries(order_id,delivery_address,status) VALUES (1,'Алматы, Сатпаева 20','Жолда'),(2,'Алматы, Абая 80','Жаңа');
