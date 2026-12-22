import { useEffect, useRef, useState, type FormEvent } from 'react'
import { X } from 'lucide-react'
import { deleteUser, saveUser, type User, type Profile } from '../services/users'
import { addressTypes, genders, limits, patterns, inputDateLocale, defaultAddressType } from '../UTIL/constant'

export type Action = { mode: 'Create', user?: undefined } | { mode: 'Edit' | 'Delete', user: User }
export const displayGender = (value: string) => value[0] + value.slice(1).toLowerCase()

export function UserDialog({ action, close, done }: {
  action: Action
  close: () => void
  done: () => void
}) {
  const dialog = useRef<HTMLDialogElement>(null)
  const [busy, setBusy] = useState(false)
  const [error, setError] = useState('')
  const { mode, user } = action
  const address = user?.address
  const yesterday = new Date()
  yesterday.setDate(yesterday.getDate() - 1)
  const maxDate = yesterday.toLocaleDateString(inputDateLocale)
  useEffect(() => { dialog.current?.showModal() }, [])

  async function submit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    if (busy) return
    setBusy(true)
    setError('')
    try {
      if (mode === 'Delete') {
        await deleteUser(user.id)
      } else {
        const data = new FormData(event.currentTarget)
        const value = (key: string) => String(data.get(key) ?? '').trim()
        if (value('addressLine1').length < limits.minAddress) {
          throw new Error(`Address line 1 needs at least ${limits.minAddress} characters after trimming spaces.`)
        }
        const profile: Profile = {
          fullName: value('fullName'),
          email: value('email'),
          gender: value('gender') as Profile['gender'],
          age: value('age') ? Number(value('age')) : null,
          dateOfBirth: value('dateOfBirth') || null,
          phoneNumber: value('phoneNumber') || null,
          address: {
            addressLine1: value('addressLine1'),
            addressLine2: value('addressLine2') || null,
            city: value('city'),
            state: value('state'),
            pinCode: value('pinCode') || null,
            addressType: value('addressType') as Profile['address']['addressType'],
          },
        }
        await saveUser(user ? { id: user.id, profile } : { profile, password: String(data.get('password')) })
      }
      done()
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Unable to complete request.')
      setBusy(false)
    }
  }

  return <dialog ref={dialog} aria-labelledby="title" onCancel={e => busy ? e.preventDefault() : close()}>
    <form onSubmit={submit}>
      <div className="row"><h2 id="title">{mode} user</h2>
        <button type="button" aria-label="Close" disabled={busy} onClick={close}><X/></button>
      </div>
      {mode === 'Delete' ? <p>Permanently delete <strong>{user.fullName}</strong> ({user.email})? This cannot be undone.</p> :
        <div className="fields">
          <label>Full name<input required pattern={patterns.required} name="fullName" maxLength={limits.name} defaultValue={user?.fullName}/></label>
          <label>Email<input required type="email" name="email" maxLength={limits.email} defaultValue={user?.email}/></label>
          {!user && <label>Password<input required pattern={patterns.required} type="password" name="password" autoComplete="new-password" maxLength={limits.password}/></label>}
          <label>Gender<select name="gender" required defaultValue={user?.gender ?? ''}>
            <option value="" disabled>Select gender</option>
            {genders.map(g => <option key={g} value={g}>{displayGender(g)}</option>)}
          </select></label>
          <label>Mobile (optional)<input type="tel" name="phoneNumber" pattern={patterns.phone} title="10 digits starting with 6, 7, 8 or 9" defaultValue={user?.phoneNumber ?? ''}/></label>
          <label>Date of birth (optional)<input type="date" name="dateOfBirth" max={maxDate} defaultValue={user?.dateOfBirth ?? ''}/></label>
          <label>Age (optional)<input type="number" name="age" min={limits.minAge} max={limits.maxAge} defaultValue={user?.age ?? ''}/></label>
          <h3 className="wide">Address</h3>
          <label className="wide">Address line 1 ({limits.minAddress} to {limits.address} characters)
            <input required name="addressLine1" minLength={13} maxLength={limits.address} defaultValue={address?.addressLine1}/>
          </label>
          <label className="wide">Address line 2 (optional)
            <input name="addressLine2" maxLength={limits.address} defaultValue={address?.addressLine2 ?? ''}/>
          </label>
          <label>City<input required pattern={patterns.required} name="city" maxLength={limits.location} defaultValue={address?.city}/></label>
          <label>State<input required pattern={patterns.required} name="state" maxLength={limits.location} defaultValue={address?.state}/></label>
          <label>PIN code (optional)
            <input name="pinCode" inputMode="numeric" pattern={patterns.pin} title="Six digits starting with 1–9" defaultValue={address?.pinCode ?? ''}/>
          </label>
          <label>Address type
            <select required name="addressType" defaultValue={address?.addressType ?? defaultAddressType}>
              {addressTypes.map(type => <option key={type} value={type}>{type}</option>)}
            </select>
          </label>
        </div>}
      {error && <p role="alert">{error}</p>}
      <footer>
        <button type="button" disabled={busy} onClick={close}>Cancel</button>
        <button disabled={busy} className={mode === 'Delete' ? 'danger' : 'primary'}>
          {busy ? 'Working…' : mode === 'Edit' ? 'Save changes' : mode + ' user'}
        </button>
      </footer>
    </form>
  </dialog>
}
