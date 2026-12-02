# AGENTS.md

Руководство для контрибьюторов и AI-агентов репозитория **moneyKeeper**.

## Стек

Java 21, Spring Boot 4.1.2 (parent), Spring Web MVC, Spring RestClient, Lombok, JUnit 5.
Сборка — Maven Wrapper (`./mvnw`). База данных пока не подключена: в `pom.xml` нет JPA/JDBC-стартеров,
единственный application-файл — `src/main/resources/application.properties`.

## Структура проекта

```
pom.xml                       зависимости и настройка Lombok как annotation processor
mvnw / mvnw.cmd               Maven Wrapper (Maven 3.10.0)
src/main/java/vectr/com/moneykeeper/           продовый код, корневой пакет vectr.com.moneykeeper
src/main/java/vectr/com/moneykeeper/MoneyKeeperApplication.java   точка входа
src/main/resources/application.properties      конфигурация (spring.application.name=moneyKeeper)
src/main/resources/templates, static           шаблоны MVC и статика
src/test/java/vectr/com/moneykeeper/           тесты, зеркалят структуру main
```

Новые классы размещайте в подпакетах корневого пакета по слоям:
`vectr.com.moneykeeper.<domain>` → `controller`, `service`, `repository`, `dto`, `model`.

## Команды

| Команда | Назначение |
|---|---|
| `./mvnw test` | сборка и запуск всех тестов |
| `./mvnw test -Dtest=MoneyKeeperApplicationTests` | один тестовый класс |
| `./mvnw test -Dtest=MoneyKeeperApplicationTests#contextLoads` | один тестовый метод |
| `./mvnw package` | сборка jar в `target/` |
| `./mvnw spring-boot:run` | локальный запуск (по умолчанию http://localhost:8080) |
| `./mvnw clean package` | полная пересборка |

На Windows используйте `mvnw.cmd` или `.\mvnw`. Перед pull request обязательно `./mvnw clean test`.

## Стиль кода и именование

- 4 пробела, без табов и wildcard-импортов; файл — UTF-8, перевод строки LF (см. `.gitattributes`).
- Классы — `PascalCase`, поля/методы — `camelCase`, константы — `UPPER_SNAKE_CASE`.
- REST-контроллеры: `<Domain>Controller`, DTO — `<Domain>Request` / `<Domain>Response`.
- Lombok (`@RequiredArgsConstructor`, `@Data`/`@Getter`) предпочтителен вместо шаблонного кода;
  внедрение зависимостей — только через конструктор, поля не инжектите через `@Autowired`.
- Логика — в сервисах, контроллеры тонкие; исключения отдавайте через `@RestControllerAdvice`.
- Каждый публичный класс/метод сервисного слоя покрывайте тестом; тесты именуйте по поведению:
  `<Method>_<Condition>_<Expected>`. Используйте `@SpringBootTest` только там, где нужен контекст,
  для юнит-тестов — обычные тесты JUnit без поднятия Spring.

## Коммиты и pull request

Репозиторий пока не содержит коммитов (`.git` не инициализирован), поэтому соблюдайте эти правила:

- Сообщение коммита: `type(scope): краткое описание` в императиве, где `type` ∈
  `feat`, `fix`, `refactor`, `test`, `docs`, `build`, `chore`.
  Пример: `feat(transactions): add monthly balance calculation`.
- Один коммит — одно логическое изменение; форматирование и переименования — отдельно.
- PR: описание проблемы и решения, ссылка на issue (`Closes #123`), список проверок
  (`./mvnw clean test` пройден), скриншоты для изменений UI.

## Что не коммитить

`target/`, `.idea/`, IDE-файлы и `HELP.md` уже в `.gitignore`. Не добавляйте в репозиторий
секреты и учётные данные — конфигурацию окружения держите в переменных среды или
`application-local.properties`, исключённом из VCS.
