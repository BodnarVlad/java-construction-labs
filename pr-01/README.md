# Практична робота № 1

Застосунок обчислює SHA-256 українського тексту за допомогою Apache Commons Codec і виводить інформацію про JVM та ОС.

Потрібні JDK 21 і Maven. Команди виконуються з каталогу pr-01:

```sh
mvn clean package
java -jar target/text-checksum-1.0.jar
javap -c -classpath target/classes ua.edu.duikt.Main
```

Дизасемблювання методу checksum показує кодування рядка в UTF-8 та виклик DigestUtils.sha256Hex.
