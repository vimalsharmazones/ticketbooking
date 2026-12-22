export async function request(path: string, options: RequestInit) {
  const response = await fetch(path, options)
  if (!response.ok) {
    const error = await response.json().catch(() => null)
    throw new Error(error?.detail || error?.message || `Request failed (${response.status}). Please try again.`)
  }
  return response
}
