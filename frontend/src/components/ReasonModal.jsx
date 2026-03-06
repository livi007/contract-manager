import { useState } from 'react'

/**
 * Mandatory "Change Reason" modal.
 * Blocks submission until the user provides a non-empty justification.
 * This enforces the audit trail policy at the UI layer.
 */
export default function ReasonModal({ title, description, saving, onSubmit, onCancel }) {
    const [reason, setReason] = useState('')

    const handleSubmit = (e) => {
        e.preventDefault()
        if (reason.trim().length < 10) return
        onSubmit(reason.trim())
    }

    return (
        <div className="modal-overlay" onClick={onCancel}>
            <div className="modal" onClick={e => e.stopPropagation()}>
                <h3>⚖ {title}</h3>
                <p>{description}</p>

                <form onSubmit={handleSubmit}>
                    <textarea
                        autoFocus
                        placeholder="e.g. Contractual amendment signed on 2026-03-05. Legal Ref: AMD-2026-001."
                        value={reason}
                        onChange={e => setReason(e.target.value)}
                        maxLength={500}
                    />
                    <div style={{ fontSize: '0.75rem', color: '#4A5A6A', marginTop: 6, textAlign: 'right' }}>
                        {reason.length}/500 · minimum 10 characters
                    </div>

                    <div className="modal-actions">
                        <button type="button" className="btn btn-ghost" onClick={onCancel} disabled={saving}>
                            Cancel
                        </button>
                        <button
                            type="submit"
                            className="btn btn-primary"
                            disabled={saving || reason.trim().length < 10}
                        >
                            {saving ? 'Saving…' : 'Confirm Override'}
                        </button>
                    </div>
                </form>
            </div>
        </div>
    )
}
