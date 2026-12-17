.DEFAULT_GOAL := run

DATA ?= data/ml-1m
USER_ID ?= 1
K ?= 5
ALG ?= AI

JAVA ?= java
JAVAC ?= javac

LIB := recsys-service/libs/argparse4j-0.9.0.jar
OUT := build/make
MAIN := recsys-service/src/main/java/Main.java
SRC := $(shell find recsys-*/src/main/java -type f -name '*.java')
PARSER := recsys-data/src/main/java/Parser.java

CP := $(OUT)/classes:$(LIB)
APP = $(JAVA) -Dmovies.data="$(DATA)" -cp "$(CP)" Main

.PHONY: run build recommend evaluate test clean help

build: $(OUT)/compiled

$(OUT)/compiled: Makefile $(SRC) $(LIB)
	@mkdir -p $(OUT)/classes
	@{ echo 'import recommender.*;'; cat $(PARSER); } > $(OUT)/Parser.java
	@$(JAVAC) --release 17 -encoding UTF-8 -cp "$(LIB)" -d $(OUT)/classes $(filter-out $(PARSER),$(SRC)) $(OUT)/Parser.java
	@touch $@

run: build
	@$(APP)

recommend: build
	@$(APP) recommend --data "$(DATA)" --user $(USER_ID) -$(ALG) --k $(K)

evaluate: build
	@$(APP) evaluate --data "$(DATA)" -$(ALG) --k $(K)

test: build
	@$(JAVAC) --release 17 -encoding UTF-8 -cp "$(CP)" -d $(OUT)/classes recsys-service/src/test/java/SessionCheck.java
	@$(JAVA) -cp "$(CP)" SessionCheck

clean:
	@rm -rf build
	@rm -rf recsys-*/build
	@rm -rf two-tower-recsystem/build

help:
	@echo "make                         - Сборка и запуск"
	@echo "make build                   - Компиляция"
	@echo "make run                     - Интерактивный режим"
	@echo "make clean                   - Очистка сборки"
	@echo "make test                    - Запуск тестов"
	@echo "make recommend               - Получение рекомендаций"
	@echo "make evaluate                - Расчёт метрик"