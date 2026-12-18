import { useState } from 'react'
import { Link, useLocation, useNavigate } from 'react-router'
import { AuthContent } from '../components/auth/AuthLayout'
import FormField from '../components/ui/FormField'
import { useAuth } from '../context/authSession'
import { formErrors } from '../services/api'
import { login } from '../services/authService'
import { validateCredentials } from '../utils/validators'

export default function LoginPage() {
  const [email, setEmail] = useState('')
  const [password, setPassword] = useState('')
  const [errors, setErrors] = useState({})
  const [pending, setPending] = useState(false)
  const { signIn } = useAuth()
  const navigate = useNavigate()
  const { state } = useLocation()

  async function submit(event) {
    event.preventDefault()
    const form = event.currentTarget
    const validation = validateCredentials({ email, password })
    setErrors(validation)
    if (Object.keys(validation).length || pending) return
    setPending(true)
    try {
      const tokens = await login({ email: email.trim(), password })
      if (!tokens?.accessToken) throw new Error('Сервер не вернул данные сессии.')
      await signIn(tokens)
      navigate(state?.returnTo || '/catalog', { replace: true, state: state?.returnState })
    } catch (error) {
      const fields = formErrors(error, ['email', 'password'])
      if (error.status === 401 && fields.password) {
        setErrors({ ...fields, password: 'Неверный пароль' })
        form.elements.namedItem('password')?.focus()
      } else if (error.status === 401 && fields.email) {
        setErrors(fields)
        form.elements.namedItem('email')?.focus()
      } else if (error.errors?.some(({ code }) => code === 'INVALID_CREDENTIALS')) {
        setErrors({ credentials: 'Неверный email или пароль' })
        form.elements.namedItem('password')?.focus()
      } else {
        setErrors(fields)
      }
    } finally {
      setPending(false)
    }
  }

  return (
    <AuthContent title="Вход" description="Войдите, чтобы ставить оценки и загружать каверы"
      footer={<>Нет аккаунта? <Link to="/register">Зарегистрироваться</Link></>}>
      {state?.registered && <p className="form-success" role="status">Аккаунт создан. Теперь войдите.</p>}
      <form className="auth-form" onSubmit={submit} noValidate>
        <FormField id="email" name="email" label="Email" type="email" autoComplete="username" placeholder="name@example.ru"
          value={email} error={errors.email} onChange={(event) => {
            setEmail(event.target.value)
            setErrors(({ password }) => ({ password }))
          }}
          {...(errors.credentials ? { 'aria-invalid': true, 'aria-describedby': 'password-description' } : {})} />
        <FormField id="password" name="password" label="Пароль" type="password" autoComplete="current-password" placeholder="Пароль"
          value={password} error={errors.password || errors.credentials} onChange={(event) => {
            setPassword(event.target.value)
            setErrors(({ email }) => ({ email }))
          }} />
        <Link className="forgot-link" to="/forgot-password">Забыли пароль?</Link>
        {errors.server && <p className="field-error" role="alert">{errors.server}</p>}
        <button className="button primary auth-submit" disabled={pending}>{pending ? 'Входим…' : 'Войти'}</button>
      </form>
    </AuthContent>
  )
}
