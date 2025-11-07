import { StrictMode } from 'react'
import { createRoot } from 'react-dom/client'
import './index.css'

localStorage.setItem("userId", 1);

import App from './App.jsx'

createRoot(document.getElementById('root')).render(
  <StrictMode>
    <App />
  </StrictMode>,
)
