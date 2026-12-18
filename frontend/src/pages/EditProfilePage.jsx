import { useState } from 'react'
import { Link, Navigate, useNavigate } from 'react-router'
import ProfileAvatar from '../components/profile/ProfileAvatar'
import { useAuth } from '../context/authSession'
import { formErrors } from '../services/api'
import { updateProfile, uploadAvatar } from '../services/userService'

export default function EditProfilePage() {
  const { user, token, reloadProfile } = useAuth()
  const navigate = useNavigate()
  const [photo, setPhoto] = useState(null)
  const [pending, setPending] = useState(false)
  const [errors, setErrors] = useState({})

  if (!user) return <Navigate to="/login" replace state={{ returnTo: '/profile/edit' }} />

  function choosePhoto(event) {
    const file = event.target.files[0]
    event.target.value = ''
    if (!file) return
    setPhoto(null)
    if (file.size === 0 || file.size > 50 * 1024 * 1024) {
      setErrors({ photo: 'Выберите непустой файл размером до 50 МБ.' })
    } else if (!/\.(jpg|png)$/i.test(file.name) || !['image/jpeg', 'image/png'].includes(file.type)) {
      setErrors({ photo: 'Выберите файл с расширением .jpg или .png.' })
    } else {
      setErrors({})
      setPhoto(file)
    }
  }

  async function submit(event) {
    event.preventDefault()
    if (pending) return
    const fields = new FormData(event.currentTarget)
    const name = fields.get('name').trim()
    const description = fields.get('description').trim()
    if (!name) return setErrors({ name: 'Введите имя.' })
    const changed = name !== user.profile.name || description !== (user.profile.bio ?? '')
    setPending(true)
    setErrors({})
    let savedText = false
    let savedPhoto = false
    try {
      if (changed) {
        await updateProfile(token, { name, description })
        savedText = true
      }
      if (photo) {
        await uploadAvatar(token, photo)
        savedPhoto = true
        setPhoto(null)
      }
      if (savedText || savedPhoto) {
        const updated = await reloadProfile(savedPhoto)
        if (savedText && (updated.name !== name || (updated.description ?? '') !== description)) {
          setErrors({ server: 'Сервер не сохранил имя или описание. Проверьте профиль и повторите сохранение.' })
          return
        }
      }
      navigate('/profile')
    } catch (error) {
      if (savedText && !savedPhoto && photo) {
        await reloadProfile(false).catch(() => {})
        setErrors({ photo: 'Не удалось сохранить фото. ' + error.message })
      } else {
        setErrors(formErrors(error, ['name', 'description']))
      }
    } finally {
      setPending(false)
    }
  }

  return (
    <main className="profile-edit-main">
      <section className="profile-edit-card" aria-labelledby="edit-profile-title">
        <h1 id="edit-profile-title">Редактирование профиля</h1>
        <form className="profile-edit-form" onSubmit={submit}>
          <label className="profile-photo-picker">
            <span className="profile-avatar-picker">
              <ProfileAvatar className="profile-avatar-preview" name={user.name} photo={user.profile.photo} />
              {!user.profile.photo && <svg className="profile-avatar-add" width="20" height="20" viewBox="0 0 20 20" aria-hidden="true">
                <circle cx="10" cy="10" r="9.5" fill="currentColor" />
                <path d="M10 5v10m-5-5h10" fill="none" stroke="var(--input)" strokeWidth="2" strokeLinecap="round" />
              </svg>}
            </span>
            <span><strong>Изменить фото</strong><small>{photo?.name || 'JPG или PNG, до 50 МБ'}</small></span>
            <input type="file" accept=".jpg,.png" aria-label="Изменить фото" onChange={choosePhoto} disabled={pending} />
          </label>
          {errors.photo && <p className="field-error" role="alert">{errors.photo}</p>}
          <label>Имя пользователя
            <input name="name" autoComplete="nickname" defaultValue={user.name} maxLength={64} required disabled={pending} />
          </label>
          {errors.name && <p className="field-error" role="alert">{errors.name}</p>}
          <label>О себе<textarea name="description" maxLength={1024} defaultValue={user.profile.bio ?? ''} disabled={pending} /></label>
          {errors.description && <p className="field-error" role="alert">{errors.description}</p>}
          {errors.server && <p className="field-error" role="alert">{errors.server}</p>}
          <div className="upload-actions">
            <button type="submit" className="button primary" disabled={pending || Boolean(errors.photo && !photo)}>Сохранить</button>
            <Link className="button" to="/profile">Отмена</Link>
          </div>
        </form>
      </section>
    </main>
  )
}
