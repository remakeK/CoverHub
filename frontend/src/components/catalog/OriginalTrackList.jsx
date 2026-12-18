import { useEffect, useRef, useState } from 'react'
import { useNavigate } from 'react-router'
import { saveOriginalTrack } from '../../services/trackSearch'

export default function OriginalTrackList({ tracks }) {
  const navigate = useNavigate()
  const action = useRef(null)
  const [pending, setPending] = useState(null)
  const [error, setError] = useState('')

  useEffect(() => () => action.current?.abort(), [])

  async function open(track) {
    if (action.current) return
    const controller = new AbortController()
    const { signal } = controller
    action.current = controller
    setPending(track.key)
    setError('')
    try {
      // MusicBrainz results have no CoverHub ID. Resolve it only on an explicit click.
      const original = await saveOriginalTrack(track, signal)
      if (!signal.aborted) navigate('/tracks/' + original.id)
    } catch (error) {
      if (!signal.aborted) setError(error.message)
    } finally {
      action.current = null
      if (!signal.aborted) setPending(null)
    }
  }

  return <>
    {error && <p className="field-error" role="alert">{error}</p>}
    <ul className="original-tracks" aria-label="Оригинальные треки">
      {tracks.map((track) => (
        <li key={track.key}>
          <button type="button" className="original-track-link"
            disabled={pending !== null} aria-busy={pending === track.key} onClick={() => open(track)}>
            <strong>{track.title}</strong>
            <span>{track.artist}</span>
          </button>
        </li>
      ))}
    </ul>
  </>
}
