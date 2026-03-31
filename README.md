# Projektová implementace: RetailPulse Analytics

Tento dokument nastiňuje konkrétní technickou implementaci projektu E-commerce Sales Tracker, zmapovanou specificky pro požadavky předmětu Enterprise Applications (LS 2025/2026).

**Dataset:** [E-commerce Sales Transactions Dataset](https://www.kaggle.com/datasets/miadul/e-commerce-sales-transactions-dataset)

## 🛠️ Základní technologie a infrastruktura

* **Framework:** Java 17 (Amazon Corretto 17) se Spring Boot 3.x.
* **Sestavení (Build tool):** Gradle.
* **IDE:** IntelliJ IDEA.
* **Databáze:** PostgreSQL 16.
* **Migrace:** Flyway nebo Liquibase pro verzování schématu.
* **Kontejnerizace:** Docker Compose spravující čtyři služby: `db`, `keycloak`, `backend` a `frontend`.

---

## 🗄️ Databázové schéma (6 tabulek)

Schéma je rozděleno na interní systémovou část pro zabezpečení a doménovou část pro analýzu dat z e-shopu.

### A. Interní správa (Uživatelé a OAuth2)
* **`users`:** Ukládá `user_id`, `username`, `email`, `password_hash` a `role`. Tato tabulka slouží pro integraci s Keycloak/OAuth2 a správu přístupových práv k aplikaci.

### B. Doménová data (E-commerce Dataset)
Pro splnění požadavku na normalizaci a komplexitu bylo ploché CSV rozděleno do následujících tabulek:
* **`customers`:** Ukládá `customer_id`, `gender`, `age` a `region`.
* **`products`:** Ukládá `product_id`, `category` a `base_price`.
* **`orders`:** Ukládá `order_id`, `customer_id`, `order_date` a `payment_method`.
* **`order_items`:** Ukládá propojení mezi `order_id` a `product_id`, včetně `quantity`, `discount_applied` a `total_amount`.
* **`shipping_details`:** Ukládá `order_id`, `shipping_cost`, `delivery_time_days` a stav `returned`.

---

## 📥 Skript pro import dat

Třída `CsvImportService.java` bude implementována pomocí knihovny OpenCSV.

* **Funkcionalita:** Zpracovává 34 500 řádků z datasetu E-commerce.
* **Logika:**
    * Čte řádek jako pole typu `String`.
    * Kontroluje, zda `Customer` nebo `Product` již existuje v lokální struktuře `HashMap`, aby se zabránilo duplicitním zápisům do databáze (princip DRY).
    * Dávkově ukládá entity každých 1 000 řádků pro optimalizaci paměťového výkonu.

---

## 🧮 Výpočty v Javě (Business logika)

Tyto metody splňují požadavek na složité operace na straně Javy bez využití SQL agregačních funkcí (`SUM`, `AVG`).

| Výpočet | Popis logiky |
| :--- | :--- |
| **Regional Profitability** | Iteruje přes všechny `orders` pro daný region; aplikuje vícenásobné podmínky `if` pro odečtení `shipping_cost` a ztrát ze stavu `returned` od `total_amount`. |
| **Loyalty Tiering** | Iteruje přes seznam objektů `Customer`; využívá vnořené cykly pro výpočet počtu objednávek a celkové útraty k přiřazení statusu "Gold", "Silver" nebo "Bronze". |
| **Discount Efficiency** | Počítá průměrnou ztrátu tržeb na kategorii iterací přes `order_items` a porovnáním výpočtu `price` * `quantity` vůči `total_amount`. |
| **Delivery Latency** | Počítá vážený průměr `delivery_time_days`, ignoruje horních 5 % odchylek pomocí řadicího algoritmu a cyklu. |
| **Return Risk Score** | Analyzuje příznaky `returned` vůči `customer_age` a `category` k identifikaci vysoce rizikových segmentů pomocí vícenásobných logických větvení. |
| **Customer Lifetime Value (CLV)** | Prochází historii nákupů zákazníka a pomocí váženého algoritmu zohledňuje četnost a hodnotu minulých `orders` pro predikci budoucí hodnoty zákazníka. |
| **Seasonal Trend Analysis** | Seskupuje pole `total_amount` z tabulky `order_items` podle měsíce (na základě `order_date`) a počítá exponenciální klouzavý průměr (EMA) pro detekci výkyvů a anomálií v prodejích. |

---

## 🌐 API Endpointy (15+ vyžadováno)

Dokumentace poskytována přes Swagger/OpenAPI na adrese `/swagger-ui.html`.

### Analytics Controller (GET)

* `GET /api/v1/analytics/profit/{region}` – Vrací regionální ziskovost.
* `GET /api/v1/analytics/top-customers` – Vrací seznam zákazníků v úrovni "Gold".
* `GET /api/v1/analytics/category-performance` – Vrací metriky efektivity slev.
* `GET /api/v1/analytics/delivery-report` – Vrací statistiky zpoždění na základě regionu.
* `GET /api/v1/analytics/risk-assessment` – Vrací skóre rizika vrácení zboží.
* `GET /api/v1/analytics/clv/{customerId}` – Vrací predikci CLV pro konkrétního zákazníka.
* `GET /api/v1/analytics/seasonal-trends` – Vrací exponenciální klouzavé průměry pro analýzu sezónnosti.

### Product & Order Management

* `GET /api/v1/products` – Vypíše všechny produkty (s využitím Caching).
* `GET /api/v1/products/{id}` – Získá detaily konkrétního produktu.
* `POST /api/v1/products` – Přidá nový produkt do katalogu.
* `PUT /api/v1/products/{id}` – Aktualizuje cenu nebo kategorii.
* `DELETE /api/v1/products/{id}` – Odstraní produkt.
* `GET /api/v1/orders/{id}` – Zobrazí detaily objednávky.
* `POST /api/v1/orders` – Vytvoří novou objednávku.
* `PUT /api/v1/orders/{id}/return` – Aktualizuje stav vrácení.
* `DELETE /api/v1/orders/{id}` – Zruší/Odstraní objednávku.
* `POST /api/v1/import/trigger` – Ručně spustí proces importu CSV.

---

## 🔒 Bezpečnost a zajištění kvality

* **OAuth2/Keycloak:** Všechny endpointy `/analytics/**` vyžadují roli `ADMIN`. Frontend obsahuje autentizaci přes OAuth propojenou s tabulkou `users`.
* **DDoS & Caching:** Bucket4j omezuje uživatele na 50 požadavků za minutu. Anotace `@Cacheable` se používá na analytických endpointech s vysokou návštěvností.
* **Testování:**
    * **Unit:** JUnit 5 pro všech 7 výpočtů v Javě.
    * **Integration:** RestAssured testy pro všech 17+ endpointů.
    * **Performance:** JMeter nebo k6 testy pro simulaci zátěže.

---

## 📏 Pokyny pro styl kódu

* **DRY & Simple:** Jedna metoda dělá vždy jen jednu věc.
* **Constraints:** Žádná metoda nepřesahuje 20 řádků nebo 2 úrovně odsazení.
* **Safety:** Anotace `@RestControllerAdvice` zajišťuje zpracování všech chybových stavů bez nezachycených výjimek.