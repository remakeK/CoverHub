import { Link, useLocation } from 'react-router'
import UploadCoverLink from '../components/covers/UploadCoverLink'

export default function MyCoversPage() {
  const { state } = useLocation()
  const draft = state?.draft
  return (
    <main className="profile-page">
      <section aria-labelledby="my-covers-title">
        <div className="demo-heading">
          <h1 id="my-covers-title">Мои каверы</h1>
          <UploadCoverLink />
        </div>
        {draft ? <div className="draft-row">
          <strong>{draft.details.title}</strong>
          <span className="upload-status">Черновик</span>
          <Link className="button" to="/upload/files" state={{ draft }}>Продолжить</Link>
        </div> : <p className="form-hint">Пока нет каверов.</p>}
      </section>
    </main>
  )
}
