import { get, post } from './api'

export async function searchOriginalTracks(query, page, signal) {
  const params = new URLSearchParams({
    query: query.trim().replace(/\s+[—–-]\s+/g, ' '),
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

export const saveOriginalTrack = (track) => post('/tracks/info', {
  title: track.title,
  artistName: track.artist,
  artistMusicBrainzId: track.artistId,
})
