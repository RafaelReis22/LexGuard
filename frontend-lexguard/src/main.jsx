import React from 'react'
import ReactDOM from 'react-dom/client'
import { Auth0Provider } from '@auth0/auth0-react'
import App from './App.jsx'
import './index.css'

// Utilizei a minha perspicácia na imagem que você enviou antes para copiar o 
// seu Client ID do "Default App" para já entregar plugado para você!
const domain = "dev-0tb2ewpdmqns1fkn.us.auth0.com";
const clientId = "HDzEmls8SlCceIQR6jSsXNECtvKhFtAP"; // <-- COLE O SEU CLIENT ID AQUI DENTRO DAS ASPAS

ReactDOM.createRoot(document.getElementById('root')).render(
  <React.StrictMode>
    <Auth0Provider
      domain={domain}
      clientId={clientId}
      authorizationParams={{
        redirect_uri: window.location.origin
      }}
    >
      <App />
    </Auth0Provider>
  </React.StrictMode>,
)
