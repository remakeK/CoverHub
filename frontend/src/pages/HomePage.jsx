import { Link } from 'react-router'
import CoverResults from '../components/covers/CoverResults'

const sections = [
  { sort: 'VIEWS', title: 'Топ по прослушиваниям' },
  { sort: 'POPULAR', title: 'Популярные каверы' },
  { sort: 'LIKES', title: 'Топ по лайкам' },
  { sort: 'NEWEST', title: 'Новые каверы' },
]

export default function HomePage() {
  return (
    <main className="demo-page home-page">
      <div className="demo-heading">
        <h1>Главная</h1>
        <Link className="button" to="/catalog">Открыть каталог</Link>
      </div>
      {sections.map(({ sort, title }) => (
        <section key={sort} aria-labelledby={'top-' + sort}>
          <h2 id={'top-' + sort}>{title}</h2>
          <CoverResults query={'sortType=' + sort + '&size=4'} preview canLike />
        </section>
      ))}
    </main>
  )
}
