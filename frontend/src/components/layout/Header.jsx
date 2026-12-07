import UploadCoverLink from '../covers/UploadCoverLink'
import { Link, NavLink } from 'react-router'
import { useAuth } from '../../context/authSession'
import ProfileAvatar from '../profile/ProfileAvatar'

export default function Header() {
  const { user, signOut } = useAuth()

  return (
    <header className="site-header">
      <div className="header-inner">
        <Link className="brand" to="/">CoverHub</Link>
        <nav className="header-nav" aria-label="Основная навигация">
          <NavLink to="/" end>Главная</NavLink>
          <NavLink to="/catalog">Каталог</NavLink>
        </nav>
        <div className="header-actions">
          {user ? <>
            <UploadCoverLink />
            <Link className="header-profile-link" to="/profile" aria-label="Мой профиль">
              <ProfileAvatar className="header-avatar" name={user.profile.name || user.name} photo={user.profile.photo} />
            </Link>
            <button className="button" type="button" onClick={signOut}>Выйти</button>
          </> : <>
            <Link className="button" to="/login">Войти</Link>
            <Link className="button primary" to="/register">Регистрация</Link>
          </>}
        </div>
      </div>
    </header>
  )
}
