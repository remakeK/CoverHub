import { useEffect, useRef, useState } from 'react'
import { searchOriginalTracks } from '../../services/trackSearch'
import CatalogSort from './CatalogSort'
import OriginalTrackList from './OriginalTrackList'

const pageSize = 9

export default function OriginalTrackSearch() {
  const [results, setResults] = useState(null)
  const [limit, setLimit] = useState(pageSize)
  const [pending, setPending] = useState(false)
  const [error, setError] = useState('')
  const activeRequest = useRef(null)

  useEffect(() => () => activeRequest.current?.abort(), [])

  async function submit(event) {
    event.preventDefault()
    const query = new FormData(event.currentTarget).get('query').trim()
    if (!query || pending) return

    const request = new AbortController()
    activeRequest.current = request
    const { signal } = request
    setPending(true)
    setResults(null)
    setLimit(pageSize)
    setError('')

    try {
      const tracks = await searchOriginalTracks(query, signal)
      if (!signal.aborted) setResults(tracks)
    } catch (error) {
      if (!signal.aborted) setError(error.message)
    } finally {
      if (!signal.aborted) setPending(false)
    }
  }

  function clearSearch(event) {
    if (event.target.value.trim()) return
    activeRequest.current?.abort()
    setResults(null)
    setError('')
    setPending(false)
  }

  return (
    <>
      {results && (
        <p className="catalog-count" aria-live="polite">
          {results.length ? 'Найдено ' + results.length : 'Ничего не найдено'}
        </p>
      )}
      <form className="catalog-toolbar" role="search" onSubmit={submit}>
        <div className="search-box">
          <input type="search" name="query" aria-label="Название песни или исполнитель"
            title="Для поиска по обоим полям: исполнитель — название песни"
            placeholder="Поиск по каталогу" onChange={clearSearch} />
          <button type="submit" className="search-submit" aria-label="Найти" disabled={pending}>
            <svg width="21" height="21" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.6" aria-hidden="true">
              <circle cx="10" cy="10" r="6" /><path d="m14.5 14.5 5 5" />
            </svg>
          </button>
        </div>
        <CatalogSort disabled />
      </form>
      {pending && <p className="catalog-count" role="status">Ищем треки…</p>}
      {error && <p role="alert">{error}</p>}
      {Boolean(results?.length) && <OriginalTrackList tracks={results.slice(0, limit)} />}
      {results && limit < results.length && (
        <div className="show-more">
          <button type="button" className="button" onClick={() => setLimit(limit + pageSize)}>Показать ещё</button>
        </div>
      )}
    </>
  )
}
