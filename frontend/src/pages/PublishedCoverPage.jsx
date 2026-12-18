import { useRef, useState } from 'react'
import { Link, useLocation, useNavigate } from 'react-router'
import { CoverDownloadIcon, DislikeIcon, HeartIcon, HeadphonesIcon } from '../components/covers/CoverIcons'
import CoverPlayer from '../components/covers/CoverPlayer'
import YoutubeCoverPlayer from '../components/covers/YoutubeCoverPlayer'
import { useAuth } from '../context/authSession'
import { categoryLabels } from '../data/coverCategories'
import { apiUrl } from '../services/api'
import { addView, downloadMedia } from '../services/coverService'
import { formatNumber } from '../utils/formatNumber'
import { useApiResource } from '../utils/useApiResource'
import { useCoverRating } from '../utils/useCoverRating'
import { youtubeVideoId } from '../utils/youtube'

const viewLabel = new Intl.PluralRules('ru-RU')
const viewForms = { one: 'прослушивание', few: 'прослушивания', many: 'прослушиваний', other: 'прослушивания' }

function RelatedCovers({ coverId, trackId, originalTrack }) {
  const query = trackId ? '/covers?' + new URLSearchParams({ originalTrackId: trackId, size: 5 }) : null
  const { data, error, retry } = useApiResource(query)
  const related = data?.content.filter(({ id }) => id !== coverId).slice(0, 4)

  return <aside className="cover-related" aria-labelledby="related-cover-title">
    <h2 id="related-cover-title">Ещё каверы на эту песню</h2>
    {!trackId && <p>Пока не удалось определить оригинальную песню.</p>}
    {trackId && !data && !error && <p role="status">Загружаем каверы…</p>}
    {error && <><p role="alert">Не удалось загрузить список каверов.</p>
      <button type="button" className="button" onClick={retry}>Повторить</button></>}
    {data && !related.length && <p>Он тут такой один, цени это.</p>}
    {Boolean(related?.length) && <ul>
      {related.map((cover) => <li key={cover.id}>
        <Link to={'/covers/' + cover.id} state={{ originalTrack, originalTrackId: trackId }}>
          <span className="related-cover-art">
            {cover.thumbnailUrl && <img src={apiUrl(cover.thumbnailUrl)} alt="" loading="lazy" />}
          </span>
          <span>
            <strong>{cover.title}</strong>
            <span className="related-cover-author">{cover.authorName}</span>
            <span className="related-cover-counts">
              <HeartIcon />{formatNumber(cover.likes)} <HeadphonesIcon />{formatNumber(cover.views)}
            </span>
          </span>
        </Link>
      </li>)}
    </ul>}
  </aside>
}

export default function PublishedCoverPage({ cover, originalTrack, originalTrackId, authorId }) {
  const { pathname, search, state } = useLocation()
  const navigate = useNavigate()
  const { token } = useAuth()
  const rating = useCoverRating(cover)
  const [downloading, setDownloading] = useState(false)
  const [views, setViews] = useState(cover.views)
  const [error, setError] = useState('')
  const viewed = useRef(false)

  const coverId = cover.id
  const media = ['VIDEO', 'AUDIO'].filter((type) => cover.mediaStatuses?.[type] === 'PROCESSING_COMPLETED')
  const origin = '/api/covers/media/' + coverId
  const ytId = youtubeVideoId(cover.youtubeUrl)
  const matchingTrack = originalTrack?.title === cover.originalTrackTitle
    && originalTrack?.artist?.name === cover.originalArtistName
  const trackId = cover.originalTrackId ?? originalTrackId ?? (matchingTrack ? originalTrack?.id : null)
  const creatorId = cover.authorId ?? cover.creatorId ?? authorId
  const original = [cover.originalTrackTitle, cover.originalArtistName].filter(Boolean).join(' — ')
  const category = categoryLabels[cover.category] ?? cover.category
  const poster = cover.thumbnailUrl ? apiUrl(cover.thumbnailUrl) : undefined
  const loginState = { returnTo: pathname + search, returnState: state }
  const login = <Link to="/login" state={loginState}>Войти</Link>
  const format = [media.includes('AUDIO') && 'Аудио', (ytId || media.includes('VIDEO')) && 'Видео']
    .filter(Boolean).join(' / ')

  function vote(next) {
    if (!token) navigate('/login', { state: loginState })
    else rating.toggleRating(next)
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
    if (!token) {
      navigate('/login', { state: loginState })
      return
    }
    setDownloading(true)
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
      setError(error instanceof TypeError ? 'Сервер прервал передачу файла. Скачивание не завершилось.' : error.message)
    } finally {
      setDownloading(false)
    }
  }

  return (
    <main className="published-cover">
      <div className="cover-main">
        <div className="cover-playback">
          {ytId && <YoutubeCoverPlayer videoId={ytId} title={cover.title} onPlay={view} />}
          {media.map((type) => <CoverPlayer key={type} type={type}
            url={apiUrl(origin + '/hls/' + type + '/master.m3u8')} poster={poster} onPlay={view} />)}
          {!media.length && !ytId && <p>Данные для воспроизведения пока недоступны.</p>}
        </div>

        <h1>{cover.title}</h1>
        <p className="cover-meta">{format && <>{format} · </>}
          {formatNumber(views)} {viewForms[viewLabel.select(views ?? 0)]}</p>
        <div className="cover-actions">
          {media.map((type) => <button key={type} className="button primary" type="button" disabled={downloading}
            onClick={() => download(type)}><CoverDownloadIcon />
            {media.length > 1 ? (type === 'VIDEO' ? 'Скачать видео' : 'Скачать аудио') : 'Скачать'}
          </button>)}
          <button type="button" className="button cover-rating" disabled={rating.pending} onClick={() => vote(true)}
            aria-label={'Лайк, всего ' + rating.likes} aria-pressed={rating.currentRating === true}>
            <HeartIcon />{formatNumber(rating.likes)}
          </button>
          <button type="button" className="button cover-rating" disabled={rating.pending} onClick={() => vote(false)}
            aria-label={'Дизлайк, всего ' + rating.dislikes} aria-pressed={rating.currentRating === false}>
            <DislikeIcon />{formatNumber(rating.dislikes)}
          </button>
        </div>
        {!token && <p className="cover-login-hint">
          {media.length ? 'Скачивание и оценки доступны после входа.' : 'Оценки доступны после входа.'} {login}
        </p>}
        {(error || rating.error) && <p className="field-error" role="alert">{error || rating.error}</p>}

        {(cover.authorName || category || original || cover.description) && <section className="cover-info" aria-label="Информация о кавере">
          <dl>
            {cover.authorName && <><dt>Автор</dt><dd>{creatorId ? <Link to={'/users/' + creatorId}>{cover.authorName}</Link> : cover.authorName}</dd></>}
            {category && <><dt>Исполнение</dt><dd>{category}</dd></>}
            {original && <><dt>Оригинал</dt><dd>{trackId ? <Link to={'/tracks/' + trackId}>{original}</Link> : original}</dd></>}
          </dl>
          {cover.description && <p className="published-description">{cover.description}</p>}
        </section>}
        <section className="cover-comments" aria-labelledby="cover-comments-title">
          <h2 id="cover-comments-title">Комментарии</h2>
          <p>Комментарии пока недоступны.</p>
        </section>
      </div>
      <RelatedCovers coverId={coverId} trackId={trackId} originalTrack={originalTrack} />
    </main>
  )
}
