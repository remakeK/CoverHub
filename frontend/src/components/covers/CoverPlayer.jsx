import { useEffect, useId, useRef, useState } from 'react'
import { FullscreenIcon, PlaybackIcon, QualityIcon, VolumeIcon } from './CoverIcons'

function formatTime(seconds) {
  const count = Math.floor(seconds)
  const hours = Math.floor(count / 3600)
  const minutes = Math.floor((count % 3600) / 60)
  const remainder = String(count % 60).padStart(2, '0')
  return hours ? hours + ':' + String(minutes).padStart(2, '0') + ':' + remainder : minutes + ':' + remainder
}

export default function CoverPlayer({ url, type, poster, onPlay }) {
  const media = useRef(null)
  const frame = useRef(null)
  const hlsPlayer = useRef(null)
  const qualityTrigger = useRef(null)
  const qualityId = useId()
  const [error, setError] = useState('')
  const [playing, setPlaying] = useState(false)
  const [position, setPosition] = useState(0)
  const [duration, setDuration] = useState(0)
  const [volume, setVolume] = useState(1)
  const [muted, setMuted] = useState(false)
  const [levels, setLevels] = useState([])
  const [quality, setQuality] = useState(-1)
  const [qualityOpen, setQualityOpen] = useState(false)
  const video = type === 'VIDEO'
  const Player = video ? 'video' : 'audio'
  const playbackLabel = playing ? 'Пауза' : 'Воспроизвести'

  useEffect(() => {
    const element = media.current
    let active = true
    let hls

    const nativeHls = element.canPlayType('application/vnd.apple.mpegurl')
    if (!video && nativeHls) {
      element.src = url
    } else {
      import('hls.js').then(({ default: Hls }) => {
        if (!active) return
        if (!Hls.isSupported()) {
          if (nativeHls) element.src = url
          else setError('Этот браузер не поддерживает воспроизведение HLS.')
          return
        }

        hls = new Hls()
        hlsPlayer.current = hls
        if (video) {
          hls.on(Hls.Events.MANIFEST_PARSED, (_event, { levels }) => {
            const found = levels.map(({ height, bitrate }, index) => ({ index, height, bitrate }))
              .filter(({ height }) => height > 0)
              .sort((a, b) => b.height - a.height || b.bitrate - a.bitrate)
            setLevels(found.filter(({ height }, index) => index === 0 || found[index - 1].height !== height))
          })
        }
        hls.on(Hls.Events.ERROR, (_event, details) => {
          if (details.fatal) setError('Не удалось загрузить поток. Обновите страницу или скачайте файл.')
        })
        hls.loadSource(url)
        hls.attachMedia(element)
      }).catch(() => {
        if (!active) return
        if (nativeHls) element.src = url
        else setError('Не удалось загрузить плеер.')
      })
    }

    return () => {
      active = false
      hls?.destroy()
      hlsPlayer.current = null
      element.removeAttribute('src')
    }
  }, [url, video])

  function togglePlayback() {
    const element = media.current
    if (element.paused) {
      element.play().catch(() => setError('Не удалось воспроизвести файл.'))
    } else {
      element.pause()
    }
  }

  function updateDuration(event) {
    const value = event.currentTarget.duration
    setDuration(Number.isFinite(value) ? value : 0)
  }

  function changePosition(event) {
    const value = Number(event.target.value)
    media.current.currentTime = value
    setPosition(value)
  }

  function changeVolume(event) {
    const element = media.current
    element.volume = Number(event.target.value)
    element.muted = false
  }

  function changeQuality(level) {
    if (!hlsPlayer.current) return
    hlsPlayer.current.nextLevel = level
    setQuality(level)
    setQualityOpen(false)
    qualityTrigger.current?.focus()
  }

  async function toggleFullscreen() {
    try {
      if (document.fullscreenElement) await document.exitFullscreen()
      else await frame.current.requestFullscreen()
    } catch {
      setError('Не удалось открыть плеер на весь экран.')
    }
  }

  return <>
    <div className="cover-player" ref={frame} data-format={video ? 'video' : 'audio'}>
      {!video && poster && <img className="cover-player-art" src={poster} alt="" />}
      <Player ref={media} preload="metadata" playsInline={video} poster={video ? poster : undefined}
        onPlay={() => { setPlaying(true); setError(''); onPlay?.() }}
        onPause={() => setPlaying(false)} onEnded={() => setPlaying(false)}
        onLoadedMetadata={updateDuration} onDurationChange={updateDuration}
        onTimeUpdate={(event) => setPosition(event.currentTarget.currentTime)}
        onVolumeChange={(event) => {
          setVolume(event.currentTarget.volume)
          setMuted(event.currentTarget.muted)
        }}
        onError={() => setError('Не удалось воспроизвести файл.')} />
      {!playing && <button className="cover-player-start" type="button" onClick={togglePlayback} aria-label="Воспроизвести">
        <PlaybackIcon />
      </button>}
      <div className="cover-player-controls">
        <button type="button" onClick={togglePlayback} aria-label={playbackLabel}><PlaybackIcon playing={playing} /></button>
        <span className="cover-player-time">{formatTime(position)}</span>
        <input className="cover-player-seek" type="range" min="0" max={duration || 1} step="0.1"
          value={Math.min(position, duration)} onChange={changePosition} disabled={!duration}
          aria-label="Позиция воспроизведения" aria-valuetext={formatTime(position)} />
        <span className="cover-player-time">{formatTime(duration)}</span>
        <button type="button" onClick={() => { media.current.muted = !muted }}
          aria-label={muted ? 'Включить звук' : 'Выключить звук'}><VolumeIcon muted={muted || volume === 0} /></button>
        <input className="cover-player-volume" type="range" min="0" max="1" step="0.05"
          value={muted ? 0 : volume} onChange={changeVolume} aria-label="Громкость" />
        {levels.length > 1 && <div className="cover-player-quality" onBlur={(event) => {
          if (!event.currentTarget.contains(event.relatedTarget)) setQualityOpen(false)
        }} onKeyDown={(event) => {
          if (event.key === 'Escape' && qualityOpen) {
            event.stopPropagation()
            setQualityOpen(false)
            qualityTrigger.current?.focus()
          }
        }}>
          <button type="button" ref={qualityTrigger} aria-label="Качество видео" aria-expanded={qualityOpen}
            aria-controls={qualityId} onClick={() => setQualityOpen(!qualityOpen)}><QualityIcon /></button>
          <div className="cover-quality-options" id={qualityId} hidden={!qualityOpen}>
            <button type="button" aria-pressed={quality === -1} onClick={() => changeQuality(-1)}>Авто</button>
            {levels.map(({ index, height }) => <button key={index} type="button" aria-pressed={quality === index}
              onClick={() => changeQuality(index)}>{height}p</button>)}
          </div>
        </div>}
        {video && document.fullscreenEnabled && <button type="button" onClick={toggleFullscreen}
          aria-label="Переключить полноэкранный режим"><FullscreenIcon /></button>}
      </div>
    </div>
    {error && <p className="field-error" role="alert">{error}</p>}
  </>
}
