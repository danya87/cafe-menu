# Лабораторна робота №6

## Варіант

**5 — Меню кафе**

## Технології

- Python 3.11+
- `csv`
- `pathlib`
- `pytest`
- `ruff`
- `build`
- GitHub Actions

Пакет:

```text
kzp-lab06-cafe-menu
```

Версія:

```text
6.0.0
```

---

## Призначення програми

Лабораторна робота №6 реалізована як окремий Python-блок проєкту.

Програма:

- читає CSV-файл меню кафе;
- перевіряє структуру та значення;
- перетворює текстові поля на типізовані значення;
- виконує аналіз даних;
- формує стабільний текстовий звіт;
- підтримує CLI;
- перевіряється через `pytest` і `ruff`;
- збирається у wheel;
- перевіряється в GitHub Actions на Ubuntu, Windows і macOS;
- підтримує потокову обробку великого CSV.

Python-частина розробляється окремо від Java-блоку попередніх лабораторних робіт.

---

## Формат CSV

Для варіанта 5 використовується CSV із заголовком:

```text
name,category,price,weight,minutes
```

Поля:

| Поле | Тип після завантаження | Призначення |
|---|---|---|
| `name` | `str` | назва позиції меню |
| `category` | `str` | категорія |
| `price` | `float` | ціна |
| `weight` | `int` | вага |
| `minutes` | `int` | час приготування |

Приклад:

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

Quoted-поле:

```text
"Салат ""Цезар"", класичний"
```

правильно читається стандартним модулем `csv`.

---

## Завдання варіанта 5

Для предметної області «Меню кафе» реалізовано:

```text
відбір        — minutes <= 20
словник       — середня price за category
множина       — унікальні category
звіт          — найдешевша та найдорожча позиція
```

Граничне значення:

```text
minutes = 20
```

включається до результату відбору.

---

## Структура модулів

Основний пакет:

```text
src/kzp_lab06/
```

Модулі:

```text
errors.py
loader.py
analysis.py
reporting.py
cli.py
streaming.py
benchmark.py
```

### `errors.py`

Містить власний виняток:

```python
DataError
```

Використовується для помилок CSV, значень і файлових операцій.

### `loader.py`

Відповідає за:

- читання CSV;
- перевірку заголовка;
- перетворення типів;
- валідацію;
- генератор `iter_records`;
- звичайне завантаження `load_records`.

### `analysis.py`

Містить предметний аналіз:

```text
filter_by_minutes
unique_categories
average_price_by_category
cheapest_item
most_expensive_item
summarize
```

### `reporting.py`

Формує детермінований текстовий звіт і записує його у UTF-8.

### `cli.py`

Містить CLI та обробку аргументів командного рядка.

### `streaming.py`

Реалізує потокову обробку без завантаження всіх записів у пам'ять.

### `benchmark.py`

Порівнює in-memory та streaming підходи за часом і peak memory.

---

## Завантаження CSV

CSV читається через:

```python
csv.DictReader
```

Файл відкривається з:

```python
encoding="utf-8"
newline=""
```

Перетворення типів:

```text
price   → float
weight  → int
minutes → int
```

Текстові значення нормалізуються через:

```python
strip()
```

Перевіряються:

- точний заголовок;
- обов'язкові значення;
- правильні числа;
- від'ємні значення;
- `NaN`;
- `Infinity`;
- зайві поля;
- пошкоджений quoted CSV.

---

## DataError

Використовується власний виняток:

```python
DataError
```

Помилка може містити:

- повідомлення;
- номер CSV-рядка;
- назву поля.

Наприклад:

```text
Некоректне числове значення (рядок 2, поле 'price')
```

Початкова причина зберігається через:

```python
raise DataError(...) from error
```

Наприклад:

```text
DataError
    ↓ __cause__
ValueError
```

Для файлової помилки:

```text
DataError
    ↓ __cause__
OSError
```

Голий:

```python
except:
```

не використовується.

---

## Колекції та comprehensions

У Lab 6 використано:

### List

```python
records: list[MenuRecord]
```

### List comprehension

Для відбору:

```python
[
    record
    for record in records
    if int(record["minutes"]) <= max_minutes
]
```

### Set

Для унікальних категорій:

```python
set[str]
```

### Set comprehension

```python
{
    str(record["category"])
    for record in records
}
```

### Dict

Для середньої ціни за категоріями:

```python
dict[str, float]
```

### Dict comprehension

Використовується для побудови агрегованих результатів.

---

## Функція з default, `*args` і `**kwargs`

Реалізовано:

```python
summarize(
    records,
    *metrics,
    max_minutes=20,
    **labels,
)
```

У цій функції:

```text
*metrics
```

задає набір показників;

```text
max_minutes=20
```

є типовим параметром;

```text
**labels
```

дозволяє змінювати назви результатів.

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

---

## Алгоритм аналізу

### Відбір

Умова:

```text
minutes <= 20
```

Для контрольного CSV:

```text
6 записів
```

проходять відбір.

### Унікальні категорії

Результат:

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

Контрольний результат:

```text
Десерти: 115.00
Закуски: 135.00
Напої: 67.50
Основні страви: 120.25
```

Категорії перед виведенням сортуються, тому порядок звіту детермінований.

### Найдешевша позиція

```text
Лимонад — 60.00 грн
```

### Найдорожча позиція

```text
Борщ український — 145.50 грн
```

---

## Текстовий звіт

Звіт записується через:

```python
with path.open(
    "w",
    encoding="utf-8",
    newline="\n",
)
```

Використовується:

- `with`;
- `Path`;
- UTF-8;
- LF;
- стабільний порядок.

Типовий файл:

```text
reports/summary.txt
```

Приклад:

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

---

## CLI

Після встановлення пакета доступна команда:

```powershell
kzp-lab06
```

Запуск із файлами:

```powershell
kzp-lab06 data/input.csv reports/summary.txt
```

Успішний результат:

```text
KZP Lab 6 — Меню кафе
Звіт збережено: reports\summary.txt
```

Exit code:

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

Exit code:

```text
2
```

Перевірка у PowerShell:

```powershell
$LASTEXITCODE
```

---

## Віртуальне середовище

Створення:

```powershell
python -m venv .venv
```

Активація на Windows:

```powershell
.\.venv\Scripts\Activate.ps1
```

Встановлення:

```powershell
python -m pip install --upgrade pip
python -m pip install -e ".[dev]"
```

Перевірка пакета:

```powershell
python -m pip show kzp-lab06-cafe-menu
```

---

## Тестування

Використовується:

```text
pytest
```

Команда:

```powershell
python -m pytest
```

Фактичний результат:

```text
57 passed
```

Тести перевіряють:

- імпорт пакета;
- CLI;
- `DataError`;
- валідний CSV;
- порожній CSV;
- header-only CSV;
- неправильний заголовок;
- неправильні `float` та `int`;
- відсутні значення;
- від'ємні числа;
- `NaN` та `Infinity`;
- quoted-поля;
- escaped quotes;
- LF;
- CRLF;
- дублікати;
- зайві поля;
- пошкоджений CSV;
- нормалізацію тексту;
- нульові значення;
- `minutes <= 20`;
- межу `20`;
- середню ціну за категорією;
- найдешевшу позицію;
- найдорожчу позицію;
- порожній аналіз;
- `*args`;
- `**kwargs`;
- типовий параметр;
- текстовий звіт;
- UTF-8;
- LF у звіті;
- streaming generator;
- batch-обробку;
- benchmark;
- рівність streaming та in-memory результатів.

---

## Ruff

Перевірка коду:

```powershell
ruff check .
```

Форматування:

```powershell
ruff format --check .
```

Фінальний результат:

```text
ruff check . — passed
ruff format --check . — passed
```

Для автоматичного форматування:

```powershell
ruff format .
```

---

## Wheel

Збірка:

```powershell
python -m build
```

Створюються:

```text
dist/kzp_lab06_cafe_menu-6.0.0-py3-none-any.whl
dist/kzp_lab06_cafe_menu-6.0.0.tar.gz
```

Для перевірки створюється окреме середовище:

```powershell
python -m venv .venv-wheel
```

Встановлення wheel:

```powershell
$wheel = Get-ChildItem dist\*.whl | Select-Object -First 1

.\.venv-wheel\Scripts\python.exe -m pip install $wheel.FullName
```

Перевірка:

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

Фактичний результат:

```text
No broken requirements found.
```

Запуск саме встановленого wheel:

```powershell
.\.venv-wheel\Scripts\kzp-lab06.exe data/input.csv reports/wheel-summary.txt
```

Wheel успішно формує той самий звіт.

---

## Потокова обробка

У межах додаткового завдання реалізовано:

```python
iter_records(path)
```

Функція використовує:

```python
yield
```

і повертає записи поступово.

Для batch-обробки використовується:

```python
itertools.islice
```

Реалізовано:

```python
batched_records(...)
analyze_streaming(...)
```

Streaming-аналіз не зберігає весь CSV як список.

---

## Benchmark

Benchmark виконується командою:

```powershell
python -m kzp_lab06.benchmark
```

Кількість записів:

```text
100000
```

Фактичний результат:

```text
In-memory:
time: 1.419342 s
peak memory: 40.598 MiB

Streaming:
time: 1.739544 s
peak memory: 0.867 MiB

Results equal: True
```

У цьому запуску streaming був трохи повільнішим, але використав приблизно у:

```text
46.8 раза
```

менше пікової пам'яті.

Результати streaming та in-memory повністю збігаються:

```text
Results equal: True
```

Benchmark використовує:

```python
time.perf_counter()
tracemalloc
```

Unit-тест не вимагає, щоб streaming був обов'язково швидшим, оскільки час залежить від JVM/OS — у цьому випадку Python runtime, навантаження системи та середовища виконання.

---

## GitHub Actions

Workflow:

```text
.github/workflows/python-ci.yml
```

запускається під час:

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

На кожній ОС CI виконує:

1. checkout;
2. встановлення Python;
3. встановлення dev-залежностей;
4. `pytest`;
5. `ruff check .`;
6. `ruff format --check .`;
7. `python -m build`;
8. upload wheel artifact.

Фактичний результат:

```text
verify-ubuntu-latest  — Success
verify-windows-latest — Success
verify-macos-latest   — Success
```

Artifacts:

```text
3
```

Створюються окремі wheel artifacts для:

```text
Ubuntu
Windows
macOS
```

---

## Структура проєкту

```text
cafe-menu/
├── .github/
│   └── workflows/
│       └── python-ci.yml
├── data/
│   └── input.csv
├── reports/
├── src/
│   └── kzp_lab06/
│       ├── __init__.py
│       ├── analysis.py
│       ├── benchmark.py
│       ├── cli.py
│       ├── errors.py
│       ├── loader.py
│       ├── reporting.py
│       └── streaming.py
├── tests/
│   ├── test_analysis.py
│   ├── test_benchmark.py
│   ├── test_cli.py
│   ├── test_csv_edges.py
│   ├── test_errors.py
│   ├── test_loader.py
│   ├── test_package.py
│   ├── test_reporting.py
│   └── test_streaming.py
├── .gitignore
├── pyproject.toml
├── README.md
└── REPORT.md
```

Локально також можуть існувати:

```text
.venv/
.venv-wheel/
build/
dist/
```

Вони не повинні комітитися до Git.

---

## Версіювання

Версія пакета:

```text
6.0.0
```

Вона задана у:

```text
pyproject.toml
```

Фінальний Git tag:

```text
v6.0.0
```

створюється після merge фінального Pull Request.

---

## Гілки

Фінальна Python-гілка:

```text
python
```

Робоча гілка Lab 6:

```text
develop-lab6
```

Фінальний напрямок Pull Request:

```text
develop-lab6 → python
```

---

## Посилання

GitHub-репозиторій:

https://github.com/danya87/cafe-menu

Python-гілка:

https://github.com/danya87/cafe-menu/tree/python

Робоча гілка Lab 6:

https://github.com/danya87/cafe-menu/tree/develop-lab6

GitHub Actions:

https://github.com/danya87/cafe-menu/actions

Python CI workflow:

https://github.com/danya87/cafe-menu/actions/workflows/python-ci.yml

Фінальний Pull Request:

```text
https://github.com/danya87/cafe-menu/pull/39
```

Фінальний CI run:

```text
https://github.com/danya87/cafe-menu/actions/runs/50335046787
```

Git tag:

```text
https://github.com/danya87/cafe-menu/releases/tag/v6.0.0
```