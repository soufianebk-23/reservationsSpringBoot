# Projet Réservations (Spring Boot 3)

Application web de réservation de spectacles réalisée dans le cadre de l'UE
**Projet d'intégration de développement** (ICC Bruxelles).

## Fonctionnalités

### Visiteur

- Catalogue des spectacles avec recherche et pagination
- Consultation des représentations, des artistes et des lieux
- Parcours de réservation en français, néerlandais ou anglais, selon le profil ou le choix du visiteur
- Choix des sièges sur un plan de salle et panier (sans être connecté)
- Inscription avec vérification du login et de l'email en direct, et email de confirmation

### Membre

- Connexion, déconnexion et mot de passe oublié (email de réinitialisation)
- Page de profil : consultation, modification, suppression du compte et choix de la langue
- Commande avec choix de la remise des tickets (par email ou au guichet)
- Paiement en ligne avec Stripe (carte bancaire, Bancontact)
- Historique des commandes, reprise d'un paiement et annulation automatique des commandes non payées
- Consultation de ses réservations

### Administrateur

- Gestion des spectacles, des représentations et des artistes
- Export des spectacles en CSV

### API REST

- Gestion des artistes (HATEOAS), avec les modifications réservées aux administrateurs
- Documentation Swagger : http://localhost:8080/swagger-ui/index.html

## Technologies

- Java 21
- Spring Boot 3.5.6 (Web, Data JPA, Security, Validation, Mail, HATEOAS)
- Thymeleaf, Thymeleaf Layout Dialect et Bootstrap 5
- MariaDB 10.4 et Flyway
- Stripe (paiement) et Mailtrap (emails de test)
- Maven

## Installation

1. Créer une base de données MariaDB/MySQL nommée `reservations` (utf8mb4).
2. Copier `.env.example` en `.env` et compléter les valeurs :
```
DB_USERNAME=root
DB_PASSWORD=
MAIL_USERNAME=...
MAIL_PASSWORD=...
STRIPE_SECRET_KEY=...
```
3. Lancer l'application :
```
mvn spring-boot:run
```
4. Ouvrir http://localhost:8080

Les tables et les données de test sont créées automatiquement par Flyway au démarrage.

La clé Stripe doit être une clé de **test**. Sans clé, garder la valeur de `.env.example` :
le site fonctionne, sauf le paiement.

## Tester le paiement

Sur la page de Stripe, utiliser la carte de test :

| Champ  | Valeur                      |
|--------|-----------------------------|
| Numéro | `4242 4242 4242 4242`       |
| Date   | une date future (ex. 12/30) |
| CVC    | `123`                       |

Aucun argent réel n'est débité.

## Comptes de test

Comptes de démonstration, données de test uniquement.

| Login  | Mot de passe | Rôle   |
|--------|--------------|--------|
| `bob`  | `12345678`   | ADMIN  |
| `anna` | `12345678`   | MEMBER |
| `annie` | `Courage1!` | MEMBER |
## Auteur

Soufiane Benktib, Bachelier en Informatique, ICC Bruxelles
