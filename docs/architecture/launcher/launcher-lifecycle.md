# Жизненный цикл лаунчера

## Цель

Описать жизненный цикл приложения `Launcher`, основные состояния системы и
взаимодействие между ключевыми компонентами

## Основная идея

`Launcher` представляет собой управляемую систему состояний

Каждый этап жизненного цикла приложения имеет четко определенную ответственность и не может
самостоятельно нарушать границы соседних этапов

## Таблица состояний

| Состояние                   | Ответственность                     |
|-----------------------------|-------------------------------------|
| `IDLE`                      | Launcher запущен и ожидает действия |
| `CHECKING_UPDATES`          | Проверка доступности новой версии   |
| `LOADING_MANIFEST`          | Получение описания сборки           |
| `VERIFYING_FILES`           | Проверка локального состояния       |
| `BUILDING_DOWNLOAD_PLAN`    | Построение плана загрузки           |
| `DOWNLOADING`               | Получение недостающих ресурсов      |
| `PREPARING_GAME`            | Подготовка окружения                |
| `EXTRACTING_NATIVES`        | Подготовка native artifacts         |
| `BUILDING_GAME_LAUNCH_PLAN` | Построение плана запуска игры       |
| `LAUNCHING`                 | Запуск игрового процесса            |
| `RUNNING`                   | Игра запущена                       |
| `FAILED`                    | Не удалось выполнять операцию       |

## Инварианты

L-1

В один момент времени `Launcher` выполняет не более одной Operation для нового профиля

L-2

Один сценарий использует общий `LaunchContext`, который передается между последовательными операциями

L-3

`LauncherEngine` не содержит бизнес-логики отдельных `Operation`

L-4

Все переходы между состояниями происходят исключительно через `LauncherStateMachine`

L-5

После завершения отдельной `Operation` `LauncherEngine` продолжает сценарий или завершает его в зависимости от результата
операции и состояния `LaunchContext`

При возврате `LaunchResult` успешному запуску соответствует `RUNNING`, неуспешному — `FAILED`

---

Инициализация launcher lifecycle flow происходит через `LauncherEngine.launch(...)`

Данный метод возвращает результат работы launcher lifecycle flow в виде `LaunchResult`

Если `LauncherEngine.launch(...)` завершается ошибкой, launcher переходит в `FAILED` и возвращает
`LaunchResult.failure(...)`

Неуспешный `LaunchResult` содержит `LaunchFailure`

Если launcher lifecycle завершается из-за failed operation, `LaunchFailure` сохраняет `OperationType` и исходный `OperationFailure`

Ошибки координации launcher lifecycle представлены через lifecycle-level `LaunchFailure` без создания искусственного
`OperationResult`

После успешной загрузки `manifest` `LauncherEngine` сохраняет в `LaunchContext` `Manifest` и `RuntimeLibrarySelection`,
затем переходит к `VERIFYING_FILES`

Если первичный `VerificationPlan` невалиден, `LauncherEngine` переходит к построению `DownloadPlan`

Если `VerificationPlan` содержит ресурсы, требующие загрузки, `LauncherEngine` запускает
`BUILD_DOWNLOAD_PLAN`, затем `DOWNLOAD_FILES`, затем повторно запускает `VERIFY_FILES`

Если построение `DownloadPlan`, загрузка ресурсов или повторная проверка завершается ошибкой, launcher
переходит в `FAILED`

Если повторная проверка успешна и новый `VerificationPlan` валиден, `LauncherEngine` запускает `PREPARE_DIRECTORIES`

Если `PREPARE_DIRECTORIES` завершается ошибкой, launcher переходит в `FAILED`

После успешной подготовки директорий `LauncherEngine` запускает `EXTRACT_NATIVES`

Если `EXTRACT_NATIVES` завершается ошибкой, launcher переходит в `FAILED`

После успешного `EXTRACT_NATIVES` `LauncherEngine` запускает `BUILD_GAME_LAUNCH_PLAN`

Во время построения `GameLaunchPlan` launcher создает `LaunchVariables` и применяет поддерживаемые
подстановки в `jvmArgs`, `gameArgs` и `authArgs`

Во время построения `GameLaunchPlan` `GameClasspathBuilder` формирует `GameClasspath` из выбранных `RuntimeLibrarySelection.libraries`

Если `LaunchInfo.clientArtifactPath` указан, builder проверяет наличие `FileEntry` с тем же `path` в `Manifest.files` и
добавляет client artifact после выбранных libraries

Если соответствующая запись отсутствует, построение плана завершается ошибкой до запуска игрового процесса

В этом сценарии `launchInfo.classpath` не используется и может быть пустым списком

Если `clientArtifactPath` отсутствует, выбранные libraries остаются источником classpath; при их отсутствии используется
fallback `launchInfo.classpath`

Все записи classpath разрешаются относительно игровой директории через `ResourcePathResolver` и формируют `GameClasspath`

`ClasspathFormatter` преобразует `GameClasspath` в строку, которая передается как значение подстановки `${classpath}`

Директория natives передается в `LaunchVariables` и может быть использована manifest metadata через
подстановку `${natives_directory}`

`GameLaunchPlanBuilder` выбирает Java executable через `JavaRuntimeSelector`

`GameLaunchPlanBuilder` передает в `JavaRuntimeSelector` manifest launch metadata и optional configured Java override

Если configured override задан, `JavaRuntimeSelector` выбирает его перед manifest-provided `LaunchInfo.javaExecutable`

Если override не задан, используется manifest-based selection flow

`ManifestJavaExecutableReferenceResolver` интерпретирует выбранное raw Java executable value как command name
или explicit filesystem path

Command name проходит через `JavaCommandPathResolver`

Explicit filesystem path пропускает PATH-oriented lookup и передается напрямую в readiness check

`JavaRuntimeSelector` возвращает `JavaExecutableReference`, который сохраняет различие между command name и explicit
filesystem path

После выбора reference `GameLaunchPlanBuilder` передает его в `JavaCommandPathResolver`

`JavaCommandPathResolver` преобразует command name reference в explicit filesystem path или
возвращает reference без изменений

При использовании no-op implementation в тестовой среде `JavaCommandPathResolver` возвращает reference без изменений

После resolution `GameLaunchPlanBuilder` выполняет readiness check через `JavaExecutableReadinessChecker`

`GameLaunchCommandBuilder` использует `JavaExecutableReference.value()` как первый элемент команды запуска

Application assembly использует `SystemJavaCommandPathEnvironmentProvider`, `DefaultJavaCommandPathResolver` и
`DefaultJavaExecutableReadinessChecker`

Если manifest указывает command name, например `java`, `GameLaunchPlanBuilder` сначала разрешает его
через PATH-oriented lookup в explicit filesystem path, а затем выполняет readiness check

Если resolved explicit filesystem path невозможно разобрать как корректный path текущей платформы,
`JavaExecutableReadinessChecker` возвращает readiness failure

Некорректные entries из `PATH` игнорируются provider-ом, чтобы corrupted system environment не ломало создание
`LauncherEngine`

После readiness check `GameLaunchPlanBuilder` определяет фактическую `JavaRuntimeVersion` через `JavaRuntimeVersionDetector`

Application assembly использует `DefaultJavaRuntimeVersionDetector`, который запускает resolved Java executable с
аргументом версии, объединяет process output и передает его в parser `JavaRuntimeVersionOutputParser`

`ProcessJavaRuntimeVersionCommandRunner` ограничивает чтение process output и ожидание завершения общим execution budget

По умолчанию execution timeout составляет 10 секунд, максимальный объем output — 64 KiB, cleanup timeout — 5 секунд

Execution budget отсчитывается после успешного создания процесса и не ограничивает сам вызов запуска процесса

При отказе или прерывании runner выполняет cleanup с ограниченным ожиданием и сохраняет interrupt flag вызывающего потока

Если cleanup завершается ошибкой после основного отказа, исходная ошибка сохраняется, а cleanup failure добавляется как
suppressed exception

После detection `GameLaunchPlanBuilder` передает detected `JavaRuntimeVersion` и `LaunchInfo.javaVersionRequirement` в
`JavaRuntimeCompatibilityChecker`

Application assembly использует `DefaultJavaRuntimeCompatibilityChecker`, который сравнивает detected `JavaRuntimeVersion`
с `LaunchInfo.javaVersionRequirement`

Если detected Java runtime version ниже requirement, `BUILD_GAME_LAUNCH_PLAN` завершается Java runtime failure

После compatibility check `GameLaunchPlanBuilder` передает resolved reference в `GameLaunchCommandBuilder`

Если `Manifest` не содержит `LaunchInfo`, `BUILD_GAME_LAUNCH_PLAN` завершается ошибкой, launcher переходит в `FAILED`

Если `BUILD_GAME_LAUNCH_PLAN` завершается с ошибкой, launcher переходит в `FAILED`

После успешного `BUILD_GAME_LAUNCH_PLAN` `LauncherEngine` запускает `LAUNCH_GAME`

Во время `LAUNCH_GAME` `GameService` передает `GameLaunchPlan` в адаптер запуска процесса

`ProcessBuilderGameProcessLauncher` перенаправляет stdout и stderr игрового процесса в соответствующие стандартные потоки
launcher process

Успешный `LAUNCH_GAME` подтверждает создание процесса, но не готовность игры и не ее дальнейшее успешное выполнение

Если `LAUNCH_GAME` завершается с ошибкой, launcher переходит в `FAILED`

После успешного `LAUNCH_GAME` launcher переходит в `RUNNING`

Если `LauncherEngine.launch(...)` завершается успешно, launcher переходит в `RUNNING` и возвращает
`LaunchResult.success(...)`

## Обоснование проекта

- `Bootstrap` отделен от `LauncherEngine` для изоляции процесса сборки зависимостей
- `LauncherEngine` не знает деталей конкретных `Operation`
- `LaunchContext` создается для одного сценария запуска и передается его операциям через `OperationManager`
- `LauncherStateMachine` централизует изменение состояния приложения
- `OperationManager` управляет запуском `Operation`
- `ExecutionStrategy` определяет способ выполнения `LauncherTask` внутри `Operation`

Связанные документы

- [ADR-0003 Launcher Engine Responsibility](../../decisions/records/0001-0025/ADR-0003-launcher-engine-responsibility.md)
- [ADR-0007 Context Ownership](../../decisions/records/0001-0025/ADR-0007-context-ownership.md)
- [RFC-0002 Session Lifecycle Management](../../rfc/RFC-0002-session-lifecycle-management.md)
- [RFC-0003 Task Lifecycle](../../rfc/RFC-0003-task-lifecycle.md)

Диаграммы

- [launcher-lifecycle.puml](../../diagrams/launcher/launcher-lifecycle.puml)
- [launcher-user-journey.puml](../../diagrams/launcher/launcher-user-journey.puml)
- [launcher-startup.puml](../../diagrams/launcher/launcher-startup.puml)
- [launch-sequence.puml](../../diagrams/launcher/launch-sequence.puml)
