# Yoga App

Application de réservation de cours de yoga composée d'une API Spring Boot,
d'une interface Angular et de tests end-to-end Cypress.

## Prérequis

- Java 21 et Maven 3.9.3 ou supérieur
- Docker Desktop avec Docker Compose (base MySQL et tests d'intégration)
- Node.js 22.12 ou supérieur et npm
- Google Chrome pour les tests E2E en mode headless

## Installation et démarrage

Depuis la racine du dépôt, installer les dépendances du front :

```shell
cd front
npm ci
```

Dans un premier terminal, démarrer l'API depuis `back`. Spring Boot démarre
également la base MySQL définie dans `back/compose.yaml` (les paramètres sont
lus depuis `back/.env`).

```shell
cd back
mvn spring-boot:run
```

Dans un second terminal, démarrer l'interface :

```shell
cd front
npm start
```

L'application est disponible à l'adresse <http://localhost:4200> et l'API
sur <http://localhost:8080>. Le serveur Angular utilise `front/proxy.conf.json`
pour transmettre les appels API.

### Compte de démonstration

Vous pouvez vous connecter à la base de données et vérifier que la table
```USERS``` a été créée.
Pour cela, cliquez sur le lien `back_mysql` ce qui vous amènera sur la vue
complète de la base de données.

Après le démarrage de l'API, l'utilisateur administrateur peut être créé dans la
base `test`, dans l'onglet ```Exec```, il faut :

1. se connecter à la base de données. Tapez la commande ci-dessous
    ```
    mysql -u user_test -p
    ```
   L'invite de commande demandera le mot de passe. Il est : ```test_password```.
2. Se connecter au schéma de base de données `test`. Dans l'invite de commande,
   tapez la commande ci-dessous :
    ```
    use test;
    ```
3. Ajouter l'admin :
    ```sql
    INSERT INTO users(first_name, last_name, admin, email, password)
    VALUES ('Admin', 'Admin', true, 'yoga@studio.com',
            '$2a$10$.Hsa/ZjUVaHqi0tp9xieMeewrnZxrZ5pQRzddUXE/WjDu2ZThe6Iq');
    ```

Identifiants : `yoga@studio.com` / `test!1234`.

## Tests

### Frontend : tests unitaires

Depuis `front` :

```shell
npm run test
```

### Backend : tests unitaires et d'intégration

Depuis `back`, exécuter les tests unitaires :

```shell
mvn test
```

Les tests d'intégration utilisent Testcontainers et requièrent Docker. Pour
exécuter les tests unitaires et d'intégration :

```shell
mvn verify
```

### Tests end-to-end

Démarrer l'API dans un terminal (`cd back`, puis `mvn spring-boot:run`). Depuis
`front`, Cypress démarre le serveur Angular pour exécuter les scénarios :

```shell
npm run e2e:ci
```

Pour ouvrir Cypress en mode interactif :

```shell
npm run e2e
```

## Couverture de code

Le critère attendu est **au moins 80 % pour chacun des indicateurs de
couverture** (instructions/statements, branches, fonctions/méthodes et lignes),
sur le front comme sur le back. Il faut vérifier chaque colonne du rapport, pas
seulement la couverture globale.

### Frontend

Depuis `front`, exécuter les tests unitaires avec couverture :

```shell
npm run test:coverage -- --runInBand
```

Jest vérifie actuellement le seuil global de 80 % des instructions. Le rapport
affiche aussi les branches, fonctions et lignes ; il se trouve dans
`front/coverage/jest/` (rapport HTML :
`front/coverage/jest/lcov-report/index.html`).

Pour générer le rapport de couverture E2E, exécuter d'abord `npm run e2e:ci`,
puis :

```shell
npm run e2e:coverage
```

Le rapport HTML E2E est généré dans `front/coverage/index.html`.

### Backend

Depuis `back`, exécuter `mvn test` pour générer le rapport des tests unitaires,
ou `mvn verify` pour inclure les tests d'intégration :

```shell
mvn verify
```

Le rapport JaCoCo HTML est généré dans `back/target/site/jacoco/index.html` et
le rapport XML dans `back/target/site/jacoco/jacoco.xml`. Il présente notamment
les instructions, branches, lignes, complexité, méthodes et classes.

La configuration JaCoCo vérifie actuellement un minimum de 90 % de lignes par
package. Les autres indicateurs sont visibles dans le rapport : vérifier qu'ils
atteignent eux aussi au moins 80 %.

## Ressources

- Collection Postman : `back/postman/yoga.postman_collection.json`
- Captures d'écran de configuration MySQL : `back/pictures/`
