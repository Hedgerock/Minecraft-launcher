# Общий путь развития проекта

## Текущий фокус

- Продолжить подготовку первого воспроизводимого технического запуска vanilla Minecraft 1.21.1 согласно
  [плану развития библиотек](libraries-roadmap.md)
- Не включать обычный пользовательский запуск без действительных URI управляемого манифеста и подписи и доверенного публичного ключа
- Не вводить Java installation discovery без подтвержденного сценария
- Не расширять Java runtime fallback policy до появления подтвержденного сценария несовместимой Java version
- Не вводить domain-specific failure codes в operation layer без отдельного подтвержденного сценария
- Использовать правила planning builders при будущих изменениях operation planning boundaries
- Не расширять Java runtime flow новыми возможностями

## Направления развития

- [Путь стабилизации фундамента](foundation-stabilization-roadmap.md)
- [Путь развития библиотек](libraries-roadmap.md)
- [Путь развития Java runtime](java-runtime-roadmap.md)
- [Путь развития presentation layer](presentation-roadmap.md)

---

## Перспективные направления

- [Перспективы развития проекта](potential-roadmap.md)

---

## Выполнено

- Правила безопасности `ResourceEntry.path` зафиксированы в [ADR-0016](../decisions/records/0001-0025/ADR-0016-resource-path-safety.md) и реализованы через общий `ResourcePathResolver`
- Введен минимальный quality gate для проверки кода и документации
- Зафиксированы правила написания ADR
- Зафиксированы правила написания git commits
- Зафиксированы правила ведения roadmap
- Завершен milestone `v0.4.0-library-native-flow`
- Подключен production PATH resolution для Java command name в application assembly
- Проведена stabilization cleanup-итерация: усилен quality gate, стабилизирована Gradle build foundation
  и зафиксированы правила написания тестов
- Зафиксирована политика reserved modules для `launcher-auth`, `launcher-common` и `launcher-ui`
- Добавлен минимальный GitHub Actions CI pipeline для проверки `./gradlew clean check`
- Завершена foundation stabilization после `v0.4.0-library-native-flow`
- Подготовлен release `v0.5.0-java-runtime-foundation`
- Java version requirement flow доведен до manifest source и подключенной compatibility boundary
- Подготовлен release `v0.6.0-java-runtime-compatibility`
- Зафиксирована граница launcher lifecycle integration testing и добавлен первый application assembly integration test
- Зафиксирована внешняя launcher boundary для обработки `LaunchResult` перед развитием future UI boundary
- Реализована минимальная обработка `LaunchResult` на application boundary без добавления presentation logic
- Завершена минимальная реализация generic operation failure context через operation result, task execution boundary
  и failed operation event без расширения `LaunchResult`
- Подготовлен release `v0.6.1-operation-lifecycle-boundary`
- Assets index flow доведен до минимальной manifest resources projection
- Минимальный launch metadata arguments flow реализован через manifest model, JSON mapping и command building,
  с интеграционным покрытием launch planning
- Реализована общая подготовка согласованного набора ресурсов перед verification и download
- Интеграционно подтверждены восстановление совместимых повторных назначений и отклонение конфликтующего download plan до
  загрузки ресурсов
- Завершен milestone `v0.7.0-manifest-runtime-flow`; подробные итоги зафиксированы в [ретроспективе manifest runtime flow](../retrospective/2026-09-manifest-runtime-flow.md)
- Завершен milestone `v0.8.0-presentation-launch-boundary`; подробные итоги зафиксированы
  в [ретроспективе presentation launch boundary](../retrospective/2026-09-presentation-launch-boundary.md)
- Завершен milestone `v0.9.0-local-ui-launch-flow`; подробные итоги зафиксированы в [ретроспективе local UI launch flow](../retrospective/2026-09-local-ui-launch-flow.md)
- Завершен milestone `v0.10.0-manifest-trust-foundation`; подробные итоги зафиксированы
  в [ретроспективе manifest trust foundation](../retrospective/2026-10-manifest-trust-foundation.md)
- Завершена [стабилизация фундамента](foundation-stabilization-roadmap.md) перед продолжением подготовки технического запуска
  vanilla Minecraft
- Завершен milestone `v0.11.0-vanilla-launch-preparation`; подробные итоги зафиксированы
  в [ретроспективе vanilla launch preparation](../retrospective/2026-11-vanilla-launch-preparation.md)
- Общий монотонный deadline подключен в `launcher-api` и `launcher-preparer` согласно
  [ADR-0090](../decisions/records/0076-0100/ADR-0090-shared-monotonic-deadline-boundary.md)
