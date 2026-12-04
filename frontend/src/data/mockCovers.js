import { categoryLabels } from './coverCategories'

const entries = [
  ['Звезда по имени Солнце', 'Лукьянов Иван', 'Аудио', categoryLabels.GUITAR, 1280, 21300],
  ['Кукушка', 'Данил Колбасенко', 'Видео', categoryLabels.VOCAL, 946, 15780],
  ['Группа крови', 'Анна Лебедева', 'Аудио', categoryLabels.PIANO, 812, 12450],
  ['Перемен', 'Ольга Миронова', 'Видео', categoryLabels.DRUMS, 631, 9870],
  ['Выхода нет', 'Павел Соколов', 'Видео', categoryLabels.GUITAR, 517, 8920],
  ['Дождь', 'Соломон Бонжуров', 'Аудио', categoryLabels.VOCAL, 384, 6410],
  ['Муравейник', 'Шашлык Шампуров', 'Аудио', categoryLabels.OTHER, 192, 3205],
  ['Лови момент', 'Александр Ментов', 'Аудио', categoryLabels.GUITAR, 146, 2640],
  ['Пачка сигарет', 'Анна Лебедева', 'Аудио', categoryLabels.VOCAL, 120, 2200],
  ['Поворот', 'Павел Соколов', 'Видео', categoryLabels.GUITAR, 98, 1700],
  ['Моё сердце', 'Ольга Миронова', 'Аудио', categoryLabels.DRUMS, 48, 961],
  ['Знаешь ли ты', 'Лукьянов Иван', 'Видео', categoryLabels.OTHER, 30, 600],
]

export const mockCovers = entries.map(([title, artist, format, performance, likes, views], index) => ({
  id: index + 1,
  title,
  artist,
  format,
  performance,
  likes,
  views,
  rating: index > 9 ? -1 : 1,
  daysOld: index * 4 + 1,
}))
