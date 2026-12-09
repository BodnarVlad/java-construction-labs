# Результати виконання ПР № 1

Фактичний вивід [GitHub Actions, запуск № 2 на Windows](https://github.com/BodnarVlad/java-construction-labs/actions/runs/48397747420).

### Build the executable JAR

```text
> mvn --batch-mode --no-transfer-progress clean package
[INFO] Compiling 1 source file with javac [debug release 21] to target\classes
[INFO] Including commons-codec:commons-codec:jar:1.16.1 in the shaded jar.
[INFO] BUILD SUCCESS
```

### Run the Java application

```text
> java -jar target/text-checksum-1.0.jar
JVM: 21.0.13.1
OS: Windows Server 2025 (amd64)
Повідомлення: Нотатка з лабораторії Java
SHA-256: e28ea94c062389466a315229856aa79bc70e94da2418a5e415f932890dbb339a
Перевірку тексту завершено.
```

### Inspect the checksum method

```text
> javap -c -classpath target/classes ua.edu.duikt.Main
  static java.lang.String checksum(java.lang.String);
    Code:
       0: aload_0
       1: getstatic     #15                 // Field java/nio/charset/StandardCharsets.UTF_8:Ljava/nio/charset/Charset;
       4: invokevirtual #55                 // Method java/lang/String.getBytes:(Ljava/nio/charset/Charset;)[B
       7: astore_1
       8: aload_1
       9: invokestatic  #61                 // Method org/apache/commons/codec/digest/DigestUtils.sha256Hex:([B)Ljava/lang/String;
      12: areturn
```

