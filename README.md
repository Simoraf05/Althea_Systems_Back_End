# Althea Systems Backend

Socle Spring Boot de l’API commune à la boutique et au back-office.

## Démarrage local

Avec un JDK 17 et Maven installés, exécuter depuis la racine du dépôt sous PowerShell.

```powershell
Set-Location backend
mvn spring-boot:run
```

Dans un autre terminal, la commande suivante vérifie que le serveur HTTP répond.

```powershell
Invoke-RestMethod http://localhost:8080/api/health
```

La réponse attendue est `{"status":"UP"}`.

## Premier jalon du catalogue

La prochaine étape est de connecter PostgreSQL, de créer les tables des catégories et des produits avec une migration, puis d’implémenter `GET /api/products`. Le socle actuel démarre sans base de données.
