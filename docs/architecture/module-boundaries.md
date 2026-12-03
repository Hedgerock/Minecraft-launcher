# Модульные границы

## Цель

Зафиксировать правила модульных зависимостей проекта и границы ответственности `launcher-core`

Документ используется как архитектурный контракт при рефакторинге пакетов, добавлении новых модулей
и проверке допустимости зависимостей

---

## Основное правило

`launcher-app` владеет composition root и отвечает за сборку конкретных реализаций

`launcher-core` содержит orchestration-логику лаунчера и не должен создавать конкретные инфраструктурные
реализации

`launcher-verification` владеет алгоритмом проверки файлов и реализациями сервисов верификации

### `launcher-core` отвечает за

- Жизненный цикл `LauncherEngine`
- Запуск `Operation`
- Управление и выполнение `ExecutionStrategy`
- Состояние события launcher lifecycle
- Контракты задач `LauncherTask`
- Формирование generic launch failure context для результата launcher lifecycle

### `launcher-core` не отвечает за реализацию

- Транспортировки HTTP
- Парсинга JSON
- Локальной файловой системы
- Установки
- Игрового процесса
- UI
- Конкретного провайдера аутентификации

`launcher-api` владеет HTTP-загрузкой manifest JSON и преобразованием внешнего JSON-контракта в доменную
модель `Manifest`

`launcher-api` определяет и применяет ограничения времени и объема HTTP-загрузки манифеста и подписи

Эти ограничения не передаются в `LauncherConfiguration` или `launcher-core`

`launcher-core` владеет `DownloadPlan`, потому что он используется слоями оркестрации для выбора
следующего шага запуска

`launcher-downloader` владеет реализацией скачивания и деталями работы с сетью/файловой системой.
Определяет ограничения получения одного ресурса и проверяет его размер до замены локального
назначения согласно [ADR-0087](../decisions/records/0076-0100/ADR-0087-bounded-resource-download-boundary.md)

Сетевые лимиты и правила потоковой записи не передаются в `launcher-core`

---

## Разрешенные зависимости для launcher-core

`launcher-core` может зависеть от

- `launcher-model`
- `launcher-common`
- Собственных портов оркестрации
- Стабильных service contracts, если не содержат конкретной инфраструктурной реализации

---

## Запрещенные зависимости для launcher-core

`launcher core` не должен зависеть от конкретных классов адаптеров

Запрещенные примеры

- `JavaLauncherHttpClient`
- `HttpManifestClient`
- `JsonManifestMapper`
- `HttpManifestService`
- `LocalFileStorage`
- `LocalFileMetadataReader`
- Конкретные реализации установщиков
- Конкретные реализации игрового процесса

---

## Интерфейсы и реализации

`launcher-core` может использовать интерфейсы, если они являются портами или стабильными контрактами

Пример допустимой зависимости
- `ManifestService`

Пример недопустимой зависимости
- `HttpManifestService`

Правило:

Ядро зависит от абстракции, корень композиции от реализации

---

## Корень композиции

`launcher-app` является composition root

Создание конкретной инфраструктурной реализации должно происходить вне `launcher-core`

`launcher-app` связывает orchestration ports `launcher-core` с конкретными адаптерами

`launcher-core` не создает конкретные инфраструктурные реализации внутри жизненного цикла
операции

---

## Граница presentation layer

`launcher-ui` владеет JavaFX entrypoint, JavaFX controls и presentation-specific adapters

`launcher-app` владеет technology-neutral application boundary приема launch request и фоновым выполнением launcher lifecycle

`launcher-app` формирует `PresentationLaunchCompletion` из полученного `LaunchResult` либо фиксирует неожиданный сбой фонового
выполнения до получения результата

`launcher-app` передает исходную причину неожиданного сбоя выполнения или синхронного вызова completion handler через
локальную диагностическую границу

Диагностика не изменяет `PresentationLaunchCompletion`, не препятствует освобождению активного запроса и не передает
техническое исключение в `launcher-ui`

`launcher-app` преобразует переходы launcher lifecycle в ограниченную модель `PresentationLaunchPhase` и передает этапы
обработчику конкретного принятого launch request до терминального исхода

Синхронный сбой обработчика этапа передается через локальную диагностическую границу и не изменяет launcher lifecycle или
`PresentationLaunchCompletion`

`launcher-ui` переносит обработку этапа в JavaFX Application Thread и определяет пользовательский текст без прямой подписки
на внутренний `EventBus` или `StateChangedEvent`

`launcher-ui` владеет переходами presentation state после `LaunchRequestResult` и `PresentationLaunchCompletion`

`launcher-ui` отдельно владеет `PresentationStartupState`, описывающим подготовку launch boundary до приема launch request

`launcher-ui` отдельно сохраняет в `PresentationStartupResult` доступность повторной подготовки. Действие Retry доступно только
при ожидаемой ошибке локального источника manifest URI

Ошибки явных аргументов и определения пользовательских путей не получают это действие

`launcher-app` проверяет manifest URI из локальной конфигурации и явного аргумента по единым требованиям до создания
`LauncherConfiguration`

Ожидаемая ошибка чтения локальной конфигурации, проверки manifest URI, определения пользовательских путей или проверки
явно заданной launcher directory отображается безопасным сообщением и не преобразуется в `LaunchResult`,
`PresentationLaunchCompletion` или `PresentationLaunchState.FAILED`

Launch action доступен только после успешной startup-подготовки и при доступности запроса согласно `PresentationLaunchStateMachine`

`launcher-app` сохраняет выбранный `ManifestSourceKind` вместе с `LauncherConfiguration` в `ResolvedLauncherConfiguration` до
application assembly

`launcher-ui` передает результат разрешения в `Bootstrap`, не интерпретируя режим источника

`launcher-app` отдельно классифицирует ожидаемый отказ определения пользовательских путей по умолчанию как
`LauncherUserPathsResolutionException`

При явно заданном manifest URI его проверка предшествует определению пользовательских путей по умолчанию

`launcher-app` отклоняет пустую или синтаксически некорректную явно заданную launcher directory до создания `LauncherConfiguration`,
сохраняя допустимость непустого относительного пути

Для исхода принятого launch request без `LaunchResult` `launcher-ui` переводит состояние в `FAILED` и отображает общее
безопасное сообщение

`launcher-core` не зависит от `PresentationLaunchCompletion` и не управляет доставкой результата в presentation layer

`launcher-app` и `launcher-core` не хранят presentation state и не управляют доступностью UI controls

Направление основной зависимости

```text
launcher-ui
    -> launcher-app
```

`launcher-ui` может напрямую зависеть от `launcher-core` только для использования внешних моделей launcher lifecycle, необходимых
presentation layer, например `LaunchResult` и `LaunchFailure`

`OperationType` используется в `launcher-ui` только как метаданные `LaunchFailure` для выбора безопасного пользовательского
сообщения

При неуспешном `LaunchResult` presentation state хранит `PresentationLaunchFailure`, полученный через `PresentationLaunchFailureMapper`,
и очищает его после принятия нового launch request

Такая зависимость не дает `launcher-ui` право управлять `LauncherEngine`, `OperationManager`, `LaunchOperation` или application
assembly напрямую

`launcher-app` не должен зависеть от JavaFX classes или presentation-specific реализаций из `launcher-ui`

Перенос обработки результата в JavaFX Application Thread является ответственностью адаптера `launcher-ui`

---

## Граница подготовки vanilla assets

`launcher-preparer` работает вне launcher lifecycle: сверяет размер и SHA-1 файла vanilla asset index, формирует набор
уникальных объектов и вычисляет SHA-256 проверенных байтов

`VanillaAssetIndexReader` возвращает `VerifiedVanillaAssetIndex` с разобранным индексом, размером и SHA-256 исходных байтов

`VanillaAssetObjectSource` предоставляет `OpenedVanillaResource`, связывающий URI ресурса и открытый поток его байтов

`VanillaAssetObjectsPreparer` проверяет объекты, закрывает открытые ресурсы и возвращает неизменяемый список `PreparedVanillaAssetObject`,
сохраняющий URI вместе с результатом проверки

Ошибки получения, проверки или закрытия ресурса останавливают подготовку без возврата частичного результата

`HttpVanillaResourceSource` получает ресурсы по допустимым HTTPS URI и отклоняет HTTP-перенаправления

`launcher-preparer` ограничивает HTTP-загрузку каждого ресурса одним deadline от отправки запроса до завершения тела
согласно [ADR-0089](../decisions/records/0076-0100/ADR-0089-bounded-vanilla-asset-http-loading.md)

По умолчанию общий deadline составляет 2 минуты, а время установления соединения ограничено 5 секундами

`HttpVanillaAssetIndexLoader` и `HttpVanillaAssetObjectSource` отклоняют ожидаемый размер выше локального предела
до начала запроса: по умолчанию 16 МиБ для индекса и 128 МиБ для отдельного объекта

`HttpVanillaAssetObjectSource` определяет URI объекта по SHA-1 относительно заданной базовой директории

`HttpVanillaAssetIndexLoader` ограничивает чтение файла индекса ожидаемым размером плюс один байт, передает исходные байты
в `VanillaAssetIndexReader` и возвращает `PreparedVanillaAssetIndex`

`PreparedVanillaAssetIndex` сохраняет URI источника вместе с проверенными метаданными после закрытия потока

`VanillaAssetsMapper` преобразует подготовленные результаты в `AssetsIndex` с метаданными файла индекса и полным набором
объектов

Mapper отклоняет пропущенные, лишние или повторные объекты и несовпадающие с индексом размеры

Файл индекса получает путь `assets/indexes/<id>.json`, объекты — `assets/objects/<первые два символа SHA-1>/<SHA-1>`

Исходные URI, проверенные SHA-256 и размеры сохраняются в `AssetIndexMetadata` и `AssetEntry`

Связка получения индекса, проверки объектов, формирования `AssetsIndex` и сборки окончательного JSON подтверждена интеграционными
тестами с контролируемыми HTTP-ответами

Проверены объединение повторных логических ссылок, сохранение метаданных ресурсов, полная замена `assets` и `assetIndex`,
сохранение остальных JSON-данных, остановка при нарушении целостности и закрытие открытых потоков

Тесты не подтверждают доступность внешнего HTTPS-источника, подписание манифеста или запуск реального Minecraft

`ManagedManifestAssetAssembler` формирует окончательные байты управляемого манифеста в UTF-8 из JSON-шаблона и подготовленного
`AssetsIndex`

Поля `assets` и `assetIndex` заменяются полностью, остальные JSON-данные и порядок элементов массивов сохраняются без runtime
selection и промежуточного преобразования в `Manifest`

Некорректный JSON, повторяющиеся имена полей и отсутствие метаданных файла индекса отклоняются

Assembler не записывает файлы и не выполняет подписание

`launcher-publisher` подписывает уже подготовленные байты манифеста и не отвечает за разбор vanilla asset index или получение
его объектов

---

## Граница подготовки vanilla client artifact

`launcher-preparer` принимает явно выбранную версию и читает `downloads.client` из метаданных этой версии согласно
[ADR-0091](../decisions/records/0076-0100/ADR-0091-vanilla-client-artifact-preparation-boundary.md)

`HttpVanillaClientArtifactLoader` получает JAR по исходному HTTPS URI без перенаправлений, с единым deadline и локальным
пределом размера

Размер и SHA-1 проверяются потоково, SHA-256 вычисляется из тех же байтов

`VanillaClientArtifactPreparer` возвращает `FileEntry` с исходным URI, проверенным размером, вычисленным SHA-256 и путем
`versions/<versionId>/client.jar`

Подготовка не изменяет JSON-шаблон, не подписывает манифест и не запускает игру

---

## Статус переноса

Сборки конкретных приложений, инфраструктурные фабрики и наборы сервисов находятся в модуле `launcher-app`.

`launcher-core` больше не отвечает за контракты сборок приложений.

`launcher-core` больше не зависит от `launcher-api`

Контракт загрузки манифеста принадлежит `launcher-core`, а HTTP-реализация находится в
`launcher-api`

`ManifestService` является orchestration port `launcher-core`

`HttpManifestService` является конкретным адаптером `launcher-api`

---

## Границы хранения

В проекте существует отдельный модуль `launcher-storage`

Поэтому новые контракты и реализации хранения не должны добавляться в `launcher-core`

Если `launcher-core` нуждается в файловом доступе, он должен зависеть от абстракции, а конкретная
реализация должна передаваться через композиционный корень

`LocalWriteTargetResolver` находится в `launcher-storage` и выполняет adapter-level подготовку назначения относительно
доверенного корня

`launcher-downloader` и `launcher-natives` используют эту реализацию перед локальной записью. `launcher-core` сохраняет
pure path policy без доступа к файловой системе

---

## Границы Java runtime

`launcher-core` владеет orchestration contracts Java runtime flow

### `launcher-core` владеет

- `JavaRuntimeSelector`
- `JavaExecutableReadinessChecker`
- `JavaCommandPathResolver`
- `JavaExecutableReferenceResolver`
- `NoOpJavaExecutableReadinessChecker`
- `DefaultJavaRuntimeCompatibilityChecker`, потому что это pure policy без доступа к filesystem, environment variables,
  system properties или process state
- No-op реализации runtime contracts, используемые в тестах и временном wiring

### `launcher-app` владеет

- `DefaultJavaRuntimeVersionDetector`
- `ProcessJavaRuntimeVersionCommandRunner`
- `JavaRuntimeVersionOutputParser`
- `SystemRuntimeEnvironmentProvider`
- `SystemJavaCommandPathEnvironmentProvider`
- `DefaultJavaExecutableReadinessChecker`
- Production wiring Java runtime flow
- Adapter-level Java process diagnostics для Java runtime version detection

Concrete Java runtime adapters не должны находиться в `launcher-core`, если они читают filesystem,
environment variables, system properties, process output или process state

---

## Граница подготовки ресурсов

`launcher-core` владеет `ResourceSetPlanner`, `PlannedResource`, `ResourceSetPlan` и `ResourceSetConflictException`

Подготовка ресурсов является pure policy без файлового или сетевого доступа

`launcher-verification` и `launcher-downloader` используют подготовленный набор для выполнения внешних действий

`launcher-app` создает planner и передает его обоим adapters

`ManifestResources` остается domain projection и не получает ответственность за локальное назначение

---

## Reserved modules

`launcher-auth` остается зарезервированным модулем и подключен к Gradle build

Исходный reserved status `launcher-auth`, `launcher-common` и `launcher-ui` зафиксирован в
[ADR-0037](../decisions/records/0026-0050/ADR-0037-reserved-modules-policy.md)

`launcher-ui` больше не является reserved module

После реализации presentation launch boundary он развивается как активный presentation module, но пока сохраняет минимальный
scope без полноценной UI state model

`launcher-common` используется для подтвержденных общих примитивов согласно
[ADR-0090](../decisions/records/0076-0100/ADR-0090-shared-monotonic-deadline-boundary.md)

`MonotonicDeadline` вычисляет остаток временного бюджета для `launcher-api` и `launcher-preparer`

Выбор лимитов, правила ожидания, отмена и обработка ошибок остаются у модулей-потребителей

---

## Границы верификации

`launcher-verification` отвечает за

- Проверку файлов
- Построение `VerificationPlan`
- Работу с `FileVerifier`
- Использования `HashService` и контракты чтения метаданных файлов

`launcher-core` может запускать операции верификации, но не должен самостоятельно выполнять детали
проверки файлов

### `launcher-core` владеет

- `VerificationService`
- `VerificationPlan`
- `ResourceVerificationResult`
- `VerificationStatus`

### `launcher-verification` владеет

- `FileVerifier`
- `DefaultFileVerifier`
- `DefaultVerificationService`
- Алгоритмом верификации
- Взаимодействием с файловой системой и хешированием через контракты

---

## Направление зависимостей

```text
launcher-ui
    -> launcher-app
        -> launcher-core
            -> launcher-model
            -> launcher-common

launcher-ui
    -> launcher-core
```

`launcher-app` также может зависеть от модулей адаптеров

- `launcher-api`
- `launcher-storage`
- `launcher-verification`
- `launcher-downloader`
- `launcher-natives`
- `launcher-game`

Пример запрещенного направления
```text
launcher-core
    -> Конкретная реализация адаптера

launcher-app
    -> launcher-ui
```

---

## Граница общей поддержки тестовых процессов

`launcher-process-test-support` владеет общей подготовкой fake Java executable для тестов launcher-app и launcher-ui

Модуль расположен в `tools/process-test-support`, не зависит от production-модулей и подключается потребителями только через
`testImplementation`

`FakeJavaExecutableFixture` получает директорию подготовки и путь marker-файла и возвращает подготовленный executable с
учетом ОС

Fixture не запускает процесс и не управляет его ожиданием или завершением

Создание манифеста, UI synchronization, ожидание marker и cleanup остаются у потребителей

Тестовая поддержка не входит в runtime classpath приложения

Граница определена в [ADR-0085](../decisions/records/0076-0100/ADR-0085-fake-java-executable-test-support-boundary.md)

---

## Граница общей поддержки HTTP-тестов

`launcher-http-test-support` владеет подготовкой локального HTTP-сервера и удерживаемого ответа для тестов
launcher-api, launcher-downloader, launcher-app и launcher-ui

Модуль расположен в `tools/http-test-support`, не зависит от production-модулей и подключается только через
`testImplementation`

`LocalHttpServer` управляет привязкой к loopback-адресу, построением URI, запуском и остановкой сервера

`PausedHttpResponse` удерживает тело ответа до освобождения с ограниченным временем ожидания

Маршруты, тестовые данные, управление клиентом и проверки остаются у потребителей. UI smoke fixture управляет
паузой до отправки заголовков самостоятельно

Тестовая поддержка не входит в runtime classpath приложения

Граница определена в [ADR-0088](../decisions/records/0076-0100/ADR-0088-http-test-support-boundary.md)

---

## Проверка правила

Правила из этого документа постепенно закрепляются архитектурными тестами

`LauncherCoreBoundaryTest` проверяет импорты запрещенных инфраструктурных типов и размещение известных конкретных адаптеров
вне launcher-core

`LauncherUiBoundaryTest` проверяет imports из launcher-app и launcher-core согласно явным спискам разрешений

`LauncherAppBoundaryTest` проверяет запрет imports из `com.launcher.ui`, `javafx` и `com.sun.javafx` в production-исходниках
launcher-app

Общий разбор Java source выполняет `JavaSourceImportParser` из инструментального модуля `launcher-architecture-test-support`

Модуль расположен в `tools/architecture-test-support`, не зависит от production-модулей и подключается потребителем только
через `testImplementation`

`JavaSourceImport` сохраняет имя импортируемого элемента и различие обычного и static import

Parser не компилирует исходник и не разрешает импортируемые типы

`ProjectRootLocator` определяет корень Gradle project от явно переданной директории

`JavaSourceImportInspector` выполняет чтение отдельного файла и обход Java source в директории, выбранной потребителем

Проверка исходного текста передается через `JavaSourceImportCheck`, а правила допустимости imports остаются у потребителя

Общая файловая поддержка сохраняет формат диагностик и не скрывает ошибки чтения, parsing или обхода директории

Проверка размещения известных concrete adapters в launcher-core остается локальной

Правила допустимости imports остаются в `CoreImportBoundaryCheck`, `UiImportBoundaryCheck` и `AppImportBoundaryCheck`

Тестовая поддержка не входит в runtime classpath приложения

Форматирование импортов, комментарии и строковые литералы не должны изменять результат проверки

Ошибки чтения или парсинга не должны приводить к пропуску проверяемого файла

Regression tests проверяют правила на контролируемых исходниках и подтверждают подключение к чтению файлов

Import-based checks не заменяют полный анализ Java type references и графа Gradle dependencies

---

## Архитектурное эволюционное правило

Новые ограничения вводятся постепенно

Сначала правило фиксируется в документации, затем добавляется архитектурный тест, затем выполняется
кодовый перенос

После завершения переноса, правило становится постоянной архитектурной границей
