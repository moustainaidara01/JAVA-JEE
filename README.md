# MicroBank Manager

Application web de gestion d'une institution de microfinance — Jakarta EE (Servlets, JSP, JSTL, JPA/Hibernate).
Projet de fin de module — Licence 3 IAGE.

## 1. Prerequis

- **JDK 17** (ou superieur)
- **Apache Maven** (IntelliJ embarque sa propre distribution Maven, aucune installation manuelle n'est requise)
- **MySQL 8+** (serveur local ou distant)
- **Apache Tomcat 10.1+** (namespace `jakarta.*`, ne fonctionne PAS avec Tomcat 9 ou anterieur)
- **IntelliJ IDEA**
  - *Ultimate* : support natif Jakarta EE / Application Servers (recommande)
  - *Community* : installer le plugin **Smart Tomcat** (Settings > Plugins) pour deployer un WAR sur Tomcat

## 2. Creation de la base de donnees

Executer le script fourni a la racine du projet :

```bash
mysql -u root -p < database.sql
```

Ce script cree la base `microbank_db`, les tables (`users`, `clients`, `accounts`, `operations`)
et quelques clients/comptes de demonstration.

> Les comptes utilisateurs de test (admin / agent) ne sont **pas** dans le script SQL : ils sont
> crees automatiquement au premier demarrage de l'application (voir `AppContextListener`), avec un
> mot de passe hache (SHA-256 + sel). Cela evite de stocker un mot de passe en clair dans un fichier SQL.

## 3. Configuration de `persistence.xml`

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

## 4. Ouverture et lancement dans IntelliJ IDEA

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

## 5. Comptes de test

| Login | Mot de passe | Role  |
|-------|---------------|-------|
| admin | admin123      | ADMIN |
| agent | agent123      | AGENT |

## 6. Parcours principal a tester

Connexion → Tableau de bord → Client → Compte → Operation → Historique → Recherche → Pagination → Releve PDF

1. Se connecter avec `admin` / `admin123`.
2. Creer un nouveau client (`Clients > + Nouveau client`).
3. Ouvrir un compte pour ce client avec un depot initial.
4. Depuis le detail du compte : effectuer un depot, un retrait, un virement vers un autre compte
   (utiliser le numero de compte, ex. `100001`).
5. Consulter l'historique (`Historique complet`), filtrer par type/periode/montant, paginer.
6. Telecharger le releve PDF et exporter le CSV.
7. En tant qu'`admin`, gerer les utilisateurs (`Utilisateurs`) : creer un agent, l'activer/desactiver.

## 7. Architecture (MVC)

```
src/main/java/sn/microbank/
├── controller/   Servlets (LoginServlet, ClientServlet, AccountServlet, OperationServlet, ...)
├── model/        Entites JPA (User, Client, Account, Operation) + enums
├── dao/          Acces aux donnees (EntityManager, requetes JPQL, pagination)
├── service/      Regles metier + transactions (deposit/withdraw/transfer, etc.)
├── filter/       AuthFilter (protection des pages via HttpSession)
└── config/       AppContextListener (creation des comptes de test, cycle de vie de l'EMF)

src/main/webapp/WEB-INF/views/   JSP (login, dashboard, clients, accounts, operations, users)
```

## 8. Choix techniques

- **Generation PDF** : [OpenPDF](https://github.com/LibrePDF/OpenPDF) (fork libre d'iText).
- **Hachage des mots de passe** : SHA-256 + sel aleatoire (`PasswordUtil`) — jamais affiche dans les JSP.
- **Pagination** : realisee cote base via `setFirstResult` / `setMaxResults` (JPA), jamais en memoire.
- **Transactions** : chaque operation bancaire (depot, retrait, virement) est executee dans une
  transaction JPA unique ; en cas d'erreur, `rollback()` annule toutes les modifications.
