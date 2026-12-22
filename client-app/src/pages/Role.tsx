import { useEffect, useState } from 'react'
import { RefreshCw, ShieldCheck } from 'lucide-react'
import { listRoles, type Role as RoleRecord } from '../services/roles'

export default function Role() {
  const [roles, setRoles] = useState<RoleRecord[]>()
  const [error, setError] = useState('')
  const [revision, setRevision] = useState(0)
  const refresh = () => setRevision(n => n + 1)

  useEffect(() => {
    const controller = new AbortController()
    const { signal } = controller
    setRoles(undefined)
    setError('')
    listRoles(signal).then(data => {
      if (!signal.aborted) setRoles(data)
    }).catch(err => {
      if (!signal.aborted) setError(err.message)
    })
    return () => controller.abort()
  }, [revision])

  return <main className="wrap">
    <h1>Role directory</h1>
    <p>View available roles and their descriptions.</p>
    <section>
      <div className="row toolbar">
        <h2><ShieldCheck/> All roles {roles && <span className="count">{roles.length}</span>}</h2>
        <button onClick={refresh} aria-label="Refresh roles" title="Refresh roles"><RefreshCw/></button>
      </div>
      {error ? <div className="center"><p role="alert">{error}</p><button onClick={refresh}>Try again</button></div>
        : !roles ? <div className="center" role="status">Loading roles...</div>
        : !roles.length ? <div className="center"><h2>No roles yet</h2></div>
        : <div className="scroll">
          <table className="roles">
            <thead><tr><th>Role</th><th>Description</th></tr></thead>
            <tbody>{roles.map(role => <tr key={role.id}>
              <td><strong>{role.name}</strong></td><td>{role.description}</td>
            </tr>)}</tbody>
          </table>
        </div>}
    </section>
  </main>
}
