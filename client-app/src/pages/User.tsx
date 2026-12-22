import { useEffect, useState } from 'react'
import { Users, Plus, RefreshCw, Pencil, Trash2, ChevronLeft, ChevronRight, UserPlus } from 'lucide-react'
import { listUsers, type UserPage } from '../services/users'
import { UserDialog, displayGender, type Action } from '../components/UserDialog'
import { defaultPageSize, pageSizes, notices, noticeDuration, userColumns, dateLocale } from '../UTIL/constant'

export default function User() {
  const [page, setPage] = useState(0)
  const [size, setSize] = useState(defaultPageSize)
  const [revision, setRevision] = useState(0)
  const [result, setResult] = useState<UserPage>()
  const [error, setError] = useState('')
  const [notice, setNotice] = useState('')
  const [action, setAction] = useState<Action>()
  const refresh = () => setRevision(n => n + 1)
  const create = () => setAction({ mode: 'Create' })

  useEffect(() => {
    const controller = new AbortController()
    setError('')
    setResult(undefined)
    listUsers(page, size, controller.signal).then(data => {
      if (controller.signal.aborted) return
      const last = Math.max(0, data.page.totalPages - 1)
      if (page > last) setPage(last)
      else setResult(data)
    }).catch(err => {
      if (!controller.signal.aborted) setError(err.message)
    })
    return () => controller.abort()
  }, [page, size, revision])

  useEffect(() => {
    const timer = setTimeout(() => setNotice(''), noticeDuration)
    return () => clearTimeout(timer)
  }, [notice, revision])

  return <>
    <main className="wrap">
      <div className="row">
        <div><h1>User directory</h1><p>Manage user accounts and contact details.</p></div>
        <button className="primary" onClick={create}><Plus/> New user</button>
      </div>
      {notice && <p role="status">{notice}</p>}
      <section>
        <div className="row toolbar">
          <h2><Users/> All users {result && <span className="count">{result.page.totalElements}</span>}</h2>
          <button onClick={refresh} aria-label="Refresh users" title="Refresh users"><RefreshCw/></button>
        </div>
        {error ? <div className="center"><p role="alert">{error}</p><button onClick={refresh}>Try again</button></div>
        : !result ? <div className="center" role="status">Loading users…</div>
        : !result.content.length ? <div className="center">
          <span className="art"><UserPlus/></span>
          <h2>No users yet</h2><p>Create your first account to see it here.</p>
          <button className="link" onClick={create}><Plus/>Create user</button>
        </div> : <div className="scroll">
          <table>
            <thead><tr>{userColumns.map(title => <th key={title}>{title}</th>)}</tr></thead>
            <tbody>{result.content.map(u => <tr key={u.id}>
              <td><div className="person"><span className="avatar">{u.fullName[0].toUpperCase()}</span>
                <div><strong>{u.fullName}</strong><small>{u.email}</small></div></div></td>
              <td>{u.phoneNumber || '—'}</td><td>{displayGender(u.gender)}</td><td>{u.age ?? '—'}</td>
              <td>{new Date(u.createdAt).toLocaleDateString(dateLocale, {dateStyle:'medium'})}</td>
              <td><button aria-label={'Edit ' + u.fullName} onClick={() => setAction({ mode:'Edit', user:u })}><Pencil/></button>
                <button className="remove" aria-label={'Delete ' + u.fullName} onClick={() => setAction({ mode:'Delete', user:u })}><Trash2/></button></td>
            </tr>)}</tbody>
          </table>
        </div>}
        <footer>
          <label>Rows per page <select value={size} onChange={e => {setSize(Number(e.target.value)); setPage(0)}}>
            {pageSizes.map(n => <option key={n}>{n}</option>)}
          </select></label>
          {result && result.page.totalPages > 0 && <span>Page {result.page.number + 1} of {result.page.totalPages}</span>}
          <button disabled={!result || page === 0} aria-label="Previous page" onClick={() => setPage(page-1)}><ChevronLeft/></button>
          <button disabled={!result || page+1 >= result.page.totalPages} aria-label="Next page" onClick={() => setPage(page+1)}><ChevronRight/></button>
        </footer>
      </section>
    </main>
    {action && <UserDialog action={action} close={() => setAction(undefined)} done={() => {
      setNotice(notices[action.mode])
      setAction(undefined)
      refresh()
    }}/>}
  </>
}
