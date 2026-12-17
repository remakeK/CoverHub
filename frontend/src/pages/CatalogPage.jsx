import { useEffect, useState } from 'react'
import { Link } from 'react-router'
import CatalogFilters from '../components/catalog/CatalogFilters'
import CatalogSort from '../components/catalog/CatalogSort'
import CoverCard from '../components/covers/CoverCard'
import OriginalTrackSearch from '../components/catalog/OriginalTrackSearch'
import { useAuth } from '../context/authSession'
import { categoryLabels } from '../data/coverCategories'
import { get } from '../services/api'
import { listCovers } from '../services/coverService'
import { initialFilters } from '../utils/catalogFilters'

const mediaTypes = { 'Аудио': 'AUDIO', 'Видео': 'VIDEO' }
const periods = { 7: 'WEEK', 30: 'MONTH', 365: 'YEAR' }
const ratings = { any: 'ALL', positive: 'POSITIVE', negative: 'NEGATIVE' }

function CoverResults({ token, params }) {
  const [result, setResult] = useState(null)
  const [pending, setPending] = useState(false)
  const [error, setError] = useState('')
  const [attempt, setAttempt] = useState(0)

  useEffect(() => {
    const controller = new AbortController()
    const { signal } = controller
    listCovers(token, params, 0, signal)
      .then((next) => { if (!signal.aborted) setResult(next) })
      .catch((error) => { if (!signal.aborted) setError(error.message) })
    return () => controller.abort()
  }, [token, params, attempt])

  async function more() {
    setPending(true)
    setError('')
    try {
      const next = await listCovers(token, params, result.page + 1)
      setResult({ ...next, content: [...result.content, ...next.content] })
    } catch (error) {
      setError(error.message)
    } finally {
      setPending(false)
    }
  }

  return <>
    {!result && !error && <p className="catalog-count" role="status">Загружаем каверы…</p>}
    {error && <p role="alert">{error} {!result && <button type="button" className="button" onClick={() => {
      setError('')
      setAttempt((value) => value + 1)
    }}>Повторить</button>}</p>}
    {result && <>
      <p className="catalog-count" role="status">Найдено {result.totalElements}</p>
      {result.content.length ? <div className="cover-grid">
        {result.content.map((cover) => <CoverCard key={cover.id} cover={cover} server />)}
      </div> : <p>Ничего не найдено.</p>}
      {result.page + 1 < result.totalPages && <div className="show-more">
        <button className="button" type="button" onClick={more} disabled={pending}>Показать ещё</button>
      </div>}
    </>}
  </>
}

export default function CatalogPage() {
  const { token } = useAuth()
  const [draft, setDraft] = useState(initialFilters)
  const [filters, setFilters] = useState(initialFilters)
  const [query, setQuery] = useState('')
  const [search, setSearch] = useState('')
  const [sort, setSort] = useState('popular')
  const [categories, setCategories] = useState(null)
  const [categoryError, setCategoryError] = useState('')
  const [categoryAttempt, setCategoryAttempt] = useState(0)

  useEffect(() => {
    if (!token) return
    const controller = new AbortController()
    const { signal } = controller
    get('/categories', signal)
      .then((items) => { if (!signal.aborted) setCategories(items) })
      .catch((error) => { if (!signal.aborted) setCategoryError(error.message) })
    return () => controller.abort()
  }, [token, categoryAttempt])

  const params = new URLSearchParams({ sortType: sort.toUpperCase(), size: 8 })
  if (search) params.set('query', search)
  if (filters.days) params.set('coverPeriod', periods[filters.days])
  if (filters.rating !== 'any') params.set('ratingFilterRequest', ratings[filters.rating])
  filters.formats.forEach((format) => params.append('mediaTypes', mediaTypes[format]))
  categories?.forEach(({ categoryId, categoryTitle }) => {
    if (filters.performances.includes(categoryLabels[categoryTitle])) params.append('categoryIds', categoryId)
  })

  function reset() {
    setDraft(initialFilters)
    setFilters(initialFilters)
    setQuery('')
    setSearch('')
    setSort('popular')
  }

  return (
    <main className="catalog">
      <aside>
        <CatalogFilters value={draft} onChange={setDraft} onApply={() => setFilters(draft)} onReset={reset}
          coversDisabled={!token} categoriesReady={Boolean(categories)} />
        {categoryError && <p role="alert">{categoryError} <button className="button" type="button" onClick={() => {
          setCategoryError('')
          setCategoryAttempt((value) => value + 1)
        }}>Повторить</button></p>}
      </aside>
      <section className="catalog-results" aria-labelledby="catalog-title">
        <h1 id="catalog-title">Каталог</h1>
        {draft.kind === 'songs' ? <OriginalTrackSearch /> : token ? <>
          <form className="catalog-toolbar" role="search" onSubmit={(event) => {
            event.preventDefault()
            setSearch(query.trim())
          }}>
            <div className="search-box">
              <input type="search" aria-label="Поиск по каверам" placeholder="Поиск по каталогу"
                value={query} onChange={(event) => {
                  setQuery(event.target.value)
                  if (!event.target.value.trim()) setSearch('')
                }} />
              <button className="search-submit" type="submit" aria-label="Найти">
                <svg width="21" height="21" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.6" aria-hidden="true">
                  <circle cx="10" cy="10" r="6" /><path d="m14.5 14.5 5 5" />
                </svg>
              </button>
            </div>
            <CatalogSort value={sort} onChange={setSort} />
          </form>
          <CoverResults key={params.toString()} params={params.toString()} token={token} />
        </> : <p><Link to="/login" state={{ returnTo: '/catalog' }}>Войдите</Link>, чтобы посмотреть каталог каверов.</p>}
      </section>
    </main>
  )
}
