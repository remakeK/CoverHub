import { get, request } from './api'

export async function searchOriginalTracks(query, page, signal) {
  const params = new URLSearchParams({
    query: query.trim().replace(/\s+[—–-]\s+/, ' - '),
    page,
    size: 9,
  })
  const result = await get('/tracks/search?' + params, signal)
  return {
    ...result,
    content: result.content.map(({ title, artist }) => ({
      key: JSON.stringify([title, artist.musicBrainzId]),
      title,
      artist: artist.name,
      artistId: artist.musicBrainzId,
    })),
  }
}

export const saveOriginalTrack = (track, signal) => request('/tracks/info', {
  method: 'POST',
  signal,
  payload: {
    title: track.title,
    artistName: track.artist,
    artistMusicBrainzId: track.artistId,
  },
})
