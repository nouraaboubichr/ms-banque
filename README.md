# TP Spring Boot — MS Banque

API REST pédagogique avec Spring Web, Spring Data JPA, H2, Lombok, DevTools,
Swagger/OpenAPI et support JSON/XML.

## 1. Prérequis

- JDK 17 (sélectionner JDK 17 dans IntelliJ).
- Maven 3.6.3+ (ou Maven intégré à IntelliJ).
- IntelliJ IDEA / Eclipse.

Le projet suit la structure standard d'un projet Spring Initializr. La version
Spring Boot 3.0.13 est choisie pour rester cohérent avec springdoc 2.1.0 du TP.
Avec Spring Boot 3, les imports JPA utilisent **jakarta.persistence** au lieu de
**javax.persistence**. Ce projet de laboratoire utilise des versions anciennes :
ne pas déployer cette configuration en production.

## 2. Lancer

Décompresser le ZIP, ouvrir le dossier `ms-banque` en tant que projet Maven
(pom.xml), puis charger les dépendances. Activer Annotation Processing dans
IntelliJ si les méthodes Lombok ne sont pas reconnues par l'IDE.

Exécuter `ma.rest.spring.MsBanqueApplication` ou lancer dans le terminal :

```bash
mvn spring-boot:run
```

Le port est **8082** (et non 8080). Le démarrage crée trois comptes de
démonstration avec soldes aléatoires et types COURANT / EPARGNE.

## 3. Console H2

URL : http://localhost:8082/h2-console

| Champ | Valeur |
|---|---|
| Driver Class | org.h2.Driver |
| JDBC URL | jdbc:h2:mem:banque |
| User Name | sa |
| Password | (laisser vide) |

Cliquer sur Connect, puis exécuter :

```sql
SELECT * FROM COMPTE;
```

H2 fonctionne en mémoire : les données sont perdues à l'arrêt de l'application.
Pas besoin d'installer MySQL ou XAMPP.

## 4. Swagger

- Swagger UI : http://localhost:8082/swagger-ui.html
- OpenAPI JSON : http://localhost:8082/v3/api-docs

## 5. API REST

| Méthode | Endpoint | Statut si succès |
|---|---|---|
| GET | /banque/comptes | 200 |
| GET | /banque/comptes/{id} | 200 |
| POST | /banque/comptes | 201 + Location |
| PUT | /banque/comptes/{id} | 200 |
| DELETE | /banque/comptes/{id} | 200, corps vide |

Un compte inexistant renvoie 404. POST et PUT acceptent JSON ou XML.

JSON :

```json
{
  "solde": 1500.0,
  "dateCreation": "2024-11-01",
  "type": "COURANT"
}
```

XML :

```xml
<compte>
    <solde>1500.0</solde>
    <dateCreation>2024-11-01</dateCreation>
    <type>COURANT</type>
</compte>
```

Pour choisir le format de réponse, définir le header **Accept** à
application/json ou application/xml. Pour POST / PUT, configurer aussi
**Content-Type** au format de la requête.

Exemples terminal :

```bash
curl -H "Accept: application/json" http://localhost:8082/banque/comptes
curl -H "Accept: application/xml" http://localhost:8082/banque/comptes
```

Sous Windows PowerShell, utiliser curl.exe. Pour POST/PUT, importer la collection
`MS-Banque.postman_collection.json` dans Postman ou utiliser `requests.http`
dans IntelliJ avec le client HTTP.

Dans SoapUI, créer un projet REST à partir de l'URL
http://localhost:8082/banque/comptes, sélectionner GET et ajouter le header
Accept avec la valeur application/xml ou application/json.

## 6. Tests automatisés

```bash
mvn test
```

CompteControllerTest vérifie le CRUD JSON/XML, le statut 201, le header Location,
les réponses 404 et la validation de base. Les tests utilisent une base H2 dédiée
(jdbc:h2:mem:banque_tests).

## Remarque

Le solde utilise double, conformément au TP. Pour une véritable application
bancaire, prévoir BigDecimal, des règles métier, des transactions, l'authentification
et une base persistante sécurisée. La console H2 est activée uniquement pour
cette démonstration locale.
