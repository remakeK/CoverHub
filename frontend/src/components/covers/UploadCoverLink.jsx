import { Link } from 'react-router'
import { CoverDownloadIcon } from './CoverIcons'

export default function UploadCoverLink({ trackId, to, label = 'Загрузить кавер' }) {
  return (
    <Link className="button primary cover-upload-link" to={to ?? (trackId ? '/upload?track=' + trackId : '/upload')}>
      <CoverDownloadIcon />
      {label}
    </Link>
  )
}
