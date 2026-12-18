import { useEffect, useState } from 'react'
import { Link, Navigate, useLocation, useNavigate } from 'react-router'
import OriginalSongPicker from '../components/upload/OriginalSongPicker'
import CoverFiles from '../components/upload/CoverFiles'
import SelectMenu from '../components/ui/SelectMenu'
import { useAuth } from '../context/authSession'
import { categoryLabels } from '../data/coverCategories'
import { get, formErrors } from '../services/api'
import { createDraft } from '../services/coverService'
import { saveOriginalTrack } from '../services/trackSearch'
import { useApiResource } from '../utils/useApiResource'

function CoverDetails({ token, initialTrack = null }) {
  const navigate = useNavigate()
  const [categoryId, setCategoryId] = useState('')
  const [track, setTrack] = useState(initialTrack)
  const [submitted, setSubmitted] = useState(false)
  const [pending, setPending] = useState(false)
  const [errors, setErrors] = useState({})
  const [categories, setCategories] = useState([])
  const [categoryError, setCategoryError] = useState('')
  const [categoryAttempt, setCategoryAttempt] = useState(0)

  useEffect(() => {
    const controller = new AbortController()
    get('/categories', controller.signal)
      .then((items) => {
        if (!controller.signal.aborted) setCategories(items.map(({ categoryId, categoryTitle }) => ({
          value: String(categoryId),
          label: categoryLabels[categoryTitle] ?? categoryTitle,
        })))
      })
      .catch(() => {
        if (!controller.signal.aborted) setCategoryError('Не удалось загрузить список исполнений.')
      })
    return () => controller.abort()
  }, [categoryAttempt])

  async function next(event) {
    event.preventDefault()
    const { title, description } = Object.fromEntries(new FormData(event.currentTarget))
    setSubmitted(true)
    if (pending) return
    if (!title.trim()) return setErrors({ title: 'Введите название кавера.' })
    if (!categoryId || !track) return
    setPending(true)
    setErrors({})
    try {
      const originalTrackId = track.id ?? (await saveOriginalTrack(track)).id
      const draft = await createDraft(token, {
        title: title.trim(), description: description.trim(),
        originalTrackId, categoryId: Number(categoryId),
      })
      navigate('/upload/files?id=' + draft.id)
    } catch (error) {
      setErrors(formErrors(error, ['title', 'description', 'categoryId']))
    } finally {
      setPending(false)
    }
  }

  return (
    <form className="cover-details" onSubmit={next}>
      <label>Название кавера
        <input name="title" required maxLength={128} placeholder="Название кавера" />
        <small className="form-hint">До 128 символов.</small>
        {errors.title && <span className="field-error" role="alert">{errors.title}</span>}
      </label>
      <div className="cover-select-field">
        <span>Исполнение</span>
        <SelectMenu label="Исполнение" placeholder={categories.length ? 'Выберите исполнение' : 'Список исполнений'} options={categories}
          value={categoryId} onChange={setCategoryId} disabled={pending || !categories.length} invalid={submitted && !categoryId} />
        {categoryError && <>
          <span className="cover-select-error" role="alert">{categoryError}</span>
          <button type="button" className="button" onClick={() => {
            setCategoryError('')
            setCategoryAttempt((count) => count + 1)
          }}>Повторить</button>
        </>}
        {submitted && !categoryId && categories.length > 0 && <span className="cover-select-error" role="alert">Выберите исполнение.</span>}
        {errors.categoryId && <span className="field-error" role="alert">{errors.categoryId}</span>}
      </div>
      <OriginalSongPicker selected={track} onSelect={setTrack} invalid={submitted && !track} />
      <label className="upload-wide">Описание
        <textarea name="description" maxLength={255} placeholder="Расскажите о кавере" />
        <small className="form-hint">До 255 символов.</small>
        {errors.description && <span className="field-error" role="alert">{errors.description}</span>}
      </label>
      {errors.server && <p className="upload-wide field-error" role="alert">{errors.server}</p>}
      <div className="upload-actions upload-wide">
        <button className="button primary" type="submit" disabled={pending}>{pending ? 'Создаём черновик…' : 'Далее'}</button>
        <Link className="button" to="/catalog">Отмена</Link>
      </div>
    </form>
  )
}

function CoverDetailsForTrack({ token, trackId }) {
  const validId = /^[1-9][0-9]*$/.test(trackId)
  const { data, error, retry } = useApiResource(validId ? '/tracks/' + trackId : null)
  if (!trackId) return <CoverDetails token={token} />
  if (!validId || error) return <div>
    <p className="field-error" role="alert">Не удалось загрузить выбранную песню.</p>
    {error && error.status !== 404 && <button type="button" className="button" onClick={retry}>Повторить</button>}
    <Link className="button" to="/upload">Выбрать другую песню</Link>
  </div>
  if (!data) return <p role="status">Загружаем выбранную песню…</p>

  const initialTrack = { id: data.id, title: data.title, artist: data.artist.name }
  return <CoverDetails token={token} initialTrack={initialTrack} />
}

export default function UploadCoverPage({ files = false }) {
  const { token } = useAuth()
  const { pathname, search } = useLocation()
  const params = new URLSearchParams(search)
  const id = params.get('id')
  const trackId = params.get('track')

  if (!token) return <Navigate to="/login" replace state={{ returnTo: pathname + search }} />
  if (files && !id) return <Navigate to="/my-covers" replace />

  return (
    <main className="upload-main">
      <section className="upload-card" aria-labelledby="upload-title">
        <div className="upload-step">
          <span>Шаг {files ? 2 : 1} из 2</span>
          <span className="upload-step-bars" aria-hidden="true" data-second-step={files} data-animate={files}><i /><i /></span>
        </div>
        {files ? <CoverFiles key={id} id={id} token={token} /> : <>
          <h1 id="upload-title">Загрузка кавера</h1>
          <p className="upload-subtitle">Данные кавера</p>
          <CoverDetailsForTrack key={trackId} token={token} trackId={trackId} />
        </>}
      </section>
    </main>
  )
}
