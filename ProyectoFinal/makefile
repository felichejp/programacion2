JAR = lib/gamelab-1.0.1.jar
OUT = /tmp/pesca
CP  = $(JAR):$(OUT):resources

.PHONY: run build test clean

run: build
	java -cp "$(CP)" inicio.PescaGame

build:
	mkdir -p $(OUT)
	javac -cp "$(JAR)" -d $(OUT) inicio/*.java

test: build
	java -cp "$(CP)" inicio.TestPesca

clean:
	rm -rf $(OUT)
