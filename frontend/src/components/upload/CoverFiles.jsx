import { useState } from 'react'
import { Link, Navigate, useNavigate } from 'react-router'
import { processMedia, publishCover, removeMedia, saveYoutube, uploadMedia } from '../../services/coverService'
import { coverStatusLabels, mediaStatusLabels, processing, useMyCovers } from '../../utils/useMyCovers'

const formats = {
  mp3: ['AUDIO', 'audio/mpeg'],
  wav: ['AUDIO', 'audio/wav', 'audio/x-wav'],
  mp4: ['VIDEO', 'video/mp4'],
  jpg: ['IMAGE', 'image/jpeg'],
  png: ['IMAGE', 'image/png'],
}
const fileLimitMB = Number(import.meta.env.VITE_MAX_COVER_FILE_MB) || 670
const youtubePattern = /^https?:\/\/(?:(?:www\.|m\.)?youtube\.com\/(?:watch\?v=|shorts\/|embed\/)|youtu\.be\/)[a-zA-Z0-9_-]{11}(?:[?&#][^\s]*)?$/

function UploadZone({ image, statuses, busy, upload, retry }) {
  const [error, setError] = useState('')
  const extensions = image ? ['jpg', 'png'] : ['mp3', 'wav', 'mp4']
  const zoneTypes = image ? ['IMAGE'] : ['AUDIO', 'VIDEO']
  const activeTypes = zoneTypes.filter((type) => statuses[type])
  const locked = Boolean(busy) || activeTypes.some((type) => processing(statuses[type]))
  const label = image ? 'Обложка кавера' : 'Файл кавера'

  function choose(file) {
    if (!file || locked) return
    const ext = file.name.split('.').at(-1).toLowerCase()
    if (!file.name.includes('.') || !extensions.includes(ext) || !formats[ext].slice(1).includes(file.type)) {
      setError('Формат файла не поддерживается.')
    } else if (!file.size || file.size > fileLimitMB * 1024 * 1024) {
      setError(file.size ? 'Файл превышает лимит ' + fileLimitMB + ' МБ.' : 'Файл пустой.')
    } else {
      setError('')
      upload(file, formats[ext][0], activeTypes)
    }
  }

  return (
    <div className="upload-zone" onDragOver={(event) => event.preventDefault()}
      onDrop={(event) => { event.preventDefault(); choose(event.dataTransfer.files[0]) }}>
      <div className="upload-icon" aria-hidden="true">
        <svg viewBox="0 0 24 24" width="22" height="22" fill="none" stroke="currentColor" strokeWidth="1.6" strokeLinecap="round" strokeLinejoin="round">
          {image ? <><rect x="3" y="4" width="18" height="16" rx="3" /><path d="m3 16 6-6 4 4 3-3 5 5" /></>
            : <><path d="M6 3h8l4 4v14H6zM14 3v5h4" /><path d="m10 12 5 3-5 3z" /></>}
        </svg>
      </div>
      <h2>{label}</h2>
      <p className="form-hint">{image ? 'JPG или PNG. Обложка необязательна.' : 'Аудио MP3 или WAV, видео MP4.'} До {fileLimitMB} МБ.</p>
      {activeTypes.map((type) => <p key={type} role="status">
        {type === 'AUDIO' ? 'Аудио · ' : type === 'VIDEO' ? 'Видео · ' : ''}{mediaStatusLabels[statuses[type]] ?? statuses[type]}
      </p>)}
      {error && <p className="cover-select-error" role="alert">{error}</p>}
      <label className="button upload-file-picker" aria-disabled={locked}>
        <span>{activeTypes.length ? 'Заменить файл' : 'Выбрать файл'}</span>
        <input type="file" accept={extensions.map((ext) => '.' + ext).join(',')} aria-label={label}
          disabled={locked} onChange={(event) => {
            choose(event.target.files[0])
            event.target.value = ''
          }} />
      </label>
      {activeTypes.filter((type) => ['UPLOADED', 'PROCESSING_FAILED'].includes(statuses[type])).map((type) =>
        <button key={type} type="button" className="button" disabled={locked} onClick={() => retry(type)}>Запустить обработку</button>)}
    </div>
  )
}

export default function CoverFiles({ id, token }) {
  const navigate = useNavigate()
  const { covers, error: loadError, reload } = useMyCovers(token)
  const cover = covers?.find((item) => String(item.id) === id)
  const [source, setSource] = useState('file')
  const [youtube, setYoutube] = useState('')
  const [savedYoutube, setSavedYoutube] = useState('')
  const [busy, setBusy] = useState('')
  const [error, setError] = useState('')
  const linkMode = source === 'link'

  if (!cover) {
    if (covers) return <Navigate to="/my-covers" replace />
    return <>
      <h1 id="upload-title">Загрузка кавера</h1>
      {loadError ? <p role="alert">{loadError} <button className="button" type="button" onClick={reload}>Повторить</button></p>
        : <p role="status">Загружаем черновик…</p>}
    </>
  }

  if (cover.status === 'PUBLISHED') return <Navigate to={'/covers/' + id + '/published'} replace state={{ cover }} />

  const statuses = cover.mediaStatuses
  const validYoutube = youtubePattern.test(youtube.trim())
  const pendingMedia = Object.values(statuses).some((status) => status !== 'PROCESSING_COMPLETED')
  const hasSource = Boolean(savedYoutube || statuses.AUDIO || statuses.VIDEO || cover.status !== 'DRAFT')
  const unsavedLink = linkMode && youtube.trim() && youtube.trim() !== savedYoutube

  async function action(message, operation) {
    if (busy) return
    setBusy(message)
    setError('')
    try {
      await operation()
    } catch (error) {
      const storageError = error.errors?.some(({ code }) => code === 'STORAGE_UPLOAD_FAILED')
      setError(storageError ? 'Хранилище не приняло файл. Попробуйте загрузить его ещё раз.' : error.message)
    } finally {
      await reload()
      setBusy('')
    }
  }

  function upload(file, type, existing) {
    if (existing.length && !window.confirm('Заменить ранее загруженный файл?')) return
    action('Загружаем файл…', async () => {
      for (const previous of existing) await removeMedia(token, id, previous)
      await uploadMedia(token, id, type, file)
      await processMedia(token, id, type)
    })
  }

  function setLink() {
    if (!validYoutube) return
    action('Сохраняем ссылку…', async () => {
      await saveYoutube(token, id, youtube.trim())
      setSavedYoutube(youtube.trim())
    })
  }

  function removeLink() {
    action('Удаляем ссылку…', async () => {
      await removeMedia(token, id, 'youtube')
      setYoutube('')
      setSavedYoutube('')
    })
  }

  return <>
    <h1 id="upload-title">{linkMode ? 'Загрузка ссылки' : 'Загрузка файлов'}</h1>
    <div className="upload-subtitle upload-file-subtitle">
      <span>{cover.title}</span><span className="upload-status">{coverStatusLabels[cover.status] ?? cover.status}</span>
    </div>
    <div className="upload-source" role="group" aria-label="Источник кавера">
      <button type="button" aria-pressed={!linkMode} onClick={() => setSource('file')} disabled={Boolean(busy)}>Файл</button>
      <button type="button" aria-pressed={linkMode} onClick={() => setSource('link')} disabled={Boolean(busy)}>По ссылке</button>
    </div>
    <div hidden={linkMode} className="upload-drop-grid">
      <UploadZone statuses={statuses} busy={busy} upload={upload}
        retry={(type) => action('Запускаем обработку…', () => processMedia(token, id, type))} />
      <UploadZone image statuses={statuses} busy={busy} upload={upload}
        retry={(type) => action('Запускаем обработку…', () => processMedia(token, id, type))} />
    </div>
    {linkMode && <div className="upload-link-panel">
      <h2>Ссылка на кавер</h2>
      <label>Ссылка на YouTube
        <input type="url" value={youtube} onChange={(event) => setYoutube(event.target.value)}
          disabled={Boolean(busy)} placeholder="https://www.youtube.com/watch?v=…" />
      </label>
      {youtube.trim() && !validYoutube && <p className="cover-select-error" role="alert">Введите корректную ссылку на YouTube.</p>}
      <div className="upload-actions">
        <button type="button" className="button" onClick={setLink}
          disabled={Boolean(busy) || !validYoutube || !unsavedLink}>Сохранить ссылку</button>
        {savedYoutube && <button type="button" className="button" onClick={removeLink} disabled={Boolean(busy)}>Удалить ссылку</button>}
      </div>
      {savedYoutube && !unsavedLink && <p role="status">Ссылка сохранена.</p>}
    </div>}
    {busy && <p className="upload-notice" role="status">{busy}</p>}
    {pendingMedia && <p className="upload-notice">Публикация станет доступна после обработки загруженных файлов.</p>}
    {(error || loadError) && <p className="field-error" role="alert">{error || loadError}</p>}
    <div className="upload-actions upload-footer">
      <div className="upload-actions">
        <button className="button upload-back" type="button" disabled>Назад</button>
        {busy ? <button className="button" type="button" disabled>Выйти</button> : <Link className="button" to="/my-covers">Выйти</Link>}
      </div>
      <button className="button primary upload-publish" type="button"
        disabled={Boolean(busy || pendingMedia || !hasSource || unsavedLink)} onClick={() =>
          action('Публикуем кавер…', async () => {
            await publishCover(token, id)
            navigate('/my-covers', { replace: true })
          })}>Опубликовать</button>
    </div>
  </>
}
