# Projektová implementace: RetailPulse Analytics

RetailPulse Analytics je studentská implementace analytické platformy pro e‑commerce, určená k demonstraci návrhu datové architektury, výpočtů obchodní logiky a vizualizací. Aplikace zpracovává prodejní data (CSV) do relační databáze a poskytuje REST API a webový dashboard pro přehled metrik jako CLV, regionální ziskovost nebo riziko vrácení.

Tento dokument popisuje technickou implementaci přizpůsobenou pro požadavky předmětu Enterprise Applications (LS 2025/2026).


## Hlavní funkce aplikace

- Analytika: regionální ziskovost, časové řady prodeje, Customer Lifetime Value (CLV), analýza vratek a rizika, přehled top zákazníků.
- Produkty: výpis produktů s vyhledáváním v polích (obsahové porovnání), filtrováním a stránkováním; vytváření / úprava / mazání produktů; detail produktu s historickými prodeji.
- Objednávky: vyhledávání a řazení objednávek; detail objednávky s položkami, platbami a informacemi o dopravě; akce: vytvořit, vrátit, zrušit.
- Zákazníci: správa zákazníků (vytvoření / úprava / smazání); historie objednávek a metriky CLV; segmentace a export top zákazníků (export je plánovaná funkce, nemusí být v aktuální verzi).
- Globálně: plně klikatelné řádky tabulek, klávesová přístupnost (Tab + Enter), filtrování a pokročilé řazení v tabulkách.

Poznámka: `README` může zaostat za rychlými změnami UI; nejrychlejší ověření je spustit frontend lokálně a prozkoumat dashboard a seznamy.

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

## 📥 Import dat

Import dat probíhá automaticky při startu aplikace pomocí třídy `DataImporter` (implementováno v `src/main/java/.../utils/data/DataImporter.java`). Import používá OpenCSV a čte `sales.csv`.

Funkce importéru:
- Načítá CSV řádek po řádku, mapuje zákazníky, produkty, objednávky, položky objednávek a detaily dopravy.
- Používá jednoduché cache (HashMap) během běhu pro snížení duplicitních zápisů.
- Import je idempotentní vůči již existujícím objednávkám (přeskakuje již uložené `order_id`).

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

* `GET /analytics/profit/{region}` – Vrací regionální ziskovost.
* `GET /analytics/top-customers` – Vrací seznam zákazníků v úrovni "Gold".
* `GET /analytics/category-performance` – Vrací metriky efektivity slev.
* `GET /analytics/delivery-report` – Vrací statistiky zpoždění na základě regionu.
* `GET /analytics/risk-assessment` – Vrací skóre rizika vrácení zboží.
* `GET /analytics/clv/{customerId}` – Vrací predikci CLV pro konkrétního zákazníka.
* `GET /analytics/seasonal-trends` – Vrací exponenciální klouzavé průměry pro analýzu sezónnosti.

### Správa produktů, zákazníků a objednávek (backend controllery)

Níže uvedené endpointy jsou implementovány v backend controllerech (cesty odpovídají zdrojovému kódu):

**Produkty** (`/products`)
- `GET /products` — Výpis produktů. Parametry dotazu: `page`, `search`, `sort`, `direction`.
- `GET /products/{id}` — Získat detail produktu.
- `POST /products` — Vytvořit nový produkt.
- `PUT /products/{id}` — Aktualizovat produkt.
- `DELETE /products/{id}` — Smazat produkt.

**Zákazníci** (`/customers`)
- `GET /customers` — Výpis zákazníků. Parametry dotazu: `page`, `search`, `sort`, `direction`.
- `GET /customers/{id}` — Získat detail zákazníka.
- `POST /customers/{id}` — Vytvořit nového zákazníka (controller očekává id v cestě a nastaví ho na entitě).
- `PUT /customers/{id}` — Aktualizovat zákazníka.
- `DELETE /customers/{id}` — Smazat zákazníka.

**Objednávky** (`/orders`)
- `GET /orders` — Výpis objednávek. Parametry dotazu: `page`, `search`, `sort`, `direction`.
- `GET /orders/{id}` — Získat detail objednávky.
- `POST /orders/{id}` — Vytvořit objednávku (controller očekává id objednávky v cestě).
- `PUT /orders/{id}` — Aktualizovat objednávku.
- `PUT /orders/{id}/return` — Označit objednávku jako vrácenou.
- `PUT /orders/{id}/cancel` — Zrušit objednávku.
- `DELETE /orders/{id}` — Smazat objednávku.

**Položky objednávek** (`/order-items`)
- `GET /order-items` — Výpis položek objednávek. Parametry dotazu: `page`, `search`, `sort`, `direction`.
- `GET /order-items/{id}` — Získat položku objednávky.
- `POST /order-items` — Vytvořit položku objednávky.
- `PUT /order-items/{id}` — Aktualizovat položku objednávky.
- `DELETE /order-items/{id}` — Smazat položku objednávky.

**Dodací údaje** (`/shipping-details`)
- `GET /shipping-details` — Výpis dodacích údajů.
- `GET /shipping-details/{id}` — Získat detail dopravy podle id.
- `GET /shipping-details/order/{orderId}` — Získat dodací údaje pro konkrétní objednávku.
- `POST /shipping-details` — Vytvořit dodací údaje.
- `PUT /shipping-details/{id}` — Aktualizovat dodací údaje.
- `DELETE /shipping-details/{id}` — Smazat dodací údaje.

**Uživatelé** (`/users`)
- `GET /users` — Výpis uživatelů. Parametry dotazu: `page`, `search`, `sort`, `direction`.
- `GET /users/{id}` — Získat uživatele.
- `POST /users` — Vytvořit uživatele.
- `PUT /users/{id}` — Aktualizovat uživatele.
- `DELETE /users/{id}` — Smazat uživatele.

Poznámky:
- `AnalyticsController` poskytuje více endpointů pouze pro čtení pod `/analytics` (viz sekce Analytics výše).
- Import dat probíhá automaticky při spuštění aplikace skrze `DataImporter`, který čte `sales.csv`.
- Některé endpointy vyžadují autentizaci a jsou omezeny rychlostí — konfigurace viz `SecurityConfig` a `RateLimitingService`. Limitace jsou řízeny podle `PricingPlan`: `BASIC` = 10 požadavků/min, `PRO` = 100 požadavků/min.

---

## 🔒 Bezpečnost a zajištění kvality

* **OAuth2/Keycloak:** Endpointy `/analytics/**` vyžadují role `SUPERADMIN` nebo `OFFICER` (viz `SecurityConfig`). Frontend používá Keycloak (konfigurace viz `frontend/src/auth.js`) a tabulka `users` obsahuje `keycloak_id` pro mapování uživatelů.
* **Poznámka k oprávněním:** Všechny operace, které mění stav zdroje (např. create, update, delete, return, cancel), vyžadují roli `SUPERADMIN`. Čtení (GET) může být povoleno i pro roli `OFFICER` tam, kde to `SecurityConfig` explicitně dovoluje.
* **Poznámka k implementaci:** V konfigurační třídě `SecurityConfig` je v aktuální verzi použito `requestMatchers("/analytics/**")` — může se jednat o překlep (očekává se `/analytics/**`). Pokud narazíte na problémy s přístupovými právy k analytickým endpointům, zkontrolujte tuto konfiguraci.
* **DDoS & Caching:** Rate limiting je realizován pomocí Bucket4j a limity jsou definovány v `PricingPlan` (BASIC = 10 pož./min, PRO = 100 pož./min). Anotace `@Cacheable` se používá na více servisních metodách (např. produkty, objednávky, uživatelé, shipping details) pro snížení zátěže a zrychlení odpovědí.
* **Testování:**
    * **Unit:** JUnit 5 pro všech 7 výpočtů v Javě.
   * **Integration:** RestAssured integrační testy pokrývající hlavní endpointy (viz testy v `src/test/java`).
    * **Performance:** JMeter testy pro simulaci zátěže, validaci aplikační cache a ověření funkčnosti rate-limitingu.

### 📊 Výsledky testování pomocí JMeter

Níže jsou dvě klíčová pozorování z JMeter zátěžových testů: ověření caching vrstvy a chování rate-limitu.

1) Ověření aplikační cache (`/products`, `/orders`, `/customers`)

- Co obrázek ukazuje: osa X představuje pořadí požadavků (1., 2., 3., ...), osa Y latenci v ms. První požadavek je "cold" (bez cache) a trvá relativně dlouho. Následující paralelní/sekvenční (2., 3., …) požadavky jsou díky `@Cacheable` a mezipaměti výrazně rychlejší — viditelný pokles latence a stabilní nízké časy odpovědí.
- Interpretace: cache snižuje latenci a zátěž backendu zejména pro opakované čtení stejných zdrojů.

   <img src="jmeter/cache_graph.png" alt="Cache: první požadavek je pomalejší, následné jsou výrazně rychlejší" width="900">

2) Ověření funkčnosti Rate Limit (`/customers`)

- Co obrázek ukazuje: na začátku jsou požadavky přijímány normálně až do konfigurovaného limitu (např. `BASIC = 10` pož./min; `PRO = 100` pož./min). Po dosažení tohoto počtu další požadavky jsou odmítnuty — server vrací HTTP 429 (Too Many Requests) a v grafu je to znázorněno prudkým poklesem úspěšných odpovědí a nárůstem chyb.
- Interpretace: rate limiting (Bucket4j) efektivně brání přetížení — po vyčerpání kvóty jsou opakované požadavky krátkodobě zamítnuty, což chrání systém před DDoS a nerovnoměrným zatížením.

   <img src="jmeter/rate_limit.png" alt="Rate limit: po dosažení limitu další požadavky dostávají HTTP 429" width="900">

Poznámka: hodnoty limitů použité při testu jsou definovány v `PricingPlan` (BASIC = 10 req/min, PRO = 100 req/min). Pro reprodukci testů spusťte JMeter skripty v `jmeter/` s odpovídající konfigurací klientů a concurrency.

---

## 📏 Pokyny pro styl kódu

* **DRY & Simple:** Jedna metoda dělá vždy jen jednu věc.
* **Constraints:** Žádná metoda nepřesahuje 20 řádků nebo 2 úrovně odsazení.

---

## ⚡ Quick start

- Build and run all services (Postgres, Keycloak, backend, frontend):

   - `docker compose up --build`

- Run backend tests locally:

   - `./gradlew test` (on Windows use `gradlew.bat test`)

- Run JMeter performance tests (optional):

   - Open `jmeter/JMeterTests.jmx` in Apache JMeter and run the plan; see `jmeter/` for configuration and example reports.

## 📝 Notes & clarifications

- Data import: the `DataImporter` reads `src/main/resources/data/sales.csv` on application startup and is idempotent with respect to existing `order_id` values — no manual pre-step required when running the app in a dev environment.

- Tests: Unit and integration tests are included (`src/test/java`). JMeter scripts demonstrate cache and rate-limit behavior but may not cover every single endpoint exhaustively; use the JMeter plan as a starting point to add custom scenarios.

- Security: If you encounter access issues with analytics endpoints, verify `SecurityConfig` request matchers (expecting `/analytics/**`). The README previously referenced `requestMatchers("/analytics/**")` as a possible typo — confirm the configured path matches your runtime environment.

- Performance & load: Rate limiting is configured via Bucket4j and caching via `@Cacheable`. Tuning limits and cache TTLs should be done per-deployment—see `PricingPlan` and cache configuration properties in `application.properties`.

If you'd like, I can also run the test suite and / or bring up the Compose stack to validate runtime behavior next. Which would you prefer?