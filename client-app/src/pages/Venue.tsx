import { useEffect, useState } from 'react'
import { Eye, MapPin, Pencil, Plus, Trash2 } from 'lucide-react'
import VenueDialog, { type VenueAction } from '../components/VenueDialog'
import Table from '../components/Table'
import { listVenues, type VenuePage } from '../services/venues'
import { defaultPageSize, noticeDuration, pageSizes } from '../UTIL/constant'

const notices = { Create: 'Venue created.', Edit: 'Venue updated.', Delete: 'Venue deleted.' }

export default function Venue() {
  const [page, setPage] = useState(1)
  const [size, setSize] = useState(defaultPageSize)
  const [revision, setRevision] = useState(0)
  const [result, setResult] = useState<VenuePage>()
  const [error, setError] = useState('')
  const [notice, setNotice] = useState('')
  const [action, setAction] = useState<VenueAction>()
  const refresh = () => setRevision(n => n + 1)

  useEffect(() => {
    const controller = new AbortController()
    const { signal } = controller
    setResult(undefined)
    setError('')
    listVenues(page, size, signal).then(data => {
      if (signal.aborted) return
      const lastPage = Math.max(1, data.page.totalPages)
      if (page > lastPage) setPage(lastPage)
      else setResult(data)
    }).catch(err => {
      if (!signal.aborted) setError(err.message)
    })
    return () => controller.abort()
  }, [page, size, revision])

  useEffect(() => {
    const timer = setTimeout(() => setNotice(''), noticeDuration)
    return () => clearTimeout(timer)
  }, [notice, revision])

  return <main className="wrap">
    <div className="row">
      <div><h1>Venue directory</h1><p>Manage event locations and contact details.</p></div>
      <button className="primary" onClick={() => setAction({ mode: 'Create' })}><Plus/> New venue</button>
    </div>
    {notice && <p role="status">{notice}</p>}
    <Table
      name="venues" icon={MapPin} columns={['Venue', 'Type', 'City', 'Status', 'Actions']}
      rows={result?.content} total={result?.page.totalElements}
      error={error} refresh={refresh}
      pagination={{
        page, pages: result?.page.totalPages, size, sizes: pageSizes.filter(n => n >= 10 && n <= 100),
        onPage: setPage,
        onSize: next => { setSize(next); setPage(1) }
      }}
    >
      {venue => <>
        <td><strong>{venue.name}</strong></td>
        <td>{venue.venueType.replaceAll('_', ' ')}</td>
        <td>{venue.venueAddress.city}</td>
        <td>{venue.active ? 'Active' : 'Inactive'}</td>
        <td>
          <button title="View details" aria-label={'View ' + venue.name} onClick={() => setAction({ mode: 'View', venue })}><Eye/></button>
          <button title="Edit" aria-label={'Edit ' + venue.name} onClick={() => setAction({ mode: 'Edit', venue })}><Pencil/></button>
          <button title="Delete" className="remove" aria-label={'Delete ' + venue.name} onClick={() => setAction({ mode: 'Delete', venue })}><Trash2/></button>
        </td>
      </>}
    </Table>
    {action && <VenueDialog action={action} close={() => setAction(undefined)} done={() => {
      if (action.mode !== 'View') setNotice(notices[action.mode])
      setAction(undefined)
      refresh()
    }}/>}
  </main>
}
