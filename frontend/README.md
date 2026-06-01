# LogDB Frontend

A simple React viewer for the LogDB backend API.

## Quick Start

```bash
cd frontend
npm install
npm run dev
```

The dev server starts on **all interfaces** on port 5173 (e.g. `http://192.168.122.47:5173`).

## Prerequisites

The backend must be running on port 8080

### Configuring the API URL

Use `.env` to point at your backend:

```
VITE_API_BASE=http://192.168.122.47:8080/api/logs
```

## Tech Stack

- React 19 + Vite
- Fetch API for backend communication
