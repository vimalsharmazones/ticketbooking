import { addressTypes, genders } from '../UTIL/constant'
import { userApi } from '../endpoint/userService'
import { request } from './request'

interface Address {
  addressLine1: string
  addressLine2: string | null
  city: string
  state: string
  pinCode: string | null
  addressType: typeof addressTypes[number]
}

export interface Profile {
  fullName: string
  email: string
  gender: typeof genders[number]
  phoneNumber: string | null
  dateOfBirth: string | null
  age: number | null
  address: Address
}

export interface User extends Profile {
  id: string
  createdAt: string
}

export interface UserPage {
  content: User[]
  page: { size: number, number: number, totalElements: number, totalPages: number }
}

export async function listUsers(pageIndex: number, size: number, signal: AbortSignal): Promise<UserPage> {
  // The API accepts one-based pages and returns zero-based page metadata.
  const response = await request(userApi.page(pageIndex + 1, size), { signal })
  return response.json()
}

export function saveUser(change: { id: string, profile: Profile } | { profile: Profile, password: string }) {
  const editing = 'id' in change
  return request(editing ? userApi.byId(change.id) : userApi.base, {
    method: editing ? 'PUT' : 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(editing ? change.profile : { ...change.profile, password: change.password }),
  })
}

export function deleteUser(id: string) {
  return request(userApi.byId(id), { method: 'DELETE' })
}
