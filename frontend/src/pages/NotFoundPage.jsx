import { Link } from 'react-router'

export default function NotFoundPage() {
  return (
    <main className="demo-page">
      <h1>Страница не найдена</h1>
      <Link className="button" to="/catalog">Вернуться в каталог</Link>
    </main>
  )
}
