// Valores do Auth0 e da API. Sobrescreva em frontend-lexguard/.env (veja .env.example).
export const config = {
  auth0Domain: import.meta.env.VITE_AUTH0_DOMAIN ?? "dev-0tb2ewpdmqns1fkn.us.auth0.com",
  auth0ClientId: import.meta.env.VITE_AUTH0_CLIENT_ID ?? "HDzEmls8SlCceIQR6jSsXNECtvKhFtAP",
  // Identificador da API no Auth0: sem ele o token não é um JWT e o backend recusa (401)
  auth0Audience: import.meta.env.VITE_AUTH0_AUDIENCE,
  apiUrl: (import.meta.env.VITE_API_URL ?? "http://localhost:8085").replace(/\/$/, ""),
};
