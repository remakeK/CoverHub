import { useRef, useState } from 'react'
import { Link, Navigate } from 'react-router'
import UploadCoverLink from '../components/covers/UploadCoverLink'
import { CloseRoundIcon, CoverNoteIcon, PencilIcon, TrashIcon } from '../components/covers/CoverIcons'
import EditCoverDialog from '../components/covers/EditCoverDialog'
import ConfirmDialog from '../components/ui/ConfirmDialog'
import { useAuth } from '../context/authSession'
import { apiUrl } from '../services/api'
import { deleteCover } from '../services/coverService'
import { coverStatusLabels, mediaState, mediaStatusLabels, processing, useMyCovers } from '../utils/useMyCovers'
import { youtubeThumbnail } from '../utils/youtube'

const progressMark = { ready: '100%', processing: '…', uploaded: '…', failed: '!', empty: '0%' }

function MediaProgress({ label, statuses, youtube = false }) {
  const state = mediaState(statuses)
  const showProgress = !youtube || statuses.some(Boolean)
  const description = statuses.filter(Boolean).map((status) => mediaStatusLabels[status] ?? status).join(', ')
    || 'Файл не загружен'
  return (
    <div className="draft-progress">
      <span className="draft-mobile-label" aria-hidden="true">{label}</span>
      {showProgress ? <span className="draft-indicator" data-media-state={state} role="img"
        aria-label={label + ': ' + description} title={description}>{progressMark[state]}</span>
        : <span className="draft-progress-empty" role="img" aria-label={label + ': ' + description}>—</span>}
    </div>
  )
}

export default function MyCoversPage() {
  const { token, user } = useAuth()
  const { covers, error, reload } = useMyCovers(token)
  const [menuId, setMenuId] = useState(null)
  const menuTrigger = useRef(null)
  const [confirming, setConfirming] = useState(null)
  const [editing, setEditing] = useState(null)
  const [deleting, setDeleting] = useState(null)
  const [deleteError, setDeleteError] = useState('')
  if (!token) return <Navigate to="/login" replace state={{ returnTo: '/my-covers' }} />

  const deleteLabel = confirming?.status === 'PUBLISHED' ? 'Удалить кавер' : 'Удалить черновик'

  async function remove(cover) {
    setConfirming(null)
    setDeleting(cover.id)
    setDeleteError('')
    try {
      await deleteCover(token, cover.id)
      await reload()
    } catch (error) {
      setDeleteError(error.message)
    } finally {
      setDeleting(null)
    }
  }

  return (
    <main className="profile-page my-covers-page">
      <section aria-labelledby="my-covers-title">
        <div className="demo-heading">
          <h1 id="my-covers-title">Мои каверы</h1>
          <UploadCoverLink />
        </div>
        {error && <p role="alert">{error} <button type="button" className="button" onClick={reload}>Повторить</button></p>}
        {deleteError && <p className="field-error" role="alert">{deleteError}</p>}
        {!covers && !error && <p role="status">Загружаем каверы…</p>}
        {covers?.length === 0 && <p className="form-hint">Пока нет каверов.</p>}
        {Boolean(covers?.length) && <div className="draft-list">
          <div className="draft-row draft-heading" aria-hidden="true">
            <span>Кавер</span><span>Статус</span><span>Файл</span><span>Обложка</span>
          </div>
          {covers.map((cover) => {
            const { AUDIO, VIDEO, IMAGE } = cover.mediaStatuses
            const active = [AUDIO, VIDEO, IMAGE].some(processing)
            const published = cover.status === 'PUBLISHED'
            const menuOpen = menuId === cover.id
            const youtubePreview = youtubeThumbnail(cover.youtubeUrl)
            const thumbnail = cover.thumbnailUrl && published ? apiUrl(cover.thumbnailUrl) : youtubePreview
            return <div className="draft-row" key={cover.id} onKeyDown={(event) => {
                if (event.key === 'Escape' && menuOpen) {
                  setMenuId(null)
                  menuTrigger.current?.focus()
                }
              }}>
              <div className="draft-cover">
                <span className="draft-thumbnail draft-placeholder">
                  <CoverNoteIcon />
                  {thumbnail && <img key={thumbnail} src={thumbnail} alt="" loading="lazy"
                    onError={(event) => { event.currentTarget.hidden = true }} />}
                </span>
                <strong>{cover.title}</strong>
              </div>
              <span className="upload-status" data-status={cover.status}>{coverStatusLabels[cover.status] ?? cover.status}</span>
              <MediaProgress label="Файл" statuses={[AUDIO, VIDEO]} youtube={Boolean(cover.youtubeUrl)} />
              <MediaProgress label="Обложка" statuses={[IMAGE]} youtube={Boolean(cover.youtubeUrl)} />
              <div className="draft-actions" onBlur={(event) => {
                if (!event.currentTarget.contains(event.relatedTarget)) setMenuId(null)
              }}>
                {published ? <Link className="button draft-open" to={'/covers/' + cover.id} state={{ authorId: user?.id }}>Открыть</Link>
                  : <Link className="button primary draft-continue" to={'/upload/files?id=' + cover.id}>Продолжить</Link>}
                <button type="button" className="button draft-more" aria-label={'Действия: ' + cover.title}
                  aria-expanded={menuOpen} disabled={active || deleting !== null}
                  onClick={(event) => {
                    menuTrigger.current = event.currentTarget
                    setMenuId(menuOpen ? null : cover.id)
                  }}>
                  <svg width="18" height="6" viewBox="0 0 18 6" fill="currentColor" aria-hidden="true">
                    <circle cx="3" cy="3" r="1.5" /><circle cx="9" cy="3" r="1.5" /><circle cx="15" cy="3" r="1.5" />
                  </svg>
                </button>
                {menuOpen && <div className="draft-menu">
                  {published && <button className="draft-edit-action" type="button" onClick={() => {
                    setMenuId(null)
                    setEditing(cover)
                  }}><PencilIcon />Редактировать</button>}
                  <button type="button" onClick={() => { setMenuId(null); setConfirming(cover) }}>
                    <CloseRoundIcon />{published ? 'Удалить кавер' : 'Удалить черновик'}
                  </button>
                </div>}
              </div>
            </div>
          })}
        </div>}
      </section>
      {editing && <EditCoverDialog cover={editing} token={token} onClose={() => setEditing(null)} returnFocus={menuTrigger} />}
      {confirming && <ConfirmDialog title={deleteLabel + '?'} confirmLabel={deleteLabel}
        variant="draft" titleIcon={<TrashIcon />} confirmIcon={<CloseRoundIcon />} returnFocus={menuTrigger}
        onCancel={() => setConfirming(null)} onConfirm={() => remove(confirming)}>
        <strong>{confirming.title}</strong>
        <p>Данные кавера и загруженные файлы будут удалены.</p>
      </ConfirmDialog>}
    </main>
  )
}
