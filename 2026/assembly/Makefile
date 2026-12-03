CC = gcc
objects = build/day2.o
.PHONY: clean

day2: $(objects)
	$(CC) -no-pie -g -o "$@" $^

build:
	mkdir build

build/%.o: %.s | build
	$(CC) -g -no-pie -c -o "$@" "$<"

clean:
	rm -rf diff build
