import { venueApi } from '../endpoint/venueService'
import { request } from './request'

export const venueTypes = ['CINEMA', 'THEATRE', 'STADIUM', 'CONCERT_HALL', 'CONVENTION_CENTER', 'OPEN_AIR'] as const

export interface VenueInput {
  name: string
  description: string
  venueType: typeof venueTypes[number]
  venueAddress: {
    addressLine1: string
    addressLine2: string | null
    city: string
    state: string
    pinCode: string | null
  }
  contactNumber: string | null
  email: string
  active: boolean
}

export interface VenueRecord extends VenueInput {
  id: string
}

export interface VenuePage {
  content: VenueRecord[]
  page: { totalPages: number; totalElements: number }
}

export async function listVenues(page: number, size: number, signal: AbortSignal): Promise<VenuePage> {
  const response = await request(`${venueApi}?page=${page}&size=${size}`, { signal })
  return response.json()
}

export async function getVenue(id: string, signal: AbortSignal): Promise<VenueRecord> {
  const response = await request(`${venueApi}/${id}`, { signal })
  return response.json()
}

export function saveVenue(input: VenueInput, id?: string) {
  return request(id ? `${venueApi}/${id}` : venueApi, {
    method: id ? 'PUT' : 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(input),
  })
}

export function deleteVenue(id: string) {
  return request(`${venueApi}/${id}`, { method: 'DELETE' })
}
