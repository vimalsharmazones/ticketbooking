import { useEffect, useState } from 'react'
import { Users, Plus, Pencil, Trash2, UserPlus } from 'lucide-react'
import Table from '../components/Table'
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
      <Table
        name="users" icon={Users} columns={userColumns}
        rows={result?.content} total={result?.page.totalElements}
        error={error} refresh={refresh}
        empty={<>
          <span className="art"><UserPlus/></span>
          <h2>No users yet</h2><p>Create your first account to see it here.</p>
          <button className="link" onClick={create}><Plus/>Create user</button>
        </>}
        pagination={{
          page: page + 1, pages: result?.page.totalPages, size, sizes: pageSizes,
          onPage: next => setPage(next - 1),
          onSize: next => { setSize(next); setPage(0) }
        }}
      >
        {u => <>
          <td><div className="person"><span className="avatar">{u.fullName[0].toUpperCase()}</span>
            <div><strong>{u.fullName}</strong><small>{u.email}</small></div></div></td>
          <td>{u.phoneNumber || '—'}</td><td>{displayGender(u.gender)}</td><td>{u.age ?? '—'}</td>
          <td>{new Date(u.createdAt).toLocaleDateString(dateLocale, {dateStyle:'medium'})}</td>
          <td><button aria-label={'Edit ' + u.fullName} onClick={() => setAction({ mode:'Edit', user:u })}><Pencil/></button>
            <button className="remove" aria-label={'Delete ' + u.fullName} onClick={() => setAction({ mode:'Delete', user:u })}><Trash2/></button></td>
        </>}
      </Table>
    </main>
    {action && <UserDialog action={action} close={() => setAction(undefined)} done={() => {
      setNotice(notices[action.mode])
      setAction(undefined)
      refresh()
    }}/>}
  </>
}
