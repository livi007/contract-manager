import { useState } from 'react'
import { extractObligations, createObligation } from '../api/client'
import { useNavigate } from 'react-router-dom'

const SAMPLE_CONTRACTS = [
    { ref: 'CONTRACT-2026-MSA-110', desc: 'Master Services Agreement — Professional Services Scope' },
    { ref: 'CONTRACT-2026-NDA-007', desc: 'Non-Disclosure Agreement — Mutual, 2-year term' },
    { ref: 'CONTRACT-2026-SLA-055', desc: 'Service Level Agreement — 99.9% uptime commitment' },
]

export default function ExtractPage() {
    const navigate = useNavigate()
    const [mode, setMode] = useState('ai') // 'ai' | 'manual'
    const [contractRef, setContractRef] = useState('')
    const [contractText, setContractText] = useState('')
    const [manualForm, setManualForm] = useState({ contractReference: '', obligationType: '', description: '', deadline: '' })
    const [loading, setLoading] = useState(false)
    const [results, setResults] = useState(null)
    const [error, setError] = useState(null)

    const handleExtract = async () => {
        if (!contractRef.trim()) return
        setLoading(true); setError(null); setResults(null)
        try {
            const obligations = await extractObligations(contractRef.trim(), contractText.trim())
            setResults(obligations)
        } catch (e) {
            setError(e.response?.data?.detail ?? 'Extraction failed. Is the backend running?')
        } finally {
            setLoading(false)
        }
    }

    const handleManualCreate = async () => {
        if (!manualForm.contractReference.trim()) return
        setLoading(true); setError(null); setResults(null)
        try {
            const ob = await createObligation(manualForm)
            setResults([ob])
        } catch (e) {
            setError(e.response?.data?.detail ?? 'Creation failed.')
        } finally {
            setLoading(false)
        }
    }

    const useSampleContract = (sample) => {
        setContractRef(sample.ref)
        setContractText(sample.desc)
    }

    return (
        <>
            <div className="page-header">
                <h1>Contract Extraction</h1>
                <p>Trigger the AI extraction pipeline or manually create a new obligation.</p>
            </div>

            {/* Mode Toggle */}
            <div className="flex gap-sm" style={{ marginBottom: 24 }}>
                <button className={`btn ${mode === 'ai' ? 'btn-primary' : 'btn-ghost'}`} onClick={() => setMode('ai')}>
                    ⬡ AI Extraction
                </button>
                <button className={`btn ${mode === 'manual' ? 'btn-primary' : 'btn-ghost'}`} onClick={() => setMode('manual')}>
                    ✎ Manual Create
                </button>
            </div>

            {mode === 'ai' ? (
                <div className="card">
                    <div className="card-header"><h2>AI Extraction Pipeline</h2></div>
                    <div style={{ padding: 24, display: 'flex', flexDirection: 'column', gap: 16 }}>
                        {/* Sample contract quick-fill */}
                        <div>
                            <div className="text-muted" style={{ fontSize: '0.75rem', marginBottom: 8, textTransform: 'uppercase', letterSpacing: '1px' }}>Quick-fill sample contract</div>
                            <div className="flex gap-sm" style={{ flexWrap: 'wrap' }}>
                                {SAMPLE_CONTRACTS.map(s => (
                                    <button key={s.ref} className="btn btn-ghost" style={{ fontSize: '0.75rem' }} onClick={() => useSampleContract(s)}>
                                        {s.ref}
                                    </button>
                                ))}
                            </div>
                        </div>

                        <div>
                            <label style={{ fontSize: '0.8rem', color: '#6A7F94', display: 'block', marginBottom: 6 }}>Contract Reference *</label>
                            <input
                                value={contractRef}
                                onChange={e => setContractRef(e.target.value)}
                                placeholder="e.g. CONTRACT-2026-MSA-110"
                                style={{
                                    width: '100%', background: 'var(--color-surface-2)', border: '1px solid var(--color-border)',
                                    borderRadius: 6, color: '#E8EDF2', fontFamily: 'var(--font-mono)', fontSize: '0.875rem',
                                    padding: '10px 14px', outline: 'none'
                                }}
                            />
                        </div>
                        <div>
                            <label style={{ fontSize: '0.8rem', color: '#6A7F94', display: 'block', marginBottom: 6 }}>Contract Text (optional — pasted from document)</label>
                            <textarea
                                value={contractText}
                                onChange={e => setContractText(e.target.value)}
                                rows={5}
                                placeholder="Paste raw contract text here. The AI pipeline will extract obligations, deadlines, parties, and clause references..."
                                style={{
                                    width: '100%', background: 'var(--color-surface-2)', border: '1px solid var(--color-border)',
                                    borderRadius: 6, color: '#E8EDF2', fontFamily: 'var(--font-body)', fontSize: '0.875rem',
                                    padding: '10px 14px', outline: 'none', resize: 'vertical'
                                }}
                            />
                        </div>
                        <div>
                            <button className="btn btn-primary" onClick={handleExtract} disabled={loading || !contractRef.trim()}>
                                {loading ? <><div className="spinner" style={{ width: 14, height: 14, borderWidth: 2 }} /> Extracting…</> : '⬡ Run AI Extraction'}
                            </button>
                        </div>
                    </div>
                </div>
            ) : (
                <div className="card">
                    <div className="card-header"><h2>Manual Obligation Creation</h2></div>
                    <div style={{ padding: 24, display: 'flex', flexDirection: 'column', gap: 16 }}>
                        {[
                            { key: 'contractReference', label: 'Contract Reference *', placeholder: 'CONTRACT-2026-XXX-000' },
                            { key: 'obligationType', label: 'Obligation Type', placeholder: 'Payment / Delivery / Compliance…' },
                            { key: 'deadline', label: 'Deadline', placeholder: 'YYYY-MM-DD', type: 'date' },
                        ].map(f => (
                            <div key={f.key}>
                                <label style={{ fontSize: '0.8rem', color: '#6A7F94', display: 'block', marginBottom: 6 }}>{f.label}</label>
                                <input
                                    type={f.type ?? 'text'}
                                    value={manualForm[f.key]}
                                    onChange={e => setManualForm(p => ({ ...p, [f.key]: e.target.value }))}
                                    placeholder={f.placeholder}
                                    style={{
                                        width: '100%', background: 'var(--color-surface-2)', border: '1px solid var(--color-border)',
                                        borderRadius: 6, color: '#E8EDF2', fontFamily: 'var(--font-body)', fontSize: '0.875rem',
                                        padding: '10px 14px', outline: 'none', colorScheme: 'dark'
                                    }}
                                />
                            </div>
                        ))}
                        <div>
                            <label style={{ fontSize: '0.8rem', color: '#6A7F94', display: 'block', marginBottom: 6 }}>Description</label>
                            <textarea
                                rows={3}
                                value={manualForm.description}
                                onChange={e => setManualForm(p => ({ ...p, description: e.target.value }))}
                                placeholder="Describe the obligation in full legal context…"
                                style={{
                                    width: '100%', background: 'var(--color-surface-2)', border: '1px solid var(--color-border)',
                                    borderRadius: 6, color: '#E8EDF2', fontFamily: 'var(--font-body)', fontSize: '0.875rem',
                                    padding: '10px 14px', outline: 'none', resize: 'vertical'
                                }}
                            />
                        </div>
                        <button className="btn btn-primary" onClick={handleManualCreate} disabled={loading || !manualForm.contractReference.trim()}>
                            {loading ? 'Saving…' : '✎ Create Obligation'}
                        </button>
                    </div>
                </div>
            )}

            {/* Error */}
            {error && (
                <div style={{ marginTop: 24, background: 'rgba(139,0,0,0.15)', border: '1px solid var(--color-breached-t)', borderRadius: 8, padding: 16, color: 'var(--color-breached-t)' }}>
                    ⚠ {error}
                </div>
            )}

            {/* Results */}
            {results && results.length > 0 && (
                <div style={{ marginTop: 24 }}>
                    <div className="card-header" style={{ marginBottom: 12 }}>
                        <h2 style={{ color: 'var(--color-completed-t)', fontSize: '1rem' }}>
                            ✓ {results.length} obligation{results.length > 1 ? 's' : ''} created successfully
                        </h2>
                    </div>
                    <div style={{ display: 'flex', flexDirection: 'column', gap: 10 }}>
                        {results.map(ob => (
                            <div key={ob.id} className="card" style={{ padding: 16, cursor: 'pointer' }} onClick={() => navigate(`/obligations/${ob.id}`)}>
                                <div className="flex items-center justify-between">
                                    <div>
                                        <div className="mono text-accent" style={{ fontSize: '0.8rem', marginBottom: 4 }}>{ob.contractReference}</div>
                                        <div style={{ fontSize: '0.875rem', color: '#C8D8E8' }}>{ob.description?.slice(0, 100)}…</div>
                                    </div>
                                    <span className={`badge ${ob.status}`}>{ob.status}</span>
                                </div>
                            </div>
                        ))}
                    </div>
                </div>
            )}
        </>
    )
}
