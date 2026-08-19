# MicroBank Manager — Documentation

## 1. Architecture MVC

L'application suit une architecture MVC classique en 4 couches, sans framework (Servlets/JSP purs) :

- **Controller** (`controller/*Servlet`) : recoit les requetes HTTP, extrait/valide les parametres,
  appelle la couche service, place les resultats en attribut de requete, puis transfere (`forward`)
  vers une JSP ou redirige (`sendRedirect`) apres une action modifiante (pattern Post/Redirect/Get).
- **Service** (`service/*Service`) : contient les regles metier (montant positif, solde suffisant,
  compte actif...) et gere les transactions JPA (`EntityTransaction`). C'est la seule couche qui
  ouvre/ferme un `EntityManager` et qui commit/rollback.
- **DAO** (`dao/*DAO`) : encapsule les requetes JPQL (CRUD, recherche, pagination). Chaque DAO recoit
  un `EntityManager` en parametre de constructeur, ce qui permet a un service de faire cooperer
  plusieurs DAO (ex. `AccountDAO` + `OperationDAO` pour un virement) dans une seule transaction.
- **Model** (`model/*`) : entites JPA annotees (`@Entity`, `@ManyToOne`, `@OneToMany`...).
- **View** (`webapp/WEB-INF/views/*.jsp`) : affichage avec JSTL (`c:`, `fmt:`), aucune logique metier.

`AuthFilter` (mapping `/*`) protege toutes les routes sauf `/login` : il verifie la presence d'un
attribut `user` dans la `HttpSession` et redirige vers `/login` sinon. Les URL `/users/*` exigent en
plus le role `ADMIN`.

## 2. Modele de donnees

```
Client 1 ────── * Account 1 ────── * Operation * ────── 1 User
```

- **Client** : identite civile (nom, prenom, telephone, email, numero de piece...). Un client peut
  posseder plusieurs comptes (`@OneToMany(mappedBy = "client")`).
- **Account** : compte bancaire (`numeroCompte` unique, `type` COURANT/EPARGNE, `solde`, `statut`
  ACTIF/BLOQUE/CLOTURE). Rattache a un client (`@ManyToOne`) ; possede plusieurs operations.
- **Operation** : mouvement financier (DEPOT, RETRAIT, VIREMENT_EMIS, VIREMENT_RECU), montant,
  reference unique, solde apres operation (pour l'affichage de l'historique). Rattachee a un compte
  et a l'utilisateur (agent) qui l'a saisie.
- **User** : agent ou administrateur (`role` AGENT/ADMIN, `statut` ACTIF/INACTIF), authentifie via
  login/mot de passe (hash SHA-256 + sel).

Un virement genere **deux** lignes `Operation` (une `VIREMENT_EMIS` sur le compte source, une
`VIREMENT_RECU` sur le compte destination) partageant le meme prefixe de reference, ce qui permet de
retrouver l'historique correct sur chacun des deux comptes independamment.

## 3. Principales fonctionnalites

- Authentification par formulaire JSP + `HttpSession`, protection des pages par `Filter`.
- CRUD clients avec validation cote serveur (nom/prenom/telephone obligatoires, email au bon format).
- Ouverture de compte avec depot initial optionnel (numero de compte genere automatiquement).
- Depot / retrait / virement avec regles metier strictes (montant positif, compte actif, solde
  suffisant, comptes source/destination distincts) et transaction JPA atomique (rollback complet en
  cas d'erreur, notamment pour le virement : debit + credit + 2 enregistrements dans une seule
  transaction).
- Historique des operations filtrable (type, periode, montant min/max) et **pagine avec JPA**
  (`setFirstResult`/`setMaxResults`, jamais en memoire).
- Recherche et pagination des clients / comptes selon le meme principe.
- Generation d'un releve de compte au format **PDF** (OpenPDF) avec totaux depots/retraits.
- Export **CSV** de l'historique (`Date;Reference;Type;Montant;Description`).
- Tableau de bord (nombre de clients, de comptes, solde total, operations du jour).
- Gestion des utilisateurs (creation, modification, activation/desactivation) reservee a l'ADMIN.

## 4. Difficultes rencontrees

- **Association LAZY hors contexte de persistance** : les DAO utilisent un `EntityManager` ferme des
  la fin de chaque appel service (`try-with-resources`). Toute association `@ManyToOne`/`@OneToMany`
  non initialisee levait donc une `LazyInitializationException` lors de l'affichage en JSP. Solution :
  utiliser `JOIN FETCH` dans les requetes JPQL qui alimentent une vue (ex. `AccountDAO.findById`
  charge le `client` associe), et transmettre explicitement en attribut de requete les collections
  necessaires (ex. liste des comptes d'un client) plutot que de naviguer les associations depuis la JSP.
- **Generation du numero de compte** : le numero devait etre unique et lisible, mais depend de l'id
  auto-genere (strategie `IDENTITY`). Solution : `persist()` puis `flush()` immediat pour obtenir
  l'id, puis mise a jour du numero de compte dans la meme transaction (une seule requete INSERT +
  un UPDATE, toujours atomique).
- **Virement inter-comptes** : garantir qu'aucune ecriture partielle ne subsiste en cas d'erreur
  (compte bloque decouvert en cours de traitement, solde insuffisant...) a impose de regrouper le
  debit, le credit et les deux insertions d'`Operation` dans une transaction unique avec `rollback()`
  explicite sur toute `BusinessException`.
- **Mots de passe** : ne jamais les afficher ni les stocker en clair. Choix d'un hash SHA-256 salé
  simple (suffisant pour un projet pedagogique) plutot que du texte clair, tout en gardant le code
  lisible sans dependance externe (BCrypt, etc.).
