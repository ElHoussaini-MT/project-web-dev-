# 🏟️ StadiumEats

![Java](https://img.shields.io/badge/Java-11-orange?logo=openjdk)
![Maven](https://img.shields.io/badge/Maven-3.9-C71A36?logo=apachemaven)
![MySQL](https://img.shields.io/badge/MySQL-8.0-4479A1?logo=mysql&logoColor=white)
![Tomcat](https://img.shields.io/badge/Tomcat-10.1-F8DC75?logo=apachetomcat&logoColor=black)
![Tests](https://img.shields.io/badge/Tests-25%2F25%20passed-22c55e)
![CI](https://img.shields.io/badge/CI-GitHub%20Actions-2088FF?logo=githubactions&logoColor=white)
![License](https://img.shields.io/badge/License-MIT-blue)

> Système de commande de nourriture pour les spectateurs d'un stade de football — commandez depuis votre siège, recevez votre repas sans bouger.

---

## 📋 Table des matières

1. [🎯 Description du projet](#-description-du-projet)
2. [👥 Membres du projet](#-membres-du-projet)
3. [🏗️ Architecture](#️-architecture)
4. [📁 Code source & Organisation](#-code-source--organisation)
5. [⚠️ Gestion des erreurs & UX](#️-gestion-des-erreurs--ux)
6. [✅ Validation des données](#-validation-des-données)
7. [🔒 Sécurité](#-sécurité)
8. [🌐 Compatibilité multiplateforme](#-compatibilité-multiplateforme)
9. [📚 Documentation](#-documentation)
10. [♿ Accessibilité](#-accessibilité)
11. [⚙️ Gestion de la configuration](#️-gestion-de-la-configuration)
12. [🚀 Installation & Déploiement](#-installation--déploiement)
13. [🧪 Tests](#-tests)
14. [🗺️ Roadmap](#️-roadmap)
15. [📄 Licence](#-licence)

---

## 🎯 Description du projet

### Contexte

Dans un stade de football, les spectateurs perdent du temps dans de longues files d'attente pour acheter de la nourriture et risquent de manquer les moments clés du match. **StadiumEats** résout ce problème en offrant un système de commande en ligne : le spectateur commande depuis son téléphone, un livreur (worker) apporte le repas directement à son siège.

### Objectifs

- Offrir une commande rapide et intuitive sans quitter son siège
- Fournir un tableau de bord temps réel aux livreurs pour optimiser les livraisons
- Donner aux administrateurs un contrôle complet sur le menu et les opérations

### Fonctionnalités par rôle

| Rôle | Fonctionnalités |
|------|----------------|
| **CLIENT** | Parcourir le menu, ajouter au panier, passer commande (paiement en ligne ou cash), suivre le statut de ses commandes |
| **WORKER** | Voir les commandes en attente, accepter une livraison → `IN_DELIVERY`, marquer livrée → `DELIVERED`, tableau de bord auto-rafraîchi (30s) |
| **ADMIN** | CRUD complet du menu, voir/filtrer toutes les commandes, modifier les statuts, lister les utilisateurs, changer les rôles |

### Cas d'utilisation

- **CLIENT** → Parcourt le menu, ajoute 2 Pizzas + 1 Thé, saisit le siège `B-42`, paie en cash → commande créée en `PENDING`
- **WORKER** → Voit la commande sur son dashboard, l'accepte → `IN_DELIVERY`, la livre → `DELIVERED`
- **ADMIN** → Ajoute un nouvel article "Nachos" au menu, désactive le "Coffee" indisponible, vérifie les statistiques

### Technologies utilisées

| Technologie | Version | Justification |
|-------------|---------|---------------|
| **Java** | 11 | Langage robuste, typage fort, écosystème mature pour le web |
| **Jakarta Servlet** | 5.0 | Standard Java EE léger pour les API REST, sans framework lourd |
| **JDBC** | — | Accès direct à la base, contrôle total des requêtes SQL |
| **MySQL** | 8.0 | SGBD relationnel fiable, support transactionnel InnoDB |
| **Apache Tomcat** | 10.1 | Conteneur de servlets Jakarta EE 9+, standard de l'industrie |
| **jBCrypt** | 0.4 | Hachage de mots de passe résistant au brute force |
| **Gson** | 2.10.1 | Sérialisation/désérialisation JSON simple et performante |
| **JUnit 5** | 5.10.1 | Framework de tests unitaires standard |
| **Mockito** | 5.8.0 | Mocking pour isoler les services de la couche DAO |
| **HTML/CSS/JS** | Vanilla | SPA sans framework, chargement rapide |

---

## 👥 Membres du projet

| # | Nom | Rôle | Responsabilités | Contributions principales |
|---|-----|------|----------------|--------------------------|
| 1 | **ILIASS MOUCHRIF** | Chef de projet | Coordination générale, planification, revue de code, intégration des modules, documentation | Architecture globale, diagrammes UML, schéma 3-tier, `README.md`, `schema.sql`, `data.sql`, intégration et tests de bout en bout |
| 2 | **YOUSSEF LAARYECH** | Backend Auth | Authentification, gestion des utilisateurs, sécurité des mots de passe | `AuthService.java` (inscription, connexion, BCrypt), `AuthServlet.java` (`/api/auth/*`), `UserDAO.java` + `UserDAOImpl.java`, `AuthServiceTest.java` (7 tests), `CorsFilter.java` (CORS restrictif), `SecurityHeadersFilter.java` (CSP + en-têtes de sécurité), `web.xml` (sessions, cookies HttpOnly/Secure, filtres) |
| 3 | **WALID LIDRISSI** | Backend Commandes | Système de commandes, paiement, persistance transactionnelle | `OrderService.java` (validation panier, calcul total), `OrderServlet.java` (`/api/orders/*`), `OrderDAO.java` + `OrderDAOImpl.java` (transactions commit/rollback), `PaymentStrategy.java` + `OnlinePaymentStrategy.java` + `CashPaymentStrategy.java`, `OrderServiceTest.java` (8 tests), `BaseApiServlet.java` (Template Method, JSON I/O, RBAC), `ConnectionFactory.java` (Singleton, env vars), `MenuItemDAO.java` + `MenuItemDAOImpl.java`, `MenuServlet.java` |
| 4 | **EL HOUSSAINI MOHAMED TAHA** | Frontend | Interface utilisateur, UX, accessibilité, responsive design | `index.html` (SPA 6 pages, ARIA, skip-link, modales), `app.js` (logique SPA, toasts, spinner, preview carte bancaire, focus management, auto-refresh worker), `style.css` (dark theme, breakpoints 480/768/1400px, focus-visible, prefers-reduced-motion) |

---

## 🏗️ Architecture

### Vue d'ensemble (3-tier)

```
┌─────────────────────────────────────────────────────────┐
│                    NAVIGATEUR (SPA)                      │
│             index.html + app.js + style.css              │
│  Login │ Menu+Panier │ Commandes │ Worker │ Admin Panel  │
└────────────────────────┬────────────────────────────────┘
                         │  HTTP / JSON (credentials: include)
                         ▼
┌─────────────────────────────────────────────────────────┐
│             TOMCAT 10.1 (Jakarta Servlet 5.0)           │
│                                                         │
│  ┌───────────────────────────────────────────────────┐  │
│  │   SecurityHeadersFilter (/*)  +  CorsFilter (/api/*)│  │
│  │   CSP + sec headers (toute réponse)  + CORS whitelist│  │
│  └──────────────────────┬────────────────────────────┘  │
│                         ▼                               │
│  ┌───────────────────────────────────────────────────┐  │
│  │         BaseApiServlet (Template Method)          │  │
│  │  ┌────────────┐ ┌────────────┐ ┌──────────────┐  │  │
│  │  │AuthServlet │ │MenuServlet │ │ OrderServlet │  │  │
│  │  └─────┬──────┘ └─────┬──────┘ └──────┬───────┘  │  │
│  └────────┼──────────────┼───────────────┼───────────┘  │
│           ▼              ▼               ▼              │
│  ┌───────────────────────────────────────────────────┐  │
│  │          Services (Facade Pattern)                │  │
│  │     AuthService           OrderService            │  │
│  │                        + PaymentStrategy          │  │
│  └──────────────────────────┬────────────────────────┘  │
│                             ▼                           │
│  ┌───────────────────────────────────────────────────┐  │
│  │            Couche DAO (DAO Pattern)               │  │
│  │   UserDAOImpl   MenuItemDAOImpl   OrderDAOImpl    │  │
│  └──────────────────────────┬────────────────────────┘  │
│                             ▼                           │
│  ┌───────────────────────────────────────────────────┐  │
│  │       ConnectionFactory (Singleton Pattern)       │  │
│  │   volatile + double-checked locking + env vars    │  │
│  └──────────────────────────┬────────────────────────┘  │
└─────────────────────────────┬───────────────────────────┘
                              │  JDBC / PreparedStatement
                              ▼
┌─────────────────────────────────────────────────────────┐
│                      MySQL 8.0                          │
│    users │ menu_items │ orders │ order_items            │
└─────────────────────────────────────────────────────────┘
```

### Les 5 Design Patterns

| # | Pattern | Classe(s) | Rôle |
|---|---------|-----------|------|
| 1 | **Singleton** | `ConnectionFactory` | Instance unique de gestion DB, thread-safe (`volatile` + double-checked locking) |
| 2 | **DAO** | `GenericDAO<T>` → interfaces → implémentations | Isole le SQL derrière des interfaces. Les services ne touchent jamais `ResultSet` |
| 3 | **Facade** | `AuthService`, `OrderService` | Cache la complexité multi-DAO. `placeOrder()` orchestre validation + paiement + persistance |
| 4 | **Template Method** | `BaseApiServlet` | Squelette commun (JSON I/O, auth, erreurs). Les sous-classes n'implémentent que la logique métier |
| 5 | **Strategy** | `PaymentStrategy` → `OnlinePaymentStrategy` / `CashPaymentStrategy` | Ajouter un paiement = nouvelle classe, zéro modification dans `OrderService` |

### Endpoints REST

| Méthode | Endpoint | Accès | Description |
|---------|----------|-------|-------------|
| `POST` | `/api/auth/login` | Public | Authentifier, démarrer la session |
| `POST` | `/api/auth/register` | Public | Créer un compte CLIENT |
| `POST` | `/api/auth/logout` | Authentifié | Invalider la session |
| `GET` | `/api/auth/users` | ADMIN | Lister tous les utilisateurs |
| `PUT` | `/api/auth/users/{id}/role` | ADMIN | Modifier le rôle d'un utilisateur |
| `GET` | `/api/menu` | Authentifié | Menu (available seulement pour CLIENT) |
| `POST` | `/api/menu` | ADMIN | Créer un article |
| `PUT` | `/api/menu/{id}` | ADMIN | Modifier un article |
| `DELETE` | `/api/menu/{id}` | ADMIN | Supprimer un article |
| `POST` | `/api/orders` | CLIENT | Passer une commande |
| `GET` | `/api/orders` | Authentifié | Commandes filtrées par rôle |
| `PUT` | `/api/orders/{id}/status` | WORKER / ADMIN | Mettre à jour le statut |

### Flux de commande step-by-step

```
 1. CLIENT   → Parcourt le menu             (GET /api/menu)
 2. CLIENT   → Ajoute des articles au panier (côté client JS, mémoire)
 3. CLIENT   → Saisit siège + moyen de paiement
 4. CLIENT   → Soumet la commande            (POST /api/orders)
 5. SERVEUR  → Valide siège, panier, disponibilité articles
 6. SERVEUR  → Sélectionne PaymentStrategy    (CASH ou ONLINE)
 7. SERVEUR  → Calcule le total, traite le paiement
 8. SERVEUR  → Persiste Order + OrderItems    (transaction atomique)
 9. SERVEUR  → Retourne la commande           (201 Created)
10. WORKER   → Voit la commande en PENDING    (GET /api/orders)
11. WORKER   → Accepte la livraison           (PUT → IN_DELIVERY)
12. WORKER   → Livre au siège, marque livrée  (PUT → DELIVERED)
```

---

## 📁 Code source & Organisation

### Arborescence

```
src/
├── main/
│   ├── java/com/stadiumeats/
│   │   ├── model/                    # POJOs — objets métier
│   │   │   ├── User.java            #   passwordHash transient (sécurité Gson)
│   │   │   ├── MenuItem.java        #   BigDecimal pour le prix
│   │   │   ├── Order.java           #   contient List<OrderItem>
│   │   │   └── OrderItem.java       #   ligne de commande
│   │   ├── dao/                      # Interfaces DAO (ISP)
│   │   │   ├── GenericDAO.java       #   CRUD générique <T> (5 méthodes)
│   │   │   ├── UserDAO.java          #   + findByUsername, findByEmail
│   │   │   ├── MenuItemDAO.java      #   + findAllAvailable, findByCategory
│   │   │   ├── OrderDAO.java         #   + findByClientId, saveWithItems
│   │   │   └── impl/                 # Implémentations JDBC (Javadoc complète)
│   │   │       ├── UserDAOImpl.java
│   │   │       ├── MenuItemDAOImpl.java
│   │   │       └── OrderDAOImpl.java #   transaction commit/rollback
│   │   ├── service/                  # Logique métier (Facade)
│   │   │   ├── AuthService.java      #   BCrypt, inscription, connexion
│   │   │   ├── OrderService.java     #   validation panier, paiement
│   │   │   ├── PaymentStrategy.java  #   interface Strategy
│   │   │   ├── OnlinePaymentStrategy.java
│   │   │   └── CashPaymentStrategy.java
│   │   ├── servlet/                  # Contrôleurs HTTP (Template Method)
│   │   │   ├── BaseApiServlet.java   #   JSON I/O, session, RBAC
│   │   │   ├── AuthServlet.java      #   /api/auth/*
│   │   │   ├── MenuServlet.java      #   /api/menu/*
│   │   │   └── OrderServlet.java     #   /api/orders/*
│   │   └── util/                     # Infrastructure
│   │       ├── ConnectionFactory.java#   Singleton + env vars
│   │       ├── CorsFilter.java       #   CORS restrictif (/api/*)
│   │       └── SecurityHeadersFilter.java # CSP + headers sécurité (/*)
│   ├── resources/
│   │   └── db.properties             # Credentials DB (hors Git)
│   └── webapp/
│       ├── WEB-INF/web.xml           # Descripteur (sessions, cookies, filtres)
│       ├── index.html                # SPA — ARIA + skip-link
│       ├── css/style.css             # Dark theme + breakpoints + focus-visible
│       └── js/app.js                 # Logique frontend + focus management
└── test/
    ├── java/com/stadiumeats/
    │   ├── service/
    │   │   ├── AuthServiceTest.java      # 7 tests unitaires (Mockito)
    │   │   └── OrderServiceTest.java     # 8 tests unitaires (Mockito)
    │   └── dao/impl/
    │       └── MenuItemDAOIntegrationTest.java  # 10 tests d'intégration (H2)
    └── resources/
        └── schema-h2.sql                 # Schéma H2 pour tests d'intégration
```

> **Total : 23 classes Java · 3 classes de test · 25 tests (15 unitaires + 10 d'intégration)**

### Conventions de nommage

| Élément | Convention | Exemple |
|---------|-----------|---------|
| Classes | PascalCase | `OrderService`, `MenuItemDAOImpl` |
| Méthodes | camelCase | `placeOrder()`, `findByUsername()` |
| Variables | camelCase | `clientId`, `seatNumber` |
| Constantes | UPPER_SNAKE | `BASE_SELECT`, `GSON` |
| Packages | lowercase | `com.stadiumeats.dao.impl` |
| Tables SQL | snake_case | `menu_items`, `order_items` |

### Stratégie Git

> 💡 **Recommandation :** Adopter la stratégie de branches suivante :

```
main ─────────────────────────── production stable
  └── develop ────────────────── intégration continue
        ├── feature/auth ─────── fonctionnalité authentification
        ├── feature/orders ───── fonctionnalité commandes
        ├── feature/frontend ─── interface utilisateur
        └── hotfix/fix-login ─── correction urgente
```

**Commits conventionnels :**

| Préfixe | Usage | Exemple |
|---------|-------|---------|
| `feat:` | Nouvelle fonctionnalité | `feat: add payment strategy pattern` |
| `fix:` | Correction de bug | `fix: prevent null pointer on empty cart` |
| `docs:` | Documentation | `docs: add Javadoc to DAO implementations` |
| `test:` | Tests | `test: add order validation edge cases` |
| `refactor:` | Refactoring | `refactor: extract base servlet helpers` |

### Pipeline CI/CD

✅ **Implémenté** via GitHub Actions (`.github/workflows/ci.yml`). À chaque `push` ou `pull_request` sur `main`/`develop`, le pipeline :

1. Démarre un service MySQL 8.0 (health-check inclus)
2. Configure le JDK 11 (Temurin) avec cache Maven
3. Initialise la base (`schema.sql` + `data.sql`)
4. Lance `mvn clean verify` (compilation + 25 tests)
5. Publie le WAR (`target/stadiumeats.war`) comme artefact de build

```yaml
# .github/workflows/ci.yml (extrait)
name: CI
on:
  push: { branches: [ main, develop ] }
  pull_request: { branches: [ main, develop ] }
jobs:
  build:
    runs-on: ubuntu-latest
    services:
      mysql:
        image: mysql:8.0
        env: { MYSQL_ROOT_PASSWORD: testpass, MYSQL_DATABASE: stadiumeats }
        ports: ['3306:3306']
        options: >-
          --health-cmd="mysqladmin ping -h localhost"
          --health-interval=10s --health-timeout=5s --health-retries=5
    steps:
      - uses: actions/checkout@v4
      - uses: actions/setup-java@v4
        with: { java-version: '11', distribution: 'temurin', cache: maven }
      - run: mvn clean verify
      - uses: actions/upload-artifact@v4
        with: { name: stadiumeats-war, path: target/stadiumeats.war }
```

---

## ⚠️ Gestion des erreurs & UX

### Codes HTTP utilisés

| Code | Signification | Utilisation |
|------|--------------|-------------|
| `200` | OK | GET réussi, PUT réussi, logout |
| `201` | Created | Register, new order, new menu item |
| `400` | Bad Request | Validation échouée, JSON malformé |
| `401` | Unauthorized | Session absente ou expirée |
| `403` | Forbidden | Rôle insuffisant |
| `404` | Not Found | Ressource ou endpoint inexistant |
| `500` | Server Error | Erreur DB, exception inattendue |

### Format JSON des erreurs

```json
{"error": "Message d'erreur lisible par l'utilisateur"}
```

Les stack traces ne sont **jamais** exposées :

```java
} catch (SQLException e) {
    serverError(resp, "Database error");  // Pas e.getMessage()
}
```

### Feedback utilisateur (Frontend)

| Composant | Comportement |
|-----------|-------------|
| **Spinner** | Overlay plein écran pendant chaque appel API |
| **Toast succès** | Notification verte glissante, disparaît après 3s |
| **Toast erreur** | Notification rouge avec le message d'erreur API |
| **Badge panier** | Compteur temps réel sur le bouton Cart |
| **Carte bancaire** | Preview live reflétant la saisie en temps réel |
| **Auto-refresh** | Dashboard worker rafraîchi toutes les 30 secondes |

---

## ✅ Validation des données

### Règles de validation : Frontend vs Backend vs SQL

| Règle | Frontend (JS) | Backend (Java) | SQL |
|-------|:---:|:---:|:---:|
| Username requis | ✅ `required` | ✅ `AuthService` | ✅ `NOT NULL` |
| Email valide | ✅ `type="email"` | ✅ `AuthService` | ✅ `NOT NULL UNIQUE` |
| Mot de passe ≥ 6 chars | ✅ `required` | ✅ `AuthService` | — |
| Username unique | — | ✅ `findByUsername()` | ✅ `UNIQUE` |
| Email unique | — | ✅ `findByEmail()` | ✅ `UNIQUE` |
| Siège requis | ✅ `required` | ✅ `OrderService` | ✅ `NOT NULL` |
| Panier non vide | ✅ JS check | ✅ `OrderService` | — |
| Quantité > 0 | ✅ JS check | ✅ `OrderService` | ✅ `CHECK` |
| Article disponible | — | ✅ `isAvailable()` | — |
| Carte 16 chiffres | ✅ regex + maxlength | — (simulation) | — |
| Expiry MM/YY valide | ✅ format + non expiré | — (simulation) | — |
| CVV 3-4 chiffres | ✅ regex + maxlength | — (simulation) | — |
| Rôle valide | — | ✅ liste autorisée | ✅ `ENUM` |
| Statut valide | — | ✅ liste autorisée | ✅ `ENUM` |

---

## 🔒 Sécurité

### Mesures implémentées

| Mesure | Implémentation | Fichier |
|--------|---------------|---------|
| **Hachage BCrypt** | `BCrypt.hashpw()` coût 10 | `AuthService.java` |
| **PreparedStatement** | 100% des requêtes, zéro concaténation | `*DAOImpl.java` |
| **Mot de passe jamais retourné** | `transient` + `setPasswordHash(null)` | `User.java`, `AuthService.java` |
| **RBAC** | `requireRole()` en haut de chaque handler | `BaseApiServlet.java` |
| **Échappement XSS (sortie)** | `escHtml()` sur tous les champs injectés en `innerHTML` (nom, description, siège, username, email…) ; IDs forcés en `Number()` | `app.js` |
| **En-têtes de sécurité** | `Content-Security-Policy`, `X-Content-Type-Options`, `X-Frame-Options`, `Referrer-Policy`, `Permissions-Policy` — appliqués à **toutes** les réponses (`/*`, page HTML incluse) | `SecurityHeadersFilter.java` |
| **CSP (defense-in-depth)** | `default-src 'self'`, `object-src 'none'`, `frame-ancestors 'none'`, `base-uri 'self'`, `form-action 'self'` | `SecurityHeadersFilter.java` |
| **CORS restrictif** | Whitelist d'origines, `Allow-Credentials: true` (sur `/api/*`) | `CorsFilter.java` |
| **HttpOnly cookie** | `<http-only>true</http-only>` | `web.xml` |
| **Secure cookie** | `<secure>` configurable | `web.xml` |
| **SameSite** | Lax par défaut (navigateurs modernes) | `web.xml` (documenté) |
| **CSRF** | JSON `Content-Type` non envoyable par formulaire HTML | `web.xml` (documenté) |
| **Credentials séparées** | `db.properties` dans `.gitignore` | `db.properties` |
| **Pas de stack traces** | Messages génériques dans tous les catch | Tous les servlets |

### Matrice RBAC

| Endpoint | CLIENT | WORKER | ADMIN |
|----------|:------:|:------:|:-----:|
| `POST /api/auth/login` | ✅ | ✅ | ✅ |
| `POST /api/auth/register` | ✅ | ✅ | ✅ |
| `POST /api/auth/logout` | ✅ | ✅ | ✅ |
| `GET /api/auth/users` | ❌ | ❌ | ✅ |
| `PUT /api/auth/users/{id}/role` | ❌ | ❌ | ✅ |
| `GET /api/menu` | ✅ | ✅ | ✅ |
| `POST /api/menu` | ❌ | ❌ | ✅ |
| `PUT /api/menu/{id}` | ❌ | ❌ | ✅ |
| `DELETE /api/menu/{id}` | ❌ | ❌ | ✅ |
| `POST /api/orders` | ✅ | ❌ | ❌ |
| `GET /api/orders` | ✅ (propres) | ✅ (actives) | ✅ (toutes) |
| `PUT /api/orders/{id}/status` | ❌ | ✅ | ✅ |

### Recommandations production

> 💡 **Recommandation :** Avant un déploiement en production :
> - Configurer **HTTPS** dans Tomcat ou via reverse proxy Nginx
> - Passer `<secure>true</secure>` dans `web.xml`
> - Ajouter du **rate limiting** sur `/api/auth/login`
> - Mettre en place un **audit log** des actions sensibles

---

## 🌐 Compatibilité multiplateforme

### Navigateurs supportés

| Navigateur | Supporté | Notes |
|------------|:--------:|-------|
| Chrome 90+ | ✅ | Navigateur principal de développement |
| Firefox 88+ | ✅ | CSS Grid et Flexbox supportés |
| Safari 14+ | ✅ | CSS standard, pas de préfixes vendeur |
| Edge 90+ | ✅ | Basé sur Chromium |
| IE 11 | ❌ | Non supporté (ES6+, CSS variables) |

### Breakpoints responsive

| Breakpoint | Cible | Adaptations |
|------------|-------|-------------|
| `@media (max-width: 480px)` | 📱 Mobile | Nav empilée, grille 1 colonne, modale plein écran |
| `@media (max-width: 768px)` | 📱 Tablette | Nav wrapping, grille 2 colonnes, stat-cards empilées |
| `@media (min-width: 1400px)` | 🖥️ Grand écran | Grille 4 colonnes, conteneurs max-width 1200px |
| `prefers-reduced-motion` | ♿ Accessibilité | Animations/transitions désactivées |

---

## 📚 Documentation

### Couverture Javadoc

| Composant | Couverture | Détails |
|-----------|:----------:|---------|
| Interfaces DAO | ✅ 100% | `GenericDAO`, `UserDAO`, `MenuItemDAO`, `OrderDAO` |
| Implementations DAO | ✅ 100% | 29 méthodes avec `@param`, `@return`, `@throws` |
| Services | ✅ 100% | `AuthService`, `OrderService`, `PaymentStrategy` |
| Servlets | ✅ 100% | `BaseApiServlet` et tous les handlers |
| Util | ✅ 100% | `ConnectionFactory`, `CorsFilter`, `SecurityHeadersFilter` |

### Générer la Javadoc

```bash
mvn javadoc:javadoc
# Résultat dans target/site/apidocs/
```

### Instructions de déploiement Tomcat

Voir la section [🚀 Installation & Déploiement](#-installation--déploiement) pour le guide complet étape par étape.

### Diagrammes UML

Le dossier `uml/` contient les diagrammes PlantUML (`.puml`) du projet :

| Fichier | Diagramme |
|---------|-----------|
| `uml/use_case.puml` | Cas d'utilisation (CLIENT / WORKER / ADMIN) |
| `uml/class_diagram.puml` | Diagramme de classes (models, DAO, services, patterns) |
| `uml/activity_diagram.puml` | Diagramme d'activité (flux de commande) |
| `uml/sequence_login.puml` | Séquence — authentification |
| `uml/sequence_place_order.puml` | Séquence — passage d'une commande |
| `uml/sequence_delivery.puml` | Séquence — livraison par le worker |

```bash
# Générer les images PNG/SVG depuis les sources .puml
plantuml uml/*.puml
```

---

## ♿ Accessibilité

### Checklist WCAG 2.1 AA

| Critère | Statut | Implémentation |
|---------|:------:|----------------|
| Skip navigation | ✅ | `<a class="skip-link">Aller au contenu principal</a>` |
| Labels formulaires | ✅ | `<label for="...">` sur tous les champs |
| `aria-live` sur toasts | ✅ | `<div id="toast-container" aria-live="polite" role="status">` |
| `role="dialog"` modales | ✅ | `aria-modal="true"` + `aria-labelledby` sur les 2 modales |
| `role="alert"` erreurs | ✅ | `aria-live="assertive"` sur les 4 erreurs carte + erreur paiement |
| `aria-label` boutons | ✅ | Panier (`Voir le panier`), Logout (`Déconnexion`) |
| Rôles sémantiques | ✅ | `role="main"`, `role="navigation"`, `role="status"` |
| Focus visible | ✅ | `:focus-visible` avec outline vert + box-shadow |
| Focus management | ✅ | Auto-focus sur premier input à l'ouverture des modales |
| Reduced motion | ✅ | `@media (prefers-reduced-motion: reduce)` |
| Contrastes dark theme | ✅ | Fond `#0a0a0f` + texte `#e8e8f0` + accent `#00ff87` |

---

## ⚙️ Gestion de la configuration

### Fichier `db.properties`

```properties
db.url=jdbc:mysql://localhost:3306/stadiumeats?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true
db.username=root
db.password=votre_mot_de_passe
```

### Variables d'environnement (prioritaires)

`ConnectionFactory` vérifie d'abord les variables d'environnement, puis retombe sur `db.properties` :

| Variable | Fallback | Description |
|----------|----------|-------------|
| `DB_URL` | `db.url` | URL JDBC complète |
| `DB_USERNAME` | `db.username` | Utilisateur MySQL |
| `DB_PASSWORD` | `db.password` | Mot de passe MySQL |

### Profils Maven

```bash
mvn clean package -Pdev    # Profil développement (défaut)
mvn clean package -Pprod   # Profil production
```

### Docker Compose

```yaml
# docker-compose.yml
version: '3.8'
services:
  db:
    image: mysql:8.0
    environment:
      MYSQL_ROOT_PASSWORD: root
      MYSQL_DATABASE: stadiumeats
    ports: ["3306:3306"]
    volumes:
      - ./sql/schema.sql:/docker-entrypoint-initdb.d/01-schema.sql
      - ./sql/data.sql:/docker-entrypoint-initdb.d/02-data.sql
    healthcheck:
      test: ["CMD", "mysqladmin", "ping", "-h", "localhost"]

  app:
    build: .
    ports: ["8080:8080"]
    depends_on:
      db: { condition: service_healthy }
    environment:
      DB_URL: jdbc:mysql://db:3306/stadiumeats?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true
      DB_USERNAME: root
      DB_PASSWORD: root
```

```bash
docker-compose up -d      # Démarrer tout
docker-compose down       # Arrêter tout
```

### Fichier `.gitignore`

```gitignore
target/                           # Build Maven
*.war, *.jar, *.class             # Artefacts compilés
src/main/resources/db.properties  # Credentials (NE JAMAIS COMMITTER)
.idea/, .vscode/, *.iml           # IDEs
.DS_Store, Thumbs.db              # Fichiers OS
```

---

## 🚀 Installation & Déploiement

### Prérequis

| Logiciel | Version | Vérification |
|----------|---------|-------------|
| Java JDK | 11+ | `java -version` |
| Maven | 3.8+ | `mvn -version` |
| MySQL | 8.0 | `mysql --version` |
| Tomcat | 10.1 | [Télécharger](https://tomcat.apache.org/download-10.cgi) |

### Étape 1 — Cloner le projet

```bash
git clone https://github.com/votre-repo/stadiumeats.git
cd stadiumeats
```

### Étape 2 — Créer la base de données

```bash
mysql -u root -p < sql/schema.sql
mysql -u root -p < sql/data.sql
```

### Étape 3 — Configurer la connexion

```bash
# Créer src/main/resources/db.properties
cat > src/main/resources/db.properties << EOF
db.url=jdbc:mysql://localhost:3306/stadiumeats?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true
db.username=root
db.password=votre_mot_de_passe
EOF
```

### Étape 4 — Compiler et packager

```bash
mvn clean package
# ✅ Tests run: 25, Failures: 0, Errors: 0
# ✅ BUILD SUCCESS → target/stadiumeats.war
```

### Étape 5 — Déployer sur Tomcat

```bash
cp target/stadiumeats.war /chemin/vers/tomcat10/webapps/
/chemin/vers/tomcat10/bin/startup.sh      # Linux/macOS
C:\tomcat10\bin\startup.bat               # Windows
```

### Étape 6 — Accéder à l'application

```
http://localhost:8080/stadiumeats/
```

### Comptes de test (seed data)

| Utilisateur | Mot de passe | Rôle |
|-------------|-------------|------|
| `admin` | `admin123` | ADMIN |
| `worker1` | `worker123` | WORKER |
| `client1` | `client123` | CLIENT |

---

## 🧪 Tests

### Exécuter les tests

```bash
mvn test
```

```
[INFO] Tests run: 25, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

### Liste des 25 tests

Les tests unitaires utilisent **JUnit 5 + Mockito** (couche DAO mockée, aucune DB requise).
Les tests d'intégration utilisent **JUnit 5 + H2** (base en mémoire, mode compatibilité MySQL).

#### AuthServiceTest — 7 tests

| # | Test | Vérifie |
|---|------|---------|
| 1 | `testRegisterSuccess` | Inscription réussie, rôle CLIENT, hash effacé |
| 2 | `testRegisterDuplicateUsername` | Rejet si username pris |
| 3 | `testRegisterDuplicateEmail` | Rejet si email pris |
| 4 | `testRegisterPasswordTooShort` | Rejet si password < 6 chars |
| 5 | `testLoginSuccess` | Authentification BCrypt réussie |
| 6 | `testLoginWrongPassword` | Rejet avec "Invalid credentials" |
| 7 | `testLoginUserNotFound` | Rejet avec "Invalid credentials" |

#### OrderServiceTest — 8 tests

| # | Test | Vérifie |
|---|------|---------|
| 1 | `testPlaceOrderSuccessCash` | Commande CASH, total correct |
| 2 | `testPlaceOrderSuccessOnline` | Commande ONLINE, total correct |
| 3 | `testPlaceOrderInvalidMenuItem` | Rejet si article inexistant |
| 4 | `testPlaceOrderEmptyCart` | Rejet si panier vide |
| 5 | `testPlaceOrderMissingSeatNumber` | Rejet si siège manquant |
| 6 | `testUpdateOrderStatus` | PENDING → IN_DELIVERY |
| 7 | `testUpdateOrderStatusInvalidValue` | Rejet statut invalide |
| 8 | `testUpdateOrderStatusNotFound` | Rejet commande inexistante |

#### MenuItemDAOIntegrationTest — 10 tests (H2 in-memory)

| # | Test | Vérifie |
|---|------|---------|
| 1 | `testSave` | INSERT — persistance d'articles |
| 2 | `testFindAll` | SELECT — tri par catégorie puis nom |
| 3 | `testFindById` | SELECT — article correct par ID |
| 4 | `testFindByIdNotFound` | SELECT — vide si ID inexistant |
| 5 | `testFindAllAvailable` | Filtre `available = TRUE` |
| 6 | `testFindByCategory` | Filtre par catégorie |
| 7 | `testUpdate` | UPDATE — modification des champs |
| 8 | `testDeleteById` | DELETE — suppression d'un article |
| 9 | `testQuantityConstraint` | Contrainte `CHECK quantity > 0` |
| 10 | `testUniqueUsernameConstraint` | Contrainte `UNIQUE username` |

### Couverture

| Couche | Couverte | Type |
|--------|:--------:|------|
| Service (AuthService) | ✅ | Unitaire (Mockito) |
| Service (OrderService) | ✅ | Unitaire (Mockito) |
| DAO (MenuItemDAO) | ✅ | Intégration (H2 + schéma réel) |
| Contraintes SQL | ✅ | Intégration (CHECK, UNIQUE) |
| Servlet | ❌ | Non couvert |

> 💡 **Recommandation :** Étendre les tests d'intégration aux autres DAO (User, Order) et ajouter des tests servlet avec `MockHttpServletRequest`.

---

## 🗺️ Roadmap

### Court terme

- [ ] Adopter la stratégie Git (branches `main`/`develop`/`feature/*`)
- [x] Mettre en place le pipeline CI/CD GitHub Actions
- [ ] Documenter les contributions détaillées par membre

### Moyen terme

- [x] Ajouter des tests d'intégration DAO (base H2 embarquée)
- [ ] Étendre les tests d'intégration aux DAO User et Order + tests servlet
- [ ] Migrer vers HikariCP (pool de connexions)
- [ ] Ajouter un reverse proxy Nginx avec HTTPS
- [ ] Implémenter le rate limiting sur `/api/auth/login`

### Long terme

- [ ] Intégration passerelle de paiement réelle (Stripe)
- [ ] Notifications WebSocket temps réel (remplacer le polling)
- [ ] Application mobile PWA
- [ ] Dashboard analytics administrateur
- [ ] Support multi-stades et multi-tenancy

---

## 📄 Licence

Ce projet est distribué sous licence **MIT**. Voir le fichier [LICENSE](LICENSE) pour plus de détails.

---

> **Déploiement rapide :** `mvn clean package` → copier `target/stadiumeats.war` dans Tomcat 10.1 `webapps/` → ouvrir `http://localhost:8080/stadiumeats/`
