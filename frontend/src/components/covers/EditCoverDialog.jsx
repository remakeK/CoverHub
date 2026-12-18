import { useId, useState } from 'react'
import { categoryLabels } from '../../data/coverCategories'
import { updateCoverCategory } from '../../services/coverService'
import { useApiResource } from '../../utils/useApiResource'
import ConfirmDialog from '../ui/ConfirmDialog'

export default function EditCoverDialog({ cover, token, onClose, returnFocus }) {
  const selectId = useId()
  const categories = useApiResource('/categories')
  const details = useApiResource('/covers/' + cover.id)
  const [selection, setSelection] = useState(null)
  const [busy, setBusy] = useState(false)
  const [saveError, setSaveError] = useState('')
  const loadError = categories.error || details.error
  const ready = Boolean(categories.data && details.data)
  const current = categories.data?.find(({ categoryTitle }) => categoryTitle === details.data?.category)
  const originalValue = current ? String(current.categoryId) : ''
  const value = selection ?? originalValue
  const canSave = ready && Boolean(value) && value !== originalValue

  async function save() {
    if (busy || !canSave) return
    setBusy(true)
    setSaveError('')
    try {
      await updateCoverCategory(token, cover.id, Number(value))
    } catch (error) {
      setSaveError(error.message)
      setBusy(false)
      return
    }
    onClose()
  }

  return (
    <ConfirmDialog title="Редактировать кавер" confirmLabel={busy ? 'Сохраняем…' : 'Сохранить'}
      confirmStyle="primary" confirmDisabled={!canSave} busy={busy} returnFocus={returnFocus}
      onCancel={onClose} onConfirm={save}>
      <strong>{cover.title}</strong>
      {loadError ? <>
        <p className="field-error" role="alert">{loadError.message}</p>
        <button type="button" className="button" onClick={() => {
          if (categories.error) categories.retry()
          if (details.error) details.retry()
        }}>Повторить</button>
      </> : !ready && <p role="status">Загружаем данные кавера…</p>}
      {ready && <label className="cover-edit-label" htmlFor={selectId}>
        Исполнение
        <select id={selectId} value={value} disabled={busy} onChange={(event) => setSelection(event.target.value)}>
          {!value && <option value="" disabled>Выберите исполнение</option>}
          {categories.data.map(({ categoryId, categoryTitle }) => (
            <option key={categoryId} value={String(categoryId)}>{categoryLabels[categoryTitle] ?? categoryTitle}</option>
          ))}
        </select>
      </label>}
      {saveError && <p className="field-error" role="alert">{saveError}</p>}
    </ConfirmDialog>
  )
}
