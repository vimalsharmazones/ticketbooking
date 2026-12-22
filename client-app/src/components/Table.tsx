import type { Key, ReactNode } from 'react'
import { ChevronLeft, ChevronRight, RefreshCw, type LucideIcon } from 'lucide-react'

type Pagination = {
  page: number
  pages?: number
  size: number
  sizes: number[]
  onPage: (page: number) => void
  onSize: (size: number) => void
}

type TableProps<T> = {
  name: string
  icon: LucideIcon
  columns: string[]
  rows?: T[]
  total?: number
  error: string
  refresh: () => void
  empty?: ReactNode
  pagination?: Pagination
  children: (row: T) => ReactNode
}

export default function Table<T extends { id: Key }>({
  name, icon: Icon, columns, rows, total, error, refresh, empty, pagination, children
}: TableProps<T>) {
  return <section>
    <div className="row toolbar">
      <h2><Icon/> All {name} {rows && <span className="count">{total ?? rows.length}</span>}</h2>
      <button onClick={refresh} aria-label={'Refresh ' + name} title={'Refresh ' + name}><RefreshCw/></button>
    </div>
    {error ? <div className="center"><p role="alert">{error}</p><button onClick={refresh}>Try again</button></div>
      : !rows ? <div className="center" role="status">Loading {name}...</div>
      : !rows.length ? <div className="center">{empty ?? <h2>No {name} yet</h2>}</div>
      : <div className="scroll">
        <table className={name} aria-label={'All ' + name}>
          <thead><tr>{columns.map(title => <th key={title} scope="col">{title}</th>)}</tr></thead>
          <tbody>{rows.map(row => <tr key={row.id}>{children(row)}</tr>)}</tbody>
        </table>
      </div>}
    {pagination && <TableFooter {...pagination}/>}
  </section>
}

function TableFooter({ page, pages, size, sizes, onPage, onSize }: Pagination) {
  return <footer>
    <label>Rows per page <select value={size} onChange={e => onSize(Number(e.target.value))}>
      {sizes.map(n => <option key={n}>{n}</option>)}
    </select></label>
    {!!pages && <span>Page {page} of {pages}</span>}
    <button disabled={!pages || page <= 1} aria-label="Previous page" onClick={() => onPage(page - 1)}><ChevronLeft/></button>
    <button disabled={!pages || page >= pages} aria-label="Next page" onClick={() => onPage(page + 1)}><ChevronRight/></button>
  </footer>
}
