# 13-нұсқа: Тамақ жеткізу қызметі — PostgreSQL + JDBC

## Іске қосу
1. PostgreSQL-де `food_delivery_db` атты жаңа деректер қорын құрыңыз (DataGrip немесе pgAdmin).
2. Осы деректер қорында `sql/setup.sql` файлын **бір рет** орындаңыз. Қайта орындасаңыз, мысал деректер қайталанады.
3. IntelliJ IDEA → Open → `FoodDelivery13` бумасын таңдаңыз. Maven жүктелуін күтіңіз. JDK 17 немесе жоғары болуы керек.
4. `src/main/java/kz/fooddelivery/DBConnection.java` ішінде `PASSWORD` мәнін өз PostgreSQL құпиясөзіңізге ауыстырыңыз. Қажет болса USER/URL өзгертіңіз.
5. `Main.java` → Run. Мәзірден кестені, кейін CRUD әрекетін таңдаңыз.

## Жоба мазмұны
- 5 байланысқан кесте; PRIMARY KEY, FOREIGN KEY, CHECK, UNIQUE
- 5 кестенің барлығына Create, Read, Update, Delete және ID бойынша іздеу
- PreparedStatement, SQLException, try-with-resources, консольдік мәзір

## Тексеру үлгісі
Мәзірде `2` (Тағамдар) → `2` (барлығын көру) → `1` (қосу) → `3` (ID іздеу) → `4` (өзгерту) → `5` (жою).

Ескерту: байланысқан жазбаны жойғанда PostgreSQL FOREIGN KEY шектеуіне байланысты жоюға рұқсат бермеуі мүмкін. Алдымен тәуелді жазбаларды жойыңыз.
