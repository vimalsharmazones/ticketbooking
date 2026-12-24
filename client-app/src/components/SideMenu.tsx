import { NavLink } from 'react-router-dom'
import { CalendarDays, Languages, MapPin, ShieldCheck, Tags, Users } from 'lucide-react'
import { routes } from '../UTIL/constant'

export default function SideMenu() {
  return <nav className="side-menu" aria-label="Administration">
    <NavLink to={routes.user}><Users aria-hidden/>User</NavLink>
    <NavLink to={routes.role}><ShieldCheck aria-hidden/>Role</NavLink>
    <NavLink to={routes.language}><Languages aria-hidden/>Language</NavLink>
    <NavLink to={routes.category}><Tags aria-hidden/>Category</NavLink>
    <NavLink to={routes.event}><CalendarDays aria-hidden/>Event</NavLink>
    <NavLink to={routes.venue}><MapPin aria-hidden/>Venue</NavLink>
  </nav>
}
