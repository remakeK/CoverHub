import { useEffect, useRef, useState } from 'react'
import { searchOriginalTracks } from '../../services/trackSearch'

const labelOf = (track) => track ? track.title + ' · ' + track.artist : ''

export default function OriginalSongPicker({ selected, onSelect, invalid }) {
  const [query, setQuery] = useState(labelOf(selected))
  const [results, setResults] = useState(null)
  const [limit, setLimit] = useState(9)
  const [pending, setPending] = useState(false)
  const [error, setError] = useState('')
  const input = useRef(null)
  const request = useRef(null)

  useEffect(() => () => request.current?.abort(), [])

  async function search() {
    if (!query.trim() || pending) return
    const controller = new AbortController()
    request.current = controller
    setPending(true)
    setError('')
    setResults(null)
    setLimit(9)
    try {
      const tracks = await searchOriginalTracks(query.trim(), controller.signal)
      if (!controller.signal.aborted) setResults(tracks)
    } catch (error) {
      if (!controller.signal.aborted) setError(error.message)
    } finally {
      if (!controller.signal.aborted) setPending(false)
    }
  }

  function change(event) {
    request.current?.abort()
    setQuery(event.target.value)
    setResults(null)
    setError('')
    setPending(false)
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
              search()
            }
          }} />
        <button type="button" className="search-submit" aria-label="Найти оригинальную песню" onClick={search}
          disabled={pending || !query.trim()}>
          <svg width="21" height="21" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.6" aria-hidden="true">
            <circle cx="10" cy="10" r="6" /><path d="m14.5 14.5 5 5" />
          </svg>
        </button>
      </div>
      <small id="original-song-hint" className="form-hint">Можно искать по названию, исполнителю или в формате «исполнитель — песня».</small>
      {pending && <p className="form-hint" role="status">Ищем треки…</p>}
      {error && <p className="cover-select-error" role="alert">{error}</p>}
      {results?.length === 0 && <p className="form-hint" role="status">Ничего не найдено.</p>}
      {Boolean(results?.length) && <ul className="upload-track-results" aria-label="Найденные песни">
        {results.slice(0, limit).map((track) => (
          <li key={track.key}>
            <button type="button" onClick={() => {
              onSelect(track)
              setQuery(labelOf(track))
              setResults(null)
              input.current?.focus()
            }}>{labelOf(track)}</button>
          </li>
        ))}
        {limit < results.length && <li><button type="button" onClick={() => setLimit(limit + 9)}>Показать ещё</button></li>}
      </ul>}
      {invalid && !pending && <p className="cover-select-error" role="alert">Выберите оригинальную песню из результатов поиска.</p>}
    </div>
  )
}
