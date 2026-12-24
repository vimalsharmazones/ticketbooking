import { useEffect, useRef, useState, type FormEvent } from 'react'
import { deleteVenue, getVenue, saveVenue, venueTypes, type VenueRecord, type VenueInput } from '../services/venues'

import { patterns } from '../UTIL/constant'

export type VenueAction = { mode: 'Create' } | { mode: 'View' | 'Edit' | 'Delete'; venue: VenueRecord }

interface Props {
  action: VenueAction
  close: () => void
  done: () => void
}

export default function VenueDialog({ action, close, done }: Props) {
  const dialog = useRef<HTMLDialogElement>(null)
  const { mode } = action
  const [details, setDetails] = useState<VenueRecord>()
  const [error, setError] = useState('')
  const [busy, setBusy] = useState(false)

  useEffect(() => {
    dialog.current?.showModal()
    if (action.mode !== 'View') return
    const controller = new AbortController()
    getVenue(action.venue.id, controller.signal).then(setDetails).catch(err => {
      if (!controller.signal.aborted) setError(err.message)
    })
    return () => controller.abort()
  }, [action])

  const venue = action.mode === 'Edit' ? action.venue : details
  const address = venue?.venueAddress
  const disabled = busy || mode === 'View'

  async function submit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    if (busy || action.mode === 'View') return
    setError('')
    setBusy(true)
    try {
      if (action.mode === 'Delete') await deleteVenue(action.venue.id)
      else {
        const data = new FormData(event.currentTarget)
        const field = (key: string) => String(data.get(key) ?? '').trim()
        if (!field('description')) throw new Error('Enter a venue description.')
        await saveVenue({
          name: field('name'),
          description: field('description'),
          venueType: field('venueType') as VenueInput['venueType'],
          active: field('active') === 'true',
          email: field('email'),
          contactNumber: field('contactNumber') || null,
          venueAddress: {
            addressLine1: field('addressLine1'),
            addressLine2: field('addressLine2') || null,
            city: field('city'),
            state: field('state'),
            pinCode: field('pinCode') || null,
          },
        }, venue?.id)
      }
      done()
    } catch (err) {
      setError((err as Error).message)
      setBusy(false)
    }
  }

  return <dialog ref={dialog} aria-labelledby="venue-title" onCancel={event => {
    if (busy) event.preventDefault()
    else close()
  }}>
    <form onSubmit={submit}>
      <h2 id="venue-title">{mode === 'View' ? 'Venue details' : mode + ' venue'}</h2>
      {action.mode === 'Delete' ? (
        <p>Delete <strong>{action.venue.name}</strong>? This cannot be undone.</p>
      ) : mode === 'View' && !details ? (
        !error && <p role="status">Loading venue...</p>
      ) : <div className="fields">
        {details && <span className="wide">ID {details.id}</span>}
        <label className="wide">Venue name
          <input name="name" required pattern={patterns.required} maxLength={200} defaultValue={venue?.name} disabled={disabled}/>
        </label>
        <label>Venue type
          <select name="venueType" defaultValue={venue?.venueType ?? ''} required disabled={disabled}>
            <option value="" disabled>Select a type</option>
            {venueTypes.map(type => <option key={type} value={type}>{type.replaceAll('_', ' ')}</option>)}
          </select>
        </label>
        <label>Status
          <select name="active" defaultValue={String(venue?.active ?? true)} disabled={disabled}>
            <option value="true">Active</option><option value="false">Inactive</option>
          </select>
        </label>
        <label className="wide">Description
          <textarea name="description" required maxLength={5000} defaultValue={venue?.description} disabled={disabled}/>
        </label>
        <label>Email
          <input name="email" type="email" required maxLength={255} defaultValue={venue?.email} disabled={disabled}/>
        </label>
        <label>Contact number (optional)
          <input name="contactNumber" type="tel" pattern="([+][1-9][0-9]{7,14}|[0-9]{8,15})"
            title="Use 8 to 15 digits, optionally starting with + and a country code" defaultValue={venue?.contactNumber ?? ''} disabled={disabled}/>
        </label>
        <label>PIN code (optional)
          <input name="pinCode" inputMode="numeric" pattern={patterns.pin} title="Six digits starting with 1–9" defaultValue={address?.pinCode ?? ''} disabled={disabled}/>
        </label>
        <label>Address line 1
          <input name="addressLine1" required pattern={patterns.required} maxLength={254} defaultValue={address?.addressLine1} disabled={disabled}/>
        </label>
        <label>Address line 2 (optional)
          <input name="addressLine2" maxLength={254} defaultValue={address?.addressLine2 ?? ''} disabled={disabled}/>
        </label>
        <label>City
          <input name="city" required pattern={patterns.required} maxLength={255} defaultValue={address?.city} disabled={disabled}/>
        </label>
        <label>State
          <input name="state" required pattern={patterns.required} maxLength={255} defaultValue={address?.state} disabled={disabled}/>
        </label>
      </div>}
      {error && <p role="alert">{error}</p>}
      <footer>
        <button type="button" disabled={busy} onClick={close}>{mode === 'View' ? 'Close' : 'Cancel'}</button>
        {mode !== 'View' && <button className={mode === 'Delete' ? 'danger' : 'primary'}
          disabled={busy}>
          {busy ? 'Working...' : mode === 'Edit' ? 'Save changes' : mode}
        </button>}
      </footer>
    </form>
  </dialog>
}
