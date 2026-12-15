# KVAS production security checklist

This repository intentionally contains only the Supabase publishable key. Never add a Supabase secret/service-role key, payment secret, webhook secret, database password, or encryption key to GitHub or browser code.

## 1. Supabase Auth URL configuration

In Supabase Dashboard → Authentication → URL Configuration:
- Site URL: `https://kvas-client.onrender.com`
- Add the exact production redirect URL: `https://kvas-client.onrender.com/**`
- Do not use broad wildcard domains in production.

Enable email confirmation. Configure a production SMTP provider before inviting public registrations; the built-in email service is rate-limited and intended for testing.

## 2. Password and account security

In Authentication → Providers → Email / Auth settings:
- Set a minimum password length of at least 12 characters.
- Require mixed-case letters, numbers and symbols if supported by the selected plan.
- Enable leaked-password protection when available (Supabase documents this as Pro-plan-and-above).
- Enable and test TOTP MFA before treating the platform as production-ready.
- Review session lifetime and refresh-token settings.

The website enforces a 12-character minimum in its form, but server-side Auth settings are authoritative.

## 3. Edge Function secrets

In Supabase Dashboard → Edge Functions → Secrets, add these secrets. Generate values locally; do not send them in chat or commit them.

- `KVAS_PAYMENT_WEBHOOK_SECRET`: a long random secret (for example, generate with `openssl rand -hex 32`).
- `KVAS_LICENSE_ENCRYPTION_KEY`: exactly 32 random bytes encoded as Base64 (for example, `openssl rand -base64 32`).

The payment webhook refuses requests until its webhook secret is configured. The license key retrieval endpoint requires the encryption secret. Keep backups of the encryption secret in a password manager: losing it means previously encrypted license keys cannot be recovered.

## 4. Payment integration

The deployed `kvas-payment-webhook` accepts only HMAC-SHA256 signed requests using `x-kvas-signature: sha256=<hex>`. A real payment provider must be integrated and its provider-specific signature, event ID, amount, currency, product and order status must be verified server-side before this internal fulfillment endpoint is called.

Do not expose a public "mark paid" endpoint. Do not issue licenses from browser code. The current webhook is a secure fulfillment primitive, not a connected checkout provider.

## 5. License and device endpoints

- `kvas-license` requires a valid Supabase user JWT.
- `list` returns only licenses belonging to the authenticated user.
- `activate` checks the key hash, account ownership, status, expiry and device limit.
- Device fingerprints are identifiers, not hardware attestation; a determined user can spoof them.
- License keys are stored as SHA-256 hashes for lookup and AES-GCM ciphertext for authenticated account display.

## 6. Before public launch

- Test signup, email confirmation, sign-in, password reset and sign-out.
- Test RLS with two separate accounts and confirm neither can read the other's records.
- Configure TOTP MFA and leaked-password protection.
- Connect a payment provider and test signed webhook retries/idempotency.
- Add monitoring, alerts, backups and incident response.
- Conduct an independent security review / penetration test.
