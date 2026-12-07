import { Link } from 'react-router'
import CoverCard from '../components/covers/CoverCard'
import { mockCovers } from '../data/mockCovers'

const topCovers = [...mockCovers].sort((a, b) => b.views - a.views).slice(0, 4)

export default function HomePage() {
  return (
    <main className="demo-page">
      <h1>Главная</h1>
      <section aria-labelledby="top-covers">
        <div className="demo-heading">
          <h2 id="top-covers">Популярные каверы</h2>
          <Link className="button" to="/catalog">Открыть каталог</Link>
        </div>
        <div className="cover-grid">
          {topCovers.map((cover) => <CoverCard key={cover.id} cover={cover} />)}
        </div>
      </section>
    </main>
  )
}
