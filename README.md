# Emoji App (Frontend)

A React + TypeScript single-page application with Ant Design UI. It shows a welcome page and a search experience for emojis with categories, server-powered search, tooltips, and clipboard copy.

## Features

- **Welcome Page**: Animated emoji welcome screen with gradient background
- **Search Page**:
  - Search by text
  - Filter by category (fetched from backend)
  - Server-powered results (no client-side dataset)
  - Emoji tiles with tooltip (name • category)
  - Click emoji to copy its Unicode code to clipboard
  - Full-width layout with the same gradient background
- **Login Icon**:
  - Click the login icon near the title to call the identity endpoint
  - If authenticated, shows nickname next to the title
  - If not authenticated and backend returns 302, redirects to login

## Tech Stack

- React 18 + TypeScript
- Ant Design (antd)
- twemoji (SVG rendering from HTML or emoji code)
- Spring
- H2

## Project Structure

```
frontend/
├── public/
│   └── index.html
├── src/
│   ├── components/
│   │   ├── WelcomePage.tsx
│   │   └── SearchPage.tsx
│   ├── types/
│   │   └── emoji.ts
│   ├── index.tsx
│   ├── App.tsx
│   └── index.css
├── package.json
└── tsconfig.json
```

## Backend API (expected)

The app expects a backend running at `http://localhost:8080`.

- **GET** `http://localhost:8080/public/api/emojiCategories`
  - Response: `string[]` of category names. Example:
    ```json
    ["all", "smileys", "animals", "food", "activities", "travel", "objects", "symbols", "flags"]
    ```

- **GET** `http://localhost:8080/public/api/search?search=<text>&category=<name>&group=<name>`
  - Query params are optional. Spaces are encoded as `%20`.
  - Response: `Emoji[]` with the following shape:
    ```ts
    interface Emoji {
      group: string;
      name: string;
      liked?: boolean;
      category: string;
      uniCodes: string[];   // e.g. ["U+1F600"] or ["U+1F469-U+200D-U+1F4BB"]
      htmlCodes: string[];  // e.g. ["&#128512;"]
    }
    ```

- **GET** `http://localhost:8080/api/me`
  - On click of the login icon, the UI invokes this endpoint with `redirect: 'manual'`.
  - If status is `200`, the UI reads `{ nickname?: string, name?: string }` and shows it next to the title.
  - If status is `302`, the browser is redirected to the `Location` header provided by the server.

## Rendering and Clipboard

- The grid renders emoji images using `twemoji` SVG parsing via `htmlCodes[0]`.
- On click, the UI copies the first Unicode code from `uniCodes[0]` to the clipboard and shows a toast.
- Tooltip shows `name • category` on hover.

## Running the App

1. Go to the frontend directory:
   ```bash
   cd frontend
   ```
2. Install dependencies:
   ```bash
   npm install
   ```
3. Start the development server:
   ```bash
   npm start
   ```
4. Ensure the backend is available at `http://localhost:8080` with the endpoints listed above.

## Configuration

- The frontend currently uses hardcoded API URLs pointing to `http://localhost:8080` in `SearchPage.tsx`.
- To change the API base, search for `http://localhost:8080` in `src/components/SearchPage.tsx` and update accordingly (or refactor to use an env variable like `REACT_APP_API_BASE`).

## Accessibility

- Emoji tiles are keyboard-accessible: press Enter/Space to copy to clipboard.
- Login icon has `aria-label` for screen readers.

## Notes

- Categories are fetched at load time.
- Search is debounced (300ms).
- Query string values are encoded with `encodeURIComponent` so spaces are `%20` (not `+`). 

## Backend

- Support as anonym as auth cases. In auth scenario added possibility to like emoji