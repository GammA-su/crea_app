# Backend account server

Serveur backend pour la version web:
- signup / login (+ `invite_code` optionnel à l'inscription)
- sessions utilisateur
- essai gratuit 15 jours (bloque l'accès après expiration)
- génération de codes invités (bypass essai), via API ou CLI admin
- sauvegarde des entrées par compte (SQLite)
- configuration serveur (`port`, `path`) par compte
- sert aussi le front `webapp/`

## Lancement local

```bash
cd /home/alpahos/1to/crea_app
python3 backend/server.py
```

Par défaut:
- host: `0.0.0.0`
- port interne: `7778`

Variables possibles:

```bash
HOST=0.0.0.0 PORT=7778 python3 backend/server.py
```

Option sécurité pour la génération de codes:

```bash
INVITE_ADMIN_SECRET="votre-secret-admin"
```

Si `INVITE_ADMIN_SECRET` est défini, l'endpoint de génération exige l'en-tête `X-Admin-Secret`.

## Paiement Stripe (Checkout hébergé)

Pour activer le paiement carte sécurisé:

```bash
STRIPE_SECRET_KEY="sk_live_..." \
STRIPE_WEBHOOK_SECRET="whsec_..." \
STRIPE_PRICE_ID_NORMAL="price_..." \
STRIPE_PRICE_ID_PRO="price_..." \
python3 backend/server.py
```

Le backend crée des sessions Stripe Checkout en mode abonnement, puis met à jour l'accès via webhook Stripe.
Tant que ces variables ne sont pas définies, les endpoints de paiement répondent `503`.

## Génération de codes hors interface web

Tu peux générer des codes "on the fly" depuis n'importe quelle machine, sans passer par la page publique:

```bash
python3 backend/invite_code_admin.py \
  --backend-url "https://ton-domaine.com" \
  --admin-secret "$INVITE_ADMIN_SECRET" \
  --count 5 \
  --max-uses 1 \
  --expires-in-days 30 \
  --note "campagne partenaires"
```

Sortie par défaut: un code par ligne.
Pour la réponse complète JSON:

```bash
python3 backend/invite_code_admin.py --backend-url "https://ton-domaine.com" --json
```

Si tu vois `backend response is not valid JSON`:
- ton `--backend-url` ne pointe probablement pas vers le backend `crea_app` (réponse HTML d'un site statique/proxy).
- il faut une URL qui sert bien `POST /api/invite-codes/generate`.
- exemple local/NAT chez toi: `http://88.165.24.84:49152`

## Endpoints API

- `POST /api/signup` `{ name, email, password, invite_code? }`
- `POST /api/login` `{ email, password }`
- `POST /api/logout`
- `GET /api/me` (retourne aussi `trial`)
- `GET /api/billing/status`
- `POST /api/billing/create-checkout-session` `{ tier: "normal"|"pro", quantity? }`
- `POST /api/billing/create-portal-session`
- `POST /api/billing/webhook/stripe` (appelé par Stripe)
- `POST /api/invite-codes/generate` `{ count?, max_uses?, expires_in_days?, note? }`
- `GET /api/entries`
- `POST /api/entries` `{ entry: {...} }`
- `GET /api/server-config`
- `PUT /api/server-config` `{ port, path }`

Quand l'essai est expiré, les endpoints métier répondent:

- `402` + `{ code: "TRIAL_EXPIRED", trial: {...} }`

## Ports (ton contexte)

Tu as indiqué:
- externe: `49152`
- interne: `7778`
- IP: `88.165.24.84`

Le serveur ici écoute en interne sur `7778`.
Avec ton NAT/redirection déjà configuré, l'accès public devient:
- `http://88.165.24.84:49152`

Le frontend est servi par ce backend, donc les appels API restent sur le même host/port.
