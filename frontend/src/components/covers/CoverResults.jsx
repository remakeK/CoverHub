import { useEffect, useRef, useState } from 'react'
import CoverCard from './CoverCard'
import { listCovers } from '../../services/coverService'
import { formatNumber } from '../../utils/formatNumber'

const coverCountRules = new Intl.PluralRules('ru-RU')
const coverCountForms = { one: 'кавер', few: 'кавера', many: 'каверов', other: 'каверов' }

export default function CoverResults({ query, originalTrack, preview = false, canLike = false }) {
  const [result, setResult] = useState(null)
  const [pending, setPending] = useState(false)
  const [error, setError] = useState('')
  const [attempt, setAttempt] = useState(0)
  const nextPage = useRef(null)

  useEffect(() => {
    const controller = new AbortController()
    const { signal } = controller
    listCovers(query, 0, signal)
      .then((next) => { if (!signal.aborted) setResult(next) })
      .catch((error) => { if (!signal.aborted) setError(error.message) })
    return () => {
      controller.abort()
      nextPage.current?.abort()
    }
  }, [query, attempt])

  async function more() {
    if (nextPage.current) return
    const controller = new AbortController()
    nextPage.current = controller
    const { signal } = controller
    setPending(true)
    setError('')
    try {
      const next = await listCovers(query, result.page + 1, signal)
      if (!signal.aborted) setResult({ ...next, content: [...result.content, ...next.content] })
    } catch (error) {
      if (!signal.aborted) setError(error.message)
    } finally {
      if (nextPage.current === controller) nextPage.current = null
      if (!signal.aborted) setPending(false)
    }
  }

  return <>
    {!result && !error && <p className="catalog-count" role="status">Загружаем каверы…</p>}
    {error && <p role="alert">{error} {!result && <button type="button" className="button" onClick={() => {
      setError('')
      setAttempt((value) => value + 1)
    }}>Повторить</button>}</p>}
    {result && <>
      {!preview && <p className="catalog-count" role="status">
        Найдено {formatNumber(result.totalElements)}{originalTrack && ' ' + coverCountForms[coverCountRules.select(result.totalElements)]}
      </p>}
      {result.content.length ? <div className="cover-grid">
        {result.content.map((cover) => <CoverCard key={cover.id} cover={cover} originalTrack={originalTrack}
          canLike={canLike} />)}
      </div> : <p>Каверы не найдены.</p>}
      {!preview && result.page + 1 < result.totalPages && <div className="show-more">
        <button className="button" type="button" onClick={more} disabled={pending}>Показать ещё</button>
      </div>}
    </>}
  </>
}
