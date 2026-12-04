# Camera API

Java 21, Maven, Spring Boot 3.3.5, OpenFeign, Spring Data JPA і H2.

```powershell
mvn spring-boot:run
```

Swagger UI доступний за http://127.0.0.1:8080/swagger-ui/index.html.
H2 Console доступна за http://127.0.0.1:8080/h2-console. JDBC URL:
`jdbc:h2:file:./data/cameradb`. Для локальної бази використовується логін
`sa` і порожній пароль. Сервер слухає лише loopback.

## Самостійна робота №1

- `GET /api/v1/camera/info` повертає метадані.
- `POST /api/v1/camera/snapshot` повертає JPEG. Для першого етапу
  запустіть з `-Dspring-boot.run.arguments=--camera.snapshot-json=true`.
  Маршрут поверне JSON із полем image у Base64.

## Самостійна робота №2

- `POST /api/v1/camera/import` імпортує камери з OpenFeign у H2.
- `GET /api/v1/camera/saved` читає збережений список.
- `GET /api/v1/camera/saved/{id}` читає один запис або повертає 404.
- `DELETE /api/v1/camera/saved/{id}` видаляє запис і повертає 204.

За замовчуванням Feign звертається до маршрутів DummyJSON із методички.
Для локального тестування задайте `--camera.base-url=http://127.0.0.1:5095/c`.
Помилка зовнішнього HTTP-клієнта повертає 502.
