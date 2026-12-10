export const BLOOD_GROUPS = ['A_POS', 'A_NEG', 'B_POS', 'B_NEG', 'AB_POS', 'AB_NEG', 'O_POS', 'O_NEG'];
export const COMPONENT_TYPES = ['PRBC', 'WHOLE_BLOOD', 'PLASMA', 'PLATELETS', 'CRYOPRECIPITATE'];

export function formatBloodGroup(bg) {
  if (!bg) return '';
  return bg.replace('_POS', '+').replace('_NEG', '-');
}

export function formatDateTime(value) {
  if (!value) return '—';
  return new Date(value).toLocaleString();
}

export function formatDate(value) {
  if (!value) return '—';
  return new Date(value).toLocaleDateString();
}

export function getCountdownText(deadlineStr) {
  if (!deadlineStr) return '—';
  const diffMs = new Date(deadlineStr).getTime() - Date.now();
  if (diffMs <= 0) return 'Deadline Passed';
  const mins = Math.floor(diffMs / 60000);
  const hrs = Math.floor(mins / 60);
  const remMins = mins % 60;
  return `${hrs}h ${remMins}m left`;
}

export function extractApiError(err, fallback = 'Something went wrong') {
  if (!err) return fallback;
  if (err.code === 'ECONNABORTED') {
    return 'Request timed out while waiting for the server. If the server is waking up, please wait a moment and try again.';
  }
  const response = err.response;
  if (!response) {
    return err.message
      ? `Unable to reach the server (${err.message}). Please check your connection or backend status.`
      : fallback;
  }
  const data = response.data;
  if (typeof data === 'string') {
    const trimmed = data.trim();
    if (!trimmed || trimmed.startsWith('<')) {
      return `Server returned HTTP ${response.status} ${response.statusText || ''}`.trim();
    }
    return trimmed;
  }
  if (!data || typeof data !== 'object') {
    return `Server returned HTTP ${response.status} ${response.statusText || ''}`.trim() || fallback;
  }
  if (data.fieldErrors && Object.keys(data.fieldErrors).length > 0) {
    return Object.entries(data.fieldErrors)
      .map(([k, v]) => `${k}: ${v}`)
      .join(' | ');
  }
  return data.message || fallback;
}
