import { useState } from 'react'
import { Link, Navigate, useNavigate } from 'react-router'
import ProfileAvatar from '../components/profile/ProfileAvatar'
import { useAuth } from '../context/authSession'
import { makeProfilePhoto } from '../utils/profileStorage'

export default function EditProfilePage() {
  const { user, saveProfile } = useAuth()
  const navigate = useNavigate()
  const [name, setName] = useState(user?.profile.name ?? '')
  const [photo, setPhoto] = useState(user?.profile.photo ?? '')
  const [processingPhoto, setProcessingPhoto] = useState(false)
  const [error, setError] = useState('')

  if (!user) return <Navigate to="/login" replace />

  async function choosePhoto(event) {
    const file = event.target.files[0]
    event.target.value = ''
    if (!file) return
    setProcessingPhoto(true)
    setError('')
    try {
      setPhoto(await makeProfilePhoto(file))
    } catch {
      setError('Не удалось открыть фото. Выберите изображение JPG или PNG.')
    } finally {
      setProcessingPhoto(false)
    }
  }

  function submit(event) {
    event.preventDefault()
    const fields = new FormData(event.currentTarget)
    try {
      saveProfile({ name: name.trim(), bio: fields.get('bio').trim(), photo })
      navigate('/profile')
    } catch {
      setError('Браузер не смог сохранить профиль.')
    }
  }

  return (
    <main className="profile-edit-main">
      <section className="profile-edit-card" aria-labelledby="edit-profile-title">
        <h1 id="edit-profile-title">Редактирование профиля</h1>
        <form className="profile-edit-form" onSubmit={submit}>
          <label className="profile-photo-picker">
            <ProfileAvatar className="profile-avatar-preview" name={name} photo={photo} />
            <span><strong>Изменить фото</strong><small>JPG или PNG</small></span>
            <input type="file" accept=".jpg,.jpeg,.png,image/jpeg,image/png" aria-label="Изменить фото"
              onChange={choosePhoto} disabled={processingPhoto} />
          </label>
          <label>Имя пользователя
            <input name="name" autoComplete="nickname" value={name} onChange={(event) => setName(event.target.value)} />
          </label>
          <label>О себе<textarea name="bio" maxLength={255} defaultValue={user.profile.bio ?? ''} /></label>
          {error && <p className="cover-select-error" role="alert">{error}</p>}
          <div className="upload-actions">
            <button type="submit" className="button primary" disabled={processingPhoto}>Сохранить</button>
            <Link className="button" to="/profile">Отмена</Link>
          </div>
        </form>
      </section>
    </main>
  )
}
