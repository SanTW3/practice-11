# Практическая работа 11

Файлы исключения и устойчивый пакетный импорт в Java. Резвухин Георгий, ЭФБО-17-25, вариант 21.

## Запуск

Требуется JDK 21+. Из папки проекта выполните sh run_selfcheck.sh.
Интерактивный запуск: sh run_selfcheck.sh --interactive.
Windows: run_selfcheck.bat и run_selfcheck.bat --interactive.
SelfCheck при любом FAIL возвращает код 1.

Вводите путь к CSV, например data/sample.csv. Выход exit или пустая строка. UTF-8, разделитель ;, заголовок inn;name;email. Нумерация ошибок физическая, с 1.

## Вариант

Вариант 21. Часть А сохраняет корректные повторные ИНН в отдельном skippedDuplicates. Дубликат не увеличивает accepted или rejected, rejected равен числу ошибок данных, skippedDuplicates хранит каждое повторное вхождение. Проверка полей выполняется до проверки дубликата. Часть Б addSkippedDuplicates(ImportResult) возвращает неизменяемый список пропущенных ИНН.

## Состав

src — исходники, data/sample.csv — данные, diagrams — DOT и PNG.
REPORT.docx — отчёт с результатами, DECISIONS.md — решения и ответы.
GUIDE.md — подготовка к защите. test-results.txt — фактический вывод.
Коммиты имеют префикс PR11:.

Репозиторий https://github.com/SanTW3/practice-11
