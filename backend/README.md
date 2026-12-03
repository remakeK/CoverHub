# Готовые эндпоинты

Если не указано иное, эндпоинт требует заголовок:

`Authorization: Bearer <accessToken>`

## Авторизация

Эндпоинты авторизации доступны без access-токена.

### Регистрация
1. `POST /api/auth/register`

#### Входные данные
1. `name` — имя пользователя
2. `email` — почта пользователя
3. `password` — пароль длиной не менее 8 символов

#### Ответ
1. `201 Created` — строка с сообщением об успешной регистрации

### Вход
1. `POST /api/auth/login`

#### Входные данные
1. `email` — почта пользователя
2. `password` — пароль

#### Ответ
1. `200 OK` — JSON с полями `accessToken` и `refreshToken`

### Обновление токенов
1. `POST /api/auth/refresh`

#### Входные данные
1. `refreshToken` — refresh-токен в JSON-теле запроса

#### Ответ
1. `200 OK` — JSON с новыми `accessToken` и `refreshToken`

### Выход
1. `POST /api/auth/logout`

#### Входные данные
1. `refreshToken` — refresh-токен в JSON-теле запроса

#### Ответ
1. `204 No Content`

## Пользователь

### Эндпоинты
1. `GET /api/users/all` — список всех пользователей

Эндпоинт доступен только пользователю с ролью `ROLE_ADMIN`.

#### Входные данные
Эндпоинт не принимает входных параметров.

#### Ответ
Список пользователей.

## Категория

### Эндпоинты
1. `GET /api/categories`

Эндпоинт доступен без access-токена.

#### Входные данные
Эндпоинт не принимает входных параметров.

#### Ответ
Список объектов с полями `categoryId` и `categoryTitle`.

Допустимые значения `categoryTitle`: `FULL_COVER`, `INSTRUMENTAL`, `VOCAL`,
`GUITAR`, `BASS`, `PIANO`, `DRUMS`, `OTHER`.

## Кавер

### Создание черновика
1. `POST /api/covers/draft`

#### Входные данные
1. `title` — обязательное название кавера, до 128 символов
2. `description` — необязательное описание
3. `originalTrackId` — обязательный id оригинальной композиции
4. `categoryId` — обязательный id категории
5. `youtubeUrl` — необязательная ссылка на YouTube

Автор кавера определяется по access-токену.

#### Ответ
1. `201 Created` — объект с полями `id`, `title`, `originalTrackId`, `status`, `createdAt`

### Публикация
1. `POST /api/covers/{coverId}/publish`

#### Входные данные
1. `coverId` — id кавера

Публикация доступна автору кавера или администратору. Кавер должен содержать
хотя бы один источник воспроизведения; все загруженные медиафайлы должны быть
обработаны.

#### Ответ
1. `200 OK` — строка с сообщением об успешной публикации

### Удаление
1. `DELETE /api/covers/{coverId}`

#### Входные данные
1. `coverId` — id кавера

Удаление доступно автору кавера или администратору. Кавер нельзя удалить во
время обработки медиафайлов.

#### Ответ
1. `204 No Content`

## Медиафайлы кавера

Для `mediaType` используются значения `VIDEO`, `AUDIO` и `IMAGE`.

### Загрузка всех медиафайлов
1. `POST /api/covers/media/{coverId}/all`

#### Входные данные
1. `coverId` — id кавера
2. `video` — необязательный multipart-файл видео
3. `audio` — необязательный multipart-файл аудио
4. `image` — необязательный multipart-файл изображения

#### Ответ
1. `201 Created` — строка с результатом загрузки

### Загрузка одного медиафайла
1. `POST /api/covers/media/{coverId}/{mediaType}`

#### Входные данные
1. `coverId` — id кавера
2. `mediaType` — тип медиафайла
3. `file` — обязательный multipart-файл

#### Ответ
1. `201 Created` — строка с результатом загрузки

### Запуск обработки
1. `POST /api/covers/media/{coverId}/{mediaType}/process`

#### Входные данные
1. `coverId` — id кавера
2. `mediaType` — `VIDEO`, `AUDIO` или `IMAGE`

Видео и аудио преобразуются в HLS. Изображение преобразуется в превью WebP.

#### Ответ
1. `202 Accepted` — строка `Задача обработки принята`

### Установка YouTube-ссылки
1. `PUT /api/covers/media/{coverId}/youtube`

#### Входные данные
1. `coverId` — id кавера
2. `youtubeUrl` — обязательный query-параметр со ссылкой на YouTube

#### Ответ
1. `200 OK` — строка с сообщением об обновлении ссылки

### Удаление YouTube-ссылки
1. `DELETE /api/covers/media/{coverId}/youtube`

#### Входные данные
1. `coverId` — id кавера

#### Ответ
1. `204 No Content`

### Удаление медиафайла
1. `DELETE /api/covers/media/{coverId}/{mediaType}`

#### Входные данные
1. `coverId` — id кавера
2. `mediaType` — тип медиафайла

#### Ответ
1. `204 No Content`

### Скачивание оригинального медиафайла
1. `GET /api/covers/media/{coverId}/{mediaType}/download`

#### Входные данные
1. `coverId` — id кавера
2. `mediaType` — тип медиафайла

#### Ответ
Поток исходного файла с заголовком `Content-Disposition: attachment`.

### Статус обработки медиафайла
1. `GET /api/covers/media/{coverId}/{mediaType}/status`

#### Входные данные
1. `coverId` — id кавера
2. `mediaType` — тип медиафайла

#### Ответ
JSON с полем `status`: `DRAFT`, `UPLOADED`, `QUEUED`, `PROCESSING`,
`PROCESSING_FAILED` или `PROCESSING_COMPLETED`.

### HLS-поток
1. `GET /api/covers/media/{coverId}/hls/{mediaType}/{objectPath}`

#### Входные данные
1. `coverId` — id кавера
2. `mediaType` — `VIDEO` или `AUDIO`
3. `objectPath` — относительный путь к HLS-плейлисту или сегменту

#### Ответ
Поток HLS-файла с MIME-типом `application/vnd.apple.mpegurl` для `.m3u8`
или `video/mp2t` для `.ts`.

## Оригинальная композиция и MusicBrainz

Эндпоинты MusicBrainz доступны без access-токена.

### Поиск композиций
1. `GET /api/tracks/search`

#### Входные данные
1. `title` — обязательная строка поиска по названию
2. `artist` — обязательная строка поиска по исполнителю
3. `page` — номер страницы, по умолчанию `0`
4. `size` — размер страницы, по умолчанию `5`, от `1` до `100`

#### Ответ
JSON с полями `content`, `page`, `size`, `totalElements`, `totalPages`.
Каждый элемент `content` содержит `title` и объект `artist` с полями
`musicBrainzId`, `name`.

### Получение или создание оригинальной композиции
1. `GET /api/tracks/info`

#### Входные данные
JSON-тело запроса:

1. `title` — название композиции
2. `artistMusicBrainzId` — UUID исполнителя из MusicBrainz
3. `artistName` — имя исполнителя

#### Ответ
Объект с полями `id`, `title`, `artist`, `status`. `artist` содержит
`musicBrainzId` и `name`; `status` имеет значение `EMPTY` или `INUSE`.

# Сущности

## Пользователь
1. `id`
2. `name` — имя
3. `email` — уникальная почта
4. `description` — описание, может быть `null`
5. `photoLink` — ссылка на аватар, может быть `null`
6. `password` — хеш пароля
7. `role` — `ROLE_USER` или `ROLE_ADMIN`
8. `createdAt` — дата регистрации

## Категория
1. `id`
2. `categoryTitle` — уникальное значение категории

## Оригинальный артист
1. `id`
2. `musicBrainzId` — уникальный UUID исполнителя из MusicBrainz
3. `name` — имя исполнителя

## Оригинальная композиция
1. `id`
2. `title` — отображаемое название
3. `normalizedTitle` — нормализованное название для поиска и уникальности
4. `status` — `EMPTY` или `INUSE`
5. `originalArtist` — оригинальный артист

## Кавер
1. `id`
2. `title` — название, до 128 символов
3. `description` — описание, до 255 символов
4. `thumbnailUrl` — ключ превью WebP, может быть `null`
5. `videoHlsMasterObjectKey` — ключ HLS master playlist для видео, может быть `null`
6. `audioHlsMasterObjectKey` — ключ HLS master playlist для аудио, может быть `null`
7. `youtubeUrl` — ссылка на YouTube, может быть `null`
8. `status` — `DRAFT`, `UPLOADED`, `PROCESSING`, `PROCESSING_COMPLETED` или `PUBLISHED`
9. `createdAt` — дата создания
10. `creator` — пользователь, создавший кавер
11. `category` — категория
12. `originalTrack` — оригинальная композиция

## Медиафайл
1. `id`
2. `mediaType` — `VIDEO`, `AUDIO` или `IMAGE`
3. `mediaStatus` — статус загрузки и обработки
4. `objectKey` — ключ исходного объекта в MinIO
5. `originalFileName` — исходное имя файла
6. `mimeType` — MIME-тип
7. `fileSize` — размер файла в байтах
8. `cover` — связанный кавер

Для одного кавера допускается не более одного медиафайла каждого типа.

## Исполнитель кавера
1. `id`
2. `name` — имя, может быть `null`
3. `cover` — связанный кавер
4. `user` — пользователь-исполнитель, может быть `null`

## Оценка кавера
1. `id`
2. `rating` — булево значение оценки
3. `cover` — связанный кавер
4. `user` — пользователь, поставивший оценку

Один пользователь может оставить только одну оценку одному каверу.

## Комментарий к каверу
1. `id`
2. `text` — текст комментария
3. `createdAt` — дата создания
4. `cover` — связанный кавер
5. `user` — автор комментария

## Refresh-сессия
1. `id`
2. `user` — владелец сессии
3. `tokenHash` — уникальный SHA-256 хеш refresh-токена
4. `expiresAt` — дата окончания действия
5. `createdAt` — дата создания
6. `revoked` — признак отзыва сессии
