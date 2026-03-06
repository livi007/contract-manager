import { useState, useEffect } from 'react'
import { useParams, useNavigate } from 'react-router-dom'
import { getObligation, getAuditHistory, updateObligation } from '../api/client'
import { format } from 'date-fns'
import AuditEntry from '../components/AuditEntry'
import ReasonModal from '../components/ReasonModal'

export default function ObligationDetailPage() {
    const { id } = useParams()
    const navigate = useNavigate()
    const [obligation, setObligation] = useState(null)
    const [audit, setAudit] = useState([])
    const [loading, setLoading] = useState(true)
    const [modalOpen, setModalOpen] = useState(false)
    const [pendingStatus, setPendingStatus] = useState(null)
    const [saving, setSaving] = useState(false)

    const load = () => {
        Promise.all([getObligation(id), getAuditHistory(id)])
            .then(([obs, aud]) => {
                setObligation(obs)
                setAudit(aud.content ?? [])
            })
            .finally(() => setLoading(false))
    }

    useEffect(() => { load() }, [id])

    const onStatusClick = (status) => {
        setPendingStatus(status)
        setModalOpen(true)
    }

    const onReasonSubmit = async (changeReason) => {
        setSaving(true)
        try {
            await updateObligation(id, {
                status: pendingStatus,
                changeReason,
                userId: '00000000-0000-0000-0000-000000000001', // placeholder — replace with auth context
            })
            setModalOpen(false)
            load()
        } finally {
            setSaving(false)
        }
    }

    const STATUS_OPTIONS = ['PENDING', 'IN_PROGRESS', 'COMPLETED', 'BREACHED']

    if (loading) return <div className="loader-wrap"><div className="spinner" /> Loading…</div>
    if (!obligation) return <div className="empty-state"><h3>Obligation not found.</h3></div>

    return (
        <>
            {/* Header */}
            <div className="page-header flex items-center justify-between" style={{ marginBottom: 0 }}>
                <div>
                    <button className="btn btn-ghost" style={{ marginBottom: 12 }} onClick={() => navigate('/')}>
                        ← Back to Dashboard
                    </button>
                    <h1>{obligation.contractReference}</h1>
                    <p>{obligation.obligationType ?? 'Obligation'} · Version {obligation.version}</p>
                </div>
                <span className={`badge ${obligation.status}`} style={{ fontSize: '0.85rem', padding: '6px 16px' }}>
                    {obligation.status.replace('_', ' ')}
                </span>
            </div>

            <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: 24, marginTop: 32 }}>
                {/* Obligation Detail Card */}
                <div className="card">
                    <div className="card-header"><h2>Details</h2></div>
                    <div style={{ padding: '16px 24px', display: 'flex', flexDirection: 'column', gap: 16 }}>
                        <DetailRow label="Description" value={obligation.description} />
                        <DetailRow label="Deadline" value={obligation.deadline
                            ? format(new Date(obligation.deadline), 'dd MMMM yyyy') : '—'} />
                        <DetailRow label="Created" value={
                            format(new Date(obligation.createdAt), 'dd MMM yyyy, HH:mm')} />
                        <DetailRow label="Last Updated" value={
                            format(new Date(obligation.updatedAt), 'dd MMM yyyy, HH:mm')} />
                    </div>

                    {/* Manual override actions */}
                    <div style={{ padding: '0 24px 24px', borderTop: '1px solid var(--color-border)', paddingTop: 16 }}>
                        <div className="text-muted" style={{ fontSize: '0.75rem', marginBottom: 10, letterSpacing: '0.5px', textTransform: 'uppercase' }}>
                            Manual Override
                        </div>
                        <div className="flex gap-sm" style={{ flexWrap: 'wrap' }}>
                            {STATUS_OPTIONS.filter(s => s !== obligation.status).map(s => (
                                <button key={s} className="btn btn-ghost" style={{ fontSize: '0.75rem' }}
                                    onClick={() => onStatusClick(s)}>
                                    → {s.replace('_', ' ')}
                                </button>
                            ))}
                        </div>
                    </div>
                </div>

                {/* Audit Timeline */}
                <div className="card">
                    <div className="card-header">
                        <h2>Audit Trail</h2>
                        <span className="text-muted" style={{ fontSize: '0.8rem' }}>{audit.length} events</span>
                    </div>
                    {audit.length === 0 ? (
                        <div className="empty-state" style={{ padding: 40 }}>
                            <div className="icon">⏱</div>
                            <h3>No changes recorded</h3>
                        </div>
                    ) : (
                        <div className="audit-timeline">
                            {audit.map(entry => <AuditEntry key={entry.id} entry={entry} compact />)}
                        </div>
                    )}
                </div>
            </div>

            {/* Reason Modal */}
            {modalOpen && (
                <ReasonModal
                    title={`Override Status → ${pendingStatus?.replace('_', ' ')}`}
                    description="As a manual override, you are required to provide a justification. This will be recorded in the audit trail."
                    saving={saving}
                    onSubmit={onReasonSubmit}
                    onCancel={() => setModalOpen(false)}
                />
            )}
        </>
    )
}

function DetailRow({ label, value }) {
    return (
        <div>
            <div style={{ fontSize: '0.7rem', textTransform: 'uppercase', letterSpacing: '1px', color: '#4A5A6A', marginBottom: 4 }}>{label}</div>
            <div style={{ color: '#C8D8E8' }}>{value ?? '—'}</div>
        </div>
    )
}
