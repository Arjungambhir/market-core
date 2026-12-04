MVN ?= mvn

.PHONY: all build test run clean

all: build

build:
	./build.sh

test:
	$(MVN) test

run:
	./run.sh

clean:
	$(MVN) clean
