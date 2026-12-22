import { roleApi } from '../endpoint/userService'
import { request } from './request'

export interface Role {
  id: string
  name: string
  description: string
}

export async function listRoles(signal: AbortSignal): Promise<Role[]> {
  const response = await request(roleApi.base, { signal })
  return response.json()
}
