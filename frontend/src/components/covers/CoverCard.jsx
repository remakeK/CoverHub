import { useEffect, useState } from 'react'
import { Link, useLocation, useNavigate } from 'react-router'
import { useAuth } from '../../context/authSession'
import { HeadphonesIcon, HeartIcon } from './CoverIcons'
import { apiUrl, get } from '../../services/api'
import { formatNumber } from '../../utils/formatNumber'
import { youtubeThumbnail } from '../../utils/youtube'
import { useCoverRating } from '../../utils/useCoverRating'

const artworkRequests = new Map()

function loadYoutubeUrl(id) {
  if (!artworkRequests.has(id)) {
    const request = get('/covers/' + id).then(({ youtubeUrl }) => youtubeUrl)
      .finally(() => artworkRequests.delete(id))
    artworkRequests.set(id, request)
  }
  return artworkRequests.get(id)
}

export default function CoverCard({ cover, originalTrack, authorId, canLike = false }) {
  const { token } = useAuth()
  const { pathname, search, hash, state } = useLocation()
  const navigate = useNavigate()
  const { currentRating, likes, pending, error, toggleRating } = useCoverRating(cover)
  const liked = currentRating === true
  const [artwork, setArtwork] = useState(null)
  const needsYoutubeUrl = !cover.thumbnailUrl && !Object.hasOwn(cover, 'youtubeUrl')

  useEffect(() => {
    if (!needsYoutubeUrl) return
    let active = true
    loadYoutubeUrl(cover.id).then((youtubeUrl) => {
      if (active) setArtwork({ id: cover.id, youtubeUrl })
    }).catch(() => {})
    return () => { active = false }
  }, [cover.id, needsYoutubeUrl])

  const youtubeUrl = cover.youtubeUrl ?? (artwork?.id === cover.id ? artwork.youtubeUrl : null)
  const thumbnail = cover.thumbnailUrl ? apiUrl(cover.thumbnailUrl) : youtubeThumbnail(youtubeUrl)

  function toggleLike() {
    if (!token) {
      navigate('/login', { state: { returnTo: pathname + search + hash, returnState: state } })
      return
    }
    toggleRating(true)
  }

  const format = cover.format || [
    cover.mediaStatuses?.AUDIO && 'Аудио',
    (cover.mediaStatuses?.VIDEO || youtubeUrl) && 'Видео',
  ].filter(Boolean).join(' / ')
  const author = cover.authorName ?? cover.artist
  const likeCount = <>
    <HeartIcon />
    {formatNumber(likes)}
  </>

  return (
    <article className="cover-card">
      <div className="cover-art">
        {thumbnail && <img key={thumbnail} src={thumbnail} alt="" loading="lazy" onError={(event) => { event.currentTarget.hidden = true }} />}
        {format && <span>{format}</span>}
      </div>
      <h2><Link className="cover-card-link" to={'/covers/' + cover.id}
        state={originalTrack || authorId ? { originalTrack, authorId } : undefined}>{cover.title}</Link></h2>
      {author && <p>{author}</p>}
      {(likes != null || cover.views != null) && <div className="cover-stats">
        {likes != null && (canLike
          ? <button type="button" className="cover-likes" onClick={toggleLike}
            disabled={pending} aria-pressed={liked} aria-label={'Лайк, всего ' + likes}>{likeCount}</button>
          : <span className={liked ? 'cover-liked' : undefined}
            aria-label={(liked ? 'Вам нравится. ' : '') + 'Лайки: ' + likes}>{likeCount}</span>)}
        {cover.views != null && <span aria-label={'Прослушивания: ' + cover.views}>
          <HeadphonesIcon />
          {formatNumber(cover.views)}
        </span>}
      </div>}
      {error && <p className="cover-rating-error" role="alert">{error}</p>}
    </article>
  )
}
