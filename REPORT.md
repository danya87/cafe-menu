# Звіт до лабораторної роботи №6

## 1. Тема, номер і варіант

**Лабораторна робота №6**

**Тема:** «Обробка даних засобами Python».

**Індивідуальний варіант:** 5.

**Предметна область:** меню кафе.

**Основна операційна система для локальної розробки:** Windows 11.

**Локальна версія Python:** TODO — вставити фактичний результат `python --version`.

**Версія Python у GitHub Actions:** 3.12.

**Версія Python-пакета:** 6.0.0.

Лабораторна робота №6 виконана як окремий Python-блок проєкту.

Java-реалізація попередніх лабораторних робіт не переноситься в Python один до одного. Для Lab 6 використано ту саму предметну область та номер варіанта, але реалізовано окремий Python-пакет відповідно до методичних вимог.

Основний процес:

```text
CSV
 ↓
loader.py
 ↓
типізовані словники
 ↓
analysis.py
 ↓
reporting.py
 ↓
текстовий звіт
```

Додатково реалізовано:

```text
CLI
pytest
Ruff
wheel
GitHub Actions
streaming
benchmark
```

GitHub-репозиторій:

```text
https://github.com/danya87/cafe-menu
```

Фінальна Python-гілка:

```text
python
```

Робоча гілка лабораторної роботи:

```text
develop-lab6
```

---

## 2. Мета роботи

Метою лабораторної роботи було створити модульний Python-застосунок для предметної області **«Меню кафе»**, який:

- читає CSV-файл;
- перевіряє його структуру;
- перетворює текстові поля на встановлені типи;
- використовує базові колекції Python;
- виконує предметний аналіз;
- формує стабільний текстовий звіт;
- обробляє помилки через власний виняток;
- запускається через CLI;
- перевіряється автоматизованими тестами;
- проходить Ruff;
- збирається у wheel;
- встановлюється у чистому середовищі;
- перевіряється в GitHub Actions на Ubuntu, Windows і macOS.

У межах додаткового завдання також реалізовано потокову обробку великого CSV через generator та `itertools`, а також порівняння streaming та in-memory підходів за часом і піковим використанням пам'яті.

---

## 3. Формат CSV

Для варіанта 5 використовується CSV із машинними англомовними назвами полів:

```text
name,category,price,weight,minutes
```

### Поля

| Поле | Тип після перетворення | Призначення |
|---|---|---|
| `name` | `str` | назва позиції меню |
| `category` | `str` | категорія |
| `price` | `float` | ціна |
| `weight` | `int` | вага |
| `minutes` | `int` | час приготування |

Контрольний файл:

```text
data/input.csv
```

Вміст:

```csv
name,category,price,weight,minutes
Борщ український,Основні страви,145.50,350,25
Капучино,Напої,75.00,250,7
Сирники,Десерти,120.00,220,15
"Салат ""Цезар"", класичний",Закуски,135.00,200,12
Лимонад,Напої,60.00,400,5
Картопля по-селянськи,Основні страви,95.00,300,20
Чізкейк,Десерти,110.00,180,18
```

Контрольний набір містить:

```text
7 записів
4 категорії
```

### Екранований CSV

Запис:

```text
Салат "Цезар", класичний
```

зберігається як:

```text
"Салат ""Цезар"", класичний"
```

Такий рядок правильно обробляється стандартним модулем Python `csv`.

### Правило порожнього CSV

Повністю порожній файл:

```text
0 байтів
```

вважається помилковим, оскільки не має заголовка.

Результат:

```text
DataError
```

Файл, який містить лише правильний заголовок:

```text
name,category,price,weight,minutes
```

є коректним та повертає:

```python
[]
```

---

## 4. Структура модулів

Python-проєкт побудовано за структурою `src layout`.

Основний пакет:

```text
src/kzp_lab06/
```

Структура:

```text
src/kzp_lab06/
├── __init__.py
├── analysis.py
├── benchmark.py
├── cli.py
├── errors.py
├── loader.py
├── reporting.py
└── streaming.py
```

### `errors.py`

Містить власний виняток:

```python
DataError
```

Він використовується для:

- помилок CSV;
- неправильних значень;
- файлових помилок;
- помилок запису звіту.

### `loader.py`

Відповідає за:

- читання CSV;
- `csv.DictReader`;
- перевірку заголовка;
- нормалізацію тексту;
- перетворення типів;
- предметну валідацію;
- генератор `iter_records`;
- звичайне in-memory завантаження `load_records`.

### `analysis.py`

Виконує:

```text
minutes <= 20
```

пошук унікальних категорій, середньої ціни за категоріями, найдешевшої та найдорожчої позиції.

### `reporting.py`

Відповідає за:

- формування тексту;
- детермінований порядок;
- UTF-8;
- LF;
- запис через `with`.

### `cli.py`

Відповідає за:

- аргументи командного рядка;
- input/output paths;
- stdout;
- stderr;
- exit codes.

### `streaming.py`

Містить streaming-обробку великого CSV через:

```python
yield
itertools.islice
```

### `benchmark.py`

Створює великий контрольний CSV та вимірює:

```text
час
peak memory
```

для in-memory та streaming підходів.

---

## 5. Перетворення даних

CSV читається через:

```python
csv.DictReader
```

Файл відкривається з:

```python
encoding="utf-8"
newline=""
```

Після `DictReader` усі поля спочатку є текстовими.

У loader виконується перетворення:

```text
name      → str
category  → str
price     → float
weight    → int
minutes   → int
```

Текстові значення нормалізуються через:

```python
strip()
```

### Колекції

У роботі використано всі передбачені методичкою основні колекції.

#### List

Основний in-memory набір:

```python
list[MenuRecord]
```

#### Dict

Один запис представлений як:

```python
dict[str, str | float | int]
```

Також словник використовується для:

```text
середньої ціни за категоріями
```

#### Set

Для унікальних категорій:

```python
set[str]
```

### Comprehensions

List comprehension використовується для відбору:

```python
[
    record
    for record in records
    if int(record["minutes"]) <= max_minutes
]
```

Set comprehension:

```python
{
    str(record["category"])
    for record in records
}
```

Dict comprehension використовується для формування агрегованих значень.

---

## 6. Функції

У Lab 6 реалізовано функцію:

```python
summarize(
    records,
    *metrics,
    max_minutes=20,
    **labels,
)
```

Вона демонструє три окремі механізми Python.

### Типове значення

```python
max_minutes=20
```

Якщо значення не задано, використовується поріг:

```text
20
```

### `*args`

Показники передаються як довільні позиційні аргументи:

```python
"count"
"selected_count"
"cheapest"
```

### `**kwargs`

Власні підписи:

```python
count="Кількість"
selected_count="Швидкі"
cheapest="Найдешевша"
```

Приклад:

```python
summarize(
    records,
    "count",
    "selected_count",
    "cheapest",
    count="Кількість",
    selected_count="Швидкі",
    cheapest="Найдешевша",
)
```

Невідома метрика завершується:

```text
ValueError
```

---

## 7. Алгоритм аналізу

Для варіанта 5 методикою визначено:

```text
відбір       — minutes <= 20
словник      — середня price за category
множина      — category
звіт         — найдешевша й найдорожча позиція
```

### Відбір

Умова:

```python
minutes <= 20
```

Контрольний результат:

```text
6 записів
```

Запис із:

```text
minutes = 20
```

включається.

До вибірки входять:

```text
Капучино
Сирники
Салат "Цезар", класичний
Лимонад
Картопля по-селянськи
Чізкейк
```

### Унікальні категорії

```text
Основні страви
Напої
Десерти
Закуски
```

Кількість:

```text
4
```

### Середня ціна за категоріями

Фактичний результат:

```text
Десерти: 115.00
Закуски: 135.00
Напої: 67.50
Основні страви: 120.25
```

Перед виведенням ключі сортуються через:

```python
sorted(...)
```

Тому результат не залежить від випадкового порядку.

### Найдешевша позиція

```text
Лимонад — 60.00 грн
```

### Найдорожча позиція

```text
Борщ український — 145.50 грн
```

---

## 8. Обробка помилок

Для очікуваних помилок створено:

```python
DataError
```

Помилка може містити:

```text
номер рядка
назву поля
контекст
```

Наприклад:

```text
Некоректне числове значення (рядок 2, поле 'price')
```

Першопричина не втрачається.

Використовується:

```python
raise DataError(...) from error
```

Тому доступний:

```python
__cause__
```

### Основні помилки

| Помилка | Реакція | Cause |
|---|---|---|
| порожній файл | `DataError` | — |
| неправильний header | `DataError` | — |
| неправильний `price` | `DataError` | `ValueError` |
| неправильний `weight` | `DataError` | `ValueError` |
| неправильний `minutes` | `DataError` | `ValueError` |
| `NaN` | `DataError` | `ValueError` |
| `Infinity` | `DataError` | `ValueError` |
| від'ємне число | `DataError` | — |
| відсутнє значення | `DataError` | — |
| зайве поле | `DataError` | — |
| пошкоджений quoted CSV | `DataError` | `csv.Error` |
| відсутній файл | `DataError` | `OSError` |
| помилка запису | `DataError` | `OSError` |

Голий:

```python
except:
```

не використовується.

---

## 9. Файловий звіт

Типовий вихідний файл:

```text
reports/summary.txt
```

Запис виконується через:

```python
with path.open(
    "w",
    encoding="utf-8",
    newline="\n",
)
```

Застосовано:

- `Path`;
- `with`;
- UTF-8;
- LF;
- створення батьківського каталогу;
- стабільний порядок.

Повний контрольний звіт:

```text
Меню кафе — лабораторна робота №6
Варіант 5

Кількість записів: 7
Кількість категорій: 4
Найдешевша позиція: Лимонад — 60.00 грн
Найдорожча позиція: Борщ український — 145.50 грн

Середня ціна за категоріями:
Десерти: 115.00
Закуски: 135.00
Напої: 67.50
Основні страви: 120.25

Відбір: minutes <= 20
Кількість відібраних записів: 6
Капучино: price=75.00, minutes=7
Сирники: price=120.00, minutes=15
Салат "Цезар", класичний: price=135.00, minutes=12
Лимонад: price=60.00, minutes=5
Картопля по-селянськи: price=95.00, minutes=20
Чізкейк: price=110.00, minutes=18
```

### CLI

Успішний запуск:

```powershell
kzp-lab06 data/input.csv reports/summary.txt
```

Результат:

```text
KZP Lab 6 — Меню кафе
Звіт збережено: reports\summary.txt
```

Код завершення:

```text
0
```

Помилковий запуск:

```powershell
kzp-lab06 data/missing.csv reports/error.txt
```

Результат:

```text
Помилка: Не вдалося прочитати файл 'data\missing.csv'
```

Перевірка:

```powershell
$LASTEXITCODE
```

Результат:

```text
2
```

Повідомлення про очікувану помилку виводиться в:

```text
stderr
```

---

## 10. Тестування

Для автоматизованого тестування використовується:

```text
pytest
```

Фінальний локальний результат:

```text
57 passed
```

Команда:

```powershell
python -m pytest
```

### Основні групи тестів

#### Package

Перевіряється:

- імпорт пакета;
- базовий CLI.

#### DataError

Перевіряється:

- повідомлення;
- номер рядка;
- назва поля.

#### Loader

Перевіряється:

- коректний CSV;
- точний header;
- header-only;
- порожній файл;
- неправильний header;
- неправильний float;
- неправильний int;
- missing value;
- negative value;
- `NaN`;
- `Infinity`;
- quoted-поле;
- file error;
- `__cause__`.

#### CSV edge cases

Перевіряється:

```text
LF
CRLF
quoted comma
escaped quotes
duplicates
missing trailing value
extra value
malformed quoted CSV
strip()
zero boundary values
```

#### Analysis

Перевіряється:

- `minutes <= 20`;
- межа `20`;
- custom threshold;
- negative threshold;
- категорії;
- середні ціни;
- cheapest;
- most expensive;
- empty input;
- default parameter;
- `*args`;
- `**kwargs`;
- unknown metric.

#### Reporting

Перевіряється:

- контрольні значення;
- детермінований порядок;
- empty report;
- UTF-8;
- створення директорій;
- LF.

#### CLI

Перевіряється:

```text
exit 0
exit 2
stdout
stderr
output file
```

#### Streaming

Перевіряється:

- `iter_records`;
- часткове споживання;
- порядок;
- batches;
- різні `batch_size`;
- streaming result.

#### Benchmark

Перевіряється:

- generation;
- кількість записів;
- рівність streaming та in-memory результатів;
- коректність вимірювань.

---

## 11. Якість та пакетування

### Ruff

Lint:

```powershell
ruff check .
```

Фінальний результат:

```text
All checks passed!
```

Перевірка форматування:

```powershell
ruff format --check .
```

Результат:

```text
усі файли відформатовані
```

### Wheel

Збірка:

```powershell
python -m build
```

Створюються:

```text
kzp_lab06_cafe_menu-6.0.0.tar.gz
kzp_lab06_cafe_menu-6.0.0-py3-none-any.whl
```

Wheel перевірено в окремому середовищі:

```text
.venv-wheel
```

Встановлення:

```powershell
$wheel = Get-ChildItem dist\*.whl | Select-Object -First 1

.\.venv-wheel\Scripts\python.exe -m pip install $wheel.FullName
```

Перевірка метаданих:

```powershell
.\.venv-wheel\Scripts\python.exe -m pip show kzp-lab06-cafe-menu
```

Результат:

```text
Name: kzp-lab06-cafe-menu
Version: 6.0.0
```

Перевірка залежностей:

```powershell
.\.venv-wheel\Scripts\python.exe -m pip check
```

Результат:

```text
No broken requirements found.
```

Запуск встановленого CLI:

```powershell
.\.venv-wheel\Scripts\kzp-lab06.exe data/input.csv reports/wheel-summary.txt
```

Пакет успішно формує той самий контрольний звіт.

---

## 12. GitHub Actions

Workflow:

```text
.github/workflows/python-ci.yml
```

Запускається на:

```text
push
pull_request
```

Matrix:

```text
ubuntu-latest
windows-latest
macos-latest
```

В CI використовується:

```text
Python 3.12
```

На кожній ОС виконуються:

```text
pytest
ruff check .
ruff format --check .
python -m build
```

Після package build wheel завантажується як artifact.

Фактичний результат:

```text
verify-ubuntu-latest  — Success
verify-windows-latest — Success
verify-macos-latest   — Success
```

Кількість artifacts:

```text
3
```

Artifacts:

```text
kzp-lab06-wheel-ubuntu-latest
kzp-lab06-wheel-windows-latest
kzp-lab06-wheel-macos-latest
```

Посилання на загальну сторінку Actions:

```text
https://github.com/danya87/cafe-menu/actions
```

Фінальний CI run:

```text
TODO: вставити URL фінального CI run
```

---

## 13. GitHub Issues і Pull Request

Розробка Lab 6 виконується у:

```text
develop-lab6
```

Фінальна Python-гілка:

```text
python
```

Роботу поділено на логічні Issues:

| Issue | Етап | Перевірка |
|---|---|---|
| #TODO | Prepare Python project | `.venv`, `pyproject.toml`, smoke tests |
| #TODO | CSV loader and validation | loader tests, `DataError` |
| #TODO | Analysis, report and CLI | analysis/report/CLI tests |
| #TODO | Extend CSV tests and code quality | edge cases, Ruff |
| #TODO | Wheel and reproducible installation | wheel, `.venv-wheel`, `pip check` |
| #TODO | Star task: streaming and benchmark | generator, `itertools`, benchmark |
| #TODO | Python CI and wheel artifacts | 3 ОС, 3 artifacts |
| #TODO | Documentation and release | README, REPORT, PR, tag |

Робочий процес:

```text
python
   ↓
develop-lab6
   ↓
Issues
   ↓
commits
   ↓
Pull Request
   ↓
GitHub Actions
   ↓
merge
   ↓
v6.0.0
```

Фінальний Pull Request:

```text
develop-lab6 → python
```

URL:

```text
TODO: вставити після створення PR
```

---

## Завдання із зірочкою

Для великих CSV реалізовано generator:

```python
iter_records(path)
```

Він використовує:

```python
yield
```

і повертає записи по одному.

Базова функція:

```python
load_records(path)
```

збережена та працює як:

```python
list(iter_records(path))
```

Для batch-обробки реалізовано:

```python
batched_records(...)
```

із:

```python
itertools.islice
```

Streaming-аналіз виконує:

```text
count
unique categories
average price by category
minutes <= 20
cheapest
most expensive
```

без збереження всіх записів у списку.

### Benchmark

Для benchmark створюється:

```text
100000 записів
```

Вимірювання часу:

```python
time.perf_counter()
```

Вимірювання пікової пам'яті:

```python
tracemalloc
```

Фактичний результат:

```text
Records: 100000

In-memory:
time: 1.419342 s
peak memory: 40.598 MiB

Streaming:
time: 1.739544 s
peak memory: 0.867 MiB

Results equal: True
```

У цьому запуску streaming був дещо повільнішим:

```text
1.739544 s
```

проти:

```text
1.419342 s
```

Однак peak memory зменшився:

```text
40.598 MiB
→
0.867 MiB
```

Тобто приблизно у:

```text
46.8 раза
```

Streaming та in-memory результати повністю збігаються:

```text
Results equal: True
```

Unit-тест навмисно не перевіряє:

```python
streaming_time < in_memory_time
```

оскільки швидкість залежить від:

- операційної системи;
- Python runtime;
- кешування;
- поточного навантаження;
- файлової системи.

Ключовими властивостями є:

```text
рівність результату
менше використання пам'яті
відсутність необхідності завантажувати весь CSV
```

---

## 14. Академічна доброчесність

Під час виконання лабораторної роботи використовувався ChatGPT як допоміжний консультативний інструмент.

Остаточні зміни додавалися у власний GitHub-репозиторій, запускалися локально та перевірялися через фактичні результати pytest, Ruff, wheel і GitHub Actions.

### Ролі

**Менеджер**

Використовувався для:

- аналізу методичних вимог;
- поділу роботи на Issues;
- планування етапів;
- контролю Level 1–3 та додаткового завдання.

**Python-консультант**

Використовувався для:

- `csv.DictReader`;
- loader;
- analysis;
- reporting;
- CLI;
- generator;
- `itertools`;
- benchmark.

**QA / Валідатор**

Використовувався для підбору тестів:

- правильний CSV;
- порожній input;
- header-only;
- bad number;
- missing column;
- missing value;
- duplicates;
- quoted CSV;
- LF;
- CRLF;
- boundary values;
- CLI codes.

**DevOps**

Використовувався для:

- `.venv`;
- pytest;
- Ruff;
- wheel;
- `.venv-wheel`;
- `pip check`;
- GitHub Actions;
- artifacts;
- versioning.

**Документатор**

Використовувався для:

- README;
- REPORT;
- структури опису;
- контрольних питань;
- підготовки матеріалів для формального звіту.

### Приклади запитів

- проаналізувати методичні вимоги Lab 6;
- визначити точні вимоги варіанта 5;
- створити структуру Python-проєкту;
- налаштувати `.venv`;
- реалізувати CSV loader;
- додати `DataError`;
- перевірити `raise ... from`;
- реалізувати analysis;
- реалізувати CLI;
- додати edge-case тести;
- перевірити Ruff;
- зібрати wheel;
- перевірити wheel у чистому середовищі;
- реалізувати streaming;
- підготувати benchmark;
- налаштувати CI на трьох ОС.

### Прийняті рекомендації

Прийнято:

- використовувати стандартний `csv.DictReader`;
- використовувати `encoding="utf-8"` і `newline=""`;
- розділити модулі;
- зберігати cause через `raise ... from`;
- використовувати stable ordering;
- не застосовувати голий `except`;
- перевіряти wheel у чистій `.venv-wheel`;
- використовувати generator для streaming;
- застосовувати `itertools.islice`;
- вимірювати пам'ять через `tracemalloc`;
- не робити нестабільний тест на обов'язкову перевагу streaming за швидкістю.

### Виправлені проблеми

Під час роботи Ruff виявив зауваження до імпорту:

```python
Sequence
```

Було використано рекомендований імпорт:

```python
from collections.abc import Sequence
```

Також перед завершенням streaming-етапу Ruff автоматично виправив два форматно-стильові зауваження через:

```powershell
ruff check . --fix
```

Після цього:

```text
ruff check . — passed
ruff format --check . — passed
57 passed
```

### Власний внесок

Автор:

- створював і редагував файли проєкту;
- запускав локальні команди;
- аналізував результати;
- працював із Git;
- створював Issues;
- перевіряв CLI;
- перевіряв wheel;
- запускав benchmark;
- перевіряв CI;
- приймав остаточні рішення щодо структури та поведінки програми.

---

## 15. Відповіді на контрольні питання

1. **Яку роль виконує `pyproject.toml` у Python-проєкті?**

   Він містить метадані пакета, версію, мінімальну версію Python, dev-залежності, build backend, console script і конфігурацію інструментів.

2. **Навіщо створюється віртуальне середовище?**

   Воно ізолює залежності конкретного проєкту від системного Python та інших Python-проєктів.

3. **Чому CSV відкривається з `newline=""`?**

   Це передає обробку фізичних закінчень рядків стандартному модулю `csv`, який правильно працює з LF, CRLF і quoted-полями.

4. **Які типи повертає `csv.DictReader` без перетворення?**

   Назви стовпців стають ключами словника, а значення полів є рядками або `None` для відсутнього поля.

5. **Чому `split(",")` не є коректним CSV-parser?**

   Кома може бути частиною quoted-поля. CSV також підтримує escaped quotes та multiline-поля.

6. **Чим відрізняються list, dict і set?**

   `list` зберігає впорядковану послідовність із можливими дублікатами, `dict` зберігає пари ключ-значення, а `set` — унікальні значення.

7. **Коли comprehension є доцільним?**

   Для короткого зрозумілого відбору або перетворення. Для складного накопичення з кількома станами звичайний цикл може бути читабельнішим.

8. **Що містять `*args` і `**kwargs`?**

   `*args` збирає додаткові позиційні аргументи у tuple, а `**kwargs` — додаткові іменовані аргументи у dict.

9. **Чому змінний об'єкт небезпечний як default parameter?**

   Він створюється один раз під час визначення функції. Його зміни можуть зберігатися між викликами.

10. **Як `raise ... from error` зберігає першопричину?**

    Початковий виняток записується у `__cause__` нового винятку.

11. **Чому loader, analysis і reporting розділено?**

    Кожний модуль має одну відповідальність. Це спрощує тестування, повторне використання та зміну окремих частин.

12. **Яку гарантію дає `with`?**

    Ресурс буде коректно закритий після виходу з блоку навіть при винятку.

13. **Навіщо потрібен детермінований порядок?**

    Однаковий input повинен формувати однаковий output на різних запусках і ОС.

14. **Які два сценарії порожнього CSV перевіряються?**

    Повністю порожній файл без header є помилкою, а файл лише з правильним header є коректним порожнім набором.

15. **Чим behavioral test відрізняється від тесту реалізації?**

    Behavioral test перевіряє зовнішню поведінку та контракт, а не конкретний внутрішній алгоритм.

16. **Які файли знаходить pytest?**

    За типовими правилами — `test_*.py` та `*_test.py`, а також функції й методи з префіксом `test_`.

17. **Які перевірки виконує Ruff?**

    `ruff check` виконує lint-перевірку, а `ruff format --check` перевіряє форматування без зміни файлів.

18. **Які CLI-коди використовуються?**

    Для успішного виконання:

    ```text
    0
    ```

    Для очікуваної помилки:

    ```text
    2
    ```

19. **Навіщо у CI запускати тести, Ruff і build?**

    Це незалежні перевірки: pytest перевіряє поведінку, Ruff — якість і форматування, а build доводить можливість створити реальний пакет.

20. **Які результати потрібно задекларувати в REPORT?**

    Формат CSV, типи, алгоритм, помилки, приклад звіту, CLI, pytest, Ruff, wheel, CI, Issues/PR, version/tag і результат benchmark додаткового завдання.

---

## 16. Висновки

У лабораторній роботі №6 для предметної області **«Меню кафе»** створено модульний Python-пакет:

```text
kzp-lab06-cafe-menu
```

версії:

```text
6.0.0
```

CSV читається через:

```python
csv.DictReader
```

з:

```text
UTF-8
newline=""
```

Для контрольних даних реалізовано:

```text
name
category
price
weight
minutes
```

Для варіанта 5 виконуються:

```text
minutes <= 20
average price by category
unique categories
cheapest item
most expensive item
```

Контрольний результат:

```text
Кількість записів: 7
Кількість категорій: 4
Найдешевша позиція: Лимонад — 60.00 грн
Найдорожча позиція: Борщ український — 145.50 грн
```

Середні ціни:

```text
Десерти: 115.00
Закуски: 135.00
Напої: 67.50
Основні страви: 120.25
```

Відбір:

```text
minutes <= 20
```

дає:

```text
6 записів
```

Для помилок реалізовано:

```python
DataError
```

із номером рядка, назвою поля та збереженням першопричини.

Фінальний тестовий набір:

```text
57 passed
```

Ruff:

```text
ruff check . — passed
ruff format --check . — passed
```

Wheel:

```text
kzp_lab06_cafe_menu-6.0.0-py3-none-any.whl
```

успішно встановлено у чистому середовищі.

```text
pip check
→ No broken requirements found.
```

GitHub Actions успішно перевіряє:

```text
Ubuntu
Windows
macOS
```

і створює:

```text
3 wheel artifacts
```

У межах завдання із зірочкою оброблено:

```text
100000 записів
```

Фактичний benchmark:

```text
In-memory:
1.419342 s
40.598 MiB

Streaming:
1.739544 s
0.867 MiB

Results equal: True
```

Streaming у цьому запуску використав приблизно у:

```text
46.8 раза
```

менше пікової пам'яті при повній рівності результатів.

Таким чином створено відтворюваний Python-пакет із модульною архітектурою, CSV-обробкою, тестами, CLI, пакетуванням, CI та потоковою обробкою великих даних.

Отримані модулі `loader`, `analysis`, `reporting`, `errors` і CLI є основою для наступної лабораторної роботи, у якій словникові записи можуть бути перетворені на об'єктну модель Python.

---

## Посилання на ресурси

GitHub-репозиторій:

```text
https://github.com/danya87/cafe-menu
```

Python-гілка:

```text
https://github.com/danya87/cafe-menu/tree/python
```

Робоча гілка Lab 6:

```text
https://github.com/danya87/cafe-menu/tree/develop-lab6
```

GitHub Actions:

```text
https://github.com/danya87/cafe-menu/actions
```

Python CI workflow:

```text
https://github.com/danya87/cafe-menu/actions/workflows/python-ci.yml
```

Issues:

```text
TODO: вставити фактичні номери Issues Lab 6
```

Фінальний Pull Request:

```text
TODO: вставити після створення PR
```

Фінальний зелений CI:

```text
TODO: вставити посилання на фінальний Actions run
```

Wheel artifacts:

```text
TODO: вставити посилання на фінальний Actions run
```

Git tag `v6.0.0`:

```text
TODO: вставити після merge
```