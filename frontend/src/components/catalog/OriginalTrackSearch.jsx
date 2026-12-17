import { useOriginalSearch } from '../../utils/useOriginalSearch'
import CatalogSort from './CatalogSort'
import OriginalTrackList from './OriginalTrackList'

export default function OriginalTrackSearch() {
  const { results, pending, error, clear, search, hasMore, loadMore } = useOriginalSearch()

  function submit(event) {
    event.preventDefault()
    if (!pending) search(new FormData(event.currentTarget).get('query'))
  }

  return (
    <>
      {results && <p className="catalog-count" role="status">
        {results.totalElements ? 'Найдено ' + results.totalElements : 'Ничего не найдено'}
      </p>}
      <form className="catalog-toolbar" role="search" onSubmit={submit}>
        <div className="search-box">
          <input type="search" name="query" aria-label="Название песни или исполнитель"
            placeholder="Поиск по каталогу" onChange={clear} />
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
      {Boolean(results?.content.length) && <OriginalTrackList tracks={results.content} />}
      {hasMore && <div className="show-more">
        <button type="button" className="button" onClick={loadMore} disabled={pending}>Показать ещё</button>
      </div>}
    </>
  )
}
