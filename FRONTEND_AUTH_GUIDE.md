# Guide Frontend - Authentification et Inscription

## 📋 Vue d'ensemble

Ce document contient toutes les informations nécessaires pour créer les interfaces d'inscription et de connexion pour votre application e-commerce.

---

## 🔗 Endpoints API

**Base URL:** `http://localhost:9104`

### 1. Inscription (Register)

- **URL:** `POST /api/auth/register`
- **Headers:** `Content-Type: application/json`
- **Authentification:** Non requise

**Corps de la requête:**
```json
{
  "nom": "string",
  "prenom": "string",
  "email": "string",
  "password": "string",
  "numTel": "string",
  "dateNaissance": "YYYY-MM-DD"
}
```

**Exemple:**
```json
{
  "nom": "Dupont",
  "prenom": "Marie",
  "email": "marie.dupont@example.com",
  "password": "MotDePasse123!",
  "numTel": "0612345678",
  "dateNaissance": "1995-03-20"
}
```

**Réponse succès (200 OK):**
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJzdWIiOiJtYXJpZS5kdXBvbnRAZXhhbXBsZS5jb20iLCJpYXQiOjE2MzI0ODc2MDAsImV4cCI6MTYzMjU3NDAwMH0.abc123...",
  "email": "marie.dupont@example.com",
  "nom": "Dupont",
  "prenom": "Marie",
  "role": "USER"
}
```

**Réponse erreur (400 BAD REQUEST):**
```json
"Email déjà utilisé"
```

---

### 2. Connexion (Login)

- **URL:** `POST /api/auth/login`
- **Headers:** `Content-Type: application/json`
- **Authentification:** Non requise

**Corps de la requête:**
```json
{
  "email": "string",
  "password": "string"
}
```

**Exemple:**
```json
{
  "email": "marie.dupont@example.com",
  "password": "MotDePasse123!"
}
```

**Réponse succès (200 OK):**
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "email": "marie.dupont@example.com",
  "nom": "Dupont",
  "prenom": "Marie",
  "role": "USER"
}
```

**Réponse erreur (401 UNAUTHORIZED):**
```json
"Email ou mot de passe incorrect"
```

---

## 💻 Exemples de Code Frontend

### JavaScript Vanilla / Fetch API

#### Fonction d'inscription
```javascript
async function register(userData) {
  try {
    const response = await fetch('http://localhost:9104/api/auth/register', {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
      },
      body: JSON.stringify({
        nom: userData.nom,
        prenom: userData.prenom,
        email: userData.email,
        password: userData.password,
        numTel: userData.numTel,
        dateNaissance: userData.dateNaissance // Format: "YYYY-MM-DD"
      })
    });

    if (!response.ok) {
      const error = await response.text();
      throw new Error(error);
    }

    const data = await response.json();
    
    // Sauvegarder le token
    localStorage.setItem('token', data.token);
    localStorage.setItem('user', JSON.stringify({
      email: data.email,
      nom: data.nom,
      prenom: data.prenom,
      role: data.role
    }));

    return data;
  } catch (error) {
    console.error('Erreur inscription:', error);
    throw error;
  }
}

// Utilisation
const newUser = {
  nom: "Dupont",
  prenom: "Marie",
  email: "marie.dupont@example.com",
  password: "MotDePasse123!",
  numTel: "0612345678",
  dateNaissance: "1995-03-20"
};

register(newUser)
  .then(data => {
    console.log('Inscription réussie:', data);
    // Rediriger vers la page d'accueil
    window.location.href = '/home';
  })
  .catch(error => {
    alert('Erreur: ' + error.message);
  });
```

#### Fonction de connexion
```javascript
async function login(email, password) {
  try {
    const response = await fetch('http://localhost:9104/api/auth/login', {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
      },
      body: JSON.stringify({
        email: email,
        password: password
      })
    });

    if (!response.ok) {
      const error = await response.text();
      throw new Error(error);
    }

    const data = await response.json();
    
    // Sauvegarder le token
    localStorage.setItem('token', data.token);
    localStorage.setItem('user', JSON.stringify({
      email: data.email,
      nom: data.nom,
      prenom: data.prenom,
      role: data.role
    }));

    return data;
  } catch (error) {
    console.error('Erreur connexion:', error);
    throw error;
  }
}

// Utilisation
login("marie.dupont@example.com", "MotDePasse123!")
  .then(data => {
    console.log('Connexion réussie:', data);
    window.location.href = '/home';
  })
  .catch(error => {
    alert('Erreur: ' + error.message);
  });
```

---

### React / Axios

#### Installation
```bash
npm install axios
```

#### Service d'authentification (authService.js)
```javascript
import axios from 'axios';

const API_URL = 'http://localhost:9104/api/auth';

class AuthService {
  async register(userData) {
    const response = await axios.post(`${API_URL}/register`, {
      nom: userData.nom,
      prenom: userData.prenom,
      email: userData.email,
      password: userData.password,
      numTel: userData.numTel,
      dateNaissance: userData.dateNaissance
    });

    if (response.data.token) {
      localStorage.setItem('token', response.data.token);
      localStorage.setItem('user', JSON.stringify(response.data));
    }

    return response.data;
  }

  async login(email, password) {
    const response = await axios.post(`${API_URL}/login`, {
      email,
      password
    });

    if (response.data.token) {
      localStorage.setItem('token', response.data.token);
      localStorage.setItem('user', JSON.stringify(response.data));
    }

    return response.data;
  }

  logout() {
    localStorage.removeItem('token');
    localStorage.removeItem('user');
  }

  getCurrentUser() {
    return JSON.parse(localStorage.getItem('user'));
  }

  getToken() {
    return localStorage.getItem('token');
  }

  isAuthenticated() {
    return !!this.getToken();
  }
}

export default new AuthService();
```

#### Composant d'inscription (Register.jsx)
```jsx
import React, { useState } from 'react';
import authService from './authService';
import { useNavigate } from 'react-router-dom';

function Register() {
  const navigate = useNavigate();
  const [formData, setFormData] = useState({
    nom: '',
    prenom: '',
    email: '',
    password: '',
    numTel: '',
    dateNaissance: ''
  });
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);

  const handleChange = (e) => {
    setFormData({
      ...formData,
      [e.target.name]: e.target.value
    });
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');
    setLoading(true);

    try {
      await authService.register(formData);
      navigate('/home');
    } catch (err) {
      setError(err.response?.data || 'Une erreur est survenue');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="register-container">
      <h2>Inscription</h2>
      <form onSubmit={handleSubmit}>
        <div className="form-group">
          <label>Nom:</label>
          <input
            type="text"
            name="nom"
            value={formData.nom}
            onChange={handleChange}
            required
          />
        </div>

        <div className="form-group">
          <label>Prénom:</label>
          <input
            type="text"
            name="prenom"
            value={formData.prenom}
            onChange={handleChange}
            required
          />
        </div>

        <div className="form-group">
          <label>Email:</label>
          <input
            type="email"
            name="email"
            value={formData.email}
            onChange={handleChange}
            required
          />
        </div>

        <div className="form-group">
          <label>Mot de passe:</label>
          <input
            type="password"
            name="password"
            value={formData.password}
            onChange={handleChange}
            required
          />
        </div>

        <div className="form-group">
          <label>Numéro de téléphone:</label>
          <input
            type="tel"
            name="numTel"
            value={formData.numTel}
            onChange={handleChange}
            required
          />
        </div>

        <div className="form-group">
          <label>Date de naissance:</label>
          <input
            type="date"
            name="dateNaissance"
            value={formData.dateNaissance}
            onChange={handleChange}
            required
          />
        </div>

        {error && <div className="error-message">{error}</div>}

        <button type="submit" disabled={loading}>
          {loading ? 'Inscription...' : "S'inscrire"}
        </button>
      </form>
    </div>
  );
}

export default Register;
```

#### Composant de connexion (Login.jsx)
```jsx
import React, { useState } from 'react';
import authService from './authService';
import { useNavigate } from 'react-router-dom';

function Login() {
  const navigate = useNavigate();
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');
    setLoading(true);

    try {
      await authService.login(email, password);
      navigate('/home');
    } catch (err) {
      setError(err.response?.data || 'Email ou mot de passe incorrect');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="login-container">
      <h2>Connexion</h2>
      <form onSubmit={handleSubmit}>
        <div className="form-group">
          <label>Email:</label>
          <input
            type="email"
            value={email}
            onChange={(e) => setEmail(e.target.value)}
            required
          />
        </div>

        <div className="form-group">
          <label>Mot de passe:</label>
          <input
            type="password"
            value={password}
            onChange={(e) => setPassword(e.target.value)}
            required
          />
        </div>

        {error && <div className="error-message">{error}</div>}

        <button type="submit" disabled={loading}>
          {loading ? 'Connexion...' : 'Se connecter'}
        </button>
      </form>
    </div>
  );
}

export default Login;
```

---

### Angular

#### Service d'authentification (auth.service.ts)
```typescript
import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { tap } from 'rxjs/operators';

interface RegisterData {
  nom: string;
  prenom: string;
  email: string;
  password: string;
  numTel: string;
  dateNaissance: string;
}

interface LoginData {
  email: string;
  password: string;
}

interface AuthResponse {
  token: string;
  email: string;
  nom: string;
  prenom: string;
  role: string;
}

@Injectable({
  providedIn: 'root'
})
export class AuthService {
  private apiUrl = 'http://localhost:9104/api/auth';

  constructor(private http: HttpClient) {}

  register(userData: RegisterData): Observable<AuthResponse> {
    return this.http.post<AuthResponse>(`${this.apiUrl}/register`, userData)
      .pipe(
        tap(response => {
          localStorage.setItem('token', response.token);
          localStorage.setItem('user', JSON.stringify(response));
        })
      );
  }

  login(email: string, password: string): Observable<AuthResponse> {
    return this.http.post<AuthResponse>(`${this.apiUrl}/login`, { email, password })
      .pipe(
        tap(response => {
          localStorage.setItem('token', response.token);
          localStorage.setItem('user', JSON.stringify(response));
        })
      );
  }

  logout(): void {
    localStorage.removeItem('token');
    localStorage.removeItem('user');
  }

  getToken(): string | null {
    return localStorage.getItem('token');
  }

  getCurrentUser(): AuthResponse | null {
    const user = localStorage.getItem('user');
    return user ? JSON.parse(user) : null;
  }

  isAuthenticated(): boolean {
    return !!this.getToken();
  }
}
```

---

### Vue.js

#### Service d'authentification (authService.js)
```javascript
import axios from 'axios';

const API_URL = 'http://localhost:9104/api/auth';

export default {
  async register(userData) {
    const response = await axios.post(`${API_URL}/register`, userData);
    if (response.data.token) {
      localStorage.setItem('token', response.data.token);
      localStorage.setItem('user', JSON.stringify(response.data));
    }
    return response.data;
  },

  async login(email, password) {
    const response = await axios.post(`${API_URL}/login`, { email, password });
    if (response.data.token) {
      localStorage.setItem('token', response.data.token);
      localStorage.setItem('user', JSON.stringify(response.data));
    }
    return response.data;
  },

  logout() {
    localStorage.removeItem('token');
    localStorage.removeItem('user');
  },

  getToken() {
    return localStorage.getItem('token');
  },

  getCurrentUser() {
    return JSON.parse(localStorage.getItem('user'));
  },

  isAuthenticated() {
    return !!this.getToken();
  }
};
```

#### Composant d'inscription (Register.vue)
```vue
<template>
  <div class="register-container">
    <h2>Inscription</h2>
    <form @submit.prevent="handleRegister">
      <div class="form-group">
        <label>Nom:</label>
        <input v-model="formData.nom" type="text" required />
      </div>

      <div class="form-group">
        <label>Prénom:</label>
        <input v-model="formData.prenom" type="text" required />
      </div>

      <div class="form-group">
        <label>Email:</label>
        <input v-model="formData.email" type="email" required />
      </div>

      <div class="form-group">
        <label>Mot de passe:</label>
        <input v-model="formData.password" type="password" required />
      </div>

      <div class="form-group">
        <label>Numéro de téléphone:</label>
        <input v-model="formData.numTel" type="tel" required />
      </div>

      <div class="form-group">
        <label>Date de naissance:</label>
        <input v-model="formData.dateNaissance" type="date" required />
      </div>

      <div v-if="error" class="error-message">{{ error }}</div>

      <button type="submit" :disabled="loading">
        {{ loading ? 'Inscription...' : "S'inscrire" }}
      </button>
    </form>
  </div>
</template>

<script>
import authService from '@/services/authService';

export default {
  name: 'Register',
  data() {
    return {
      formData: {
        nom: '',
        prenom: '',
        email: '',
        password: '',
        numTel: '',
        dateNaissance: ''
      },
      error: '',
      loading: false
    };
  },
  methods: {
    async handleRegister() {
      this.error = '';
      this.loading = true;

      try {
        await authService.register(this.formData);
        this.$router.push('/home');
      } catch (err) {
        this.error = err.response?.data || 'Une erreur est survenue';
      } finally {
        this.loading = false;
      }
    }
  }
};
</script>
```

---

## 🔐 Utilisation du Token JWT

Après l'inscription ou la connexion, vous devez inclure le token dans toutes les requêtes protégées :

### Avec Fetch
```javascript
const token = localStorage.getItem('token');

fetch('http://localhost:9104/api/produits', {
  headers: {
    'Authorization': `Bearer ${token}`,
    'Content-Type': 'application/json'
  }
})
.then(response => response.json())
.then(data => console.log(data));
```

### Avec Axios (Intercepteur)
```javascript
import axios from 'axios';

// Ajouter le token automatiquement à toutes les requêtes
axios.interceptors.request.use(
  config => {
    const token = localStorage.getItem('token');
    if (token) {
      config.headers['Authorization'] = `Bearer ${token}`;
    }
    return config;
  },
  error => {
    return Promise.reject(error);
  }
);
```

---

## 📝 Validation des Champs

### Règles de validation recommandées

**Nom et Prénom:**
- Requis
- Minimum 2 caractères
- Maximum 50 caractères

**Email:**
- Requis
- Format email valide
- Unique (vérifié côté backend)

**Mot de passe:**
- Requis
- Minimum 8 caractères
- Recommandé: au moins une majuscule, une minuscule, un chiffre

**Numéro de téléphone:**
- Requis
- Format: 10 chiffres (ex: 0612345678)

**Date de naissance:**
- Requis
- Format: YYYY-MM-DD
- L'utilisateur doit avoir au moins 18 ans

### Exemple de validation JavaScript
```javascript
function validateRegisterForm(formData) {
  const errors = {};

  // Nom
  if (!formData.nom || formData.nom.length < 2) {
    errors.nom = 'Le nom doit contenir au moins 2 caractères';
  }

  // Prénom
  if (!formData.prenom || formData.prenom.length < 2) {
    errors.prenom = 'Le prénom doit contenir au moins 2 caractères';
  }

  // Email
  const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
  if (!formData.email || !emailRegex.test(formData.email)) {
    errors.email = 'Email invalide';
  }

  // Mot de passe
  if (!formData.password || formData.password.length < 8) {
    errors.password = 'Le mot de passe doit contenir au moins 8 caractères';
  }

  // Téléphone
  const phoneRegex = /^0[1-9]\d{8}$/;
  if (!formData.numTel || !phoneRegex.test(formData.numTel)) {
    errors.numTel = 'Numéro de téléphone invalide (format: 0612345678)';
  }

  // Date de naissance (au moins 18 ans)
  if (formData.dateNaissance) {
    const birthDate = new Date(formData.dateNaissance);
    const today = new Date();
    const age = today.getFullYear() - birthDate.getFullYear();
    if (age < 18) {
      errors.dateNaissance = 'Vous devez avoir au moins 18 ans';
    }
  } else {
    errors.dateNaissance = 'Date de naissance requise';
  }

  return {
    isValid: Object.keys(errors).length === 0,
    errors
  };
}
```

---

## 🎨 Exemple de CSS

```css
.register-container,
.login-container {
  max-width: 400px;
  margin: 50px auto;
  padding: 30px;
  background: #fff;
  border-radius: 8px;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.1);
}

h2 {
  text-align: center;
  color: #333;
  margin-bottom: 30px;
}

.form-group {
  margin-bottom: 20px;
}

.form-group label {
  display: block;
  margin-bottom: 5px;
  color: #555;
  font-weight: 500;
}

.form-group input {
  width: 100%;
  padding: 10px;
  border: 1px solid #ddd;
  border-radius: 4px;
  font-size: 14px;
  transition: border-color 0.3s;
}

.form-group input:focus {
  outline: none;
  border-color: #4CAF50;
}

button {
  width: 100%;
  padding: 12px;
  background-color: #4CAF50;
  color: white;
  border: none;
  border-radius: 4px;
  font-size: 16px;
  cursor: pointer;
  transition: background-color 0.3s;
}

button:hover {
  background-color: #45a049;
}

button:disabled {
  background-color: #ccc;
  cursor: not-allowed;
}

.error-message {
  background-color: #ffebee;
  color: #c62828;
  padding: 10px;
  border-radius: 4px;
  margin-bottom: 15px;
  text-align: center;
}

.success-message {
  background-color: #e8f5e9;
  color: #2e7d32;
  padding: 10px;
  border-radius: 4px;
  margin-bottom: 15px;
  text-align: center;
}
```

---

## 🔄 Gestion de la Déconnexion

```javascript
function logout() {
  localStorage.removeItem('token');
  localStorage.removeItem('user');
  window.location.href = '/login';
}
```

---

## 🛡️ Protection des Routes

### React Router
```jsx
import { Navigate } from 'react-router-dom';
import authService from './authService';

function PrivateRoute({ children }) {
  return authService.isAuthenticated() ? children : <Navigate to="/login" />;
}

// Utilisation
<Route path="/home" element={
  <PrivateRoute>
    <Home />
  </PrivateRoute>
} />
```

---

## ⚠️ Gestion des Erreurs

**Erreurs possibles:**

1. **400 Bad Request** - Email déjà utilisé (inscription)
2. **401 Unauthorized** - Identifiants incorrects (connexion)
3. **500 Internal Server Error** - Erreur serveur

**Exemple de gestion:**
```javascript
try {
  await authService.login(email, password);
} catch (error) {
  if (error.response) {
    // Erreur de réponse du serveur
    if (error.response.status === 401) {
      setError('Email ou mot de passe incorrect');
    } else if (error.response.status === 400) {
      setError(error.response.data);
    } else {
      setError('Une erreur est survenue. Veuillez réessayer.');
    }
  } else if (error.request) {
    // Pas de réponse du serveur
    setError('Impossible de contacter le serveur');
  } else {
    setError('Une erreur est survenue');
  }
}
```

---

## 📱 Responsive Design

```css
@media (max-width: 768px) {
  .register-container,
  .login-container {
    margin: 20px;
    padding: 20px;
  }
}
```

---

## ✅ Checklist d'Implémentation

- [ ] Créer le formulaire d'inscription avec tous les champs
- [ ] Créer le formulaire de connexion
- [ ] Implémenter la validation des champs
- [ ] Gérer les appels API (register/login)
- [ ] Sauvegarder le token JWT dans localStorage
- [ ] Ajouter le token dans les headers des requêtes protégées
- [ ] Implémenter la déconnexion
- [ ] Protéger les routes privées
- [ ] Gérer les erreurs et afficher les messages
- [ ] Ajouter le style CSS
- [ ] Tester sur mobile (responsive)
