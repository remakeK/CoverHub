import { Link, useParams } from 'react-router'
import { mockCovers } from '../data/mockCovers'
import { mockSongs } from '../data/mockSongs'
import { formatNumber } from '../utils/formatNumber'
import NotFoundPage from './NotFoundPage'

export default function CoverPage() {
  const { coverId } = useParams()
  const cover = mockCovers.find(({ id }) => String(id) === coverId)
  if (!cover) return <NotFoundPage />
  const original = mockSongs.find(({ title }) => title === cover.title)

  return (
    <main className="demo-page">
      <Link to="/catalog">Вернуться в каталог</Link>
      <h1>{cover.title}</h1>
      <p>{cover.artist}</p>
      <p>{cover.format} · {cover.performance}</p>
      <p>{formatNumber(cover.views)} прослушиваний · {formatNumber(cover.likes)} оценок</p>
      {original && <p>Оригинал <Link to={'/tracks/' + original.id}>{original.title} · {original.artist}</Link></p>}
      <p>Демонстрационный кавер. Файл для воспроизведения и скачивания пока недоступен.</p>
    </main>
  )
}
