import { useRef, useState } from 'react'
import { Link, useLocation, useParams } from 'react-router'
import { useAuth } from '../context/authSession'
import { apiUrl } from '../services/api'
import { addView, downloadMedia, rateCover } from '../services/coverService'

export default function PublishedCoverPage() {
  const { coverId } = useParams()
  const { state, pathname } = useLocation()
  const { token } = useAuth()
  const cover = String(state?.cover?.id) === coverId ? state.cover : null
  const [rating, setRating] = useState(null)
  const [pending, setPending] = useState(false)
  const [views, setViews] = useState(null)
  const [error, setError] = useState('')
  const viewed = useRef(false)

  if (!cover) return <main className="demo-page">
    <Link to="/catalog">Вернуться в каталог</Link>
    <p>Откройте кавер из каталога или профиля. Загрузка деталей по прямой ссылке пока недоступна.</p>
  </main>

  const media = ['VIDEO', 'AUDIO'].filter((type) => cover.mediaStatuses[type] === 'PROCESSING_COMPLETED')
  const origin = '/api/covers/media/' + coverId
  const login = <Link to="/login" state={{ returnTo: pathname, returnState: state }}>Войдите</Link>

  async function vote(next) {
    setPending(true)
    setError('')
    try {
      setRating(await rateCover(token, coverId, rating?.currentUserRating === next ? null : next))
    } catch (error) {
      setError(error.message)
    } finally {
      setPending(false)
    }
  }

  async function view() {
    if (!token || viewed.current) return
    viewed.current = true
    try {
      setViews(await addView(token, coverId))
    } catch {
      viewed.current = false
    }
  }

  async function download(type) {
    setPending(true)
    setError('')
    try {
      const blob = await downloadMedia(token, coverId, type)
      const url = URL.createObjectURL(blob)
      const link = document.createElement('a')
      link.href = url
      link.download = 'cover-' + coverId + '-' + type.toLowerCase()
      link.click()
      setTimeout(() => URL.revokeObjectURL(url), 60000)
    } catch (error) {
      setError(error.message)
    } finally {
      setPending(false)
    }
  }

  return (
    <main className="demo-page published-cover">
      <Link to="/catalog">Вернуться в каталог</Link>
      <h1>{cover.title}</h1>
      {media.map((type) => {
        const Player = type === 'VIDEO' ? 'video' : 'audio'
        return <div key={type}>
          <Player controls onPlay={view} preload="none">
            <source src={apiUrl(origin + '/hls/' + type + '/master.m3u8')} type="application/vnd.apple.mpegurl" />
          </Player>
          {token && <button className="button" type="button" disabled={pending} onClick={() => download(type)}>
            {type === 'VIDEO' ? 'Скачать видео' : 'Скачать аудио'}
          </button>}
        </div>
      })}
      {!media.length && <p>Данные для воспроизведения пока недоступны.</p>}
      {media.length > 0 && !token && <p>{login}, чтобы скачать файл.</p>}
      {views !== null && <p>{views} прослушиваний</p>}
      {token ? <div className="cover-stats">
        <button type="button" className="button" disabled={pending} onClick={() => vote(true)}
          aria-pressed={rating?.currentUserRating === true}>Лайк{rating ? ' · ' + rating.likes : ''}</button>
        <button type="button" className="button" disabled={pending} onClick={() => vote(false)}
          aria-pressed={rating?.currentUserRating === false}>Дизлайк{rating ? ' · ' + rating.dislikes : ''}</button>
      </div> : <p>{login}, чтобы оценить кавер.</p>}
      {error && <p className="field-error" role="alert">{error}</p>}
    </main>
  )
}
