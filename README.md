# KVAS Client Website

Static public website for KVAS Client.

## Files
- `index.html` — page structure and public Supabase configuration
- `styles.css` — responsive dark/orange visual design
- `app.js` — Supabase Auth registration, sign-in, password reset and read-only account overview

## Authentication
The browser uses the Supabase publishable key only. It is designed to be public and is safe to include in a frontend when Row Level Security (RLS) is enabled and correctly configured. Never place a Supabase secret/service-role key in this repository.

Registration requires email confirmation when enabled in Supabase Auth. Password minimum is 12 characters in the UI; configure matching server-side password rules and leaked-password protection in the Supabase dashboard.

## KVAS data model
The Supabase project has additive KVAS tables for purchases, licenses, devices, store items and inventory. User-facing tables are protected by RLS. Sensitive writes and license issuance must be performed by trusted server-side code only.

## Important production setup still required
- Configure allowed Auth redirect URLs for the production domain.
- Enable leaked-password protection and MFA policies in Supabase Auth.
- Configure a verified payment provider and webhook secret before issuing paid licenses.
- Configure and deploy server-side license fulfillment/device activation functions.
- Add monitoring, backups, incident alerts and perform penetration/security testing.

The website does not claim that Store checkout or paid license fulfillment is live until a payment provider is integrated and its webhook is verified.
