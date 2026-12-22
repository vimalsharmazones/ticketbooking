import { useEffect, useState } from 'react'
import { Eye, CalendarDays, Pencil, Plus, Trash2 } from 'lucide-react'
import EventDialog, { type EventAction } from '../components/EventDialog'
import Table from '../components/Table'
import { listEvents, type EventPage } from '../services/events'
import { defaultPageSize, noticeDuration, pageSizes } from '../UTIL/constant'

const notices = { Create: 'Event created.', Edit: 'Event updated.', Delete: 'Event deleted.' }

export default function Event() {
  const [page, setPage] = useState(1)
  const [size, setSize] = useState(defaultPageSize)
  const [revision, setRevision] = useState(0)
  const [result, setResult] = useState<EventPage>()
  const [error, setError] = useState('')
  const [notice, setNotice] = useState('')
  const [action, setAction] = useState<EventAction>()
  const refresh = () => setRevision(n => n + 1)

  useEffect(() => {
    const controller = new AbortController()
    const { signal } = controller
    setResult(undefined)
    setError('')
    listEvents(page, size, signal).then(data => {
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
      <div><h1>Event directory</h1><p>Manage event details, languages and age restrictions.</p></div>
      <button className="primary" onClick={() => setAction({ mode: 'Create' })}><Plus/> New event</button>
    </div>
    {notice && <p role="status">{notice}</p>}
    <Table
      name="events" icon={CalendarDays} columns={['Event', 'Category', 'Languages', 'Duration', 'Age restriction', 'Actions']}
      rows={result?.content} total={result?.page.totalElements}
      error={error} refresh={refresh}
      pagination={{
        page, pages: result?.page.totalPages, size, sizes: pageSizes.filter(n => n >= 10 && n <= 100),
        onPage: setPage,
        onSize: next => { setSize(next); setPage(1) }
      }}
    >
      {event => <>
        <td><div className="event-title">
          {event.posterPath && <img src={event.posterPath} alt="" loading="lazy"/>}
          <strong>{event.title}</strong>
        </div></td>
        <td>{event.category.name}</td>
        <td>{event.languages.map(language => language.name).join(', ')}</td>
        <td>{event.durationMinutes ? event.durationMinutes + ' min' : 'N/A'}</td>
        <td>{event.ageRestriction}</td>
        <td>
          <button title="View details" aria-label={'View ' + event.title} onClick={() => setAction({ mode: 'View', event })}><Eye/></button>
          <button title="Edit" aria-label={'Edit ' + event.title} onClick={() => setAction({ mode: 'Edit', event })}><Pencil/></button>
          <button title="Delete" className="remove" aria-label={'Delete ' + event.title} onClick={() => setAction({ mode: 'Delete', event })}><Trash2/></button>
        </td>
      </>}
    </Table>
    {action && <EventDialog action={action} close={() => setAction(undefined)} done={saved => {
      if (action.mode !== 'View') setNotice(notices[action.mode])
      if (action.mode === 'Create') setPage(1)
      setAction(undefined)
      if (action.mode === 'Edit' && saved) {
        setResult(current => current && {
          ...current,
          content: current.content.map(event => event.id === saved.id ? saved : event),
        })
      } else refresh()
    }}/>}
  </main>
}
