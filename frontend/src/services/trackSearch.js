import { get } from './api'

async function findTracks(title, artist, signal) {
  const params = new URLSearchParams({ title, artist, page: 0, size: 100 })
  const { content } = await get('/tracks/search?' + params, signal)
  return content
}

export async function searchOriginalTracks(query, signal) {
  const combined = query.match(/^(.+?)\s+[—–-]\s+(.+)$/)
  let tracks
  if (combined) {
    const [, artist, title] = combined
    tracks = await findTracks(title, artist, signal)
  } else {
    const byArtist = async () => {
      // Both searches reach MusicBrainz, so space out their start times.
      await new Promise((resolve) => setTimeout(resolve, 1200))
      signal.throwIfAborted()
      return findTracks('', query, signal)
    }
    const [titleMatches, artistMatches] = await Promise.allSettled([
      findTracks(query, '', signal),
      byArtist(),
    ])
    signal.throwIfAborted()
    if (titleMatches.status === 'rejected' && artistMatches.status === 'rejected') throw titleMatches.reason
    tracks = [...(titleMatches.value ?? []), ...(artistMatches.value ?? [])]
  }

  const uniqueTracks = new Map()
  for (const track of tracks) {
    const key = JSON.stringify([track.title, track.artist.musicBrainzId])
    uniqueTracks.set(key, { key, title: track.title, artist: track.artist.name, artistId: track.artist.musicBrainzId })
  }
  return [...uniqueTracks.values()]
}
