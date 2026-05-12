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

export const updateToken = () => {
  return new Promise((resolve, reject) => {
    keycloak.updateToken(30)
      .then(() => resolve(keycloak.token))
      .catch(() => {
        keycloak.login()
        reject()
      })
  })
}

export const logout = () => {
  keycloak.logout()
}

export const getToken = () => keycloak.token

export const getUserProfile = () => {
  const clientId = import.meta.env.VITE_KEYCLOAK_CLIENT_ID || 'ea-client'
  const realmRoles = keycloak.realmAccess?.roles || []
  const clientRoles = keycloak.resourceAccess?.[clientId]?.roles || []
  
  return {
    name: keycloak.tokenParsed?.preferred_username || keycloak.tokenParsed?.name || 'User',
    roles: [...realmRoles, ...clientRoles]
  }
}

export const hasRole = (role) => {
  return keycloak.hasRealmRole(role) || keycloak.hasResourceRole(role)
}

export default keycloak