import { useState, useEffect } from 'react'
import { useNavigate } from 'react-router-dom'
import { getObligations } from '../api/client'
import { format } from 'date-fns'

const STATUS_ORDER = ['BREACHED', 'PENDING', 'IN_PROGRESS', 'COMPLETED', 'ARCHIVED']

export default function DashboardPage() {
    const [data, setData] = useState(null)
    const [loading, setLoading] = useState(true)
    const navigate = useNavigate()

    useEffect(() => {
        getObligations(0, 50)
            .then(setData)
            .finally(() => setLoading(false))
    }, [])

    const obligations = data?.content ?? []

    const stats = {
        total: obligations.length,
        breached: obligations.filter(o => o.status === 'BREACHED').length,
        pending: obligations.filter(o => o.status === 'PENDING').length,
        completed: obligations.filter(o => o.status === 'COMPLETED').length,
    }

    return (
        <>
            <div className="page-header">
                <h1>Obligation Dashboard</h1>
                <p>Track, monitor, and manage all AI-extracted contract obligations in real-time.</p>
            </div>

            {/* Stats Row */}
            <div className="stats-row">
                <div className="stat-card">
                    <div className="stat-card-label">Total</div>
                    <div className="stat-card-value accent">{loading ? '—' : stats.total}</div>
                </div>
                <div className="stat-card">
                    <div className="stat-card-label">Breached</div>
                    <div className="stat-card-value danger">{loading ? '—' : stats.breached}</div>
                </div>
                <div className="stat-card">
                    <div className="stat-card-label">Pending</div>
                    <div className="stat-card-value warn">{loading ? '—' : stats.pending}</div>
                </div>
                <div className="stat-card">
                    <div className="stat-card-label">Completed</div>
                    <div className="stat-card-value success">{loading ? '—' : stats.completed}</div>
                </div>
            </div>

            {/* Obligations Table */}
            <div className="card">
                <div className="card-header">
                    <h2>All Obligations</h2>
                    <span className="text-muted" style={{ fontSize: '0.8rem' }}>Click a row to view audit history</span>
                </div>
                <div className="table-wrap">
                    {loading ? (
                        <div className="loader-wrap"><div className="spinner" /> Loading obligations…</div>
                    ) : obligations.length === 0 ? (
                        <div className="empty-state">
                            <div className="icon">📄</div>
                            <h3>No obligations yet</h3>
                            <p>Obligations will appear here once the AI extraction pipeline runs on a contract.</p>
                        </div>
                    ) : (
                        <table>
                            <thead>
                                <tr>
                                    <th>Reference</th>
                                    <th>Type</th>
                                    <th>Description</th>
                                    <th>Status</th>
                                    <th>Deadline</th>
                                    <th>Version</th>
                                </tr>
                            </thead>
                            <tbody>
                                {obligations
                                    .sort((a, b) => STATUS_ORDER.indexOf(a.status) - STATUS_ORDER.indexOf(b.status))
                                    .map(o => (
                                        <tr key={o.id} onClick={() => navigate(`/obligations/${o.id}`)}>
                                            <td className="mono text-accent" style={{ fontSize: '0.8rem' }}>{o.contractReference}</td>
                                            <td>{o.obligationType ?? '—'}</td>
                                            <td style={{ maxWidth: 260, overflow: 'hidden', textOverflow: 'ellipsis', whiteSpace: 'nowrap' }}>
                                                {o.description ?? '—'}
                                            </td>
                                            <td><span className={`badge ${o.status}`}>{o.status.replace('_', ' ')}</span></td>
                                            <td className="mono" style={{ fontSize: '0.8rem' }}>
                                                {o.deadline ? format(new Date(o.deadline), 'dd MMM yyyy') : '—'}
                                            </td>
                                            <td className="mono text-muted" style={{ fontSize: '0.8rem' }}>v{o.version}</td>
                                        </tr>
                                    ))}
                            </tbody>
                        </table>
                    )}
                </div>
            </div>
        </>
    )
}
