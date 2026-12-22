import { defineConfig } from 'vite'
import react from '@vitejs/plugin-react'

import { apiPrefix } from './src/endpoint/userService'

const backend = 'http://localhost:8080'

export default defineConfig({
  plugins: [react()],
  server: { proxy: { [apiPrefix]: backend } },
})
