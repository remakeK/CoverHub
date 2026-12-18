import { useState } from 'react'
import { useParams } from 'react-router'
import CatalogSort from '../components/catalog/CatalogSort'
import CoverResults from '../components/covers/CoverResults'
import UploadCoverLink from '../components/covers/UploadCoverLink'
import { useApiResource } from '../utils/useApiResource'
import NotFoundPage from './NotFoundPage'

function OriginalSong({ track }) {
  const [sort, setSort] = useState('popular')
  const query = new URLSearchParams({ originalTrackId: track.id, sortType: sort.toUpperCase(), size: 8 }).toString()

  return (
    <main className="original-song">
      <div className="original-song-heading">
        <h1>{track.title}</h1>
        <p>{track.artist.name}</p>
        <UploadCoverLink trackId={track.id} label="Загрузить свой кавер" />
      </div>
      <section aria-labelledby="track-covers">
        <div className="demo-heading">
          <h2 id="track-covers">Каверы на эту песню</h2>
          <CatalogSort value={sort} onChange={setSort} />
        </div>
        <CoverResults key={query} query={query} originalTrack={track} />
      </section>
    </main>
  )
}

export default function OriginalSongPage() {
  const { trackId } = useParams()
  const validId = /^[1-9][0-9]*$/.test(trackId)
  const { data, error, retry } = useApiResource(validId ? '/tracks/' + trackId : null)
  if (!validId || error?.status === 404) return <NotFoundPage />
  if (data) return <OriginalSong key={data.id} track={data} />

  return <main className="original-song">
    {error ? <p role="alert">{error.message} <button className="button" type="button" onClick={retry}>Повторить</button></p>
      : <p role="status">Загружаем оригинал…</p>}
  </main>
}
