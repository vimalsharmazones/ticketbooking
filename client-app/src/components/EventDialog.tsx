import { useEffect, useRef, useState, type FormEvent } from 'react'
import { ageRestrictions, deleteEvent, getEvent, getEventOptions, saveEvent, uploadPoster, type EventRecord } from '../services/events'

export type EventAction = { mode: 'Create' } | { mode: 'View' | 'Edit' | 'Delete'; event: EventRecord }
type Options = Awaited<ReturnType<typeof getEventOptions>>

function EventDetails({ event }: { event: EventRecord }) {
  return <div className="event-details">
    {event.posterPath && <img className="event-preview" src={event.posterPath} alt={event.title + ' poster'} />}
    <p>Title</p><strong>{event.title}</strong>
    <p>Description</p><div>{event.description}</div>
    <p>Category</p>{event.category.name}
    <p>Languages</p>{event.languages.map(item => item.name).join(', ')}
    <p>Duration</p>{event.durationMinutes ? event.durationMinutes + ' minutes' : 'Unspecified'}
    <p>Age restriction</p>{event.ageRestriction}
    <p>ID</p>{event.id}
    <p>Created</p>{new Date(event.createdAt).toLocaleString()}
    {event.updatedAt && <><p>Updated</p>{new Date(event.updatedAt).toLocaleString()}</>}
  </div>
}

function PosterInput({ current }: { current?: string | null }) {
  const [preview, setPreview] = useState<string>()
  useEffect(() => {
    if (preview) return () => URL.revokeObjectURL(preview)
  }, [preview])
  const src = preview || current
  return <label className="wide">Poster image (optional)
    <input type="file" name="poster" accept="image/jpeg,image/png" onChange={e => {
      const input = e.currentTarget
      const file = input.files?.[0]
      const error = file && file.size > 5 * 1024 * 1024 ? 'Choose an image up to 5 MB.'
        : file && !['image/png', 'image/jpeg'].includes(file.type) ? 'Choose a JPEG or PNG image.' : ''
      input.setCustomValidity(error)
      if (error) input.reportValidity()
      setPreview(file && !error ? URL.createObjectURL(file) : undefined)
    }}/>
    <small>JPEG or PNG, up to 5 MB and 16 megapixels. {current && 'Choose a file to replace the current poster.'}</small>
    {src && <img className="event-preview" src={src} alt="Poster preview"/>}
  </label>
}

function EventFields({ event, options }: { event?: EventRecord; options: Options }) {
  return <div className="fields">
    <label className="wide">Title
      <input name="title" required maxLength={200} defaultValue={event?.title} />
    </label>
    <label className="wide">Description
      <textarea name="description" required rows={4} maxLength={5000} defaultValue={event?.description} />
    </label>
    <label>Category
      <select name="categoryId" required defaultValue={event?.category.id ?? ''}>
        <option value="" disabled>Select category</option>
        {options.categories.map(item => <option key={item.id} value={item.id}>{item.name}</option>)}
      </select>
    </label>
    <label>Age restriction
      <select name="ageRestriction" required defaultValue={event?.ageRestriction ?? ''}>
        <option value="" disabled>Select restriction</option>
        {ageRestrictions.map(age => <option key={age}>{age}</option>)}
      </select>
    </label>
    <fieldset className="wide event-languages">
      <legend>Languages (choose at least one)</legend>
      {options.languages.map(item => <label key={item.id}>
        <input type="checkbox" name="languageIds" value={item.id}
          defaultChecked={event?.languages.some(language => language.id === item.id)} />
        {item.name}
      </label>)}
    </fieldset>
    <label>Duration in minutes (optional)
      <input type="number" min={1} max={2147483647} name="durationMinutes" defaultValue={event?.durationMinutes ?? ''} />
    </label>
    <PosterInput current={event?.posterPath}/>
  </div>
}

interface Props {
  action: EventAction
  close: () => void
  done: (saved?: EventRecord) => void
}

export default function EventDialog({ action, close, done }: Props) {
  const dialog = useRef<HTMLDialogElement>(null)
  const uploaded = useRef<{ file: File; id: string } | null>(null)
  const { mode } = action
  const [details, setDetails] = useState<EventRecord>()
  const [options, setOptions] = useState<Options>()
  const [error, setError] = useState('')
  const [busy, setBusy] = useState(false)

  useEffect(() => {
    dialog.current?.showModal()
    const controller = new AbortController()
    const { signal } = controller
    async function load() {
      if (action.mode === 'View') setDetails(await getEvent(action.event.id, signal))
      else if (action.mode !== 'Delete') setOptions(await getEventOptions(signal))
    }
    load().catch(err => {
      if (!signal.aborted) setError(err.message)
    })
    return () => controller.abort()
  }, [action])

  const ready = options && options.categories.length > 0 && options.languages.length > 0

  async function submit(e: FormEvent<HTMLFormElement>) {
    e.preventDefault()
    if (busy || action.mode === 'View') return
    setError('')
    try {
      if (action.mode === 'Delete') {
        setBusy(true)
        await deleteEvent(action.event.id)
        done()
      } else {
        if (!ready) return
        const data = new FormData(e.currentTarget)
        const poster = data.get('poster')
        const field = (key: string) => String(data.get(key) ?? '').trim()
        const languageIds = data.getAll('languageIds').map(String)
        if (!field('title') || !field('description')) return setError('Enter a title and description.')
        if (!languageIds.length) return setError('Choose at least one language.')
        const ageRestriction = ageRestrictions.find(age => age === field('ageRestriction'))
        if (!ageRestriction) return setError('Choose an age restriction.')
        setBusy(true)
        let posterId: string | undefined
        if (poster instanceof File && poster.name) {
          if (uploaded.current?.file !== poster) {
            const { id } = await uploadPoster(poster)
            uploaded.current = { file: poster, id }
          }
          posterId = uploaded.current.id
        }
        const saved = await saveEvent({
          posterId,
          title: field('title'), description: field('description'),
          categoryId: field('categoryId'), languageIds, ageRestriction,
          durationMinutes: field('durationMinutes') ? Number(field('durationMinutes')) : null,
        }, action.mode === 'Edit' ? action.event.id : undefined)
        done(saved)
      }
    } catch (err) {
      setError((err as Error).message)
      setBusy(false)
    }
  }

  return <dialog ref={dialog} aria-labelledby="event-title" onCancel={e => {
    if (busy) e.preventDefault()
    else close()
  }}>
    <form onSubmit={submit}>
      <h2 id="event-title">{mode === 'View' ? 'Event details' : mode + ' event'}</h2>
      {action.mode === 'Delete' ? <p>Delete <strong>{action.event.title}</strong>? This cannot be undone.</p>
        : action.mode === 'View' ? details && <EventDetails event={details}/>
        : options && (ready
          ? <fieldset className="event-form" disabled={busy}>
              <EventFields event={action.mode === 'Edit' ? action.event : undefined} options={options}/>
            </fieldset>
          : <p role="alert">Add at least one category and one language before saving an event.</p>)}
      {mode !== 'Delete' && !details && !options && !error && <p role="status">Loading event information...</p>}
      {error && <p role="alert">{error}</p>}
      <footer>
        <button type="button" disabled={busy} onClick={close}>{mode === 'View' ? 'Close' : 'Cancel'}</button>
        {mode !== 'View' && <button className={mode === 'Delete' ? 'danger' : 'primary'}
          disabled={busy || (mode !== 'Delete' && !ready)}>
          {busy ? 'Working...' : mode === 'Edit' ? 'Save changes' : mode}
        </button>}
      </footer>
    </form>
  </dialog>
}
