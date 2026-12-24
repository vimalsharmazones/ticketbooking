import { createRoot } from 'react-dom/client'
import { BrowserRouter, Navigate, Route, Routes } from 'react-router-dom'
import { Ticket } from 'lucide-react'
import SideMenu from './components/SideMenu'
import User from './pages/User'
import Venue from './pages/Venue'
import Role from './pages/Role'
import EventPage from './pages/Event'
import Category from './pages/Category'
import Language from './pages/Language'
import { routes } from './UTIL/constant'
import './style.css'

createRoot(document.getElementById('root')!).render(
  <BrowserRouter>
    <header>
      <div className="wrap">
        <span className="logo"><Ticket /></span>TicketDesk
        <span className="divider" /><small>Administration</small>
      </div>
    </header>
    <div className="workspace wrap">
      <SideMenu />
      <Routes>
        <Route path={routes.venue} element={<Venue />} />
        <Route path={routes.user} element={<User />} />
        <Route path={routes.role} element={<Role />} />
        <Route path={routes.event} element={<EventPage />} />
        <Route path={routes.category} element={<Category />} />
        <Route path={routes.language} element={<Language />} />
        <Route path="*" element={<Navigate to={routes.user} replace />} />
      </Routes>
    </div>
  </BrowserRouter>
)
