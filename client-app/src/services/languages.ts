import { languageApi } from '../endpoint/eventService'
import { request } from './request'

export interface LanguageRecord {
  id: string
  name: string
}

export interface LanguagePage {
  content: LanguageRecord[]
  page: { totalPages: number; totalElements: number }
}

export async function listLanguages(page: number, size: number, signal: AbortSignal): Promise<LanguagePage> {
  const response = await request(`${languageApi}?page=${page}&size=${size}`, { signal })
  return response.json()
}

export async function getLanguage(id: string, signal: AbortSignal): Promise<LanguageRecord> {
  const response = await request(`${languageApi}/${id}`, { signal })
  return response.json()
}

export function saveLanguage(name: string, id?: string) {
  return request(id ? `${languageApi}/${id}` : languageApi, {
    method: id ? 'PUT' : 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ name: name.trim() }),
  })
}

export function deleteLanguage(id: string) {
  return request(`${languageApi}/${id}`, { method: 'DELETE' })
}
