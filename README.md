# MicroBank Manager

Application web de gestion d'une institution de microfinance — Jakarta EE (Servlets, JSP, JSTL, JPA/Hibernate).
Projet de fin de module — Licence 3 IAGE — Développement Web Java / Jakarta EE.

## 1. Fonctionnalités

### Authentification & sécurité
- Connexion par formulaire JSP (`/login`), session utilisateur gérée avec `HttpSession`.
- Protection de toutes les pages par un `Filter` (`AuthFilter`) : redirection vers `/login` si aucune
  session active.
- Deux rôles : **AGENT** et **ADMIN**. Les pages de gestion des utilisateurs (`/users/*`) sont
  réservées à l'ADMIN (accès direct par URL bloqué avec une erreur 403 pour un AGENT).
- Mots de passe hachés (SHA-256 + sel aléatoire), jamais stockés ni affichés en clair.

### Gestion des clients
- Création, modification, suppression et consultation d'un client (nom, prénom, date de naissance,
  téléphone, email, adresse, numéro de pièce, statut).
- Liste des clients avec **recherche** (nom, prénom, téléphone, numéro de pièce) et **pagination**
  réalisées côté base de données via JPA (`setFirstResult` / `setMaxResults`), jamais en mémoire.
- Un client ne peut pas être supprimé s'il possède déjà des comptes.

### Gestion des comptes
- Ouverture d'un compte (COURANT ou ÉPARGNE) pour un client, avec dépôt initial optionnel et numéro
  de compte généré automatiquement et garanti unique.
- Consultation du détail d'un compte (titulaire, type, solde, date d'ouverture, statut, dernières
  opérations).
- Changement de statut d'un compte : ACTIF / BLOQUÉ / CLÔTURÉ.
- Liste des comptes avec recherche (numéro de compte, nom/prénom du titulaire) et pagination JPA.

### Opérations bancaires
- **Dépôt**, **retrait** et **virement** entre deux comptes, avec règles métier strictes :
  montant strictement positif, compte(s) actif(s), solde suffisant, comptes source et destination
  différents pour un virement.
- Chaque opération financière est exécutée dans **une transaction JPA unique** : pour un virement,
  le débit, le crédit et l'enregistrement des deux écritures sont atomiques — en cas d'erreur,
  `rollback()` annule tout, aucune écriture partielle n'est possible.
- **Historique des opérations** d'un compte, filtrable par type, période (date de début/fin) et
  montant (min/max), et **paginé côté base de données** avec JPA.

### Documents & export
- Génération d'un **relevé de compte au format PDF** (client, compte, période, liste des opérations,
  total des dépôts, total des retraits, solde final) via la bibliothèque OpenPDF.
- **Export CSV** de l'historique des opérations (`Date;Reference;Type;Montant;Description`), avec
  conservation des filtres actifs à l'écran.

### Tableau de bord
- Après connexion : nombre total de clients, nombre total de comptes, solde total de l'institution,
  nombre d'opérations effectuées le jour même.

### Gestion des utilisateurs (ADMIN)
- Création et modification d'agents/administrateurs.
- Activation / désactivation d'un compte utilisateur (empêche la connexion sans supprimer les données).

### Interface
- Interface responsive avec **Bootstrap 5** : navbar, formulaires, tableaux, boutons d'action,
  messages de succès/erreur, badges de statut colorés.
- Validation des formulaires côté serveur avec messages d'erreur clairs affichés dans les JSP
  (champs obligatoires, format email, montant positif, solde suffisant, etc.).

## 2. Technologies & outils utilisés

| Catégorie | Technologie |
|---|---|
| Langage | Java 17 |
| Plateforme web | Jakarta EE 10 — Jakarta Servlet 6.0, Jakarta Server Pages (JSP) 3.1, JSTL 3.0 |
| Persistance | JPA (Jakarta Persistence 3.1) avec **Hibernate ORM 6.4** comme fournisseur, `EntityManager`, `persistence.xml` |
| Base de données | MySQL 8+ |
| Serveur d'applications | Apache Tomcat 10.1+ |
| Build | Apache Maven (packaging `war`) |
| Interface / CSS | Bootstrap 5 (CDN) |
| Génération PDF | [OpenPDF](https://github.com/LibrePDF/OpenPDF) (fork libre d'iText) |
| Sécurité mots de passe | SHA-256 + sel aléatoire (implémentation maison, `PasswordUtil`) |
| IDE recommandé | IntelliJ IDEA (Ultimate pour le support natif Application Servers) |
| Gestion de version | Git / GitHub |
| Architecture | MVC (Servlets = contrôleurs, JSP = vues, JPA = modèle) + couche **DAO** + couche **Service** (règles métier et transactions) |

## 3. Prerequis

- **JDK 17** (ou superieur)
- **Apache Maven** (IntelliJ embarque sa propre distribution Maven, aucune installation manuelle n'est requise)
- **MySQL 8+** (serveur local ou distant)
- **Apache Tomcat 10.1+** (namespace `jakarta.*`, ne fonctionne PAS avec Tomcat 9 ou anterieur)
- **IntelliJ IDEA**
  - *Ultimate* : support natif Jakarta EE / Application Servers (recommande)
  - *Community* : installer le plugin **Smart Tomcat** (Settings > Plugins) pour deployer un WAR sur Tomcat

## 4. Creation de la base de donnees

Executer le script fourni a la racine du projet :

```bash
mysql -u root -p < database.sql
```

Ce script cree la base `microbank_db`, les tables (`users`, `clients`, `accounts`, `operations`)
et quelques clients/comptes de demonstration.

> Les comptes utilisateurs de test (admin / agent) ne sont **pas** dans le script SQL : ils sont
> crees automatiquement au premier demarrage de l'application (voir `AppContextListener`), avec un
> mot de passe hache (SHA-256 + sel). Cela evite de stocker un mot de passe en clair dans un fichier SQL.

## 5. Configuration de `persistence.xml`

Le fichier se trouve dans `src/main/resources/META-INF/persistence.xml`.
Adapter les identifiants de connexion a votre environnement :

```xml
<property name="jakarta.persistence.jdbc.url"
          value="jdbc:mysql://localhost:3306/microbank_db?useSSL=false&amp;serverTimezone=UTC&amp;allowPublicKeyRetrieval=true"/>
<property name="jakarta.persistence.jdbc.user" value="root"/>
<property name="jakarta.persistence.jdbc.password" value=""/>
```

`hibernate.hbm2ddl.auto` est volontairement en `validate` : le schema doit deja exister
(cree via `database.sql`) — Hibernate ne modifie jamais la structure de la base.

## 6. Ouverture et lancement dans IntelliJ IDEA

1. **File > Open** puis selectionner le dossier `microbank-manager` (le `pom.xml` est detecte automatiquement).
2. Attendre le telechargement des dependances Maven (barre de progression en bas a droite).
3. **File > Project Structure > Project** : verifier que le SDK est bien un JDK 17.
4. Configurer l'artefact web :
   - **File > Project Structure > Artifacts > + > Web Application: Exploded > From modules...**
   - Selectionner `microbank-manager`, valider (IntelliJ Ultimate uniquement).
5. Ajouter une configuration de lancement :
   - **Run > Edit Configurations > + > Tomcat Server > Local**
   - Renseigner le chemin d'installation de Tomcat 10.1+
   - Onglet **Deployment** : ajouter l'artefact `microbank-manager:war exploded`
   - *(IntelliJ Community avec Smart Tomcat)* : clic droit sur `pom.xml > Add Framework Support`
     n'est pas necessaire ; configurer directement Smart Tomcat avec le dossier `target/microbank-manager`
     genere par `mvn package`.
6. Lancer la configuration (bouton Run / Debug).
7. Ouvrir un navigateur : `http://localhost:8080/microbank-manager/login`

### Alternative en ligne de commande (sans IntelliJ)

```bash
mvn clean package
# copier target/microbank-manager.war dans <TOMCAT_HOME>/webapps/
# puis demarrer Tomcat (bin/startup.sh ou bin/startup.bat)
```

## 7. Comptes de test

| Login | Mot de passe | Role  |
|-------|---------------|-------|
| admin | admin123      | ADMIN |
| agent | agent123      | AGENT |

## 8. Parcours principal a tester

Connexion → Tableau de bord → Client → Compte → Operation → Historique → Recherche → Pagination → Releve PDF

1. Se connecter avec `admin` / `admin123`.
2. Creer un nouveau client (`Clients > + Nouveau client`).
3. Ouvrir un compte pour ce client avec un depot initial.
4. Depuis le detail du compte : effectuer un depot, un retrait, un virement vers un autre compte
   (utiliser le numero de compte, ex. `100001`).
5. Consulter l'historique (`Historique complet`), filtrer par type/periode/montant, paginer.
6. Telecharger le releve PDF et exporter le CSV.
7. En tant qu'`admin`, gerer les utilisateurs (`Utilisateurs`) : creer un agent, l'activer/desactiver.

## 9. Architecture (MVC)

```
src/main/java/sn/microbank/
├── controller/   Servlets (LoginServlet, ClientServlet, AccountServlet, OperationServlet, ...)
├── model/        Entites JPA (User, Client, Account, Operation) + enums
├── dao/          Acces aux donnees (EntityManager, requetes JPQL, pagination)
├── service/      Regles metier + transactions (deposit/withdraw/transfer, etc.)
├── filter/       AuthFilter (protection des pages via HttpSession)
├── util/         PasswordUtil, DateFormatUtil (fonctions JSTL pour les dates java.time)
└── config/       AppContextListener (creation des comptes de test, cycle de vie de l'EMF)

src/main/webapp/WEB-INF/views/   JSP (login, dashboard, clients, accounts, operations, users)
```

## 10. Choix techniques

- **Generation PDF** : [OpenPDF](https://github.com/LibrePDF/OpenPDF) (fork libre d'iText).
- **Hachage des mots de passe** : SHA-256 + sel aleatoire (`PasswordUtil`) — jamais affiche dans les JSP.
- **Pagination** : realisee cote base via `setFirstResult` / `setMaxResults` (JPA), jamais en memoire.
- **Transactions** : chaque operation bancaire (depot, retrait, virement) est executee dans une
  transaction JPA unique ; en cas d'erreur, `rollback()` annule toutes les modifications.
- **Dates `java.time`** : JSTL `<fmt:formatDate>` ne supportant que `java.util.Date`, une petite
  bibliotheque de fonctions EL maison (`functions.tld` + `DateFormatUtil`) formate proprement les
  `LocalDate`/`LocalDateTime` des entites dans les JSP.
