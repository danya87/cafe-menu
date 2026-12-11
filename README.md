# Лабораторна робота №1

## Варіант

**5 — Меню кафе**

## Призначення програми

Консольна Java-програма читає записи меню кафе з текстового UTF-8 файла, перевіряє коректність кожного запису, пропускає помилкові рядки з повідомленням про номер рядка та причину помилки, обчислює підсумкові показники та формує звіт.

Результат виводиться у консоль та записується у текстовий файл.

## Формат вхідних даних

Кожний рядок має формат:

```text
name;category;price;weightG;prepMin
```

де:

- `name` — назва страви або напою;
- `category` — категорія;
- `price` — ціна;
- `weightG` — вага у грамах;
- `prepMin` — час приготування у хвилинах.

Приклад коректного запису:

```text
Борщ український;Основні страви;145.50;350;25
```

Приклад вхідного файла:

```text
Борщ український;Основні страви;145.50;350;25
Капучино;Напої;75.00;250;7
Сирники;Десерти;120.00;220;15
Вареники;Основні страви;помилка;300;20
Лимонад;Напої;60.00;-400;5

Салат овочевий;Закуски;95.00;180
```

Некоректні записи не завершують роботу програми. Для кожного такого рядка виводиться його номер та причина пропуску.

## Результати

Для коректних записів програма обчислює:

- кількість коректних записів;
- середню ціну;
- найбільшу вагу;
- найдовший час приготування.

Для наведеного тестового набору результат:

```text
Меню кафе — варіант 5
Коректних записів: 3
Середня ціна: 113.50
Найбільша вага: 350 г
Найдовший час приготування: 25 хв
```

## Файли за замовчуванням

Вхідний файл:

```text
data/input.csv
```

Вихідний файл:

```text
out/report.txt
```

## Параметри командного рядка

Програма підтримує:

```text
--help
--version
--input <файл>
--output <файл>
```

`--help` — виведення довідки.

`--version` — виведення версії програми.

`--input <файл>` — задає шлях до вхідного UTF-8 файла.

`--output <файл>` — задає шлях до файла звіту.

## Maven

Проєкт використовує Maven Wrapper, тому окрема локальна версія Maven для звичайної роботи з проєктом не потрібна.

На Windows використовується:

```powershell
.\mvnw.cmd
```

На macOS та Ubuntu:

```bash
./mvnw
```

### Запуск тестів

Windows:

```powershell
.\mvnw.cmd test
```

macOS / Ubuntu:

```bash
./mvnw test
```

### Повна перевірка

Команда `verify` виконує компіляцію, JUnit 5 тести, статичний аналіз SpotBugs та пакування програми.

Windows:

```powershell
.\mvnw.cmd clean verify
```

macOS / Ubuntu:

```bash
./mvnw clean verify
```

### Створення виконуваного JAR

Windows:

```powershell
.\mvnw.cmd package
```

macOS / Ubuntu:

```bash
./mvnw package
```

Після успішної збірки створюється:

```text
target/lab01-1.0.0.jar
```

## Запуск JAR

Звичайний запуск:

```powershell
java -jar target/lab01-1.0.0.jar
```

Виведення довідки:

```powershell
java -jar target/lab01-1.0.0.jar --help
```

Виведення версії:

```powershell
java -jar target/lab01-1.0.0.jar --version
```

Поточна версія програми:

```text
1.0.0
```

Явне задання вхідного та вихідного файла:

```powershell
java -jar target/lab01-1.0.0.jar --input data/input.csv --output out/custom-report.txt
```

## Тестування

Для автоматизованого тестування використовується **JUnit 5**.

Тестами перевіряються:

- обробка коректного запису;
- пропуск порожнього рядка;
- неправильна кількість полів;
- нечислове значення;
- від'ємне числове значення;
- порожнє обов'язкове поле;
- ситуація, коли всі записи є некоректними;
- правильність обчислення середньої ціни;
- робота з українським текстом у UTF-8;
- параметр `--version`.

## Статичний аналіз

Для статичного аналізу використовується **SpotBugs**.

SpotBugs запускається автоматично під час Maven-фази:

```text
verify
```

Повна локальна перевірка:

```powershell
.\mvnw.cmd clean verify
```

## GitHub Actions

Для проєкту налаштовано GitHub Actions.

Workflow запускається під час:

- `push`;
- `pull_request`.

Проєкт автоматично перевіряється на:

- Ubuntu;
- Windows;
- macOS.

На кожній операційній системі використовується **Temurin JDK 21** та Maven Wrapper.

CI виконує:

1. checkout репозиторію;
2. встановлення JDK 21;
3. кешування Maven-залежностей;
4. запуск Maven Wrapper;
5. виконання `verify`;
6. запуск JUnit 5 тестів;
7. статичний аналіз SpotBugs;
8. створення виконуваного JAR;
9. публікацію JAR як GitHub Actions artifact.

Після успішного workflow створюються окремі JAR artifacts для Ubuntu, Windows та macOS.

## Версія

Версія проєкту:

```text
1.0.0
```

Вона вказана у:

- `pom.xml`;
- параметрі програми `--version`;
- Git-тегу `v1.0.0`.

## Структура проєкту

```text
cafe-menu/
├── .github/
│   └── workflows/
│       └── ci.yml
├── .mvn/
│   └── wrapper/
│       └── maven-wrapper.properties
├── data/
│   └── input.csv
├── src/
│   ├── main/
│   │   └── java/
│   │       └── ua/
│   │           └── lpnu/
│   │               └── kzp/
│   │                   └── Main.java
│   └── test/
│       └── java/
│           └── ua/
│               └── lpnu/
│                   └── kzp/
│                       └── MainTest.java
├── .editorconfig
├── .gitattributes
├── .gitignore
├── mvnw
├── mvnw.cmd
├── pom.xml
├── README.md
└── REPORT.md
```


# Лабораторна робота №2

## Варіант

**5 — Меню кафе**

## Призначення програми

Консольна Java-програма обробляє записи меню кафе з UTF-8 файла.

У лабораторній роботі №2 рядкове представлення даних із Lab 1 замінено об'єктною моделлю. Один запис меню представлено класом-сутністю `MenuItem`.

Програма читає записи з CSV-файла, створює об'єкти `MenuItem`, перевіряє коректність даних, пропускає помилкові рядки з повідомленням про номер рядка та причину помилки, обчислює показники варіанта, виводить результат у консоль і записує звіт у текстовий файл.

Формат вхідних даних, предметні показники та зовнішній формат звіту залишилися сумісними з Lab 1.

## Формат вхідних даних

Кожний рядок має формат:

```text
name;category;price;weightG;prepMin
```

де:

- `name` — назва страви або напою;
- `category` — категорія;
- `price` — ціна;
- `weightG` — вага у грамах;
- `prepMin` — час приготування у хвилинах.

Приклад коректного запису:

```text
Борщ український;Основні страви;145.50;350;25
```

Вхідний файл за замовчуванням:

```text
data/input.csv
```

Вихідний файл за замовчуванням:

```text
out/report.txt
```

## Клас MenuItem

Клас `MenuItem` представляє одну позицію меню та містить поля:

- `name`;
- `category`;
- `price`;
- `weightG`;
- `prepMin`.

Клас є незмінним: він оголошений як `final`, усі поля мають `private final`, setter-и відсутні.

Під час створення об'єкта перевіряються такі правила:

- `name` не може бути `null` або порожнім;
- `category` не може бути `null` або порожньою;
- `price` має бути скінченним числом і не може бути від'ємною;
- `weightG` не може бути від'ємною;
- `prepMin` не може бути від'ємним.

## Фабричний метод fromCsv

Для створення `MenuItem` з одного CSV-рядка використовується статичний фабричний метод:

```java
MenuItem.fromCsv(String line)
```

Метод перевіряє кількість полів, виконує числові перетворення та передає отримані значення основному конструктору `MenuItem`.

Правила предметної валідації не дублюються: остаточна перевірка стану об'єкта виконується конструктором.

## Record PriceWeight

Для допоміжного незмінного представлення ціни та ваги використовується record `PriceWeight`.

Він містить:

- `price`;
- `weightG`.

Під час створення `PriceWeight` перевіряється коректність ціни та ваги.

## MenuItem.Builder

Для поетапного створення об'єктів реалізовано `MenuItem.Builder`.

Builder підтримує:

- `name`;
- `category`;
- `price`;
- `weightG`;
- `prepMin`.

Метод `build()` створює об'єкт через основний конструктор `MenuItem`, тому Builder не обходить перевірку інваріантів.

## Відмінності від Lab 1

У Lab 1 розбір CSV і перевірка значень виконувалися безпосередньо під час обробки рядків.

У Lab 2:

- створено клас-сутність `MenuItem`;
- валідацію перенесено до конструктора;
- розбір CSV перенесено до `fromCsv`;
- коректні записи зберігаються як об'єкти `MenuItem`;
- створено record `PriceWeight`;
- реалізовано `MenuItem.Builder`;
- розширено автоматизоване тестування.

Зовнішня поведінка програми не змінилася.

## Результати

Для контрольного файла програма формує:

```text
Меню кафе — варіант 5
Коректних записів: 3
Середня ціна: 113.50
Найбільша вага: 350 г
Найдовший час приготування: 25 хв
```

Результати збігаються з Lab 1.

## Параметри командного рядка

Програма підтримує:

```text
--help
--version
--input <файл>
--output <файл>
```

`--help` — виведення довідки.

`--version` — виведення версії програми.

`--input <файл>` — задає шлях до вхідного UTF-8 файла.

`--output <файл>` — задає шлях до файла звіту.

## Maven

Проєкт використовує Maven Wrapper.

Запуск тестів на Windows:

```powershell
.\mvnw.cmd test
```

На macOS / Ubuntu:

```bash
./mvnw test
```

Повна перевірка на Windows:

```powershell
.\mvnw.cmd clean verify
```

На macOS / Ubuntu:

```bash
./mvnw clean verify
```

Створення виконуваного JAR на Windows:

```powershell
.\mvnw.cmd package
```

На macOS / Ubuntu:

```bash
./mvnw package
```

Після успішної збірки створюється:

```text
target/lab01-2.0.0.jar
```

## Запуск JAR

Звичайний запуск:

```powershell
java -jar target/lab01-2.0.0.jar
```

Виведення версії:

```powershell
java -jar target/lab01-2.0.0.jar --version
```

Результат:

```text
2.0.0
```

Виведення довідки:

```powershell
java -jar target/lab01-2.0.0.jar --help
```

Запуск із заданими файлами:

```powershell
java -jar target/lab01-2.0.0.jar --input data/input.csv --output out/report.txt
```

## Тестування

Для автоматизованого тестування використовується JUnit 5.

Загалом виконується **30 тестів**:

- 10 тестів Lab 1;
- 20 тестів Lab 2.

Тести перевіряють:

- збереження поведінки Lab 1;
- створення коректного `MenuItem`;
- `null`, порожні, від'ємні та граничні значення;
- роботу `fromCsv`;
- неправильну кількість CSV-полів;
- нечислові значення;
- порушення інваріантів;
- компоненти та рівність `PriceWeight`;
- валідацію `PriceWeight`;
- створення об'єкта через `MenuItem.Builder`;
- неможливість обходу валідації через Builder.

Фінальний результат:

```text
Tests run: 30, Failures: 0, Errors: 0, Skipped: 0
```

## Статичний аналіз

Для статичного аналізу використовується SpotBugs.

SpotBugs запускається під час Maven-фази `verify`.

Фінальний результат:

```text
BugInstance size is 0
Error size is 0
```

## GitHub Actions

Workflow запускається під час `push` і `pull_request`.

Проєкт автоматично перевіряється на:

- Ubuntu;
- Windows;
- macOS.

На кожній операційній системі використовується Temurin JDK 21 та Maven Wrapper.

CI виконує:

1. checkout репозиторію;
2. встановлення JDK 21;
3. кешування Maven-залежностей;
4. запуск Maven Wrapper;
5. виконання `verify`;
6. запуск 30 JUnit 5 тестів;
7. статичний аналіз SpotBugs;
8. створення виконуваного JAR;
9. публікацію JAR як GitHub Actions artifact.

Після успішного workflow створюються три JAR artifacts — окремо для Ubuntu, Windows і macOS.

## Версія

Поточна версія проєкту:

```text
2.0.0
```

Вона вказана у:

- `pom.xml`;
- параметрі програми `--version`.

Фінальний реліз лабораторної роботи позначається Git-тегом:

```text
v2.0.0
```

## Структура проєкту

```text
cafe-menu/
├── .github/
│   └── workflows/
│       └── ci.yml
├── .mvn/
│   └── wrapper/
│       └── maven-wrapper.properties
├── data/
│   └── input.csv
├── src/
│   ├── main/
│   │   └── java/
│   │       └── ua/
│   │           └── lpnu/
│   │               └── kzp/
│   │                   ├── Main.java
│   │                   ├── MenuItem.java
│   │                   └── PriceWeight.java
│   └── test/
│       └── java/
│           └── ua/
│               └── lpnu/
│                   └── kzp/
│                       ├── MainTest.java
│                       └── MenuItemTest.java
├── .editorconfig
├── .gitattributes
├── .gitignore
├── mvnw
├── mvnw.cmd
├── pom.xml
├── README.md
└── REPORT.md
```




# Лабораторна робота №3

## Варіант

**5 — Меню кафе**

## Призначення програми

Консольна Java-програма обробляє записи меню кафе з UTF-8 файла.

У лабораторній роботі №3 модель Lab 2 розширено до поліморфної ієрархії. Спільні властивості позицій меню винесено до базового типу `MenuItem`, а різну поведінку реалізовано у підтипах `Dish`, `Drink` і `Dessert`.

Програма читає записи з CSV-файла, створює відповідні об'єкти `MenuItem`, перевіряє коректність даних, пропускає помилкові рядки з повідомленням про номер рядка та причину помилки, обчислює показники варіанта, виводить результат у консоль і записує звіт у текстовий файл.

Формат вхідних даних, предметні показники та зовнішній формат звіту залишилися сумісними з Lab 2.

## Формат вхідних даних

Кожний рядок має формат:

    name;category;price;weightG;prepMin

де:

- `name` — назва страви або напою;
- `category` — категорія;
- `price` — ціна;
- `weightG` — вага у грамах;
- `prepMin` — час приготування у хвилинах.

Приклад коректного запису:

    Борщ український;Основні страви;145.50;350;25

Вхідний файл за замовчуванням:

    data/input.csv

Вихідний файл за замовчуванням:

    out/report.txt

## Ієрархія MenuItem

`MenuItem` є спільним базовим типом для позицій меню.

Ієрархія має вигляд:

    MenuItem
    ├── Dish
    ├── Drink
    └── Dessert

У базовому типі зберігаються спільні поля:

- `name`;
- `category`;
- `price`;
- `weightG`;
- `prepMin`;
- `kind`.

Усі поля мають `private final`, setter-и відсутні.

Спільна валідація винесена до `MenuItem` і не дублюється у підтипах.

Основні правила:

- `name` не може бути `null` або порожнім;
- `category` не може бути `null` або порожньою;
- `price` має бути скінченним числом і не може бути від'ємною;
- `weightG` не може бути від'ємною;
- `prepMin` не може бути від'ємним;
- `kind` не може бути `null`.

## Підтипи

Реалізовано три конкретні підтипи:

- `Dish` — страва;
- `Drink` — напій;
- `Dessert` — десерт.

Кожний підтип успадковує спільний стан від `MenuItem` та має власну реалізацію поліморфного методу.

## MenuKind

Для типу позиції меню використовується enum `MenuKind`.

Він містить:

    DISH
    DRINK
    DESSERT

`MenuKind` використовується у предметній моделі та під час створення відповідного підтипу.

## Поліморфізм

У базовому типі `MenuItem` оголошено поліморфний метод:

    preparationCost()

Підтипи перевизначають його через `@Override`.

Реалізації:

- `Dish` — 30 % від ціни;
- `Drink` — 15 % від ціни;
- `Dessert` — 25 % від ціни.

Різні підтипи можуть зберігатися в одній колекції `List<MenuItem>`.

Поліморфний метод викликається через базовий тип без перевірки конкретного підтипу через `if` або `switch`.

## Фабричний метод fromCsv

Для створення позиції меню з CSV-рядка використовується статичний фабричний метод:

    MenuItem.fromCsv(String line)

Метод перевіряє кількість полів, виконує числові перетворення, визначає `MenuKind` та створює відповідний підтип.

Категорія `Напої` створює `Drink`.

Категорія `Десерти` створює `Dessert`.

Інші допустимі непорожні категорії, зокрема `Основні страви` та `Закуски`, створюють `Dish`, що зберігає сумісність із Lab 2.

## Рівність об'єктів

У `MenuItem` реалізовано узгоджені методи `equals()` і `hashCode()`.

Два об'єкти вважаються рівними, якщо:

- належать до одного конкретного підтипу;
- мають однакові значення предметних полів.

Різні підтипи не вважаються рівними лише через однакові значення полів.

Коректність `equals()` і `hashCode()` перевіряється за допомогою `HashSet`.

## Вибір спадкування

Для моделі використано спадкування, оскільки `Dish`, `Drink` і `Dessert` є різновидами `MenuItem`.

Підтипи мають спільний стан і правила валідації, але відрізняються поведінкою.

Такий підхід відповідає відношенню `is-a` та дозволяє обробляти різні позиції меню через один базовий тип.

## Sealed-ієрархія

У межах завдання із зірочкою `MenuItem` реалізовано як `sealed` базовий тип.

Дозволені підтипи:

    Dish
    Drink
    Dessert

Класи `Dish`, `Drink` і `Dessert` оголошені як `final`.

Для окремої допоміжної операції реалізовано вичерпний pattern-matching `switch`, який обробляє всі дозволені підтипи.

`switch` не дублює логіку `preparationCost()`, яка реалізована через поліморфізм.

## Record PriceWeight

Для допоміжного незмінного представлення ціни та ваги збережено record `PriceWeight`.

Він містить:

- `price`;
- `weightG`.

Під час створення `PriceWeight` перевіряється коректність ціни та ваги.

## MenuItem.Builder

Для поетапного створення об'єктів збережено `MenuItem.Builder`.

Builder підтримує:

- `name`;
- `category`;
- `price`;
- `weightG`;
- `prepMin`.

Метод `build()` визначає тип позиції та створює відповідний підтип `MenuItem`.

Builder не обходить перевірку інваріантів.

## Архітектура запуску

Для розділення відповідальності логіку запуску програми винесено в окремі класи:

    Main
    ↓
    ArgumentsParser
    ↓
    AppArguments
    ↓
    CafeMenuController
    ↓
    MenuItem та його підтипи

`Main` використовується лише як точка входу та передає керування іншим компонентам.

`ArgumentsParser` виконує розбір параметрів командного рядка.

`AppArguments` зберігає параметри запуску.

`CafeMenuController` керує основним процесом обробки даних.

## Відмінності від Lab 2

У Lab 2 одна позиція меню була представлена одним класом `MenuItem`.

У Lab 3:

- `MenuItem` став абстрактним базовим типом;
- створено `Dish`, `Drink` і `Dessert`;
- створено enum `MenuKind`;
- реалізовано поліморфний метод `preparationCost()`;
- різні підтипи обробляються через `MenuItem`;
- реалізовано `equals()` і `hashCode()`;
- рівність перевіряється через `HashSet`;
- `MenuItem` реалізовано як `sealed`;
- додано вичерпний pattern-matching `switch`;
- кількість автоматизованих тестів збільшено до 55.

Формат CSV та зовнішня поведінка програми не змінилися.

## Результати

Для контрольного файла програма формує:

    Меню кафе — варіант 5
    Коректних записів: 3
    Середня ціна: 113.50
    Найбільша вага: 350 г
    Найдовший час приготування: 25 хв

Результати збігаються з Lab 2.

## Параметри командного рядка

Програма підтримує:

    --help
    --version
    --input <файл>
    --output <файл>

`--help` — виведення довідки.

`--version` — виведення версії програми.

`--input <файл>` — задає шлях до вхідного UTF-8 файла.

`--output <файл>` — задає шлях до файла звіту.

## Maven

Проєкт використовує Maven Wrapper.

Запуск тестів на Windows:

    .\mvnw.cmd test

На macOS / Ubuntu:

    ./mvnw test

Повна перевірка на Windows:

    .\mvnw.cmd clean verify

На macOS / Ubuntu:

    ./mvnw clean verify

Створення виконуваного JAR на Windows:

    .\mvnw.cmd package

На macOS / Ubuntu:

    ./mvnw package

Після успішної збірки створюється:

    target/lab01-3.0.0.jar

## Запуск JAR

Звичайний запуск:

    java -jar target/lab01-3.0.0.jar

Виведення версії:

    java -jar target/lab01-3.0.0.jar --version

Результат:

    3.0.0

Виведення довідки:

    java -jar target/lab01-3.0.0.jar --help

Запуск із заданими файлами:

    java -jar target/lab01-3.0.0.jar --input data/input.csv --output out/report.txt

## Версіювання

Єдиним джерелом версії проєкту є `pom.xml`.

Версія автоматично підставляється Maven під час збірки та використовується програмою для параметра `--version`.

Hardcoded-версія у Java-коді не використовується.

## Тестування

Для автоматизованого тестування використовується JUnit 5.

Загалом виконується **55 тестів**:

- 10 тестів `MainTest`;
- 20 тестів `MenuItemTest`;
- 10 тестів `MenuItemPolymorphismTest`;
- 11 тестів `MenuItemEqualityTest`;
- 4 тести `MenuItemSealedTest`.

Тести перевіряють:

- збереження поведінки попередніх лабораторних робіт;
- валідацію `MenuItem`;
- роботу `fromCsv`;
- `PriceWeight`;
- `MenuItem.Builder`;
- створення `Dish`, `Drink` і `Dessert`;
- `MenuKind`;
- поліморфну поведінку;
- різні результати `preparationCost()`;
- роботу `List<MenuItem>`;
- `equals()` і `hashCode()`;
- поведінку рівних об'єктів у `HashSet`;
- нерівність різних підтипів;
- sealed-ієрархію;
- перелік дозволених підтипів;
- усі гілки pattern-matching `switch`.

Фінальний результат:

    Tests run: 55, Failures: 0, Errors: 0, Skipped: 0

## Статичний аналіз

Для статичного аналізу використовується SpotBugs.

SpotBugs запускається під час Maven-фази `verify`.

Фінальний результат:

    BugInstance size is 0
    Error size is 0

## GitHub Actions

Workflow запускається під час:

- `push`;
- `pull_request`.

Проєкт автоматично перевіряється на:

- Ubuntu;
- Windows;
- macOS.

На кожній операційній системі використовується Temurin JDK 21 та Maven Wrapper.

CI виконує:

1. checkout репозиторію;
2. встановлення JDK 21;
3. кешування Maven-залежностей;
4. запуск Maven Wrapper;
5. виконання `verify`;
6. запуск 55 JUnit 5 тестів;
7. статичний аналіз SpotBugs;
8. створення виконуваного JAR;
9. публікацію JAR як GitHub Actions artifact.

Після успішного workflow створюються три JAR artifacts — окремо для Ubuntu, Windows і macOS.

## Версія

Поточна версія проєкту:

    3.0.0

Версія задається у `pom.xml` та автоматично використовується параметром програми `--version`.

Фінальний реліз лабораторної роботи позначається Git-тегом:

    v3.0.0

## Структура проєкту

    cafe-menu/
    ├── .github/
    │   └── workflows/
    │       └── ci.yml
    ├── .mvn/
    │   └── wrapper/
    │       └── maven-wrapper.properties
    ├── data/
    │   └── input.csv
    ├── src/
    │   ├── main/
    │   │   ├── java/
    │   │   │   └── ua/
    │   │   │       └── lpnu/
    │   │   │           └── kzp/
    │   │   │               ├── AppArguments.java
    │   │   │               ├── ArgumentsParser.java
    │   │   │               ├── CafeMenuController.java
    │   │   │               ├── Dessert.java
    │   │   │               ├── Dish.java
    │   │   │               ├── Drink.java
    │   │   │               ├── Main.java
    │   │   │               ├── MenuItem.java
    │   │   │               ├── MenuKind.java
    │   │   │               ├── PriceWeight.java
    │   │   │               └── ProjectVersion.java
    │   │   └── resources/
    │   │       └── version.properties
    │   └── test/
    │       └── java/
    │           └── ua/
    │               └── lpnu/
    │                   └── kzp/
    │                       ├── MainTest.java
    │                       ├── MenuItemEqualityTest.java
    │                       ├── MenuItemPolymorphismTest.java
    │                       ├── MenuItemSealedTest.java
    │                       └── MenuItemTest.java
    ├── .editorconfig
    ├── .gitattributes
    ├── .gitignore
    ├── mvnw
    ├── mvnw.cmd
    ├── pom.xml
    ├── README.md
    └── REPORT.md



# Лабораторна робота №4

## Варіант

**5 — Меню кафе**

## Призначення програми

Консольна Java-програма обробляє записи меню кафе з UTF-8 файла.

У лабораторній роботі №4 обробку колекції позицій меню розширено за допомогою Java Stream API. Основні запити до `List<MenuItem>` винесено в окремий клас `MenuItemQueries`.

Реалізовано фільтрацію, перетворення, групування, зведену статистику, сортування top-N та пошук через `Optional`.

Предметна модель Lab 3, формат CSV, параметри командного рядка та зовнішній формат звіту залишилися сумісними з попередньою лабораторною роботою.

## Формат вхідних даних

Кожний рядок має формат:

```text
name;category;price;weightG;prepMin
```

де:

- `name` — назва страви або напою;
- `category` — категорія;
- `price` — ціна;
- `weightG` — вага у грамах;
- `prepMin` — час приготування у хвилинах.

Приклад коректного запису:

```text
Борщ український;Основні страви;145.50;350;25
```

Вхідний файл за замовчуванням:

```text
data/input.csv
```

Вихідний файл за замовчуванням:

```text
out/report.txt
```

## Ієрархія MenuItem

`MenuItem` є спільним базовим типом для позицій меню.

Ієрархія:

```text
MenuItem
├── Dish
├── Drink
└── Dessert
```

У базовому типі зберігаються:

- `name`;
- `category`;
- `price`;
- `weightG`;
- `prepMin`;
- `kind`.

Спільна валідація винесена до `MenuItem`.

Основні правила:

- `name` не може бути `null` або порожнім;
- `category` не може бути `null` або порожньою;
- `price` має бути скінченним числом і не може бути від'ємною;
- `weightG` не може бути від'ємною;
- `prepMin` не може бути від'ємним;
- `kind` не може бути `null`.

## Підтипи

Реалізовано три конкретні підтипи:

- `Dish` — страва;
- `Drink` — напій;
- `Dessert` — десерт.

Кожний підтип успадковує спільний стан від `MenuItem` і має власну реалізацію поліморфної поведінки.

## MenuKind

Для типу позиції меню використовується enum `MenuKind`.

Він містить:

```text
DISH
DRINK
DESSERT
```

`MenuKind` використовується у предметній моделі та під час створення відповідного підтипу.

## Поліморфізм

У базовому типі `MenuItem` оголошено метод:

```text
preparationCost()
```

Підтипи перевизначають його через `@Override`.

Різні підтипи можуть зберігатися в одній колекції:

```java
List<MenuItem>
```

Поліморфний метод викликається через базовий тип без централізованих перевірок конкретного підтипу.

## Stream API запити

Для потокової обробки колекції створено окремий клас:

```text
MenuItemQueries
```

У ньому реалізовано основні запити Lab 4:

```text
filterByPrepTime()
names()
averagePriceByCategory()
priceStatistics()
topByPrice()
findByName()
averagePriceByCategoryAndKind()
```

Запити використовують Java Stream API та не містять ручних циклів.

## Фільтрація

Метод:

```java
MenuItemQueries.filterByPrepTime(List<MenuItem> items)
```

використовує `filter` і повертає позиції меню, час приготування яких не перевищує 20 хвилин.

Граничне значення `20` включається до результату.

Приклад умови:

```java
item.getPrepMin() <= 20
```

## Перетворення

Метод:

```java
MenuItemQueries.names(List<MenuItem> items)
```

використовує `map` і перетворює колекцію `MenuItem` на список назв:

```java
List<String>
```

## Групування

Метод:

```java
MenuItemQueries.averagePriceByCategory(List<MenuItem> items)
```

використовує `Collectors.groupingBy` та `Collectors.averagingDouble`.

Результат:

```java
Map<String, Double>
```

Ключем є категорія, а значенням — середня ціна позицій цієї категорії.

## Статистика ціни

Метод:

```java
MenuItemQueries.priceStatistics(List<MenuItem> items)
```

обчислює зведену статистику за ціною через:

```java
Collectors.summarizingDouble(...)
```

Результат має тип:

```java
DoubleSummaryStatistics
```

Статистика містить:

- кількість значень;
- суму;
- мінімум;
- максимум;
- середнє значення.

Для порожнього списку:

```text
count = 0
sum = 0.0
average = 0.0
min = +Infinity
max = -Infinity
```

## Top-N

Метод:

```java
MenuItemQueries.topByPrice(List<MenuItem> items, int limit)
```

повертає перші `N` позицій меню після сортування.

Основний критерій:

```text
price — за спаданням
```

Другий критерій:

```text
prepMin — за зростанням
```

Для побудови складеного компаратора використовуються:

```java
Comparator.comparingDouble(...)
        .reversed()
        .thenComparingInt(...)
```

Після сортування застосовується:

```java
limit(N)
```

Поведінка:

- `N = 0` — порожній список;
- `N > size` — повертаються всі елементи;
- `N < 0` — `IllegalArgumentException`.

## Optional-пошук

Метод:

```java
MenuItemQueries.findByName(List<MenuItem> items, String name)
```

шукає позицію меню за назвою.

Результат:

```java
Optional<MenuItem>
```

Якщо запис знайдено — повертається `Optional` із відповідним `MenuItem`.

Якщо запис відсутній:

```java
Optional.empty()
```

Для дубльованої назви використовується перший знайдений запис через:

```java
findFirst()
```

## Дворівневе groupingBy

У межах додаткового завдання реалізовано дворівневе групування:

```java
MenuItemQueries.averagePriceByCategoryAndKind(...)
```

Результат:

```java
Map<String, Map<MenuKind, Double>>
```

Структура групування:

```text
category
    ↓
MenuKind
    ↓
average price
```

Для кожної комбінації категорії та типу обчислюється середня ціна.

## Відсутність мутації

Stream API запити не змінюють склад і порядок початкової колекції.

Ця властивість перевіряється окремим автоматизованим тестом.

Результати запитів формуються як нові значення або нові колекції.

## Фабричний метод fromCsv

Для створення позиції меню з CSV-рядка використовується:

```java
MenuItem.fromCsv(String line)
```

Метод:

- перевіряє кількість полів;
- виконує числові перетворення;
- визначає `MenuKind`;
- створює відповідний підтип.

Категорія `Напої` створює `Drink`.

Категорія `Десерти` створює `Dessert`.

Інші допустимі категорії, зокрема `Основні страви` та `Закуски`, створюють `Dish`.

## Рівність об'єктів

У `MenuItem` реалізовано узгоджені:

```text
equals()
hashCode()
```

Два об'єкти вважаються рівними, якщо вони:

- належать до одного конкретного підтипу;
- мають однакові значення предметних полів.

Коректність рівності перевіряється за допомогою `HashSet`.

## Sealed-ієрархія

`MenuItem` реалізовано як `sealed` базовий тип.

Дозволені підтипи:

```text
Dish
Drink
Dessert
```

`Dish`, `Drink` і `Dessert` оголошені як `final`.

Для окремої допоміжної операції використовується вичерпний pattern-matching `switch`.

## Record PriceWeight

Для допоміжного незмінного представлення ціни та ваги використовується record:

```text
PriceWeight
```

Він містить:

- `price`;
- `weightG`.

## MenuItem.Builder

Для поетапного створення позицій меню використовується:

```text
MenuItem.Builder
```

Builder підтримує:

- `name`;
- `category`;
- `price`;
- `weightG`;
- `prepMin`.

`build()` створює відповідний підтип `MenuItem` і не обходить предметну валідацію.

## Архітектура запуску

Логіку запуску розділено між окремими компонентами:

```text
Main
    ↓
ArgumentsParser
    ↓
AppArguments
    ↓
CafeMenuController
    ↓
MenuItem та його підтипи
```

`Main` використовується лише як точка входу.

`ArgumentsParser` виконує розбір параметрів командного рядка.

`AppArguments` зберігає параметри запуску.

`CafeMenuController` керує основним процесом обробки даних.

`MenuItemQueries` містить потокові запити до колекції позицій меню.

## Відмінності від Lab 3

У Lab 3 було створено поліморфну ієрархію `MenuItem`, реалізовано підтипи, `MenuKind`, `equals()`, `hashCode()` та sealed-ієрархію.

У Lab 4:

- створено `MenuItemQueries`;
- реалізовано потокову фільтрацію через `filter`;
- реалізовано перетворення через `map`;
- реалізовано групування через `groupingBy`;
- додано статистику через `DoubleSummaryStatistics`;
- реалізовано top-N через складений `Comparator`;
- реалізовано пошук через `Optional`;
- перевірено порожні колекції;
- перевірено граничні значення;
- перевірено дублікати;
- реалізовано дворівневе `groupingBy`;
- перевірено відсутність мутації вхідної колекції;
- кількість автоматизованих тестів збільшено з 55 до 76.

Предметна модель, CSV і зовнішня поведінка програми не змінилися.

## Результати

Для контрольного файла програма формує:

```text
Меню кафе — варіант 5
Коректних записів: 3
Середня ціна: 113.50
Найбільша вага: 350 г
Найдовший час приготування: 25 хв
```

Результати збігаються з Lab 3.

## Параметри командного рядка

Програма підтримує:

```text
--help
--version
--input <файл>
--output <файл>
```

`--help` — виведення довідки.

`--version` — виведення версії програми.

`--input <файл>` — задає шлях до вхідного UTF-8 файла.

`--output <файл>` — задає шлях до файла звіту.

## Maven

Проєкт використовує Maven Wrapper.

Запуск тестів на Windows:

```powershell
.\mvnw.cmd test
```

На macOS / Ubuntu:

```bash
./mvnw test
```

Повна перевірка на Windows:

```powershell
.\mvnw.cmd clean verify
```

На macOS / Ubuntu:

```bash
./mvnw clean verify
```

Створення виконуваного JAR на Windows:

```powershell
.\mvnw.cmd package
```

На macOS / Ubuntu:

```bash
./mvnw package
```

Після успішної збірки створюється:

```text
target/lab01-4.0.0.jar
```

## Запуск JAR

Звичайний запуск:

```powershell
java -jar target/lab01-4.0.0.jar
```

Виведення версії:

```powershell
java -jar target/lab01-4.0.0.jar --version
```

Результат:

```text
4.0.0
```

Виведення довідки:

```powershell
java -jar target/lab01-4.0.0.jar --help
```

Запуск із заданими файлами:

```powershell
java -jar target/lab01-4.0.0.jar --input data/input.csv --output out/report.txt
```

## Версіювання

Єдиним джерелом версії проєкту є:

```text
pom.xml
```

Поточна версія:

```text
4.0.0
```

Версія автоматично підставляється Maven під час збірки та використовується програмою для параметра `--version`.

Hardcoded-версія у Java-коді не використовується.

## Тестування

Для автоматизованого тестування використовується JUnit 5.

Загалом виконується **76 тестів**:

- 10 тестів `MainTest`;
- 20 тестів `MenuItemTest`;
- 10 тестів `MenuItemPolymorphismTest`;
- 11 тестів `MenuItemEqualityTest`;
- 4 тести `MenuItemSealedTest`;
- 21 тест `MenuItemQueriesTest`.

Тести Lab 4 перевіряють:

- фільтрацію за часом приготування;
- граничне значення `20` хв;
- перетворення позицій у назви;
- середню ціну за категорією;
- кілька позицій однієї категорії;
- порожній список;
- `null`-списки;
- статистику ціни;
- статистику порожнього потоку;
- top-N за ціною;
- другий критерій сортування;
- `N = 0`;
- `N > size`;
- негативний `N`;
- знайдений результат `Optional`;
- відсутній результат `Optional`;
- дублікати та `findFirst()`;
- дворівневе `groupingBy`;
- відсутність мутації початкової колекції.

Усі тести попередніх лабораторних робіт збережено.

Фінальний результат:

```text
Tests run: 76, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

## Статичний аналіз

Для статичного аналізу використовується SpotBugs.

SpotBugs запускається під час Maven-фази:

```text
verify
```

Фінальний результат:

```text
BugInstance size is 0
Error size is 0
```

## GitHub Actions

Workflow запускається під час:

- `push`;
- `pull_request`.

Проєкт автоматично перевіряється на:

- Ubuntu;
- Windows;
- macOS.

На кожній операційній системі використовується Temurin JDK 21 та Maven Wrapper.

CI виконує:

1. checkout репозиторію;
2. встановлення JDK 21;
3. кешування Maven-залежностей;
4. запуск Maven Wrapper;
5. виконання `verify`;
6. запуск 76 JUnit 5 тестів;
7. статичний аналіз SpotBugs;
8. створення виконуваного JAR;
9. публікацію JAR як GitHub Actions artifact.

Після успішного workflow створюються три JAR artifacts — окремо для Ubuntu, Windows і macOS.

## Версія

Поточна версія проєкту:

```text
4.0.0
```

Фінальний реліз лабораторної роботи позначається Git-тегом:

```text
v4.0.0
```

## Структура проєкту

```text
cafe-menu/
├── .github/
│   └── workflows/
│       └── ci.yml
├── .mvn/
│   └── wrapper/
│       └── maven-wrapper.properties
├── data/
│   └── input.csv
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── ua/
│   │   │       └── lpnu/
│   │   │           └── kzp/
│   │   │               ├── AppArguments.java
│   │   │               ├── ArgumentsParser.java
│   │   │               ├── CafeMenuController.java
│   │   │               ├── Dessert.java
│   │   │               ├── Dish.java
│   │   │               ├── Drink.java
│   │   │               ├── Main.java
│   │   │               ├── MenuItem.java
│   │   │               ├── MenuItemQueries.java
│   │   │               ├── MenuKind.java
│   │   │               ├── PriceWeight.java
│   │   │               └── ProjectVersion.java
│   │   └── resources/
│   │       └── version.properties
│   └── test/
│       └── java/
│           └── ua/
│               └── lpnu/
│                   └── kzp/
│                       ├── MainTest.java
│                       ├── MenuItemEqualityTest.java
│                       ├── MenuItemPolymorphismTest.java
│                       ├── MenuItemQueriesTest.java
│                       ├── MenuItemSealedTest.java
│                       └── MenuItemTest.java
├── .editorconfig
├── .gitattributes
├── .gitignore
├── mvnw
├── mvnw.cmd
├── pom.xml
├── README.md
└── REPORT.md
```


# Лабораторна робота №5

## Варіант

**5 — Меню кафе**

## Призначення програми

Консольна Java-програма обробляє записи меню кафе з UTF-8 файла.

У лабораторній роботі №5 до проєкту додано параметризоване сховище `Repository<T>`, власний тип помилки `DataStorageException`, анотацію `@CsvColumn`, універсальний рефлексивний CSV-експортер, CSV-parser, імпорт даних і перевірку round-trip.

Додатково реалізовано спільний інтерфейс `Exporter<T>`, JSON-експорт і кешування reflection-полів із фактичним вимірюванням часу роботи.

Предметна модель попередніх лабораторних робіт, параметри командного рядка та зовнішній текстовий звіт залишилися сумісними.

---

## Формат основних вхідних даних

Основний вхідний файл програми збережено з попередніх лабораторних робіт.

Кожний рядок має формат:

```text
name;category;price;weightG;prepMin
```

де:

- `name` — назва страви або напою;
- `category` — категорія;
- `price` — ціна;
- `weightG` — вага у грамах;
- `prepMin` — час приготування у хвилинах.

Приклад:

```text
Борщ український;Основні страви;145.50;350;25
```

Вхідний файл за замовчуванням:

```text
data/input.csv
```

Вихідний текстовий звіт:

```text
out/report.txt
```

---

## Ієрархія MenuItem

`MenuItem` залишається спільним базовим типом для позицій меню.

```text
MenuItem
├── Dish
├── Drink
└── Dessert
```

У базовому типі зберігаються:

- `name`;
- `category`;
- `price`;
- `weightG`;
- `prepMin`;
- `kind`.

Реалізовано спільну валідацію, поліморфну поведінку, `equals()`, `hashCode()`, sealed-ієрархію та підтримку Stream API з Lab 4.

---

# Збереження даних Lab 5

## Repository<T>

Для збереження об'єктів створено generic-клас:

```java
Repository<T>
```

Repository не використовує raw types.

Основні методи:

```java
add(T item)
all()
find(Predicate<? super T> predicate)
```

`add(T)` додає об'єкт до внутрішньої колекції.

`all()` повертає незмінний snapshot через:

```java
List.copyOf(...)
```

Тому зовнішній код не може змінити внутрішній список repository.

`find(...)` виконує типобезпечний пошук за переданим `Predicate`.

Приклад:

```java
Repository<MenuItemRecord> repository = new Repository<>();

repository.add(item);

List<MenuItemRecord> snapshot = repository.all();

List<MenuItemRecord> drinks =
        repository.find(
                item -> item.category() == MenuCategory.DRINK);
```

---

## DataStorageException

Для помилок шару збереження створено власний checked exception:

```java
DataStorageException
```

Він підтримує:

```java
DataStorageException(String message)
DataStorageException(String message, Throwable cause)
```

Початкова причина помилки не поглинається.

Наприклад, при неправильному числовому значенні:

```text
DataStorageException
    ↓ cause
NumberFormatException
```

При файловій помилці:

```text
DataStorageException
    ↓ cause
IOException
```

Це дозволяє зберегти як зрозуміле повідомлення рівня storage, так і технічну причину помилки.

---

## MenuItemRecord

Для CSV-збереження використовується окреме незмінне представлення:

```java
MenuItemRecord
```

Поля:

```text
name
category
price
weightGrams
preparationMinutes
```

Типи:

```text
name                 String
category             MenuCategory
price                double
weightGrams          int
preparationMinutes   int
```

`MenuItemRecord` реалізовано як Java `record`, тому він автоматично має узгоджені:

```text
equals()
hashCode()
```

Це використовується для round-trip перевірки.

Ключ відновлення для варіанта 5:

```text
name
```

---

## MenuCategory

Для категорії запису Lab 5 використовується enum:

```java
MenuCategory
```

Значення:

```text
MAIN_DISH
DRINK
DESSERT
APPETIZER
```

Їх CSV-представлення:

```text
Основні страви
Напої
Десерти
Закуски
```

Для відновлення категорії реалізовано:

```java
MenuCategory.fromDisplayName(...)
```

Невідома категорія завершується помилкою, яка зберігається як `cause` у `DataStorageException`.

---

# @CsvColumn

Створено власну анотацію:

```java
@CsvColumn
```

Вона оголошена з:

```java
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.FIELD)
```

і містить:

```java
String value();
```

Анотація доступна через reflection під час виконання програми.

Поля `MenuItemRecord` мають такі назви CSV-стовпців:

```text
name               → назва
category           → категорія
price              → ціна
weightGrams        → вага
preparationMinutes → час готування
```

Анотація не виконує експорт сама.

Вона зберігає метадані, які читають exporter-и через reflection.

---

# Детермінований порядок CSV

Порядок полів не залежить від порядку, у якому вони оголошені в класі.

Reflection-поля сортуються за Java-іменами:

```text
category
name
preparationMinutes
price
weightGrams
```

Тому фактичний CSV-заголовок:

```text
категорія,назва,час готування,ціна,вага
```

Такий підхід забезпечує однаковий результат на різних JVM та операційних системах.

---

# CsvExporter<T>

Створено універсальний generic-експортер:

```java
CsvExporter<T>
```

Він не містить перевірок на:

```java
MenuItemRecord
```

або інший конкретний предметний клас.

Exporter працює з будь-яким класом, поля якого позначені:

```java
@CsvColumn
```

Reflection використовується для:

- отримання полів;
- перевірки `@CsvColumn`;
- отримання назв стовпців;
- читання значень;
- формування CSV.

Основні операції:

```java
header()
toCsv(...)
export(...)
write(...)
```

---

## CSV escaping

Реалізовано екранування:

- коми;
- подвійних лапок;
- `LF`;
- `CR`;
- multiline-полів.

Якщо значення містить спеціальні символи, воно береться у подвійні лапки.

Внутрішня лапка подвоюється.

Наприклад:

```text
Салат "Цезар", класичний
```

експортується як:

```text
"Салат ""Цезар"", класичний"
```

---

## Запис CSV

Файлові операції виконуються через:

```java
Path
Files
```

Кодування задається явно:

```java
StandardCharsets.UTF_8
```

При необхідності exporter створює батьківські директорії.

---

# Приклад CSV Lab 5

Для тестового набору з п'яти позицій формується CSV такого вигляду:

```text
категорія,назва,час готування,ціна,вага
Основні страви,Борщ український,25,145.5,350
Напої,Капучино,7,75.0,250
Десерти,Сирники,15,120.0,220
Закуски,"Салат ""Цезар"", класичний",12,135.0,200
Напої,Лимонад,5,60.0,400
```

Цей приклад перевіряє як звичайні записи, так і CSV escaping.

---

# CsvParser

Для читання CSV створено:

```java
CsvParser
```

Parser підтримує:

- звичайні поля;
- quoted-поля;
- кому всередині quoted-поля;
- подвоєні лапки;
- multiline-поля;
- `LF`;
- `CRLF`;
- повний CSV-документ.

Основні методи:

```java
parseRecord(...)
parseDocument(...)
```

Parser не використовує простий:

```java
split(",")
```

оскільки кома може бути частиною значення в лапках.

---

## Некоректний CSV

Parser виявляє, зокрема:

```text
Unclosed CSV quote
```

та:

```text
Unexpected character after closing CSV quote
```

Такі помилки завершуються через:

```java
DataStorageException
```

---

# Імпорт MenuItemRecord

Для предметного відновлення реалізовано:

```java
MenuItemRecord.fromFields(...)
MenuItemRecord.fromCsv(...)
```

`fromFields(...)`:

1. перевіряє кількість полів;
2. відновлює `MenuCategory`;
3. перетворює `preparationMinutes` у `int`;
4. перетворює `price` у `double`;
5. перетворює `weightGrams` у `int`;
6. створює новий `MenuItemRecord`;
7. повторно застосовує предметну валідацію.

---

# MenuItemCsvStorage

Для читання повного CSV-файла створено:

```java
MenuItemCsvStorage
```

Читання виконується через:

```java
Files.readString(path, StandardCharsets.UTF_8)
```

Перед імпортом перевіряється заголовок:

```text
категорія,назва,час готування,ціна,вага
```

Підтримуються:

- звичайний CSV;
- порожній CSV;
- файл тільки із заголовком;
- некоректний заголовок;
- пошкоджений рядок;
- файлова помилка.

---

# Round-trip

У Lab 5 перевіряється повний цикл:

```text
MenuItemRecord
      ↓
CsvExporter
      ↓
CSV
      ↓
CsvParser
      ↓
MenuItemRecord.fromFields
      ↓
MenuItemRecord
```

Початковий і відновлений списки порівнюються через:

```java
equals()
```

Автоматизований тест підтверджує:

```text
original.equals(restored) == true
```

Також перевіряється:

- збереження значень;
- збереження порядку;
- збереження ключа `name`;
- правильне відновлення категорії;
- правильне відновлення числових полів.

---

# Обробка помилок

Перевіряються такі ситуації:

| Помилка | Результат |
|---|---|
| неправильна кількість полів | `DataStorageException` |
| неправильне число | `DataStorageException` + `NumberFormatException` у cause |
| невідома категорія | `DataStorageException` + `IllegalArgumentException` у cause |
| порушення валідації | `DataStorageException` + `IllegalArgumentException` у cause |
| незакриті лапки | `DataStorageException` |
| символ після закритих лапок | `DataStorageException` |
| неправильний CSV-заголовок | `DataStorageException` |
| відсутній файл | `DataStorageException` + `IOException` у cause |

Помилки не поглинаються порожніми `catch`.

---

# Exporter<T>

У межах додаткового завдання створено спільний generic-інтерфейс:

```java
Exporter<T>
```

Основні методи:

```java
String export(List<? extends T> items)
void write(Path path, List<? extends T> items)
```

Інтерфейс реалізують:

```text
CsvExporter<T>
JsonExporter<T>
```

Це дозволяє використовувати різні формати через спільний контракт.

---

# JsonExporter<T>

Другим форматом експорту реалізовано JSON.

```java
JsonExporter<T>
```

JSON exporter використовує ті самі:

```java
@CsvColumn
```

поля, що і CSV exporter.

Приклад:

```json
[
  {"категорія":"Напої","назва":"Капучино","час готування":7,"ціна":75.0,"вага":250}
]
```

Реалізовано JSON escaping для:

- `\`;
- `"`;
- `\r`;
- `\n`;
- `\t`.

Запис JSON також виконується в UTF-8.

---

# AnnotatedFieldResolver

Для винесення reflection-логіки створено:

```java
AnnotatedFieldResolver
```

Він:

- знаходить поля з `@CsvColumn`;
- сортує їх детерміновано;
- перевіряє reflection-доступ;
- може працювати без кешу;
- може кешувати знайдені поля за `Class<?>`.

Методи:

```java
resolve(...)
resolveWithoutCache(...)
clearCache()
cacheSize()
```

Для кешу використовується:

```java
ConcurrentHashMap<Class<?>, List<Field>>
```

---

# Benchmark reflection-кешу

Для перевірки ефекту кешування створено:

```text
ReflectionCacheBenchmark
ReflectionCacheBenchmarkMain
```

Benchmark виконувався на:

```text
Records: 5000
Iterations: 10
```

Фактичний результат контрольного запуску:

```text
Without cache: 47.835 ms
With cache: 8.672 ms
```

У цьому конкретному запуску кешований варіант був приблизно у 5.5 раза швидшим.

Цей результат не використовується як нестабільна умова unit-тесту.

Автоматизований тест лише перевіряє, що benchmark повертає коректні невід'ємні вимірювання.

Запуск benchmark на Windows:

```powershell
.\mvnw.cmd exec:java "-Dexec.mainClass=ua.lpnu.kzp.ReflectionCacheBenchmarkMain"
```

---

# Відмінності від Lab 4

У Lab 4 основний акцент був на Stream API.

У Lab 5 додано:

- `Repository<T>`;
- immutable snapshot через `List.copyOf`;
- пошук через `Predicate<? super T>`;
- `DataStorageException`;
- підтримку `cause`;
- `MenuItemRecord`;
- `MenuCategory`;
- `@CsvColumn`;
- runtime reflection;
- `CsvExporter<T>`;
- детермінований CSV-заголовок;
- CSV escaping;
- UTF-8 запис;
- `CsvParser`;
- підтримку quoted і multiline CSV;
- підтримку LF і CRLF;
- `fromFields(...)`;
- `fromCsv(...)`;
- `MenuItemCsvStorage`;
- повний round-trip;
- перевірку файлових та форматних помилок;
- спільний `Exporter<T>`;
- `JsonExporter<T>`;
- `AnnotatedFieldResolver`;
- reflection cache;
- benchmark кешування.

Кількість автоматизованих тестів збільшено:

```text
76 → 141
```

---

# Сумісність з Lab 4

Додавання storage-шару не змінило попередню зовнішню поведінку програми.

Для того самого:

```text
data/input.csv
```

Lab 5 формує:

```text
Меню кафе — варіант 5
Коректних записів: 3
Середня ціна: 113.50
Найбільша вага: 350 г
Найдовший час приготування: 25 хв
```

Отже основні контрольні показники Lab 4 збережено.

---

# Параметри командного рядка

Програма підтримує:

```text
--help
--version
--input <файл>
--output <файл>
```

`--help` — виведення довідки.

`--version` — поточна версія програми.

`--input <файл>` — шлях до основного UTF-8 файла.

`--output <файл>` — шлях до текстового звіту.

---

# Maven

Проєкт використовує Maven Wrapper.

## Тести

Windows:

```powershell
.\mvnw.cmd clean test
```

macOS / Ubuntu:

```bash
./mvnw clean test
```

## Повна перевірка

Windows:

```powershell
.\mvnw.cmd clean verify
```

macOS / Ubuntu:

```bash
./mvnw clean verify
```

## Пакування

Windows:

```powershell
.\mvnw.cmd clean package
```

macOS / Ubuntu:

```bash
./mvnw clean package
```

Після збірки створюється виконуваний JAR:

```text
target/lab01-5.0.0.jar
```

---

# Запуск JAR

Перевірка версії:

```powershell
java -jar target/lab01-5.0.0.jar --version
```

Результат:

```text
5.0.0
```

Довідка:

```powershell
java -jar target/lab01-5.0.0.jar --help
```

Контрольний запуск:

```powershell
java -jar target/lab01-5.0.0.jar --input data/input.csv --output out/report.txt
```

Читання UTF-8 звіту у PowerShell:

```powershell
Get-Content out/report.txt -Encoding UTF8
```

---

# Версіювання

Єдиним джерелом версії застосунку є:

```text
pom.xml
```

Поточна версія:

```text
5.0.0
```

Параметр:

```text
--version
```

виводить:

```text
5.0.0
```

Hardcoded-версія у Java-коді не використовується.

Фінальний Git tag Lab 5:

```text
v5.0.0
```

створюється після завершення фінального merge.

---

# Тестування

Для автоматизованого тестування використовується JUnit 5.

Фактична кількість тестів після Lab 5:

```text
141
```

Результат:

```text
Tests run: 141
Failures: 0
Errors: 0
Skipped: 0
BUILD SUCCESS
```

## Тести попередніх лабораторних робіт

Збережено:

- `MainTest` — 10;
- `MenuItemTest` — 20;
- `MenuItemPolymorphismTest` — 10;
- `MenuItemEqualityTest` — 11;
- `MenuItemSealedTest` — 4;
- `MenuItemQueriesTest` — 21.

Разом до Lab 5:

```text
76
```

## Нові тести Lab 5

Додано:

- `RepositoryTest` — 8;
- `DataStorageExceptionTest` — 2;
- `MenuItemRecordTest` — 10;
- `CsvExporterTest` — 11;
- `CsvParserTest` — 9;
- `MenuItemRecordCsvTest` — 8;
- `MenuItemCsvStorageTest` — 6;
- `AnnotatedFieldResolverTest` — 4;
- `JsonExporterTest` — 6;
- `ReflectionCacheBenchmarkTest` — 1.

Разом нових тестів:

```text
65
```

Загалом:

```text
76 + 65 = 141
```

---

# Що перевіряють тести Lab 5

Автоматизовані тести перевіряють:

- generic `Repository<T>`;
- `add(T)`;
- immutable snapshot;
- незалежність старого snapshot після зміни repository;
- `find(Predicate<? super T>)`;
- `null`-перевірки;
- `DataStorageException`;
- збереження `cause`;
- runtime-доступність `@CsvColumn`;
- `MenuItemRecord`;
- `MenuCategory`;
- валідацію полів;
- детермінований порядок reflection-полів;
- CSV header;
- CSV export;
- escaping коми;
- escaping лапок;
- multiline escaping;
- порожній набір;
- UTF-8 файл;
- автоматичне створення директорії;
- quoted CSV;
- escaped quotes;
- multiline CSV;
- LF;
- CRLF;
- незакриті лапки;
- символ після закритої лапки;
- `fromFields`;
- `fromCsv`;
- неправильну кількість полів;
- неправильне число;
- невідому категорію;
- повторну предметну валідацію;
- round-trip;
- збереження ключа `name`;
- збереження порядку;
- порожній CSV;
- CSV лише із заголовком;
- неправильний заголовок;
- пошкоджений рядок;
- файлову помилку;
- `IOException` у `cause`;
- JSON export;
- JSON escaping;
- спільний `Exporter<T>`;
- кеш reflection-полів;
- очищення кешу;
- benchmark.

---

# Статичний аналіз

Для статичного аналізу використовується SpotBugs.

Він запускається під час:

```text
verify
```

Фактичний результат Lab 5:

```text
BugInstance size is 0
Error size is 0
No errors/warnings found
BUILD SUCCESS
```

---

# GitHub Actions

Workflow:

```text
.github/workflows/ci.yml
```

запускається під час:

```text
push
pull_request
```

Проєкт перевіряється на:

- Ubuntu;
- Windows;
- macOS.

Використовується JDK 21 та Maven Wrapper.

CI виконує:

1. checkout;
2. встановлення JDK;
3. Maven cache;
4. `verify`;
5. усі попередні та нові JUnit-тести;
6. SpotBugs;
7. створення виконуваного JAR;
8. публікацію JAR як artifact.

Після успішної перевірки створюються окремі JAR artifacts для:

```text
Ubuntu
Windows
macOS
```

---

# Структура проєкту

```text
cafe-menu/
├── .github/
│   └── workflows/
│       └── ci.yml
├── .mvn/
│   └── wrapper/
│       └── maven-wrapper.properties
├── data/
│   └── input.csv
├── out/
│   └── report.txt
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── ua/
│   │   │       └── lpnu/
│   │   │           └── kzp/
│   │   │               ├── AnnotatedFieldResolver.java
│   │   │               ├── AppArguments.java
│   │   │               ├── ArgumentsParser.java
│   │   │               ├── CafeMenuController.java
│   │   │               ├── CsvColumn.java
│   │   │               ├── CsvExporter.java
│   │   │               ├── CsvParser.java
│   │   │               ├── DataStorageException.java
│   │   │               ├── Dessert.java
│   │   │               ├── Dish.java
│   │   │               ├── Drink.java
│   │   │               ├── Exporter.java
│   │   │               ├── JsonExporter.java
│   │   │               ├── Main.java
│   │   │               ├── MenuCategory.java
│   │   │               ├── MenuItem.java
│   │   │               ├── MenuItemCsvStorage.java
│   │   │               ├── MenuItemQueries.java
│   │   │               ├── MenuItemRecord.java
│   │   │               ├── MenuKind.java
│   │   │               ├── PriceWeight.java
│   │   │               ├── ProjectVersion.java
│   │   │               ├── ReflectionCacheBenchmark.java
│   │   │               └── ReflectionCacheBenchmarkMain.java
│   │   └── resources/
│   │       └── version.properties
│   └── test/
│       └── java/
│           └── ua/
│               └── lpnu/
│                   └── kzp/
│                       ├── AnnotatedFieldResolverTest.java
│                       ├── CsvExporterTest.java
│                       ├── CsvParserTest.java
│                       ├── DataStorageExceptionTest.java
│                       ├── JsonExporterTest.java
│                       ├── MainTest.java
│                       ├── MenuItemCsvStorageTest.java
│                       ├── MenuItemEqualityTest.java
│                       ├── MenuItemPolymorphismTest.java
│                       ├── MenuItemQueriesTest.java
│                       ├── MenuItemRecordCsvTest.java
│                       ├── MenuItemRecordTest.java
│                       ├── MenuItemSealedTest.java
│                       ├── MenuItemTest.java
│                       ├── ReflectionCacheBenchmarkTest.java
│                       └── RepositoryTest.java
├── .editorconfig
├── .gitattributes
├── .gitignore
├── mvnw
├── mvnw.cmd
├── pom.xml
├── README.md
└── REPORT.md
```

---

# Результати Lab 5

У лабораторній роботі №5:

- створено `Repository<T>` без raw types;
- реалізовано immutable snapshot;
- реалізовано пошук через `Predicate<? super T>`;
- створено `DataStorageException`;
- реалізовано збереження `cause`;
- створено `MenuItemRecord`;
- створено `MenuCategory`;
- створено runtime-анотацію `@CsvColumn`;
- реалізовано generic `CsvExporter<T>`;
- реалізовано reflection-доступ до полів;
- реалізовано детермінований порядок CSV;
- реалізовано CSV escaping;
- реалізовано UTF-8 read/write;
- реалізовано `CsvParser`;
- підтримано quoted, multiline, LF і CRLF;
- реалізовано `fromFields` і `fromCsv`;
- реалізовано `MenuItemCsvStorage`;
- реалізовано повний round-trip;
- перевірено форматні та файлові помилки;
- створено спільний `Exporter<T>`;
- реалізовано `JsonExporter<T>`;
- реалізовано кеш reflection-полів;
- виконано benchmark на 5000 записах у 10 ітераціях;
- отримано `47.835 ms` без кешу та `8.672 ms` з кешем;
- кількість тестів збільшено до `141`;
- усі тести проходять;
- SpotBugs не виявляє дефектів;
- створюється `lab01-5.0.0.jar`;
- попередній контрольний результат Lab 4 збережено.

## Посилання на ресурси проєкту

GitHub-репозиторій:

https://github.com/danya87/cafe-menu

GitHub Actions:

https://github.com/danya87/cafe-menu/actions

Pull Request Lab 5:

https://github.com/danya87/cafe-menu/pull/30

Фінальний CI-запуск:

https://github.com/danya87/cafe-menu/actions/runs/48828187514

Git tag:

TODO: додати після merge