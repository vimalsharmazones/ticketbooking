import { useEffect, useState } from 'react'
import { Eye, Tags, Pencil, Plus, Trash2 } from 'lucide-react'
import CategoryDialog, { type CategoryAction } from '../components/CategoryDialog'
import Table from '../components/Table'
import { listCategories, type CategoryPage } from '../services/categories'
import { defaultPageSize, noticeDuration, pageSizes } from '../UTIL/constant'

const notices = { Create: 'Category created.', Edit: 'Category updated.', Delete: 'Category deleted.' }

export default function Category() {
  const [page, setPage] = useState(1)
  const [size, setSize] = useState(defaultPageSize)
  const [revision, setRevision] = useState(0)
  const [result, setResult] = useState<CategoryPage>()
  const [error, setError] = useState('')
  const [notice, setNotice] = useState('')
  const [action, setAction] = useState<CategoryAction>()
  const refresh = () => setRevision(n => n + 1)

  useEffect(() => {
    const controller = new AbortController()
    const { signal } = controller
    setResult(undefined)
    setError('')
    listCategories(page, size, signal).then(data => {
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
      <div><h1>Category directory</h1><p>Manage categories available for events.</p></div>
      <button className="primary" onClick={() => setAction({ mode: 'Create' })}><Plus/> New category</button>
    </div>
    {notice && <p role="status">{notice}</p>}
    <Table
      name="categories" icon={Tags} columns={['Category', 'Actions']}
      rows={result?.content} total={result?.page.totalElements}
      error={error} refresh={refresh}
      pagination={{
        page, pages: result?.page.totalPages, size, sizes: pageSizes.filter(n => n >= 10 && n <= 100),
        onPage: setPage,
        onSize: next => { setSize(next); setPage(1) }
      }}
    >
      {category => <>
        <td><strong>{category.name}</strong></td>
        <td>
          <button title="View details" aria-label={'View ' + category.name} onClick={() => setAction({ mode: 'View', category })}><Eye/></button>
          <button title="Edit" aria-label={'Edit ' + category.name} onClick={() => setAction({ mode: 'Edit', category })}><Pencil/></button>
          <button title="Delete" className="remove" aria-label={'Delete ' + category.name} onClick={() => setAction({ mode: 'Delete', category })}><Trash2/></button>
        </td>
      </>}
    </Table>
    {action && <CategoryDialog action={action} close={() => setAction(undefined)} done={() => {
      if (action.mode !== 'View') setNotice(notices[action.mode])
      setAction(undefined)
      refresh()
    }}/>}
  </main>
}
