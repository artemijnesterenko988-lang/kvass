# KVAS Client Website

Static website for the KVAS Client platform.

## Files
- `index.html` — page structure and content
- `styles.css` — responsive dark/orange visual design
- `app.js` — navigation and optional KVAS Account API form

## Local preview
Open `index.html` in a browser.

## API connection
Set `window.KVAS_API_BASE` in `index.html` to the deployed KVAS API base URL before enabling account registration/sign-in. The API must support:
- `POST /api/v1/auth/login`
- `POST /api/v1/auth/register`

Store, licenses, inventory and management dashboard are currently presentation placeholders and are not backed by production services.

## Deployment
Configured as a Render Static Site with the repository root as the publish directory.
