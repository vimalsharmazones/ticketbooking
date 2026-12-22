import { NavLink } from 'react-router-dom'
import { ShieldCheck, Users } from 'lucide-react'
import { routes } from '../UTIL/constant'

export default function RightMenu() {
  return <nav className="right-menu" aria-label="Administration">
    <NavLink to={routes.user}><Users aria-hidden/>User</NavLink>
    <NavLink to={routes.role}><ShieldCheck aria-hidden/>Role</NavLink>
  </nav>
}
