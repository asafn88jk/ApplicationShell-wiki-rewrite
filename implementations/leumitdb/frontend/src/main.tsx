import React from 'react'
import { createRoot } from 'react-dom/client'
import { App } from './clients/leumitdb/app/App'
import './styles.css'

// Product readiness registry markers mirror concrete Management, Connections, Metadata, and Virtual Database contributions.

const rootElement = document.getElementById('root')

if (rootElement) {
  createRoot(rootElement).render(
    <React.StrictMode>
      <App />
    </React.StrictMode>,
  )
}

export { App }
