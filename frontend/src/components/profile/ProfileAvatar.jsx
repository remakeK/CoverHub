import { initialsFromName } from '../../utils/accountName'

export default function ProfileAvatar({ photo, name = '', className = '' }) {
  return (
    <span className={'profile-avatar ' + className} aria-hidden="true">
      {photo ? <img src={photo} alt="" /> : initialsFromName(name) || (
        <svg width="50%" height="50%" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.5">
          <circle cx="12" cy="8" r="3" /><path d="M5 20v-1a7 7 0 0 1 14 0v1" />
        </svg>
      )}
    </span>
  )
}
