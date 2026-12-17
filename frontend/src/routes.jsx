import UploadCoverPage from './pages/UploadCoverPage'
import MyCoversPage from './pages/MyCoversPage'
import { Route, Routes } from 'react-router'
import AuthLayout from './components/auth/AuthLayout'
import CatalogPage from './pages/CatalogPage'
import LoginPage from './pages/LoginPage'
import RegisterPage from './pages/RegisterPage'
import ForgotPasswordPage from './pages/ForgotPasswordPage'
import HomePage from './pages/HomePage'
import CoverPage from './pages/CoverPage'
import PublishedCoverPage from './pages/PublishedCoverPage'
import OriginalSongPage from './pages/OriginalSongPage'
import NotFoundPage from './pages/NotFoundPage'
import ProfilePage from './pages/ProfilePage'
import EditProfilePage from './pages/EditProfilePage'

export default function AppRoutes() {
  return (
    <Routes>
      <Route path="/" element={<HomePage />} />
      <Route path="/catalog" element={<CatalogPage />} />
      <Route path="/covers/:coverId" element={<CoverPage />} />
      <Route path="/covers/:coverId/published" element={<PublishedCoverPage />} />
      <Route path="/tracks/:trackId" element={<OriginalSongPage />} />
      <Route path="/upload" element={<UploadCoverPage />} />
      <Route path="/upload/files" element={<UploadCoverPage files />} />
      <Route path="/my-covers" element={<MyCoversPage />} />
      <Route path="/profile" element={<ProfilePage />} />
      <Route path="/users/:userId" element={<ProfilePage />} />
      <Route path="/profile/edit" element={<EditProfilePage />} />
      <Route element={<AuthLayout />}>
        <Route path="/login" element={<LoginPage />} />
        <Route path="/register" element={<RegisterPage />} />
        <Route path="/forgot-password" element={<ForgotPasswordPage />} />
      </Route>
      <Route path="*" element={<NotFoundPage />} />
    </Routes>
  )
}
