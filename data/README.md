# Данные и запуск

Из корня RecSys-project распакуйте один архив GroupLens в data. Можно использовать старую папку с помощью `--data`. Данные не включены в распространяемый архив. Сохраните их исходную кодировку и переводы строк. Условия использования описаны в README каждого набора на [GroupLens](https://grouplens.org/datasets/movielens/).

| Набор | Файлы | Модель для recommend |
|---|---|---|
| [100K](https://files.grouplens.org/datasets/movielens/ml-100k.zip) | data/ml-100k/u.data и u.item | data/models/ml-100k.tsv |
| [Latest Small](https://files.grouplens.org/datasets/movielens/ml-latest-small.zip) | data/ml-latest-small/ratings.csv и movies.csv | data/models/ml-latest-small.tsv |
| [1M](https://files.grouplens.org/datasets/movielens/ml-1m.zip) | data/ml-1m/ratings.dat и movies.dat | data/models/ml-1m.tsv |

В полном архиве есть готовые JAR и по две модели на каждый набор. Для проверки качества `evaluate` автоматически выбирает файл с суффиксом `-test.tsv`. Восстановленный из ячейки Colab архив содержит только модели выбранного при сборке набора. Предыдущая версия TWO_TOWER_V1 несовместима.

```bash
# Из корня RecSys-project. Скачивание можно пропустить, если файлы уже есть.
curl -fLO https://files.grouplens.org/datasets/movielens/ml-100k.zip
unzip -n ml-100k.zip -d data
java -jar build/libs/movies.jar
```

В одном процессе вводите по строке.

```text
recommend --user 99999 --k 5
rate --user 99999 --item 50 --rating 5
recommend --user 99999 --k 5
rate --user 99999 --item 50 --rating 1
recommend --user 99999 --k 5
recommend --user 1 -CF --k 5
recommend --user 1 -SVD --k 5
evaluate -AI --k 10
exit
```

`rate` действует только в этом процессе. Вызов одной команды в отдельном процессе заканчивает её сеанс. Разные каталоги данных используют отдельные сеансы. Параметр `--data` выбирает каталог для следующих запросов. Путь к модели запоминается в рамках набора, его можно переопределить через `--model`. Команда `reload` сбрасывает кэш моделей и сохраняет оценки в памяти. Для возврата к исходным данным перезапустите программу. Исходное меню доступно через `menu --user 1`.

Сборка с JDK 17 или 21 из корня проекта

```bash
chmod +x gradlew
./gradlew clean build
java -jar build/libs/movies.jar recommend --user 1 -AI --k 5
```

Wrapper скачивает Gradle 8.14.3 при первом запуске. Зависимость argparse4j 0.9.0 поставляется в recsys-service/libs с лицензией. Запускайте JAR из корня, так как относительные пути отсчитываются от текущего каталога.
