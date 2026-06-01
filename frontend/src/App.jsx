import { useState, useEffect, useCallback } from 'react'
import './App.css'

const API_BASE = import.meta.env.VITE_API_BASE || 'http://localhost:8080/api/logs'

function formatDate(isoString) {
  if (!isoString) return '—'
  const d = new Date(isoString)
  return d.toLocaleString(undefined, {
    year: 'numeric',
    month: 'short',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit',
    second: '2-digit',
  })
}

export default function App() {
  const [logs, setLogs] = useState([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState(null)
  const [userFilter, setUserFilter] = useState('')
  const [appFilter, setAppFilter] = useState('')
  const [activeFilter, setActiveFilter] = useState('')

  const fetchLogs = useCallback(async (user, app) => {
    setLoading(true)
    setError(null)

    let url = API_BASE
    if (user && app) {
      url = `${API_BASE}/app/${encodeURIComponent(app)}/user/${encodeURIComponent(user)}`
    } else if (user) {
      url = `${API_BASE}/user/${encodeURIComponent(user)}`
    } else if (app) {
      url = `${API_BASE}/app/${encodeURIComponent(app)}`
    }

    try {
      const res = await fetch(url)
      if (!res.ok) throw new Error(`Server returned ${res.status}`)
      const data = await res.json()
      setLogs(Array.isArray(data) ? data : [])
    } catch (err) {
      setError(err.message)
      setLogs([])
    } finally {
      setLoading(false)
    }
  }, [])

  // Initial load
  useEffect(() => {
    fetchLogs('', '')
  }, [fetchLogs])

  const handleSearch = () => {
    const filterLabel = userFilter
      ? `user: "${userFilter}"`
      : appFilter
        ? `app: "${appFilter}"`
        : ''
    setActiveFilter(filterLabel)
    fetchLogs(userFilter, appFilter)
  }

  const handleReset = () => {
    setUserFilter('')
    setAppFilter('')
    setActiveFilter('')
    fetchLogs('', '')
  }

  const handleFlag = async (id, currentFlag) => {
    try {
      const res = await fetch(`${API_BASE}/flag/${id}`, { method: 'POST' })
      if (res.ok) {
        setLogs((prev) =>
          prev.map((log) => (log.id === id ? { ...log, flagged: !currentFlag } : log))
        )
      }
    } catch {
      // silently fail for flag toggle
    }
  }

  const handleKeyDown = (e) => {
    if (e.key === 'Enter') handleSearch()
  }

  return (
    <div className="app">
      <header className="header">
        <h1>📋 LogDB Viewer</h1>
        <p>Search and inspect application session logs</p>
      </header>

      {/* Search Panel */}
      <div className="search-panel">
        <div className="search-field">
          <label htmlFor="user-search">User</label>
          <input
            id="user-search"
            type="text"
            placeholder="e.g. alice"
            value={userFilter}
            onChange={(e) => setUserFilter(e.target.value)}
            onKeyDown={handleKeyDown}
          />
        </div>
        <div className="search-field">
          <label htmlFor="app-search">App</label>
          <input
            id="app-search"
            type="text"
            placeholder="e.g. web"
            value={appFilter}
            onChange={(e) => setAppFilter(e.target.value)}
            onKeyDown={handleKeyDown}
          />
        </div>
        <div className="search-actions">
          <button className="btn btn-primary" onClick={handleSearch}>
            Search
          </button>
          <button className="btn btn-secondary" onClick={handleReset}>
            Reset
          </button>
        </div>
      </div>

      {/* Error Banner */}
      {error && (
        <div className="error-banner">
          <span>⚠️</span> {error}
        </div>
      )}

      {/* Stats Bar */}
      <div className="stats-bar">
        <span>
          {loading ? (
            <span className="spinner" />
          ) : (
            `${logs.length} log entr${logs.length === 1 ? 'y' : 'ies'}`
          )}
        </span>
        {activeFilter && <span className="active-filter">{activeFilter}</span>}
      </div>

      {/* Table */}
      <div className="table-wrapper">
        {loading ? (
          <div className="state-message">
            <div className="spinner" />
            <p>Loading logs…</p>
          </div>
        ) : logs.length === 0 ? (
          <div className="state-message">
            <div className="icon">🔍</div>
            <p>No logs found{activeFilter ? ` for "${activeFilter}"` : ''}.</p>
          </div>
        ) : (
          <table>
            <thead>
              <tr>
                <th>ID</th>
                <th>App</th>
                <th>User</th>
                <th>Session Start</th>
                <th>Flagged</th>
                <th>Action</th>
              </tr>
            </thead>
            <tbody>
              {logs.map((log) => (
                <tr key={log.id}>
                  <td className="col-id">{log.id}</td>
                  <td className="col-app">{log.app}</td>
                  <td className="col-user">{log.user}</td>
                  <td className="col-time">{formatDate(log.sessionStartTime)}</td>
                  <td className="col-flagged">
                    <span className={`flag-badge ${log.flagged ? 'yes' : 'no'}`}>
                      {log.flagged ? '🚩 Yes' : 'No'}
                    </span>
                  </td>
                  <td className="col-flagged">
                    <button
                      className={`btn btn-flag ${log.flagged ? 'flagged' : ''}`}
                      onClick={() => handleFlag(log.id, log.flagged)}
                    >
                      {log.flagged ? 'Unflag' : 'Flag'}
                    </button>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        )}
      </div>
    </div>
  )
}
