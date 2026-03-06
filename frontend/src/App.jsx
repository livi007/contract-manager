import { Routes, Route, NavLink } from 'react-router-dom'
import DashboardPage from './pages/DashboardPage'
import AuditPage from './pages/AuditPage'
import ExtractPage from './pages/ExtractPage'
import ObligationDetailPage from './pages/ObligationDetailPage'

const NAV = [
    { to: '/', label: '⬡  Dashboard', end: true },
    { to: '/extract', label: '✦  Extract / Create' },
    { to: '/audit', label: '⏱  Audit Log' },
]

export default function App() {
    return (
        <div className="app-shell">
            {/* Top Bar */}
            <header className="topbar">
                <div className="topbar-logo">ACOMS <span>/ Contract Monitor</span></div>
                <div className="flex gap-sm items-center">
                    <span className="text-muted" style={{ fontSize: '0.8rem' }}>Enterprise · LegalTech</span>
                    <span className="badge PENDING" style={{ fontSize: '0.65rem' }}>LIVE</span>
                </div>
            </header>

            {/* Sidebar */}
            <nav className="sidebar">
                <div className="sidebar-section-label">Navigation</div>
                {NAV.map(({ to, label, end }) => (
                    <NavLink
                        key={to}
                        to={to}
                        end={end}
                        className={({ isActive }) => `sidebar-link${isActive ? ' active' : ''}`}
                    >
                        {label}
                    </NavLink>
                ))}
                <div className="sidebar-section-label" style={{ marginTop: 'auto' }}>System</div>
                <a className="sidebar-link" href="#">⚙  Settings</a>
                <a className="sidebar-link" href="#">？  Docs</a>
            </nav>

            {/* Main */}
            <main className="main-content">
                <Routes>
                    <Route path="/" element={<DashboardPage />} />
                    <Route path="/extract" element={<ExtractPage />} />
                    <Route path="/audit" element={<AuditPage />} />
                    <Route path="/obligations/:id" element={<ObligationDetailPage />} />
                </Routes>
            </main>
        </div>
    )
}
