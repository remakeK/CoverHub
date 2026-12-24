# Готовые эндпоинты

Если не указано иное, эндпоинт требует `Authorization: Bearer <accessToken>`.
Refresh-токен передаётся только в HTTP-only cookie `refreshToken`.

Ошибки возвращаются в формате `{"status": 400, "errors": [{"field": "…",
"code": "…", "message": "…"}]}`. Для локального HTTP-запуска cookie
создаётся без флага `Secure`; в production следует задать
`REFRESH_COOKIE_SECURE=true`.

## Моковые данные для разработки

Скрипт [load-mock-data.sql](scripts/load-mock-data.sql) не является миграцией:
он создаёт два тестовых аккаунта, оригинальные треки и 16 опубликованных
каверов со ссылками на YouTube, но без файлов в MinIO. Его можно запускать
после миграций повторно — записи не дублируются.

При стандартных настройках Docker Compose:

```powershell
cmd /c "docker compose exec -T postgres psql -U postgres -d cover-hub < backend\scripts\load-mock-data.sql"
```

В Bash:

```bash
docker compose exec -T -e PGCLIENTENCODING=UTF8 postgres psql -U postgres -d cover-hub < backend/scripts/load-mock-data.sql
```

Учётные записи: `demo.alina@example.test` и `demo.boris@example.test`; пароль
для обеих — `password`.

## Хранилище файлов

При запуске приложение проверяет существование бакета `MINIO_BUCKET` и создаёт
его, если бакета ещё нет. Это поведение включено по умолчанию. Если бакетом
управляет внешняя инфраструктура или MinIO не поднимается в конкретном
окружении, его можно отключить переменной
`MINIO_BUCKET_INITIALIZER_ENABLED=false`.

## Авторизация

### Регистрация

1. `POST /api/auth/register`

#### Входные данные

JSON: `name` — обязательное имя; `email` — обязательная корректная почта;
`password` — обязательный пароль от 8 символов.

#### Ответ

1. `201 Created` — `Пользователь успешно зарегистрирован.`

### Вход

1. `POST /api/auth/login`

#### Входные данные

JSON: обязательные `email` и `password`.

#### Ответ

1. `200 OK` — JSON `{ "accessToken": "..." }`; refresh-токен устанавливается
   в cookie.

### Обновление токена

1. `POST /api/auth/refresh`

#### Входные данные

Cookie `refreshToken`.

#### Ответ

1. `200 OK` — JSON с новым `accessToken`; refresh-cookie обновляется.

### Выход

1. `POST /api/auth/logout`

#### Входные данные

Cookie `refreshToken`.

#### Ответ

1. `204 No Content` — refresh-токен отозван, cookie очищается.

### Текущий пользователь

1. `GET /api/auth/me`

#### Входные данные

Нет параметров.

#### Ответ

Объект: `id`, `name`, `email`, `description`, `role`, `createdAt`.

## Пользователи

### Профиль пользователя

1. `GET /api/users/{userId}`

Доступен без токена.

#### Входные данные

1. `userId` — id пользователя.

#### Ответ

`id`, `name`, `description`, `avatarUrl`, `createdAt`, `coverCount`,
`viewCount`, `likeCount`.

### Обновление своего профиля

1. `PATCH /api/users/me`

#### Входные данные

JSON с необязательными полями `name` (непустая строка до 64 символов) и
`description` (до 1024 символов). Можно передать одно из полей.

#### Ответ

1. `200 OK` — `Профиль успешно обновлен.`

### Список пользователей

1. `GET /api/users/all`

Только `ROLE_ADMIN`.

#### Входные данные

Нет параметров.

#### Ответ

Список объектов: `id`, `name`, `email`, `description`, `role`, `createdAt`.

### Получение аватара

1. `GET /api/users/media/{userId}/avatar`

Доступен без токена.

#### Входные данные

1. `userId` — id пользователя.

#### Ответ

Поток WebP-изображения (`image/webp`).

### Загрузка аватара

1. `PUT /api/users/media/avatar`

#### Входные данные

Multipart-параметр `file`: PNG или JPEG, не более 50 МБ.

#### Ответ

1. `201 Created` — `Файл успешно загружен.`

### Удаление аватара

1. `DELETE /api/users/media/avatar`

#### Входные данные

Нет параметров.

#### Ответ

1. `204 No Content`

## Категории

### Список категорий

1. `GET /api/categories`

Доступен без токена.

#### Входные данные

Нет параметров.

#### Ответ

Список объектов `categoryId`, `categoryTitle`. Возможные категории:
`FULL_COVER`, `INSTRUMENTAL`, `VOCAL`, `GUITAR`, `BASS`, `PIANO`, `DRUMS`,
`OTHER`.

## Каверы

### Поиск опубликованных каверов

1. `GET /api/covers`

#### Входные данные

Необязательные query-параметры:

1. `query` — слова для поиска по названию кавера, автору, оригинальному
   треку или оригинальному артисту;
2. `mediaTypes` — повторяемый параметр с `AUDIO` и/или `VIDEO`;
3. `categoryIds` — повторяемый параметр с id категорий;
4. `coverPeriod` — `ALL_TIME`, `TODAY`, `WEEK`, `MONTH` или `YEAR`;
5. `ratingFilterRequest` — `ALL`, `POSITIVE` или `NEGATIVE`;
6. `sortType` — `NEWEST`, `VIEWS`, `LIKES` или `POPULAR`, по умолчанию
   `POPULAR`;
7. `page` — номер страницы, по умолчанию `0`;
8. `size` — размер страницы, по умолчанию `8`.

#### Ответ

`content`, `page`, `size`, `totalElements`, `totalPages`; элемент `content`:
`id`, `title`, `authorName`, `thumbnailUrl`, `youtubeUrl`, `likes`,
`dislikes`, `views`, `status`, `mediaStatuses`, `currentUserRating`.
`currentUserRating` равно `true` для лайка, `false` для дизлайка и `null`, если
запрос анонимный либо пользователь ещё не оценивал кавер.

### Опубликованные каверы пользователя

1. `GET /api/covers/user/{userId}`

Доступен без токена.

#### Входные данные

1. `userId` — id пользователя;
2. `page` — номер страницы, по умолчанию `0`;
3. `size` — размер страницы, по умолчанию `5`.

#### Ответ

Страница с теми же карточками, что и в поиске каверов.

### Увеличение счётчика просмотров

1. `POST /api/covers/{coverId}`

#### Входные данные

1. `coverId` — id опубликованного кавера.

#### Ответ

1. `200 OK` — новое число просмотров.

### Получение опубликованного кавера

1. `GET /api/covers/{coverId}`

Доступен без токена.

#### Входные данные

1. `coverId` — id опубликованного кавера.

#### Ответ

`id`, `title`, `description`, `authorId`, `authorName`, `thumbnailUrl`,
`likes`, `dislikes`, `currentUserRating`, `views`, `category`,
`originalTrackId`, `originalTrackTitle`, `originalArtists` (массив объектов с `musicBrainzId` и `name`), `youtubeUrl`,
`status`, `mediaStatuses`. Правила для `currentUserRating` совпадают с
карточкой кавера.

### Мои каверы

1. `GET /api/covers/me`

#### Входные данные

Нет параметров.

#### Ответ

Список: `id`, `title`, `authorName`, `thumbnailUrl`, `youtubeUrl`, `likes`,
`views`, `status`, `mediaStatuses`. `thumbnailUrl` содержит путь к превью либо
`null`; `mediaStatuses` — объект с ключами типов медиа и их статусами.

### Создание черновика

1. `POST /api/covers/draft`

#### Входные данные

JSON:

1. `title` — обязательное название, до 128 символов;
2. `description` — необязательное описание;
3. `originalTrackId` — обязательный положительный id оригинальной композиции;
4. `categoryId` — обязательный положительный id категории;
5. `youtubeUrl` — необязательная корректная ссылка на YouTube.

У одного автора может быть только один кавер с одинаковыми `title` и
`originalTrackId`.

#### Ответ

1. `201 Created` — `id`, `title`, `originalTrackId`, `status`, `createdAt`.

### Публикация

1. `POST /api/covers/{coverId}/publish`

#### Входные данные

1. `coverId` — id кавера.

Автор или администратор может опубликовать кавер только при наличии ссылки на
YouTube либо аудио/видео-источника и после обработки всех загруженных файлов.

#### Ответ

1. `200 OK` — `Кавер успешно опубликован.`

### Редактирование кавера

1. `PATCH /api/covers/{coverId}`

Доступно автору кавера или администратору, в том числе для опубликованного
кавера.

#### Входные данные

JSON с необязательными полями: `title` (непустая строка до 128 символов),
`description` (до 255 символов; пустая строка удаляет описание), `categoryId`
и `originalTrackId` (положительные id). Можно передать одно или несколько
полей. Нельзя создать второй кавер того же автора с тем же названием для того
же оригинального трека.

#### Ответ

1. `200 OK` — `coverId`, `title`, `description`, `categoryId`,
   `originalTrackId`.

### Удаление

1. `DELETE /api/covers/{coverId}`

#### Входные данные

1. `coverId` — id кавера.

Доступно автору или администратору; удаление во время обработки запрещено.

#### Ответ

1. `204 No Content`

### Оценка кавера

1. `PUT /api/covers/{coverId}/rating`
2. `DELETE /api/covers/{coverId}/rating`

Кавер должен быть опубликован. Один пользователь может оставить одну оценку:
повторный `PUT` заменяет её, а `DELETE` удаляет. Операции идемпотентны.

#### Входные данные

Для `PUT`: query-параметр `rating` — `true` для лайка или `false` для
дизлайка. Для `DELETE` дополнительных параметров нет.

#### Ответ

1. `200 OK` — JSON: `likes`, `dislikes`, `currentUserRating`; после удаления
   `currentUserRating` равно `null`.

### Комментарии к опубликованному каверу

| Метод и путь | Доступ | Ответ |
|---|---|---|
| `GET /api/covers/{coverId}/comments` | Публичный | `200`, страница комментариев |
| `POST /api/covers/{coverId}/comments` | Вошедший пользователь | `201`, созданный комментарий |
| `PATCH /api/covers/{coverId}/comments/{commentId}` | Автор комментария | `200`, обновлённый комментарий |
| `DELETE /api/covers/{coverId}/comments/{commentId}` | Автор комментария или администратор | `204`, пустой ответ |

Для создания и редактирования передайте JSON `{"text":"Отличное исполнение!"}`. Текст обязателен, до 255 символов. Сервер определяет автора по access-токену.

Каждый комментарий содержит `id`, `coverId`, `userId`, `text`, `createdAt`. Список возвращает новые комментарии первыми в поле `content`. Параметры пагинации — `page` (с нуля) и `size` (от 1 до 2048, по умолчанию 20).

При недостаточных правах сервер возвращает `403`. Если комментария под указанным кавером нет, ответ — `404`.

## Медиафайлы кавера

`mediaType`: `VIDEO`, `AUDIO` или `IMAGE`. Операции изменения и запуска
обработки доступны автору кавера или администратору.

### Загрузка всех файлов

1. `POST /api/covers/media/{coverId}/all`

#### Входные данные

Multipart-форма: `video`, `audio`, `image` — необязательные файлы; `coverId`
— id кавера.

#### Ответ

1. `201 Created` — `Все файлы загрузились без ошибок.`

### Загрузка одного файла

1. `POST /api/covers/media/{coverId}/{mediaType}`

#### Входные данные

1. `coverId` — id кавера;
2. `mediaType` — тип медиа;
3. `file` — обязательный multipart-файл.

#### Ответ

1. `201 Created` — `Файл успешно загружен.`

### Запуск обработки

1. `POST /api/covers/media/{coverId}/{mediaType}/process`

#### Входные данные

1. `coverId` — id кавера;
2. `mediaType` — `VIDEO`, `AUDIO` или `IMAGE`.

Видео и аудио преобразуются в HLS, изображение — в WebP-превью.

#### Ответ

1. `202 Accepted` — `Задача обработки принята`.

### Получение превью

1. `GET /api/covers/media/{coverId}/thumbnail`

Доступен без токена для опубликованного кавера; иначе — автору или
администратору.

#### Входные данные

1. `coverId` — id кавера.

#### Ответ

Поток WebP-изображения (`image/webp`).

### Скачивание исходного файла

1. `GET /api/covers/media/{coverId}/{mediaType}/download`

#### Входные данные

1. `coverId` — id кавера;
2. `mediaType` — тип медиа.

#### Ответ

Поток файла с `Content-Disposition: attachment`. Неопубликованные каверы
доступны только автору или администратору.

### Статус обработки

1. `GET /api/covers/media/{coverId}/{mediaType}/status`

#### Входные данные

1. `coverId` — id кавера;
2. `mediaType` — тип медиа.

#### Ответ

JSON `{ "status": "..." }`, где значение: `DRAFT`, `UPLOADED`, `QUEUED`,
`PROCESSING`, `PROCESSING_FAILED` или `PROCESSING_COMPLETED`.

### Установка YouTube-ссылки

1. `PUT /api/covers/media/{coverId}/youtube`

#### Входные данные

1. `coverId` — id кавера;
2. `youtubeUrl` — обязательный query-параметр.

#### Ответ

1. `200 OK` — `Ссылка на ютуб успешно обновлена`.

### Удаление YouTube-ссылки

1. `DELETE /api/covers/media/{coverId}/youtube`

#### Входные данные

1. `coverId` — id кавера.

#### Ответ

1. `204 No Content`

### Удаление файла

1. `DELETE /api/covers/media/{coverId}/{mediaType}`

#### Входные данные

1. `coverId` — id кавера;
2. `mediaType` — тип медиа.

#### Ответ

1. `204 No Content`

### HLS-поток

1. `GET /api/covers/media/{coverId}/hls/{mediaType}/{objectPath}`

Доступен без токена для опубликованного кавера; иначе — автору или
администратору.

#### Входные данные

1. `coverId` — id кавера;
2. `mediaType` — `VIDEO` или `AUDIO`;
3. `objectPath` — путь к HLS-плейлисту `.m3u8` или сегменту `.ts`.

#### Ответ

Поток `application/vnd.apple.mpegurl` для плейлиста или `video/mp2t` для
сегмента.

## Оригинальные композиции и MusicBrainz

Эндпоинты доступны без токена.

### Поиск композиций

1. `GET /api/tracks/search`

#### Входные данные

1. `query` — обязательная строка поиска по названию, исполнителю или обоим значениям;
2. `page` — номер страницы, по умолчанию `0`;
3. `size` — размер страницы, по умолчанию `5`.

#### Ответ

`content`, `page`, `size`, `totalElements`, `totalPages`; элемент `content`:
`title`, `recordingId` (MBID выбранной записи) и `artists` — список исполнителей в порядке MusicBrainz. Каждый артист содержит `musicBrainzId` (UUID) и `name`.

### Получение или создание композиции

1. `POST /api/tracks/info`

#### Входные данные

Передайте результат поиска целиком, например:

```json
{"title":"Дуэт","recordingId":"00000000-0000-0000-0000-000000000003","artists":[{"musicBrainzId":"00000000-0000-0000-0000-000000000001","name":"Первый артист"},{"musicBrainzId":"00000000-0000-0000-0000-000000000002","name":"Второй артист"}]}
```

Обязательны название, непустой список артистов, UUID и имя каждого артиста. Название и имена — до 255 символов.
Версии Live и Remaster объединяются по нормализованному названию и полному составу исполнителей независимо от порядка.
Ответ сохраняет порядок первого сохранения.

Если передан `recordingId` и у трека ещё нет описания, сервер запрашивает аннотацию выбранной записи и сверяет название и состав исполнителей. Непустую аннотацию он сохраняет в `description`. Если аннотация отсутствует или MusicBrainz временно недоступен, трек сохраняется с `description: null`. Запросы без `recordingId` также поддерживаются.

#### Ответ

`id`, `title`, `artists`, `description`, `status`; каждый элемент `artists` содержит `musicBrainzId` и `name`,
`status` — `EMPTY` или `INUSE`.

### Получение композиции

1. `GET /api/tracks/{trackId}`

#### Входные данные

1. `trackId` — id композиции в локальной базе.

#### Ответ

`id`, `title`, `artists`, `description`, `status`.

# Сущности

## Пользователь

`id`, `name`, `email`, `description`, `photoObjectKey`, `password`, `role`,
`createdAt`. `photoObjectKey` и `description` могут быть `null`; роль —
`ROLE_USER` или `ROLE_ADMIN`.

## Категория

`id`, `categoryTitle`.

## Оригинальный артист

`id`, уникальный `musicBrainzId`, `name`.

## Оригинальная композиция

`id`, `title`, `normalizedTitle`, `description`, `status`, `originalArtists`. Миграция V8 переносит известного исполнителя старого трека на первую позицию, сохраняя id трека и ссылки каверов. Статус:
`EMPTY` или `INUSE`.

## Кавер

`id`, `title`, `description`, `thumbnailObjectKey`, `videoHlsMasterObjectKey`,
`audioHlsMasterObjectKey`, `youtubeUrl`, `views`, `likes`, `dislikes`,
`popularity`, `status`, `createdAt`, `creator`, `category`, `originalTrack`.
Ключи обработки и `youtubeUrl` могут быть `null`.

## Медиафайл

`id`, `mediaType`, `mediaStatus`, `objectKey`, `originalFileName`, `mimeType`,
`fileSize`, `cover`. Для одного кавера допускается один файл каждого типа.

## Исполнитель кавера

`id`, `name`, `cover`, `user`.

## Оценка кавера

`id`, `rating`, `cover`, `user`. Один пользователь может оставить одну оценку
одному каверу.

## Комментарий к каверу

`id`, `text`, `createdAt`, `user`, `cover`.

## Refresh-сессия

`id`, `user`, `tokenHash`, `expiresAt`, `createdAt`, `revoked`.
