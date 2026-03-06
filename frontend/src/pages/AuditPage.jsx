import { useState, useEffect } from 'react'
import { getRecentAudit } from '../api/client'
import AuditEntry from '../components/AuditEntry'

export default function AuditPage() {
    const [data, setData] = useState(null)
    const [loading, setLoading] = useState(true)

    useEffect(() => {
        getRecentAudit(30).then(setData).finally(() => setLoading(false))
    }, [])

    const entries = data?.content ?? []

    return (
        <>
            <div className="page-header">
                <h1>Global Audit Log</h1>
                <p>A forensic, append-only record of every extraction, update, and modification across all obligations.</p>
            </div>

            <div className="card">
                <div className="card-header">
                    <h2>Recent Changes</h2>
                    <div className="flex gap-sm items-center">
                        <span className="ai-badge">⬡ AI</span>
                        <span className="human-badge">✎ Human</span>
                    </div>
                </div>

                {loading ? (
                    <div className="loader-wrap"><div className="spinner" /> Loading audit log…</div>
                ) : entries.length === 0 ? (
                    <div className="empty-state">
                        <div className="icon">🔍</div>
                        <h3>No audit records yet</h3>
                        <p>Every change to an obligation will appear here with a full history.</p>
                    </div>
                ) : (
                    <div className="audit-timeline">
                        {entries.map(entry => <AuditEntry key={entry.id} entry={entry} />)}
                    </div>
                )}
            </div>
        </>
    )
}
