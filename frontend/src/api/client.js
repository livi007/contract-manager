import axios from 'axios'

const api = axios.create({
    baseURL: '/api/v1',
    headers: { 'Content-Type': 'application/json' },
})

// ── Obligations ─────────────────────────────────────────────
export const getObligations = (page = 0, size = 20) =>
    api.get(`/obligations?page=${page}&size=${size}&sort=deadline,asc`).then(r => r.data)

export const getObligation = (id) =>
    api.get(`/obligations/${id}`).then(r => r.data)

export const createObligation = (payload, userId = '00000000-0000-0000-0000-000000000001') =>
    api.post(`/obligations?userId=${userId}`, payload).then(r => r.data)

export const updateObligation = (id, payload) =>
    api.patch(`/obligations/${id}`, payload).then(r => r.data)

export const archiveObligation = (id, changeReason, userId) =>
    api.delete(`/obligations/${id}`, { params: { changeReason, userId } }).then(r => r.data)

// ── AI Extraction ────────────────────────────────────────────
export const extractObligations = (contractReference, text = '') =>
    api.post('/extract', { contractReference, text }).then(r => r.data)

// ── Audit Trail ──────────────────────────────────────────────
export const getAuditHistory = (obligationId, page = 0, size = 10) =>
    api.get(`/obligations/${obligationId}/audit?page=${page}&size=${size}`).then(r => r.data)

export const getRecentAudit = (size = 20) =>
    api.get(`/obligations/audit/recent?size=${size}`).then(r => r.data)
