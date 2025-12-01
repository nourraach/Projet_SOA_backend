# 📋 Spécification API Backend pour Frontend Angular

## 🌐 Configuration de Base

**URL Backend:** `http://localhost:9104`

**CORS:** Configuré pour accepter `http://localhost:4200`

---

## 🔐 1. AUTHENTIFICATION

### 1.1 Register (Inscription)

**Endpoint:** `POST /api/auth/register`

**Headers:**
```
Content-Type: application/json
```

**Body (JSON):**
```json
{
  "nom": "Doe",
  "prenom": "John",
  "email": "john.doe@example.com",
  "password": "motdepasse123",
  "dateNaissance": "1990-01-15",
  "numTel": "0612345678"
}
```

**Réponse Success (200):**
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "userId": 1,
  "email": "john.doe@example.com",
  "nom": "Doe",
  "prenom": "John"
}
```

**Réponse Erreur (400):**
```json
"Cet email est déjà utilisé"
```

---

### 1.2 Login (Connexion)

**Endpoint:** `POST /api/auth/login`

**Headers:**
```
Content-Type: application/json
```

**Body (JSON):**
```json
{
  "email": "john.doe@example.com",
  "password": "motdepasse123"
}
```

**Réponse Success (200):**
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "userId": 1,
  "email": "john.doe@example.com",
  "nom": "Doe",