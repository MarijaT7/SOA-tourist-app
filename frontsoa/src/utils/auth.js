const TOKEN_KEY = 'bearer_token';

const decodeBase64Url = (value) => {
  if (!value) return '';
  const normalized = value.replace(/-/g, '+').replace(/_/g, '/');
  const padded = normalized.padEnd(Math.ceil(normalized.length / 4) * 4, '=');

  try {
    return atob(padded);
  } catch {
    return '';
  }
};

export const parseJwt = (token) => {
  if (!token) return null;
  const parts = token.split('.');
  if (parts.length < 2) return null;

  try {
    const payload = decodeBase64Url(parts[1]);
    return JSON.parse(payload);
  } catch {
    return null;
  }
};

export const getToken = () => sessionStorage.getItem(TOKEN_KEY);

export const clearToken = () => sessionStorage.removeItem(TOKEN_KEY);

export const getUserRoles = (token = getToken()) => {
  const payload = parseJwt(token);
  if (!payload) return [];

  const raw = payload.role || payload.roles || payload.authorities || payload.authority;
  if (!raw) return [];

  if (Array.isArray(raw)) {
    return raw.map((value) => String(value).toLowerCase());
  }

  return [String(raw).toLowerCase()];
};

export const isLoggedIn = () => Boolean(getToken());

export const isGuide = () => getUserRoles().includes('guide');

export const getAuthState = () => {
  const token = getToken();
  const roles = getUserRoles(token);

  return {
    token,
    roles,
    isLoggedIn: Boolean(token),
    isGuide: roles.includes('guide'),
  };
};

export const getAuthHeader = () => {
  const token = getToken();
  return token ? { Authorization: `Bearer ${token}` } : {};
};
