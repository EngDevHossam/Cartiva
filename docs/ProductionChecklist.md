# Before production
- Replace public demo identity with a real backend, secure server-side authorization, token refresh/revocation policies, sign-up, email and reset delivery.
- Connect a payment provider's official test environment and a secure backend generating payment intents. Do not collect card numbers in this demo. Add payment confirmation and idempotency server-side.
- Server-side carts/orders, verified stock/prices, shipment tracking and remote push via FCM.
- Add real Firebase configuration only for an actual project with appropriate consent and privacy disclosures; currently analytics stays in the debug log.
- Decide per-account data separation, encrypt sensitive local order data or avoid storing it, add deletion controls and privacy policy.
- Expand instrumentation for process death, deep links, RTL, accessibility and dark mode; test migrations, security and real slow/offline network.
- Add code quality and release signing workflows, production/staging backend environments, analytics and crash reporting.
- Refactor duplicated Gradle configuration into Convention Plugins only after this build is stable.
