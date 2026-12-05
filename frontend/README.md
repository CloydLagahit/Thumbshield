# ThumbShield Frontend (React + Vite)

Mobile-first, works on desktop too. Dark theme by default (mint on deep green), light mode toggle in the top bar.

## Run
1. Start the backend (`mvn spring-boot:run` in ThumbShield-backend) so it listens on port 8080.
2. `npm install`, then `npm run dev`, then open http://localhost:5173
3. To test on a real phone on the same Wi-Fi: open `http://<your-pc-ip>:5173` and set `VITE_API_URL=http://<your-pc-ip>:8080` in a `.env` file (copy `.env.example`).

## Pages (one route each)
| Route | Page | Who |
|---|---|---|
| /login | Log in | everyone |
| /register | Create account | everyone |
| / | Focus setup (learner home): minutes, deck, apps, start/end session, test the distraction apps | learner |
| /courses | Browse, join or leave courses; join your teacher's course to get the lessons they upload | learner |
| /lesson | My lesson: tick the lessons, read their cards, or press START QUIZ for a short quiz | learner |
| /progress | My progress: goal bar, weekly stats, courses | learner |
| /educator | Educator dashboard | educator |
| /educator/upload | Upload lessons (PDF to short cards + quiz) | educator |
| /educator/lessons/:deckId | Preview of one uploaded lesson (uses `useParams`) | educator |
| /profile | Profile, change password, log out | everyone |

Logged-out users are sent to /login; a learner opening /educator is sent back to their own home.

## Mobile / APK
- Under 720px wide the top links become a bottom tab bar; tap targets are at least 44px; inputs use 16px text so phones do not zoom.
- Safe-area insets are respected (notches and gesture bars).
- To package as an APK with Capacitor (after `npm run build`):
  `npm i @capacitor/core @capacitor/cli @capacitor/android`, `npx cap init ThumbShield com.csit321g5.thumbshield --web-dir=dist`, `npx cap add android`, `npx cap sync`, `npx cap open android` (Android Studio builds the APK).
  Set `VITE_API_URL` to an address the phone can reach (the emulator reaches your PC at `http://10.0.2.2:8080`). The backend already allows the `http://localhost` and `https://localhost` origins Capacitor uses. Plain `http` to a non-HTTPS backend needs `android:usesCleartextTraffic="true"` in AndroidManifest.xml during development.

## Code map
- `src/common/api.js` fetch wrapper that adds the Bearer token. `src/Lagahit/AuthContext.jsx` login/register/logout state.
- `src/App.jsx` routes and the `Guard`. `src/common/components/Layout.jsx` top bar and bottom tabs.
- `src/theme.css` all colours (CSS variables) and responsive rules.
