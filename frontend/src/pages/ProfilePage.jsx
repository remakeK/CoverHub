import { Link, Navigate } from 'react-router'
import ProfileAvatar from '../components/profile/ProfileAvatar'
import { useAuth } from '../context/authSession'

export default function ProfilePage() {
  const { user } = useAuth()
  if (!user) return <Navigate to="/login" replace />
  const { name, bio, photo } = user.profile

  return (
    <main className="profile-page">
      <section className="profile-summary" aria-labelledby="profile-title">
        <ProfileAvatar className="profile-avatar-large" name={name} photo={photo} />
        <div className="profile-info">
          <h1 id="profile-title">{name || 'Мой профиль'}</h1>
          {bio && <p>{bio}</p>}
        </div>
        <Link className="button profile-edit-link" to="/profile/edit">
          <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.8" aria-hidden="true">
            <path d="m4 16 11-11 4 4L8 20H4Z M13 7l4 4" />
          </svg>
          Редактировать профиль
        </Link>
      </section>
      <section className="profile-covers" aria-labelledby="profile-covers">
        <h2 id="profile-covers">{name ? 'Каверы ' + name : 'Мои каверы'}</h2>
        <p>Пока нет опубликованных каверов.</p>
      </section>
    </main>
  )
}
