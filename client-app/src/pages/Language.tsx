import { useEffect, useState } from 'react'
import { Eye, Languages, Pencil, Plus, Trash2 } from 'lucide-react'
import LanguageDialog, { type LanguageAction } from '../components/LanguageDialog'
import Table from '../components/Table'
import { listLanguages, type LanguagePage } from '../services/languages'
import { defaultPageSize, noticeDuration, pageSizes } from '../UTIL/constant'

const notices = { Create: 'Language created.', Edit: 'Language updated.', Delete: 'Language deleted.' }

export default function Language() {
  const [page, setPage] = useState(1)
  const [size, setSize] = useState(defaultPageSize)
  const [revision, setRevision] = useState(0)
  const [result, setResult] = useState<LanguagePage>()
  const [error, setError] = useState('')
  const [notice, setNotice] = useState('')
  const [action, setAction] = useState<LanguageAction>()
  const refresh = () => setRevision(n => n + 1)

  useEffect(() => {
    const controller = new AbortController()
    const { signal } = controller
    setResult(undefined)
    setError('')
    listLanguages(page, size, signal).then(data => {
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
      <div><h1>Language directory</h1><p>Manage languages available for events.</p></div>
      <button className="primary" onClick={() => setAction({ mode: 'Create' })}><Plus/> New language</button>
    </div>
    {notice && <p role="status">{notice}</p>}
    <Table
      name="languages" icon={Languages} columns={['Language', 'Actions']}
      rows={result?.content} total={result?.page.totalElements}
      error={error} refresh={refresh}
      pagination={{
        page, pages: result?.page.totalPages, size, sizes: pageSizes.filter(n => n >= 10 && n <= 100),
        onPage: setPage,
        onSize: next => { setSize(next); setPage(1) }
      }}
    >
      {language => <>
        <td><strong>{language.name}</strong></td>
        <td>
          <button title="View details" aria-label={'View ' + language.name} onClick={() => setAction({ mode: 'View', language })}><Eye/></button>
          <button title="Edit" aria-label={'Edit ' + language.name} onClick={() => setAction({ mode: 'Edit', language })}><Pencil/></button>
          <button title="Delete" className="remove" aria-label={'Delete ' + language.name} onClick={() => setAction({ mode: 'Delete', language })}><Trash2/></button>
        </td>
      </>}
    </Table>
    {action && <LanguageDialog action={action} close={() => setAction(undefined)} done={() => {
      if (action.mode !== 'View') setNotice(notices[action.mode])
      setAction(undefined)
      refresh()
    }}/>}
  </main>
}
