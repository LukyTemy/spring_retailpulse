import Keycloak from 'keycloak-js'

const keycloak = new Keycloak({
  url: import.meta.env.VITE_KEYCLOAK_URL || 'http://localhost:8091',
  realm: import.meta.env.VITE_KEYCLOAK_REALM || 'EA',
  clientId: import.meta.env.VITE_KEYCLOAK_CLIENT_ID || 'spring-app-client'
})

export const initAuth = (onAuthenticated) => {
  keycloak.init({ onLoad: 'login-required', checkLoginIframe: false })
    .then((authenticated) => {
      if (authenticated) {
        onAuthenticated()
      } else {
        window.location.reload()
      }
    })
    .catch((error) => {
      console.error(error)
    })
}

export const logout = () => {
  keycloak.logout()
}

export const getToken = () => keycloak.token

export default keycloak