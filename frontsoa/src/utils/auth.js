const TOKEN_KEY = 'bearer_token';
const POSITION_KEY_PREFIX = 'tour_execution_id_';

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

export const clearToken = () => {
  sessionStorage.removeItem(TOKEN_KEY);
  Object.keys(sessionStorage)
    .filter((key) => key.startsWith(POSITION_KEY_PREFIX))
    .forEach((key) => sessionStorage.removeItem(key));
};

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

export const isTourist = () => getUserRoles().includes('tourist');

export const isAdmin = () => getUserRoles().includes('admin');

export const getAuthState = () => {
  const token = getToken();
  const roles = getUserRoles(token);

  return {
    token,
    roles,
    isLoggedIn: Boolean(token),
    isGuide: roles.includes('guide'),
    isTourist: roles.includes('tourist'),
    isAdmin: roles.includes('admin'),
  };
};

export const getAuthHeader = () => {
  const token = getToken();
  return token ? { Authorization: `Bearer ${token}` } : {};
};
