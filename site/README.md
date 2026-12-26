# Alder website

Plain HTML, CSS and JavaScript. Run `node site/build.mjs`, then open `site/dist/index.html`.
A push to `main` that changes `site/` publishes the page (`.github/workflows/pages.yml`).

- `tokens.css` holds the colours, type and spacing. They follow the app: Instrument Serif for headings, Inter for the rest, tungsten as the accent.
- `assets/home`, `assets/wall`, `assets/feat` and `assets/title.webp` are captures from a TV. Each `*-glow.webp` is a small blurred copy that colours the page behind it.
- `assets/sintel.mp4` is cut from the Sintel trailer, © Blender Foundation, CC BY 3.0. Keep the credit in the footer.
- The Downloader code is in `index.html` and `home.js`. The numbers under "What people say" are typed by hand.
