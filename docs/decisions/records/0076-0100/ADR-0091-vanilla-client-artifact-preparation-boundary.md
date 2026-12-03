[← Назад к списку решений](../../README.md)

# ADR-0091: Определить границу подготовки vanilla client artifact

## Статус

Accepted

> Примечание: решение реализовано в итерациях
> `feat(preparer): read vanilla client artifact metadata`
> `feat(preparer): verify vanilla client artifact bytes`
> `feat(preparer): load and verify vanilla client artifact over HTTPS`
> `feat(preparer): prepare vanilla client artifact manifest entry`

---

## Контекст

На момент принятия решения launcher восстанавливает client artifact по записи в `files` и включает его в game classpath
по `launchInfo.clientArtifactPath` согласно [ADR-0078](ADR-0078-client-artifact-classpath-boundary.md)

Подготовка метаданных этого файла из исходных данных vanilla не входит в существующую сборку манифеста с assets

Для первого технического запуска Minecraft 1.21.1 необходима проверенная запись о client artifact без изменения
launcher lifecycle

---

## Решение

Подготовка vanilla client artifact принадлежит `launcher-preparer` и выполняется вне launcher lifecycle

Издатель явно выбирает версию и передает соответствующие метаданные версии. Для client artifact используются URI,
ожидаемый размер и SHA-1 из `downloads.client`

Байты получают по тому же HTTPS URI, который указывается в результате подготовки. Перенаправления не допускаются

Загрузка использует один deadline до завершения тела и локальный предел размера. Метаданные не определяют эти пределы

Размер и SHA-1 сверяются потоково. SHA-256 вычисляется из тех же байтов. При отказе проверенная запись не возвращается

Результат подготовки содержит `FileEntry` с исходным URI, проверенным размером, вычисленным SHA-256 и допустимым
относительным путем назначения. `clientArtifactPath` соответствует этому же `FileEntry.path`

Путь назначения определяется при подготовке и не выводится из URI

---

## Последствия

Подготовленный client artifact использует существующие verification/download flow и правила построения game classpath

Сборка манифеста получает проверенные метаданные вместо переноса ожидаемых значений из исходного JSON

Подготовка зависит от доступности выбранного источника. Совпадение размера и SHA-1 проверяет соответствие байтов
переданным метаданным, но не подтверждает происхождение самих метаданных

---

## Не входит в решение

- Автоматический выбор версии и полная поддержка Minecraft version JSON
- Подготовка libraries, natives и launch arguments
- Вставка подготовленной записи в JSON-шаблон, подписание и публикация манифеста
- Подтверждение запуска реальной игры

---

## Связанные решения

- [ADR-0073: Определить допустимые URI ресурсов управляемого манифеста](../0051-0075/ADR-0073-managed-manifest-resource-uri-boundary.md)
- [ADR-0078: Определить источник client artifact для game classpath](ADR-0078-client-artifact-classpath-boundary.md)
- [ADR-0082: Определить границу сборки управляемого манифеста с подготовленными assets](ADR-0082-managed-manifest-asset-assembly-boundary.md)
- [ADR-0089: Определить границу ограниченной HTTP-загрузки vanilla assets](ADR-0089-bounded-vanilla-asset-http-loading.md)
