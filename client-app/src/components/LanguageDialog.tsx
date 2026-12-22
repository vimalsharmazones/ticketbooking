import { useEffect, useRef, useState, type FormEvent } from 'react'
import { deleteLanguage, getLanguage, saveLanguage, type LanguageRecord } from '../services/languages'

export type LanguageAction = { mode: 'Create' } | { mode: 'View' | 'Edit' | 'Delete'; language: LanguageRecord }

interface Props {
  action: LanguageAction
  close: () => void
  done: () => void
}

export default function LanguageDialog({ action, close, done }: Props) {
  const dialog = useRef<HTMLDialogElement>(null)
  const { mode } = action
  const [name, setName] = useState(action.mode === 'Edit' ? action.language.name : '')
  const [details, setDetails] = useState<LanguageRecord>()
  const [error, setError] = useState('')
  const [busy, setBusy] = useState(false)

  useEffect(() => {
    dialog.current?.showModal()
    if (action.mode !== 'View') return
    const controller = new AbortController()
    getLanguage(action.language.id, controller.signal).then(setDetails).catch(err => {
      if (!controller.signal.aborted) setError(err.message)
    })
    return () => controller.abort()
  }, [action])

  async function submit(event: FormEvent) {
    event.preventDefault()
    if (busy || action.mode === 'View') return
    setError('')
    setBusy(true)
    try {
      if (action.mode === 'Delete') await deleteLanguage(action.language.id)
      else await saveLanguage(name, action.mode === 'Edit' ? action.language.id : undefined)
      done()
    } catch (err) {
      setError((err as Error).message)
      setBusy(false)
    }
  }

  return <dialog ref={dialog} aria-labelledby="language-title" onCancel={event => {
    if (busy) event.preventDefault()
    else close()
  }}>
    <form onSubmit={submit}>
      <h2 id="language-title">{mode === 'View' ? 'Language details' : mode + ' language'}</h2>
      {action.mode === 'View' ? details
        ? <><p>Name</p><strong>{details.name}</strong><p>ID</p>{details.id}</>
        : !error && <p role="status">Loading language...</p>
        : action.mode === 'Delete'
          ? <p>Delete <strong>{action.language.name}</strong>? This cannot be undone.</p>
          : <div className="fields"><label className="wide">Language name
              <input required autoFocus value={name} disabled={busy} onChange={e => setName(e.target.value)} />
            </label></div>}
      {error && <p role="alert">{error}</p>}
      <footer>
        <button type="button" disabled={busy} onClick={close}>{mode === 'View' ? 'Close' : 'Cancel'}</button>
        {mode !== 'View' && <button className={mode === 'Delete' ? 'danger' : 'primary'}
          disabled={busy || (mode !== 'Delete' && !name.trim())}>
          {busy ? 'Working...' : mode === 'Edit' ? 'Save changes' : mode}
        </button>}
      </footer>
    </form>
  </dialog>
}
