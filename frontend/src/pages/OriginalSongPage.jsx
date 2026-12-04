import { Link, useParams } from 'react-router'
import CoverCard from '../components/covers/CoverCard'
import UploadCoverLink from '../components/covers/UploadCoverLink'
import { mockCovers } from '../data/mockCovers'
import { mockSongs } from '../data/mockSongs'
import NotFoundPage from './NotFoundPage'

export default function OriginalSongPage() {
  const { trackId } = useParams()
  const track = mockSongs.find(({ id }) => String(id) === trackId)
  if (!track) return <NotFoundPage />
  const covers = mockCovers.filter(({ title }) => title === track.title)

  return (
    <main className="demo-page">
      <Link to="/catalog">Вернуться в каталог</Link>
      <h1>{track.title}</h1>
      <p>{track.artist}</p>
      <UploadCoverLink trackId={track.id} />
      <section aria-labelledby="track-covers">
        <h2 id="track-covers">Каверы на песню</h2>
        {covers.length > 0 ? (
          <div className="cover-grid">{covers.map((cover) => <CoverCard key={cover.id} cover={cover} />)}</div>
        ) : <p>В демонстрационном каталоге пока нет каверов на эту песню.</p>}
      </section>
    </main>
  )
}
