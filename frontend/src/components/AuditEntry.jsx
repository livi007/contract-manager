import { format } from 'date-fns'

/**
 * A single entry in the Audit Timeline.
 * Shows: action type, timestamp, AI/Human badge, change reason, and a before/after diff.
 */
export default function AuditEntry({ entry, compact = false }) {
    const {
        actionType,
        changeTimestamp,
        userId,
        changeReason,
        isAiGenerated,
        previousValue,
        newValue,
    } = entry

    const dotClass = `audit-dot ${isAiGenerated ? 'ai' :
            actionType === 'INSERT' ? 'insert' :
                actionType === 'DELETE' || actionType === 'ARCHIVE' ? 'delete' : ''
        }`

    // Compute which fields actually changed between previousValue and newValue
    const diffKeys = getDiffKeys(previousValue, newValue)

    return (
        <div className="audit-entry">
            <div className={dotClass} title={actionType}>
                {isAiGenerated ? '⬡' : '✎'}
            </div>

            <div className="audit-body">
                <div className="audit-meta">
                    <span className="audit-action-type">{actionType}</span>
                    <span className="audit-timestamp">
                        {format(new Date(changeTimestamp), 'dd MMM yyyy, HH:mm:ss')}
                    </span>
                    {isAiGenerated
                        ? <span className="ai-badge">⬡ AI Extraction</span>
                        : <span className="human-badge">✎ Human Override</span>}
                    {userId && <span className="audit-user">by {userId.slice(0, 8)}…</span>}
                </div>

                <p className="audit-reason">"{changeReason}"</p>

                {!compact && diffKeys.length > 0 && (
                    <div className="audit-diff">
                        {diffKeys.map(key => (
                            <div key={key} className="diff-row">
                                <div className="diff-old">{key}: {stringify(previousValue?.[key])}</div>
                                <div className="diff-new">{key}: {stringify(newValue?.[key])}</div>
                            </div>
                        ))}
                    </div>
                )}

                {compact && diffKeys.length > 0 && (
                    <div className="text-muted" style={{ fontSize: '0.75rem', fontFamily: 'var(--font-mono)' }}>
                        Changed: {diffKeys.join(', ')}
                    </div>
                )}
            </div>
        </div>
    )
}

function getDiffKeys(prev, next) {
    if (!prev || !next) return []
    const keys = new Set([...Object.keys(prev), ...Object.keys(next)])
    return [...keys].filter(k =>
        JSON.stringify(prev[k]) !== JSON.stringify(next[k]) &&
        !['updatedAt', 'version'].includes(k)
    )
}

function stringify(val) {
    if (val === null || val === undefined) return '—'
    if (typeof val === 'object') return JSON.stringify(val)
    return String(val)
}
