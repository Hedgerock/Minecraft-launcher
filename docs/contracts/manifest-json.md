# Контракт manifest JSON

## Назначение

`manifest JSON` описывает минимальные данные, необходимые launcher для проверки файлов,
восстановления отсутствующих ресурсов и построения плана запуска игры

На текущем этапе контракт отражает только те поля, которые уже используются runtime-жизненным циклом

---

## Владелец

Разбор JSON принадлежит модулю `launcher-api`

`launcher-core` не зависит от JSON-формата и работает только с доменной моделью `Manifest`

Получение manifest JSON по HTTP принадлежит модулю `launcher-api`

`JavaLauncherHttpClient` выполняет HTTP GET и возвращает тело ответа как строку либо исходные байты

`HttpManifestClient` предоставляет оба способа загрузки манифеста по `manifestUri`

HTTP-загрузка манифеста и подписи ограничена согласно
[ADR-0086](../decisions/records/0076-0100/ADR-0086-bounded-manifest-http-loading.md)

- Манифест — до 32 МиБ за 30 секунд на запрос
- Бинарная подпись — до 64 байт за 10 секунд на запрос

Время установления нового соединения ограничено 5 секундами и не увеличивает общий бюджет запроса

Временной бюджет охватывает получение всего тела, а ограничение размера применяется к фактически полученным байтам

При превышении ограничения частичный результат не возвращается

`HttpManifestService` использует строковый результат для преобразования JSON в `ManifestLoadResult` в технических режимах
`EXPLICIT_URI` и `LOCAL_CONFIG`

Для источника `MANAGED` `SignedHttpManifestService` получает исходные байты манифеста и отдельной подписи, проверяет подпись
Ed25519 до декодирования JSON и только после этого создает `ManifestLoadResult`

Подпись не является полем manifest JSON

```text
JSON manifest
    -> ManifestJson
        -> RuntimeLibraryMetadata
            -> LibraryArtifactMetadata

RuntimeEnvironment
    -> RuntimeLibrarySelector
        -> LibraryEntry
            -> Manifest
```

---

## Минимальная структура

```json
{
  "minecraftVersion": "1.12.1",
  "loader": {
    "type": "fabric",
    "version": "0.16.10"
  },
  "files": [
    {
      "path": "mods/example.jar",
      "sha256": "cb285f51cd38267e1e85b1b174578b11b35460edb630ad7b861d15c6d78698a6",
      "size": 123456789,
      "url": "https://localhost/files/mods/example.jar"
    },
    {
      "path": "path/to/artifact.jar",
      "sha256": "ca978112ca1bbdcafac231b39a23dc4da786eff8147c4e72b9807785afee48bb",
      "size": 1,
      "url": "https://localhost/path/to/artifact.jar"
    }
  ],
  "launchInfo": {
    "mainClass": "net.minecraft.client.main.Main",
    "jvmArgs": ["-Xmx2G"],
    "gameArgs": ["--username", "Player"],
    "classpath": [],
    "javaExecutable": "java",
    "javaVersionRequirement": {
      "minimumMajorVersion": 17
    },
    "authArgs": ["--accessToken", "${access_token}"],
    "clientArtifactPath": "path/to/artifact.jar"
  },
  "libraries": [
    {
      "path": "libraries/org/example/example.jar",
      "sha256": "535436571185ff3d2564aceead2dfece7bf7b69fc80ea0174a508b133110af2e",
      "size": 987654321,
      "url": "https://localhost/libraries/org/example/example.jar",
      "rules": [
        {
          "action": "allow",
          "os": "windows"
        }
      ],
      "classifiers": {
        "natives-windows": {
          "path": "libraries/org/example/example/natives-windows.jar",
          "sha256": "0a25f1fc0a064dcfb819195351e236343acc842edb439dd2e3339e9e48980fb4",
          "size": 123456789,
          "url": "https://localhost/files/libraries/org/example/example/natives-windows.jar"
        }
      },
      "natives": {
        "windows": "natives-windows"
      },
      "extract": {
        "exclude": [
          "META-INF/"
        ]
      }
    }
  ],
  "assets": [
    {
      "path": "assets/asset.jar",
      "sha256": "28864708a2073c5871f3ef3bda93e5e4f78f5af68ac144cbee1a1253ea417c83",
      "size": 123456789,
      "url": "https://localhost/assets/example/assets.jar"
    }
  ],
  "assetIndex": {
    "id": "17",
    "path": "assets/indexes/17.json",
    "sha256": "948ceb8ad872f49c786b94a460c73c59ea2d3588be3a05110ec3ceb62b45b660",
    "size": 123,
    "url": "https://example.test/assets/indexes/17.json"
  }
}
```

Пример описывает сборку с загрузчиком

Для сборки без загрузчика поле `loader` может отсутствовать или иметь значение `null`

---

## Правила преобразования

`minecraftVersion` переносится в `Manifest.minecraftVersion`

Если `loader` содержит объект, его `type` и `version` должны быть непустыми; объект преобразуется в `LoaderInfo`

Если `loader` отсутствует или равен `null`, `Manifest.loader` имеет значение `null`

`files` преобразуется в список `FileEntry`

`launchInfo` преобразуется в `LaunchInfo`

`launchInfo.clientArtifactPath` может отсутствовать; указанное значение не должно быть пустым или пробельным

`launchInfo.classpath` должен присутствовать; пустой список допустим только при указанном `clientArtifactPath`

`ResourceEntry` является общей защитой уровня ресурсов для физической метадаты `path`, `sha256`, `size` и `url`

`ManifestResources` строит список `ResourceEntry` из `Manifest.files`, `Manifest.libraries` и `Manifest.assetsIndex`

`FileEntry` и `LibraryEntry` остаются manifest-specific моделями и не заменяются напрямую `ResourceEntry`

На текущем этапе `ManifestResources` используется как источник verification flow, поэтому `Manifest.files`,
`Manifest.libraries` и `Manifest.assetsIndex` участвуют в verification/download lifecycle через общий `ResourceEntry` контракт

`libraries` сначала преобразуется в список `RuntimeLibraryMetadata`

Каждая `RuntimeLibraryMetadata` содержит `LibraryArtifactMetadata`, описывающий downloadable artifact
библиотеки, список `rules`, `classifiers` и `natives` metadata

`LibraryArtifactMetadata` содержит физическую метадату

- `path`
- `sha256`
- `size`
- `url`

`classifiers` преобразуется в `LibraryClassifiersMetadata`

`natives` преобразуется в `LibraryNativesMetadata`

Отсутствие `classifiers` и `natives` означает пустые metadata

`extract.exclude` преобразуется в `NativeExtractionRules`

Отсутствие `extract` или `extract.exclude` означает пустые правила распаковки

`RuntimeLibrarySelector` сохраняет extraction rules вместе с selected native artifact

`DefaultNativeExtractionService` использует правила при распаковке native artifacts

Затем `RuntimeLibrarySelector` формирует `RuntimeLibrarySelection` на основе `RuntimeLibraryMetadata`

`RuntimeLibrarySelection` разделяет выбранные обычные libraries и selected native artifacts

Для совместимости текущего verification/download flow `Manifest.libraries` содержит compatibility projection
через `RuntimeLibrarySelection.selectedArtifacts()`

`RuntimeLibrarySelector` получает `RuntimeEnvironment` как входные данные

Текущий `RuntimeEnvironment` предоставляется через `RuntimeEnvironmentProvider`

На текущем этапе `RuntimeEnvironment` содержит только `OperatingSystem`

`RuntimeLibraryMetadata` также может содержать список `LibraryRule`

Отсутствие `rules` означает, что library доступна для любого `RuntimeEnvironment`

Если `rules` указаны, `DefaultRuntimeLibrarySelector` выбирает library на основе текущего
`RuntimeEnvironment.operatingSystem`

Селектор учитывает только правила, совпадающие с текущей `OperatingSystem`

Если совпадающих правил несколько, применяется последнее совпадающее правило

Library включается в `RuntimeLibrarySelection.libraries`, если последнее совпадающее правило имеет
`action` `ALLOW`

Library исключается из `RuntimeLibrarySelection.libraries`, если совпадающих правил нет или последнее
совпадающее правило имеет `action` `DISALLOW`

`launchInfo.javaExecutable` описывает manifest-provided Java executable reference

`ManifestJavaExecutableReferenceResolver` интерпретирует это значение в `JavaExecutableReference`

Если значение не содержит путевой разделитель, возвращается command name `JavaExecutableReference`

Если значение содержит путевой разделитель, возвращается explicit filesystem path `JavaExecutableReference`

`launchInfo.javaVersionRequirement` преобразуется в `JavaVersionRequirement`

`launchInfo.javaVersionRequirement.minimumMajorVersion` описывает минимальную major version Java, необходимую для
запуска сборки

`launchInfo.authArgs` преобразуются в `LaunchInfo.authArgs`

Отсутствие `launchInfo.authArgs` означает пустой список auth arguments

`launchInfo.authArgs` участвует в построении `GameLaunchPlan.command` после `launchInfo.gameArgs`

`assets` преобразуется в список `AssetEntry` внутри `AssetsIndex`

Необязательное поле `assetIndex` преобразуется в `AssetIndexMetadata` внутри того же `AssetsIndex`

`AssetIndexMetadata` содержит идентификатор индекса и физическую метадату его файла: `path`, `sha256`, `size` и `url`

Путь файла индекса должен соответствовать `assets/indexes/<id>.json` относительно игровой директории

Отсутствие `assets` означает пустой список asset objects

Отсутствие `assetIndex` означает, что файл индекса не объявлен

Объявленный файл индекса и asset objects преобразуются в `ResourceEntry` через `ManifestResources` и участвуют в существующем
verification/download flow

`JsonManifestMapper` не выполняет запуск, загрузку файлов или проверку хеша

`JsonManifestMapper` не делает PATH lookup, readiness или version selection

`LaunchInfo` требует наличие `javaVersionRequirement`

`JavaVersionRequirement.minimumMajorVersion` должен быть положительным целым числом

`JsonManifestMapper` отвечает только за преобразование JSON-строки в `ManifestLoadResult`

`ManifestLoadResult` содержит `Manifest` и `RuntimeLibrarySelection`

---

## Подстановка аргументов запуска

`launchInfo.jvmArgs`, `launchInfo.gameArgs` и `launchInfo.authArgs` могут содержать поддерживаемые подстановки

`${access_token}` в примере сохраняется без изменения

Получение токена и его подстановка пока не реализованы

На текущем этапе поддерживается


| Подстановка            | Значение                                                                  |
|------------------------|---------------------------------------------------------------------------|
| `${version_name}`      | Версия Minecraft из `Manifest.minecraftVersion`                           |
| `${game_directory}`    | Путь к игровой директории из `DirectoryProvider`                          |
| `${classpath}`         | Отформатированный `GameClasspath`; правила выбора его записей описаны ниже |
| `${natives_directory}` | Путь к директории natives из `DirectoryProvider`                          |
| `${assets_root}`       | Путь к директории assets из `DirectoryProvider`                           |
| `${assets_index_name}` | Идентификатор объявленного `AssetIndexMetadata`                           |

`LaunchInfo.gameArgs` определяет, нужны ли asset-related аргументы конкретной сборке. `GameLaunchPlanBuilder` не добавляет
их автоматически

`${assets_root}` доступен независимо от наличия файла индекса

Если аргумент требует `${assets_index_name}`, но `assetIndex` не объявлен, построение плана завершается ошибкой до запуска
игрового процесса

`libraries` является основным источником classpath entries и описывает библиотеки для построения classpath

На текущем этапе `LibraryEntry` содержит `path`, `sha256`, `size` и `url`

Даже после добавления physical metadata `LibraryEntry` остается library-specific metadata и не заменяет `FileEntry`

Включение `libraries` в verification/download flow зафиксировано отдельным архитектурным решением и реализовано через
`ManifestResources`

После добавления physical metadata `libraries` могут быть использованы как источник восстанавливаемых ресурсов

Однако `LibraryEntry` не должен напрямую заменять `FileEntry`

Для verification/download flow должен использоваться общий resource-level contract, который выражает только `path`,
`sha256`, `size` и `url`

`GameClasspathBuilder` строит classpath из выбранных `RuntimeLibrarySelection.libraries`

Если `launchInfo.clientArtifactPath` указан, builder проверяет точное совпадение с `FileEntry.path` в `Manifest.files` и
добавляет client artifact после выбранных libraries

При отсутствии соответствующего `FileEntry` построение `GameClasspath` завершается ошибкой

В этом случае `launchInfo.classpath` не используется и может быть пустым списком

Если `clientArtifactPath` отсутствует, выбранные libraries остаются основным источником classpath, а `launchInfo.classpath`
используется как fallback только при отсутствии выбранных libraries

Во время построения `GameLaunchPlan` все записи classpath разрешаются относительно игровой директории через `ResourcePathResolver`
и формируют `GameClasspath`

`ClasspathFormatter` преобразует `GameClasspath` в строку, которая передается как значение подстановки `${classpath}`

`Manifest.libraries` остается compatibility projection для verification/download flow и не является источником
game classpath

`GameClasspathBuilder` не выполняет прямой `gameDirectory.resolve(...)`, а делегирует построение локального
пути общему resolver-у

```text
clientArtifactPath указан:
RuntimeLibrarySelection.libraries + launchInfo.clientArtifactPath
    -> GameClasspathBuilder
        -> GameClasspath
            -> ClasspathFormatter
                -> LaunchVariables.classpath
                    -> ${classpath}

clientArtifactPath отсутствует:
    RuntimeLibrarySelection.libraries или, если список пуст, launchInfo.classpath
        -> GameClasspathBuilder
```

Модель `libraries` поддерживает OS-specific rules, classifiers и natives metadata на уровне JSON mapping
и runtime library selection

Подстановки применяются во время построения команды запуска

```text
LaunchInfo
    -> GameLaunchPlanBuilder
        -> LaunchVariables
            -> LaunchArgumentResolver
                -> GameLaunchPlan.command
```
Неизвестные подстановки сохраняются без изменения

---

## Валидация

Базовая структурная валидация выполняется во время преобразования JSON

Предметная валидация остается ответственностью доменных моделей

- `Manifest`
- `LoaderInfo`
- `FileEntry`
- `LaunchInfo`
- `LibraryEntry`
- `AssetEntry`
- `AssetsIndex`
- `AssetIndexMetadata`

Если JSON невозможно прочитать или преобразовать в корректный `Manifest`, mapper завершает работу ошибкой
`ManifestMappingException`

`LaunchInfo` требует непустые значения `mainClass` и `javaExecutable`

`Manifest` требует наличие списка `libraries`, пустой список допустим для минимальных сценариев

Неполный объект `loader` отклоняется; отсутствие поля или `loader: null` допустимо

Отсутствие `assets` допустимо и означает пустой список asset objects

Отсутствие `assetIndex` означает, что файл индекса не объявлен

---

## Не входит в контракт текущей версии

- Правила без OS
- Правила на основе features
- Правила на основе architecture
- Автоматический выбор Java runtime
- Проверка существования Java executable на файловой системе
- Расширение механизма подстановки переменных
- Получение auth arguments из authentication flow или session model
- Loader-specific правила запуска
- Проверка совместимости выбранного Java executable с `javaVersionRequirement`
- Автоматический выбор Java installation по `javaVersionRequirement`

Данные поля должны появляться отдельными итерациями после появления подтвержденных runtime-сценариев

---

## Связанные компоненты

- `JsonManifestMapper`
- `ManifestMapper`
- `HttpManifestService`
- `Manifest`
- `LoaderInfo`
- `FileEntry`
- `LaunchInfo`
- `AssetEntry`
- `AssetsIndex`
- `AssetIndexMetadata`
