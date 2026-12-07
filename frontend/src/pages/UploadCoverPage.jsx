import { useEffect, useState } from 'react'
import { Link, Navigate, useLocation, useNavigate } from 'react-router'
import OriginalSongPicker from '../components/upload/OriginalSongPicker'
import SelectMenu from '../components/ui/SelectMenu'
import { useAuth } from '../context/authSession'
import { categoryLabels } from '../data/coverCategories'
import { mockSongs } from '../data/mockSongs'
import { get } from '../services/api'

const fileTypes = {
  mp3: ['audio/mpeg'],
  wav: ['audio/wav', 'audio/x-wav'],
  mp4: ['video/mp4'],
  jpg: ['image/jpeg'],
  png: ['image/png'],
}
const maxFileSize = 100 * 1024 * 1024
const youtubePattern = /^https?:\/\/(?:(?:www\.|m\.)?youtube\.com\/(?:watch\?v=|shorts\/|embed\/)|youtu\.be\/)[a-zA-Z0-9_-]{11}(?:[?&#][^\s]*)?$/

function UploadZone({ image = false }) {
  const [file, setFile] = useState(null)
  const [error, setError] = useState('')
  const extensions = image ? ['jpg', 'png'] : ['mp3', 'wav', 'mp4']
  const help = image ? 'JPG или PNG, до 100 МБ. Обложка необязательна.' : 'Аудио MP3 или WAV, видео MP4. До 100 МБ.'

  function choose(next) {
    if (!next) return
    const ext = next.name.slice(next.name.lastIndexOf('.') + 1).toLowerCase()
    if (!extensions.includes(ext) || (next.type && !fileTypes[ext].includes(next.type))) {
      setError('Формат файла не поддерживается.')
    } else if (next.size === 0 || next.size > maxFileSize) {
      setError(next.size === 0 ? 'Файл пустой.' : 'Файл превышает лимит 100 МБ.')
    } else {
      setError('')
      setFile(next)
    }
  }

  return (
    <div className="upload-zone" onDragOver={(event) => event.preventDefault()}
      onDrop={(event) => { event.preventDefault(); choose(event.dataTransfer.files[0]) }}>
      <div className="upload-icon" aria-hidden="true">
        <svg viewBox="0 0 24 24" width="22" height="22" fill="none" stroke="currentColor" strokeWidth="1.6" strokeLinecap="round" strokeLinejoin="round">
          {image
            ? <><rect x="3" y="4" width="18" height="16" rx="3" /><circle cx="9" cy="9" r="1.5" /><path d="m4 17 5-4 4 3 4-5 4 4" /></>
            : <><path d="M6 3h8l4 4v14H6zM14 3v5h4" /><path d="m10 10 5 3-5 3z" /></>}
        </svg>
      </div>
      <h2>{image ? 'Обложка кавера' : 'Файл кавера'}</h2>
      <p aria-live="polite">{file ? file.name : image ? 'Перетащите изображение или выберите файл' : 'Добавьте аудио или видео'}</p>
      <p className="form-hint">{help}</p>
      {error && <p className="cover-select-error" role="alert">{error}</p>}
      <label className="button upload-file-picker">
        <span>{file ? 'Заменить файл' : 'Выбрать файл'}</span>
        <input type="file" accept={extensions.map((ext) => '.' + ext).join(',')}
          aria-label={image ? 'Выбрать обложку кавера' : 'Выбрать файл кавера'} onChange={(event) => {
            choose(event.target.files[0])
            event.target.value = ''
          }} />
      </label>
    </div>
  )
}

function CoverDetails() {
  const navigate = useNavigate()
  const { user } = useAuth()
  const { state, search } = useLocation()
  const initial = state?.draft?.details
  const trackId = new URLSearchParams(search).get('track')
  const selectedTrack = mockSongs.find((track) => String(track.id) === trackId)
  const [categoryId, setCategoryId] = useState(initial?.categoryId ?? '')
  const [track, setTrack] = useState(initial?.track ?? selectedTrack ?? null)
  const [submitted, setSubmitted] = useState(false)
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

  function next(event) {
    event.preventDefault()
    const { title, artist, description } = Object.fromEntries(new FormData(event.currentTarget))
    setSubmitted(true)
    if (!title.trim() || !artist.trim() || !categoryId || !track) return
    const details = { title: title.trim(), artist: artist.trim(), description: description.trim(), categoryId, track }
    navigate('/upload/files', { state: { draft: { ...state?.draft, details } } })
  }

  return (
    <form className="cover-details" onSubmit={next}>
      <label>Название кавера
        <input name="title" required maxLength={128} pattern=".*\S.*" placeholder="Название кавера" defaultValue={initial?.title} />
        <small className="form-hint">До 128 символов.</small>
      </label>
      <div className="cover-select-field">
        <span>Исполнение</span>
        <SelectMenu label="Исполнение" placeholder={categories.length ? 'Выберите исполнение' : 'Список исполнений'} options={categories}
          value={categoryId} onChange={setCategoryId} disabled={!categories.length} invalid={submitted && !categoryId} />
        {categoryError && <>
          <span className="cover-select-error" role="alert">{categoryError}</span>
          <button type="button" className="button" onClick={() => {
            setCategoryError('')
            setCategoryAttempt((count) => count + 1)
          }}>Повторить</button>
        </>}
        {submitted && !categoryId && categories.length > 0 && <span className="cover-select-error" role="alert">Выберите исполнение.</span>}
      </div>
      <label className="upload-wide">Исполнитель
        <input name="artist" required pattern=".*\S.*" placeholder="Имя исполнителя"
          defaultValue={initial?.artist ?? (user?.profile.name || user?.name)} />
      </label>
      <OriginalSongPicker selected={track} onSelect={setTrack} invalid={submitted && !track} />
      <label className="upload-wide">Описание
        <textarea name="description" maxLength={255} placeholder="Расскажите о кавере" defaultValue={initial?.description} />
        <small className="form-hint">До 255 символов.</small>
      </label>
      <div className="upload-actions upload-wide">
        <button className="button primary" type="submit">Далее</button>
        <Link className="button" to="/catalog">Отмена</Link>
        <span>На следующем шаге откроется локальный черновик.</span>
      </div>
    </form>
  )
}

function CoverFiles({ draft, source, setSource }) {
  const [youtubeUrl, setYoutubeUrl] = useState(draft.youtubeUrl ?? '')
  const byLink = source === 'link'
  const invalidYoutube = Boolean(youtubeUrl.trim()) && !youtubePattern.test(youtubeUrl.trim())

  return <>
    <div className="upload-subtitle upload-file-subtitle"><span>{draft.details.title}</span><span className="upload-status">Черновик</span></div>
    <div className="upload-source" role="group" aria-label="Источник кавера">
      <button type="button" aria-pressed={!byLink} onClick={() => setSource('file')}>Файл</button>
      <button type="button" aria-pressed={byLink} onClick={() => setSource('link')}>По ссылке</button>
    </div>
    <div hidden={byLink} className="upload-drop-grid"><UploadZone /><UploadZone image /></div>
    {byLink && (
      <div className="upload-link-panel">
        <h2><span className="upload-icon" aria-hidden="true">↗</span>Ссылка на кавер</h2>
        <label>Ссылка на YouTube
          <input type="url" value={youtubeUrl} onChange={(event) => setYoutubeUrl(event.target.value)}
            aria-invalid={invalidYoutube} aria-describedby="youtube-hint" placeholder="https://www.youtube.com/watch?v=…" />
        </label>
        <p id="youtube-hint">Поддерживаются обычные, короткие и embed-ссылки YouTube, а также Shorts.</p>
        {invalidYoutube && <p className="cover-select-error" role="alert">Введите корректную ссылку на YouTube.</p>}
      </div>
    )}
    <p className="upload-notice">Файлы остаются в браузере. Публикация будет доступна после подключения серверного черновика.</p>
    <div className="upload-actions upload-footer">
      <Link className="button" to="/my-covers" state={{ draft: { ...draft, source, youtubeUrl: youtubeUrl.trim() } }}>Выйти</Link>
      <button className="button primary upload-publish" type="button" disabled>Опубликовать</button>
    </div>
  </>
}

export default function UploadCoverPage({ files = false }) {
  const { state } = useLocation()
  const draft = state?.draft
  const [source, setSource] = useState(draft?.source ?? 'file')
  if (files && !draft?.details) return <Navigate to="/upload" replace />
  return (
    <main className="upload-main">
      <section className="upload-card" aria-labelledby="upload-title">
        <div className="upload-step">
          <span>Шаг {files ? 2 : 1} из 2</span>
          <span aria-hidden="true" className="upload-step-bars" data-second-step={files} data-animate={files && Boolean(draft?.details)}>
            <i /><i />
          </span>
        </div>
        <h1 id="upload-title">{!files ? 'Загрузка кавера' : source === 'link' ? 'Загрузка ссылки' : 'Загрузка файлов'}</h1>
        {files ? <CoverFiles draft={draft} source={source} setSource={setSource} /> : <><p className="upload-subtitle">Данные кавера</p><CoverDetails /></>}
      </section>
    </main>
  )
}
