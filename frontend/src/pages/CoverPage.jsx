import { Link, useLocation, useParams } from 'react-router'
import { useApiResource } from '../utils/useApiResource'
import NotFoundPage from './NotFoundPage'
import PublishedCoverPage from './PublishedCoverPage'

export default function CoverPage() {
  const { coverId } = useParams()
  const { state } = useLocation()
  const validId = /^[1-9][0-9]*$/.test(coverId)
  const { data, error, retry } = useApiResource(validId ? '/covers/' + coverId : null)
  if (!validId || error?.status === 404) return <NotFoundPage />
  if (data) return <PublishedCoverPage key={data.id} cover={data} originalTrack={state?.originalTrack}
    originalTrackId={state?.originalTrackId} authorId={state?.authorId} />

  return <main className="demo-page">
    <Link to="/catalog">Вернуться в каталог</Link>
    {error ? <p role="alert">{error.message} <button className="button" type="button" onClick={retry}>Повторить</button></p>
      : <p role="status">Загружаем кавер…</p>}
  </main>
}
