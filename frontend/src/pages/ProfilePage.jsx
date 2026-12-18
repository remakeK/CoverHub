import { useEffect, useState } from 'react'
import { Link, Navigate, useNavigate, useParams } from 'react-router'
import CoverCard from '../components/covers/CoverCard'
import { PencilIcon } from '../components/covers/CoverIcons'
import ProfileAvatar from '../components/profile/ProfileAvatar'
import ConfirmDialog from '../components/ui/ConfirmDialog'
import { useAuth } from '../context/authSession'
import { apiUrl } from '../services/api'
import { getProfile, getProfileCovers } from '../services/userService'
import { formatNumber } from '../utils/formatNumber'

const registrationDateFormat = new Intl.DateTimeFormat('ru-RU', {
  day: 'numeric', month: 'long', year: 'numeric', timeZone: 'UTC',
})

function Profile({ id, currentUser }) {
  const { signOut, sessionError } = useAuth()
  const navigate = useNavigate()
  const [confirmExit, setConfirmExit] = useState(false)
  const [exiting, setExiting] = useState(false)
  const [profile, setProfile] = useState(currentUser?.publicProfile ?? null)
  const [covers, setCovers] = useState(null)
  const [error, setError] = useState('')
  const [pending, setPending] = useState(false)
  const registrationDay = profile?.createdAt?.slice(0, 10)
  const registrationDate = registrationDay ? new Date(registrationDay) : null
  const memberSince = registrationDate && !Number.isNaN(registrationDate.getTime())
    ? registrationDateFormat.format(registrationDate) : null

  useEffect(() => {
    const controller = new AbortController()
    const { signal } = controller
    Promise.all([getProfile(id, signal), getProfileCovers(id, 0, signal)])
      .then(([nextProfile, nextCovers]) => {
        if (!signal.aborted) {
          setProfile(nextProfile)
          setCovers(nextCovers)
        }
      }).catch((error) => { if (!signal.aborted) setError(error.message) })
    return () => controller.abort()
  }, [id])

  async function exitProfile() {
    setConfirmExit(false)
    setExiting(true)
    if (await signOut()) navigate('/', { replace: true })
    else setExiting(false)
  }

  async function more() {
    setPending(true)
    setError('')
    try {
      const next = await getProfileCovers(id, covers.page + 1)
      setCovers({ ...next, content: [...covers.content, ...next.content] })
    } catch (error) {
      setError(error.message)
    } finally {
      setPending(false)
    }
  }

  return (
    <main className="profile-page">
      {error && <p role="alert">{error}</p>}
      {currentUser && sessionError && <p className="field-error" role="alert">{sessionError}</p>}
      {!profile && !error && <p role="status">Загружаем профиль…</p>}
      {profile && <>
        <section className="profile-summary" aria-labelledby="profile-title">
          <ProfileAvatar className="profile-avatar-large" name={profile.name}
            photo={currentUser ? currentUser.profile.photo : profile.avatarUrl && apiUrl(profile.avatarUrl)} />
          <div className="profile-info">
            <h1 id="profile-title">{profile.name}</h1>
            {profile.description && <p>{profile.description}</p>}
            <p>{formatNumber(profile.coverCount)} каверов · {formatNumber(profile.viewCount)} прослушиваний · {formatNumber(profile.likeCount)} лайков</p>
            {memberSince && <p>На сайте с <time dateTime={registrationDay}>{memberSince}</time></p>}
          </div>
          {currentUser && <div className="profile-actions">
            <Link className="button profile-edit-link" to="/profile/edit"><PencilIcon />Редактировать профиль</Link>
            <button className="button danger profile-exit-button" type="button" disabled={exiting} onClick={() => setConfirmExit(true)}>
              <span>{exiting ? 'Выходим…' : 'Выйти'}</span>
            </button>
          </div>}
        </section>
        <section className="profile-covers" aria-labelledby="profile-covers">
          <h2 id="profile-covers">{currentUser ? 'Мои каверы' : 'Каверы пользователя'}</h2>
          {covers && (covers.content.length ? <div className="cover-grid">
            {covers.content.map((cover) => <CoverCard key={cover.id} cover={cover} authorId={id} />)}
          </div> : <p>Пока нет опубликованных каверов.</p>)}
          {covers && covers.page + 1 < covers.totalPages &&
            <button className="button" type="button" onClick={more} disabled={pending}>Показать ещё</button>}
        </section>
      </>}
      {confirmExit && <ConfirmDialog title="Выйти из профиля?" confirmLabel="Выйти"
        onCancel={() => setConfirmExit(false)} onConfirm={exitProfile}>
        <p>Для загрузки каверов нужно будет войти снова.</p>
      </ConfirmDialog>}
    </main>
  )
}

export default function ProfilePage() {
  const { userId } = useParams()
  const { user } = useAuth()
  if (!userId && !user) return <Navigate to="/login" replace state={{ returnTo: '/profile' }} />
  const id = userId || String(user.id)
  return <Profile key={id} id={id} currentUser={String(user?.id) === id ? user : null} />
}
