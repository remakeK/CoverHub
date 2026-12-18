export function youtubeVideoId(value) {
  if (!value) return null
  try {
    const url = new URL(value)
    if (url.protocol !== 'https:' && url.protocol !== 'http:') return null

    const [, type, pathId] = url.pathname.split('/')
    const id = url.hostname === 'youtu.be' ? type
      : ['youtube.com', 'www.youtube.com', 'm.youtube.com'].includes(url.hostname)
        ? type === 'watch' ? url.searchParams.get('v') : ['shorts', 'embed'].includes(type) ? pathId : null
        : null
    return /^[a-zA-Z0-9_-]{11}$/.test(id ?? '') ? id : null
  } catch {
    return null
  }
}

export function youtubeThumbnail(value) {
  const id = youtubeVideoId(value)
  return id ? 'https://i.ytimg.com/vi/' + id + '/mqdefault.jpg' : null
}
