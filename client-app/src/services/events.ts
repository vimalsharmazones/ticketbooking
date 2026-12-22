import { eventApi } from '../endpoint/eventService'
import { listCategories, type CategoryRecord } from './categories'
import { listLanguages, type LanguageRecord } from './languages'
import { request } from './request'

export const ageRestrictions = ['CHILD', 'ADULT'] as const

interface EventFields {
  title: string
  description: string
  durationMinutes: number | null
  ageRestriction: typeof ageRestrictions[number]
}

export interface EventRecord extends EventFields {
  posterPath: string | null
  id: string
  category: CategoryRecord
  languages: LanguageRecord[]
  createdAt: string
  updatedAt: string
}

export interface EventPage {
  content: EventRecord[]
  page: { totalPages: number; totalElements: number }
}

export async function listEvents(page: number, size: number, signal: AbortSignal): Promise<EventPage> {
  const response = await request(`${eventApi}?page=${page}&size=${size}`, { signal })
  return response.json()
}

export async function getEvent(id: string, signal: AbortSignal): Promise<EventRecord> {
  const response = await request(`${eventApi}/${id}`, { signal })
  return response.json()
}

export async function uploadPoster(file: File): Promise<{ id: string; url: string }> {
  const body = new FormData()
  body.append('poster', file)
  const response = await request(`${eventApi}/posters`, { method: 'POST', body })
  return response.json()
}

interface EventRequest extends EventFields {
  categoryId: string
  languageIds: string[]
  posterId?: string
}

export async function saveEvent(data: EventRequest, id?: string): Promise<EventRecord> {
  const url = id ? `${eventApi}/${id}` : eventApi
  const response = await request(url, {
    method: id ? 'PUT' : 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(data),
  })
  return response.json()
}

export function deleteEvent(id: string) {
  return request(`${eventApi}/${id}`, { method: 'DELETE' })
}

export async function getEventOptions(signal: AbortSignal) {
  async function loadAll(list: typeof listCategories | typeof listLanguages) {
    const first = await list(1, 100, signal)
    const items = first.content
    for (let page = 2; page <= first.page.totalPages; page++) {
      items.push(...(await list(page, 100, signal)).content)
    }
    return items.sort((a, b) => a.name.localeCompare(b.name))
  }
  const [categories, languages] = await Promise.all([loadAll(listCategories), loadAll(listLanguages)])
  return { categories, languages }
}
