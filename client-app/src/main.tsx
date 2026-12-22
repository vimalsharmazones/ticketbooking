import { createRoot } from 'react-dom/client'
import { BrowserRouter, Navigate, Route, Routes } from 'react-router-dom'
import { Ticket } from 'lucide-react'
import RightMenu from './components/RightMenu'
import User from './pages/User'
import Role from './pages/Role'
import { routes } from './UTIL/constant'
import './style.css'

createRoot(document.getElementById('root')!).render(
  <BrowserRouter>
    <header>
      <div className="wrap">
        <span className="logo"><Ticket /></span>TicketDesk
        <span className="divider" /><small>Administration</small>
        <RightMenu />
      </div>
    </header>
    <Routes>
      <Route path={routes.user} element={<User />} />
      <Route path={routes.role} element={<Role />} />
      <Route path="*" element={<Navigate to={routes.user} replace />} />
    </Routes>
  </BrowserRouter>
)
