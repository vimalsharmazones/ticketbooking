import { venueApi } from './src/endpoint/venueService'
import { defineConfig } from 'vite'
import react from '@vitejs/plugin-react'

import { apiPrefix } from './src/endpoint/userService'
import { categoryApi, eventApi, languageApi } from './src/endpoint/eventService'

const eventBackend = 'http://localhost:8081'
const backend = 'http://localhost:8080'

export default defineConfig({
  plugins: [react()],
  server: { proxy: {
    [venueApi]: 'http://localhost:8082',
    [languageApi]: eventBackend,
    [categoryApi]: eventBackend,
    [eventApi]: eventBackend,
    [apiPrefix]: backend,
  } },
})
