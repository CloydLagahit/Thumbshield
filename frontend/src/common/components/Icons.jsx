// Tiny inline icons (no icon library needed, so the app also works offline in the APK).
const paths = {
  focus: 'M12 3l7 3v5c0 5-3 8-7 10-4-2-7-5-7-10V6l7-3z',
  courses: 'M3 7h18M3 12h18M3 17h18',
  lesson: 'M4 5a2 2 0 012-2h12v16H6a2 2 0 00-2 2V5zm2 14h12',
  progress: 'M4 20V10m6 10V4m6 16v-7m4 7H2',
  profile: 'M12 12a4 4 0 100-8 4 4 0 000 8zm-8 9a8 8 0 0116 0',
  upload: 'M12 16V4m0 0L8 8m4-4l4 4M4 20h16',
  educator: 'M3 9l9-5 9 5-9 5-9-5zm4 3v4c0 1.5 2.2 3 5 3s5-1.5 5-3v-4',
  sun: 'M12 4V2m0 20v-2m8-8h2M2 12h2m13.7-5.7l1.4-1.4M4.9 19.1l1.4-1.4m0-11.4L4.9 4.9m14.2 14.2l-1.4-1.4M12 8a4 4 0 100 8 4 4 0 000-8z',
  moon: 'M20 14.5A8 8 0 019.5 4 8 8 0 1020 14.5z',
};
export default function Icon({ name }) {
  return (
    <svg width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.8" strokeLinecap="round" strokeLinejoin="round" aria-hidden="true">
      <path d={paths[name]} />
    </svg>
  );
}
