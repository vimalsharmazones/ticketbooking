import { useEffect, useState } from 'react'
import { ShieldCheck } from 'lucide-react'
import Table from '../components/Table'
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
    <Table
      name="shieldcheck" icon={ShieldCheck} columns={['Role', 'Description']}
      rows={roles}
      error={error} refresh={refresh}
    >
      {role => <>
        <td><strong>{role.name}</strong></td><td>{role.description}</td>
      </>}
    </Table>
  </main>
}
