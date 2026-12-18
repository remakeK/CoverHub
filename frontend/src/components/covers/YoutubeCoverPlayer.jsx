import { useEffect, useEffectEvent, useRef } from 'react'

let apiReady

function loadPlayerApi() {
  if (window.YT?.Player) return Promise.resolve(window.YT)

  apiReady ??= new Promise((resolve, reject) => {
    const script = document.createElement('script')
    const onReady = () => resolve(window.YT)
    window.onYouTubeIframeAPIReady = onReady
    script.src = 'https://www.youtube.com/iframe_api'
    script.addEventListener('error', () => {
      if (window.onYouTubeIframeAPIReady === onReady) delete window.onYouTubeIframeAPIReady
      script.remove()
      apiReady = null
      reject(new Error('YouTube IFrame API unavailable'))
    }, { once: true })
    document.head.append(script)
  })

  return apiReady
}

export default function YoutubeCoverPlayer({ videoId, title, onPlay }) {
  const host = useRef(null)
  const reportPlay = useEffectEvent(() => onPlay())

  useEffect(() => {
    const element = host.current
    const params = new URLSearchParams({ enablejsapi: '1', origin: window.location.origin })
    const iframe = document.createElement('iframe')
    iframe.className = 'cover-youtube-player'
    iframe.title = 'YouTube: ' + title
    iframe.referrerPolicy = 'strict-origin-when-cross-origin'
    iframe.allowFullscreen = true
    iframe.src = 'https://www.youtube-nocookie.com/embed/' + videoId + '?' + params
    element.append(iframe)

    let active = true
    let player
    loadPlayerApi().then((YT) => {
      if (!active) return
      player = new YT.Player(iframe, {
        events: {
          onStateChange(event) {
            if (active && event.data === YT.PlayerState.PLAYING) reportPlay()
          },
        },
      })
    }).catch(() => {
      // The embedded video can play even if the API script fails to load.
    })

    return () => {
      active = false
      player?.destroy()
      iframe.remove()
    }
  }, [videoId, title])

  return <div ref={host} />
}
