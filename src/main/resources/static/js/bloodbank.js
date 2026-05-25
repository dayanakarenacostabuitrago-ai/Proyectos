/* ============================================================
   bloodbank.js — Utilidades compartidas
   Usado por todas las vistas Thymeleaf
   ============================================================ */

/**
 * Wrapper de fetch para la API REST.
 * Lanza error si la respuesta no es 2xx.
 */
async function apiFetch(url, options = {}) {
  const res = await fetch(url, {
    headers: { 'Content-Type': 'application/json', ...options.headers },
    ...options
  });
  if (!res.ok) {
    const err = await res.json().catch(() => ({}));
    const ex = new Error(err.mensaje || err.error || `HTTP ${res.status}`);
    ex.status = res.status;
    ex.data   = err;
    throw ex;
  }
  // 204 No Content
  if (res.status === 204) return null;
  return res.json();
}

/* ============================================================
   Sistema de Toasts
   Uso: toast('success'|'error'|'warning'|'info', 'Título', 'Mensaje')
   ============================================================ */
const TOAST_ICONS = {
  success: '✅',
  error:   '❌',
  warning: '⚠️',
  info:    'ℹ️'
};

function toast(type, title, message, duration = 4500) {
  const container = document.getElementById('toast-container');
  if (!container) return;

  const id = 'toast-' + Date.now();
  const el = document.createElement('div');
  el.id        = id;
  el.className = `toast ${type}`;
  el.style.position = 'relative';
  el.innerHTML = `
    <span class="toast-icon">${TOAST_ICONS[type] || 'ℹ️'}</span>
    <div class="toast-body">
      <div class="toast-title">${title}</div>
      ${message ? `<div class="toast-msg">${message}</div>` : ''}
    </div>
    <button class="toast-close" onclick="dismissToast('${id}')">✕</button>
    <div class="toast-progress"></div>
  `;
  container.appendChild(el);

  setTimeout(() => dismissToast(id), duration);
}

function dismissToast(id) {
  const el = document.getElementById(id);
  if (!el) return;
  el.classList.add('toast-dismiss');
  setTimeout(() => el.remove(), 300);
}