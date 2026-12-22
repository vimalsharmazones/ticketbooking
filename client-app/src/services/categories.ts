import { categoryApi } from '../endpoint/eventService'
import { request } from './request'

export interface CategoryRecord {
  id: string
  name: string
}

export interface CategoryPage {
  content: CategoryRecord[]
  page: { totalPages: number; totalElements: number }
}

export async function listCategories(page: number, size: number, signal: AbortSignal): Promise<CategoryPage> {
  const response = await request(`${categoryApi}?page=${page}&size=${size}`, { signal })
  return response.json()
}

export async function getCategory(id: string, signal: AbortSignal): Promise<CategoryRecord> {
  const response = await request(`${categoryApi}/${id}`, { signal })
  return response.json()
}

export function saveCategory(name: string, id?: string) {
  return request(id ? `${categoryApi}/${id}` : categoryApi, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ name: name.trim() }),
  })
}

export function deleteCategory(id: string) {
  return request(`${categoryApi}/${id}`, { method: 'DELETE' })
}
