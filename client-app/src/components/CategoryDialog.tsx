import { useEffect, useRef, useState, type FormEvent } from 'react'
import { deleteCategory, getCategory, saveCategory, type CategoryRecord } from '../services/categories'

export type CategoryAction = { mode: 'Create' } | { mode: 'View' | 'Edit' | 'Delete'; category: CategoryRecord }

interface Props {
  action: CategoryAction
  close: () => void
  done: () => void
}

export default function CategoryDialog({ action, close, done }: Props) {
  const dialog = useRef<HTMLDialogElement>(null)
  const { mode } = action
  const [name, setName] = useState(action.mode === 'Edit' ? action.category.name : '')
  const [details, setDetails] = useState<CategoryRecord>()
  const [error, setError] = useState('')
  const [busy, setBusy] = useState(false)

  useEffect(() => {
    dialog.current?.showModal()
    if (action.mode !== 'View') return
    const controller = new AbortController()
    getCategory(action.category.id, controller.signal).then(setDetails).catch(err => {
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
      if (action.mode === 'Delete') await deleteCategory(action.category.id)
      else await saveCategory(name, action.mode === 'Edit' ? action.category.id : undefined)
      done()
    } catch (err) {
      setError((err as Error).message)
      setBusy(false)
    }
  }

  return <dialog ref={dialog} aria-labelledby="category-title" onCancel={event => {
    if (busy) event.preventDefault()
    else close()
  }}>
    <form onSubmit={submit}>
      <h2 id="category-title">{mode === 'View' ? 'Category details' : mode + ' category'}</h2>
      {action.mode === 'View' ? details
        ? <><p>Name</p><strong>{details.name}</strong><p>ID</p>{details.id}</>
        : !error && <p role="status">Loading category...</p>
        : action.mode === 'Delete'
          ? <p>Delete <strong>{action.category.name}</strong>? This cannot be undone.</p>
          : <div className="fields"><label className="wide">Category name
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
