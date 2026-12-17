import { useRef, useState } from 'react'
import { useOriginalSearch } from '../../utils/useOriginalSearch'

const labelOf = (track) => track ? track.title + ' · ' + track.artist : ''

export default function OriginalSongPicker({ selected, suggestedTrack, onSelect, invalid }) {
  const [query, setQuery] = useState(labelOf(selected ?? suggestedTrack))
  const { results, pending, error, clear, search, hasMore, loadMore } = useOriginalSearch()
  const input = useRef(null)

  function change(event) {
    clear()
    setQuery(event.target.value)
    onSelect(null)
  }

  return (
    <div className="cover-select-field upload-wide">
      <label htmlFor="original-song">Оригинальная песня</label>
      <div className="search-box">
        <input id="original-song" ref={input} type="search" value={query} onChange={change}
          aria-invalid={invalid} aria-describedby="original-song-hint" placeholder="Название песни или исполнитель"
          onKeyDown={(event) => {
            if (event.key === 'Enter' && !selected) {
              event.preventDefault()
              if (!pending) search(query)
            }
          }} />
        <button type="button" className="search-submit" aria-label="Найти оригинальную песню"
          onClick={() => search(query)} disabled={pending || !query.trim()}>
          <svg width="21" height="21" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.6" aria-hidden="true">
            <circle cx="10" cy="10" r="6" /><path d="m14.5 14.5 5 5" />
          </svg>
        </button>
      </div>
      <small id="original-song-hint" className="form-hint">Введите название песни или имя исполнителя.</small>
      {pending && <p className="form-hint" role="status">Ищем треки…</p>}
      {error && <p className="cover-select-error" role="alert">{error}</p>}
      {results?.content.length === 0 && <p className="form-hint" role="status">Ничего не найдено.</p>}
      {Boolean(results?.content.length) && <ul className="upload-track-results" aria-label="Найденные песни">
        {results.content.map((track) => (
          <li key={track.key}>
            <button type="button" onClick={() => {
              onSelect(track)
              setQuery(labelOf(track))
              clear()
              input.current?.focus()
            }}>{labelOf(track)}</button>
          </li>
        ))}
        {hasMore && <li><button type="button" onClick={loadMore} disabled={pending}>Показать ещё</button></li>}
      </ul>}
      {invalid && !pending && <p className="cover-select-error" role="alert">Выберите оригинальную песню из результатов поиска.</p>}
    </div>
  )
}
