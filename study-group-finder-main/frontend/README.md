# StudySync Frontend — React App

A React 18 frontend for the Study Group Finder Spring Boot API.

## Stack
- React 18 + React Router v6
- Axios (API calls)
- @stomp/stompjs + sockjs-client (WebSocket chat)
- Google Fonts: Syne (display) + DM Sans (body)
- Pure CSS (no UI library — custom design system)

## Pages
| Route | Description |
|---|---|
| `/login` | Login with JWT |
| `/register` | Create account |
| `/groups` | Discover & search groups |
| `/groups/:id` | Group detail — members, sessions, chat, ratings |
| `/my-groups` | Your joined groups |
| `/create-group` | Create a new group |
| `/leaderboard` | Top-rated groups |

## Quick Start

### Prerequisites
- Node.js 18+
- Spring Boot backend running on `http://localhost:8080`

### Install & Run
```bash
cd study-group-finder-frontend
npm install
npm start
```

Opens at **http://localhost:3000**

The `"proxy": "http://localhost:8080"` in `package.json` routes all `/api` and `/ws` calls to the backend automatically.

## Demo Login
```
alice@example.com / password123
bob@example.com   / password123
```

## Build for Production
```bash
npm run build
```

Outputs to `build/` folder — can be served from the Spring Boot `static/` folder or deployed to Vercel/Netlify.

## Features
- JWT auth with auto token injection on every request
- Protected routes (redirect to login if not authenticated)
- Real-time group chat via WebSocket/STOMP
- Join/leave event notifications in chat
- Session scheduling form (creator only)
- Star rating system with average display
- Filter groups by subject, mode, and status
- Rating leaderboard page
- Toast notifications for all actions
- Responsive sidebar (collapses on small screens)
