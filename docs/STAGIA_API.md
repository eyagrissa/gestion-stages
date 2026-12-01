# API STAGIA

## Authentification

- `POST /api/auth/register`
- `POST /api/auth/login`

Rôles autorisés à l'inscription: `STUDENT`, `COMPANY`. `ADMIN` est rejeté.

## Étudiants

- `GET /api/students/me`
- `PUT /api/students/me`
- `GET /api/students/dashboard`

## Entreprises

- `GET /api/companies/me`
- `PUT /api/companies/me`
- `GET /api/companies/dashboard`

## Offres

- `GET /api/offers` — public
- `GET /api/offers/{id}` — public
- `GET /api/offers/my` — COMPANY
- `POST /api/offers` — COMPANY
- `PUT /api/offers/{id}` — propriétaire COMPANY
- `PATCH /api/offers/{id}/publish?published=true|false` — propriétaire COMPANY
- `DELETE /api/offers/{id}` — propriétaire COMPANY

## Candidatures

- `POST /api/applications/{offerId}` — STUDENT
- `GET /api/applications/my` — STUDENT
- `PATCH /api/applications/{id}/withdraw` — propriétaire STUDENT
- `GET /api/applications/offer/{offerId}` — propriétaire COMPANY
- `PATCH /api/applications/{id}/status?status=...` — propriétaire COMPANY

## Notifications

- `GET /api/notifications`
- `GET /api/notifications/unread-count`
- `PATCH /api/notifications/{id}/read`
- `PATCH /api/notifications/read-all`

## Administration

- `GET /api/admin/dashboard`
- `GET/PATCH /api/admin/users...`
- `GET/PATCH /api/admin/companies...`
- `GET/PATCH/DELETE /api/admin/offers...`
- `GET /api/admin/applications`
- `GET /api/admin/applications/{id}`
- `PATCH /api/admin/applications/{id}/status`

Tous les endpoints `/api/admin/**` exigent `ROLE_ADMIN`.
