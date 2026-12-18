export function HeartIcon() {
  return <svg width="20" height="20" viewBox="0 0 24 24" fill="currentColor" aria-hidden="true">
    <path d="M12 21 3.6 12.7A5.1 5.1 0 0 1 11 5.6l1 1 1-1a5.1 5.1 0 0 1 7.4 7.1Z" />
  </svg>
}

export function DislikeIcon() {
  return <svg width="20" height="20" viewBox="0 0 24 24" fill="currentColor" aria-hidden="true">
    <path d="M12 21 3.6 12.7a5.1 5.1 0 0 1 6.8-7.5L9 10l3 2-1.6 4.5-2.7-2.8 2.7 4.6L12 21Zm1.9-2 6.5-6.3a5.1 5.1 0 0 0-7.4-7.1l-.5.5-1.4 3.2 3.3 2.2-2.7 6.3L13.9 19Z" />
  </svg>
}

export function HeadphonesIcon() {
  return <svg width="16" height="16" viewBox="0 0 24 24" fill="currentColor" aria-hidden="true">
    <path d="M12 3a9 9 0 0 0-9 9v6a2 2 0 0 0 2 2h3v-7H5v-1a7 7 0 1 1 14 0v1h-3v7h3a2 2 0 0 0 2-2v-6a9 9 0 0 0-9-9Z" />
  </svg>
}

export function CoverDownloadIcon() {
  return <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor"
    strokeWidth="2" strokeLinecap="round" strokeLinejoin="round" aria-hidden="true">
    <path d="M12 3v11m-5-5 5 5 5-5M4 15a8 7 0 0 0 16 0" />
  </svg>
}

export function PlaybackIcon({ playing }) {
  return <svg width="20" height="20" viewBox="0 0 24 24" fill="currentColor" aria-hidden="true">
    {playing ? <path d="M6 4h4v16H6zm8 0h4v16h-4z" />
      : <path d="M7 4.7a1.2 1.2 0 0 1 1.8-1l12 7.3a1.2 1.2 0 0 1 0 2l-12 7.3a1.2 1.2 0 0 1-1.8-1z" />}
  </svg>
}

export function VolumeIcon({ muted }) {
  return <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor"
    strokeWidth="1.7" strokeLinecap="round" strokeLinejoin="round" aria-hidden="true">
    <path fill="currentColor" d="M3 9v6h4l5 4V5L7 9Z" />
    {muted ? <path d="m16 9 6 6m0-6-6 6" /> : <path d="M16 8a6 6 0 0 1 0 8m3-11a10 10 0 0 1 0 14" />}
  </svg>
}

export function QualityIcon() {
  return <svg width="20" height="20" viewBox="0 0 24 24" fill="currentColor" aria-hidden="true">
    <path fillRule="evenodd" d="M12 1.5 15.1 3l.7 2 2.1 1 1.9-.5 2.2 2.6-.9 1.9v2.2l1.2 1.7-1.6 3.1-2.1-.1-1.8 1.4-.2 2.1-3.3 1-1.5-1.4-2.2-.3-1.8 1-2.8-2-.1-2.2-1.5-1.6-2-.1L1.5 12 3 10.4l.4-2.2L2.6 6.3l2.2-2.5 2.1.4 2-1 .6-2 2.5.3ZM12 8a4 4 0 1 0 0 8 4 4 0 0 0 0-8Z" />
  </svg>
}

export function FullscreenIcon() {
  return <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor"
    strokeWidth="2" strokeLinecap="round" strokeLinejoin="round" aria-hidden="true">
    <path d="M9 4H4v5m11-5h5v5M4 15v5h5m11-5v5h-5" />
  </svg>
}

export function CoverNoteIcon() {
  return (
    <svg width="24" height="24" viewBox="0 0 24 24" fill="none" aria-hidden="true">
      <path d="M7.84998 19.8501V3.8501L22.85 0.850098V16.8501M7.84998 19.8501C7.84998 22.8501 0.849976 23.8501 0.849976 19.8501C0.849976 16.8501 7.84998 14.8501 7.84998 19.8501ZM22.85 16.8501C22.85 19.8501 15.85 20.8501 15.85 16.8501C15.85 13.8501 22.85 11.8501 22.85 16.8501Z"
        stroke="currentColor" strokeWidth="1.7" strokeLinecap="round" strokeLinejoin="round" />
    </svg>
  )
}

export function PencilIcon() {
  return (
    <svg width="16" height="16" viewBox="0 0 16 16" fill="currentColor" aria-hidden="true">
      <path d="m1.5 11.2-.6 3.3a.5.5 0 0 0 .6.6l3.3-.6 7.2-7.2-3.3-3.3-7.2 7.2Zm8.1-8.1 3.3 3.3 1.8-1.8a1.3 1.3 0 0 0 0-1.8l-1.5-1.5a1.3 1.3 0 0 0-1.8 0L9.6 3.1Z" />
    </svg>
  )
}

export function TrashIcon() {
  return (
    <svg width="16" height="16" viewBox="0 0 16 16" fill="none" aria-hidden="true">
      <path d="M0.75 3.75H14.75M4.75 3.75V0.75H10.75V3.75M1.75 3.75L2.75 14.75H12.75L13.75 3.75M5.75 6.75V11.75M9.75 6.75V11.75"
        stroke="currentColor" strokeWidth="1.5" strokeLinecap="round" strokeLinejoin="round" />
    </svg>
  )
}

export function CloseRoundIcon() {
  return (
    <svg width="24" height="24" viewBox="0 0 24 24" fill="none" aria-hidden="true">
      <path d="M12 3C16.9706 3 21 7.02944 21 12C21 16.9706 16.9706 21 12 21C7.02944 21 3 16.9706 3 12C3 7.02944 7.02944 3 12 3ZM16.707 7.29297C16.3166 6.9025 15.6835 6.90261 15.293 7.29297L12 10.5859L8.70703 7.29297C8.31649 6.90261 7.68344 6.9025 7.29297 7.29297C6.9025 7.68344 6.90261 8.31649 7.29297 8.70703L10.5859 12L7.29297 15.293C6.90244 15.6835 6.90244 16.3165 7.29297 16.707C7.68349 17.0976 8.31651 17.0976 8.70703 16.707L12 13.4141L15.293 16.707C15.6835 17.0976 16.3165 17.0976 16.707 16.707C17.0976 16.3165 17.0976 15.6835 16.707 15.293L13.4141 12L16.707 8.70703C17.0974 8.31649 17.0975 7.68344 16.707 7.29297Z"
        fill="currentColor" />
    </svg>
  )
}
