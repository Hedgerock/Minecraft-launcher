# Индекс архитектурных решений

## Назначение

Документ помогает быстро найти архитектурные решения проекта

Подробный формат ADR описан в [Правилах написания ADR](../rules/adr-guidelines.md)

---

## Решения

| ADR                                                                                   | Решение                                                            | Область             |
|---------------------------------------------------------------------------------------|--------------------------------------------------------------------|---------------------|
| [ADR-0001](records/0001-0025/ADR-0001-launch-context-responsibility.md)               | Ответственность `LaunchContext`                                    | launch context      |
| [ADR-0002](records/0001-0025/ADR-0002-launcher-lifecycle.md)                          | Жизненный цикл launcher                                            | launcher lifecycle  |
| [ADR-0003](records/0001-0025/ADR-0003-launcher-engine-responsibility.md)              | Ответственность `LauncherEngine`                                   | launcher engine     |
| [ADR-0004](records/0001-0025/ADR-0004-file-verification.md)                           | Проверка файлов                                                    | verification        |
| [ADR-0005](records/0001-0025/ADR-0005-immutable-domain-model.md)                      | Immutable domain model                                             | model               |
| [ADR-0006](records/0001-0025/ADR-0006-authentication-boundaries.md)                   | Границы аутентификации                                             | authentication      |
| [ADR-0007](records/0001-0025/ADR-0007-context-ownership.md)                           | Владения контекста                                                 | context             |
| [ADR-0008](records/0001-0025/ADR-0008-operation-resolution-strategy.md)               | Operation resolution strategy                                      | operation           |
| [ADR-0009](records/0001-0025/ADR-0009-download-planning.md)                           | Планирование загрузки                                              | download            |
| [ADR-0010](records/0001-0025/ADR-0010-execution-strategy-selection.md)                | Execution strategy selection                                       | execution           |
| [ADR-0011](records/0001-0025/ADR-0011-failure-policy-extraction.md)                   | Failure policy extraction                                          | failure policy      |
| [ADR-0012](records/0001-0025/ADR-0012-launcher-engine-uses-operation-manager.md)      | LauncherEngine использует `OperationManager`                       | operation           |
| [ADR-0013](records/0001-0025/ADR-0013-core-owns-orchestration-ports.md)               | Порты оркестрации принадлежат launcher-core                        | module boundaries   |
| [ADR-0014](records/0001-0025/ADR-0014-manifest-resources-verification-flow.md)        | `ManifestResources` как source для verification flow               | verification        |
| [ADR-0015](records/0001-0025/ADR-0015-minimal-library-metadata-scope.md)              | Минимальный scope library metadata                                 | libraries           |
| [ADR-0016](records/0001-0025/ADR-0016-resource-path-safety.md)                        | Безопасность resource path                                         | resource paths      |
| [ADR-0017](records/0001-0025/ADR-0017-library-runtime-metadata-boundary.md)           | Граница runtime metadata для libraries                             | libraries           |
| [ADR-0018](records/0001-0025/ADR-0018-runtime-environment-boundary.md)                | Runtime environment boundary                                       | runtime             |
| [ADR-0019](records/0001-0025/ADR-0019-os-specific-library-rules.md)                   | OS-specific rules для libraries                                    | libraries           |
| [ADR-0020](records/0001-0025/ADR-0020-library-classifiers-and-natives-boundary.md)    | Classifiers и natives metadata boundary                            | libraries           |
| [ADR-0021](records/0001-0025/ADR-0021-native-artifact-processing-boundary.md)         | Граница обработки native artifacts                                 | natives             |
| [ADR-0022](records/0001-0025/ADR-0022-manifest-load-result-boundary.md)               | `ManifestLoadResult` boundary                                      | manifest            |
| [ADR-0023](records/0001-0025/ADR-0023-use-libraries-as-game-classpath-source.md)      | `RuntimeLibrarySelection.libraries` как source для game classpath  | classpath           |
| [ADR-0024](records/0001-0025/ADR-0024-native-extraction-operation-boundary.md)        | Native extraction operation boundary                               | natives             |
| [ADR-0025](records/0001-0025/ADR-0025-native-extraction-service-implementation.md)    | Реализация native extraction service                               | natives             |
| [ADR-0026](records/0026-0050/ADR-0026-native-extraction-exclude-rules.md)             | Extract exclude rules для native artifacts                         | natives             |
| [ADR-0027](records/0026-0050/ADR-0027-natives-directory-launch-argument.md)           | Директория natives в launch arguments                              | launch arguments    |
| [ADR-0028](records/0026-0050/ADR-0028-native-extraction-output-policy.md)             | Output policy распакованных native artifacts                       | natives             |
| [ADR-0029](records/0026-0050/ADR-0029-java-runtime-selection-boundary.md)             | Граница выбора Java runtime                                        | java runtime        |
| [ADR-0030](records/0026-0050/ADR-0030-java-executable-readiness-boundary.md)          | Граница проверки Java executable                                   | java runtime        |
| [ADR-0031](records/0026-0050/ADR-0031-java-executable-reference-boundary.md)          | Граница Java executable reference                                  | java runtime        |
| [ADR-0032](records/0026-0050/ADR-0032-java-command-path-resolution-boundary.md)       | Граница PATH resolution для Java command name                      | java runtime        |
| [ADR-0033](records/0026-0050/ADR-0033-manifest-java-executable-reference-interpretation.md) | Интерпретация Java executable reference из manifest metadata       | java runtime        |
| [ADR-0034](records/0026-0050/ADR-0034-core-boundary-classification.md)                | Классификация границ launcher-core                                 | module boundaries   |
| [ADR-0035](records/0026-0050/ADR-0035-java-executable-readiness-adapter-boundary.md)  | Граница реализации Java executable readiness checker               | java runtime        |
| [ADR-0036](records/0026-0050/ADR-0036-java-command-path-resolver-boundary.md)         | Граница Java command path resolver                                 | java runtime        |
| [ADR-0037](records/0026-0050/ADR-0037-reserved-modules-policy.md)                     | Политика reserved modules                                          | module boundaries   |
| [ADR-0038](records/0026-0050/ADR-0038-configured-java-override-boundary.md)           | Граница configured Java override                                   | java runtime        |
| [ADR-0039](records/0026-0050/ADR-0039-java-runtime-failure-model.md)                  | Модель ошибок Java runtime                                         | java runtime        |
| [ADR-0040](records/0026-0050/ADR-0040-operation-failure-diagnostics-boundary.md)      | Граница operation failure diagnostics                              | operation           |
| [ADR-0041](records/0026-0050/ADR-0041-java-version-requirements-boundary.md)          | Граница Java version requirements                                  | java runtime        |
| [ADR-0042](records/0026-0050/ADR-0042-manifest-java-version-requirement-source.md)    | Manifest source для Java version requirement                       | java runtime        |
| [ADR-0043](records/0026-0050/ADR-0043-java-version-compatibility-boundary.md)         | Граница проверки совместимости Java version                        | java runtime        |
| [ADR-0044](records/0026-0050/ADR-0044-java-runtime-version-detection-boundary.md)     | Граница определения Java runtime version                           | java runtime        |
| [ADR-0045](records/0026-0050/ADR-0045-java-process-lifecycle-diagnostics-boundary.md) | Граница Java process lifecycle diagnostics                         | java runtime        |
| [ADR-0046](records/0026-0050/ADR-0046-launcher-launch-result-boundary.md)             | Граница результата запуска Launcher                                | launcher lifecycle  |
| [ADR-0047](records/0026-0050/ADR-0047-launcher-result-handling-boundary.md)           | Граница обработки результата запуска Launcher                      | launcher boundary   |
| [ADR-0048](records/0026-0050/ADR-0048-generic-operation-failure-context-boundary.md)  | Граница generic operation failure context                          | operation           |
| [ADR-0049](records/0026-0050/ADR-0049-assets-index-flow-boundary.md)                  | Граница assets index flow                                          | assets              |
| [ADR-0050](records/0026-0050/ADR-0050-launch-metadata-arguments-boundary.md)          | Граница launch metadata arguments                                  | launch metadata     |
| [ADR-0051](records/0051-0075/ADR-0051-manifest-resource-consistency-boundary.md)      | Граница согласованности manifest resources                         | manifest resources  |
| [ADR-0052](records/0051-0075/ADR-0052-presentation-launch-request-boundary.md)        | Граница запроса запуска из presentation layer                      | presentation        |
| [ADR-0053](records/0051-0075/ADR-0053-presentation-launch-state-boundary.md)          | Граница состояния запуска в presentation layer                     | presentation        |
| [ADR-0054](records/0051-0075/ADR-0054-generic-launch-failure-context-boundary.md)     | Граница generic launch failure context                             | launcher lifecycle  |
| [ADR-0055](records/0051-0075/ADR-0055-presentation-launch-failure-boundary.md)        | Граница отображения launch failure в presentation layer            | presentation        |
| [ADR-0056](records/0051-0075/ADR-0056-presentation-launch-completion-boundary.md)     | Граница завершения принятого запроса запуска                       | presentation        |
| [ADR-0057](records/0051-0075/ADR-0057-presentation-launch-diagnostics-boundary.md)    | Граница локальной диагностики при неожиданных сбоях запроса запуска | presentation        |
| [ADR-0058](records/0051-0075/ADR-0058-presentation-launch-phase-reporting-boundary.md) | Граница передачи этапов presentation launch request                | presentation        |
| [ADR-0059](records/0051-0075/ADR-0059-launcher-manifest-source-boundary.md)           | Граница источника manifest URI для запуска из UI                   | presentation        |
| [ADR-0060](records/0051-0075/ADR-0060-launcher-user-directories-boundary.md)          | Пользовательские каталоги конфигурации и данных                    | configuration       |
| [ADR-0061](records/0051-0075/ADR-0061-presentation-startup-configuration-failure-boundary.md) | Граница ошибки startup конфигурации в presentation layer           | presentation        |
| [ADR-0062](records/0051-0075/ADR-0062-startup-manifest-uri-validation-boundary.md)    | Граница проверки Manifest URI при startup                          | configuration       |
| [ADR-0063](records/0051-0075/ADR-0063-startup-user-paths-failure-boundary.md)         | Граница ошибки пользовательских путей при startup                  | configuration       |
| [ADR-0064](records/0051-0075/ADR-0064-explicit-launcher-directory-failure-boundary.md) | Граница ошибки явно заданной launcher directory при startup        | configuration       |
| [ADR-0065](records/0051-0075/ADR-0065-presentation-startup-configuration-retry-boundary.md) | Граница повторной подготовки локальной startup-конфигурации        | configuration       |
| [ADR-0066](records/0051-0075/ADR-0066-publisher-managed-manifest-source-boundary.md)  | Граница управляемого источника манифеста                           | configuration       |
| [ADR-0067](records/0051-0075/ADR-0067-startup-manifest-source-selection-boundary.md)  | Граница выбора источника манифеста при startup                     | configuration       |
| [ADR-0068](records/0051-0075/ADR-0068-bundled-manifest-uri-source-boundary.md)        | Поставка URI управляемого манифеста в составе приложения           | configuration       |
| [ADR-0069](records/0051-0075/ADR-0069-managed-manifest-acceptance-boundary.md)        | Граница принятия управляемого манифеста                            | manifest            |
| [ADR-0070](records/0051-0075/ADR-0070-managed-manifest-authenticity-boundary.md)      | Подтверждение подлинности управляемого манифеста                   | manifest            |
| [ADR-0071](records/0051-0075/ADR-0071-managed-manifest-signature-delivery-contract.md) | Контракт доставки подписи управляемого манифеста                   | manifest            |
| [ADR-0072](records/0051-0075/ADR-0072-managed-manifest-publication-boundary.md)       | Граница публикации подписанного управляемого манифеста             | manifest            |
| [ADR-0073](records/0051-0075/ADR-0073-managed-manifest-resource-uri-boundary.md)      | Допустимые URI ресурсов управляемого манифеста                     | manifest resources  |
| [ADR-0074](records/0051-0075/ADR-0074-local-resource-write-boundary.md)               | Граница локальной записи ресурсов                                  | resource paths      |
| [ADR-0075](records/0051-0075/ADR-0075-first-managed-manifest-publication-policy.md)   | Политика первой публикации управляемого манифеста                  | manifest            |
| [ADR-0076](records/0076-0100/ADR-0076-publisher-signing-key-source-boundary.md)       | Источник закрытого ключа для первой публикации манифеста           | manifest            |
| [ADR-0077](records/0076-0100/ADR-0077-optional-manifest-loader.md)                    | Семантика отсутствующего загрузчика в манифесте                    | manifest            |
| [ADR-0078](records/0076-0100/ADR-0078-client-artifact-classpath-boundary.md)          | Источник client artifact для game classpath                        | classpath           |
| [ADR-0079](records/0076-0100/ADR-0079-minecraft-asset-index-launch-boundary.md)       | Граница Minecraft asset index для запуска игры                     | assets              |
| [ADR-0080](records/0076-0100/ADR-0080-vanilla-asset-preparation-boundary.md)          | Граница подготовки vanilla asset objects для управляемого манифеста | assets              |
| [ADR-0081](records/0076-0100/ADR-0081-vanilla-asset-resource-source.md)               | Источник vanilla assets для управляемого манифеста                 | assets              |
| [ADR-0082](records/0076-0100/ADR-0082-managed-manifest-asset-assembly-boundary.md)    | Граница сборки управляемого манифеста с подготовленными assets     | manifest            |
| [ADR-0083](records/0076-0100/ADR-0083-architecture-test-support-boundary.md)          | Граница общей поддержки архитектурных тестов                       | architecture tests  |
| [ADR-0084](records/0076-0100/ADR-0084-architecture-source-inspection-boundary.md)     | Граница файловой поддержки архитектурных проверок                  | architecture tests  |
| [ADR-0085](records/0076-0100/ADR-0085-fake-java-executable-test-support-boundary.md)  | Подготовка общего тестового Java executable                        | test infrastructure |
| [ADR-0086](records/0076-0100/ADR-0086-bounded-manifest-http-loading.md)               | Ограниченная HTTP-загрузка манифеста и подписи                     | HTTP loading        |
| [ADR-0087](records/0076-0100/ADR-0087-bounded-resource-download-boundary.md)          | Ограниченная потоковая загрузка ресурсов                           | resource download   |
| [ADR-0088](records/0076-0100/ADR-0088-http-test-support-boundary.md)                  | Общая поддержка HTTP-тестов                                        | test infrastructure |
| [ADR-0089](records/0076-0100/ADR-0089-bounded-vanilla-asset-http-loading.md)          | Ограниченная HTTP-загрузка vanilla assets                          | assets              |
| [ADR-0090](records/0076-0100/ADR-0090-shared-monotonic-deadline-boundary.md)          | Граница общего монотонного deadline                                | shared primitives   |
| [ADR-0091](records/0076-0100/ADR-0091-vanilla-client-artifact-preparation-boundary.md)| Граница подготовки vanilla client artifact                         | client artifact     |
