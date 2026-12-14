# Étude de cas — RestTemplate, Feign et WebClient avec Eureka et Consul

Le service Voiture expose `GET /api/cars/byClient/{clientId}` sur le port 8089. Le service Client appelle exactement cette API par trois clients HTTP et expose les résultats sur le port 8088. `WebClient.block()` est volontaire : cette étude compare trois appels synchrones. Les services utilisent le nom logique `service-voiture` avec Spring Cloud LoadBalancer.

## Construire

```powershell
mvn clean test
```

## Mode Eureka

Dans trois terminaux, depuis la racine du projet :

```powershell
mvn -pl eureka-server spring-boot:run
mvn -pl service-voiture spring-boot:run -Dspring-boot.run.profiles=eureka
mvn -pl service-client spring-boot:run -Dspring-boot.run.profiles=eureka
```

Vérifier [Eureka](http://localhost:8761/) puis les trois URL :

```text
http://localhost:8088/api/clients/1/car/rest
http://localhost:8088/api/clients/1/car/feign
http://localhost:8088/api/clients/1/car/webclient
```

Les trois réponses doivent décrire la même Toyota Yaris.

## Mode Consul

Arrêter les services Eureka, puis :

```powershell
docker compose up -d consul
mvn -pl service-voiture spring-boot:run -Dspring-boot.run.profiles=consul
mvn -pl service-client spring-boot:run -Dspring-boot.run.profiles=consul
```

Vérifier [Consul](http://localhost:8500/ui/) : `service-client` et `service-voiture` doivent être en état passant. Les trois URL restent identiques. Le changement de profil désactive le client de découverte inutilisé.

## Mesures et résilience

```powershell
python scripts/benchmark.py --requests 1000 --concurrency 10 100 500 1000
```

Le script écrit `results/benchmark.csv` avec erreurs, latences p50/p95 et requêtes par seconde pour chaque méthode. Répéter les mesures trois fois après échauffement, sur la même machine et avec la même configuration. `CAR_DELAY_MS=20` peut ajouter un délai constant côté Voiture.

Pour examiner la tolérance aux pannes, arrêter Voiture puis appeler chaque URL ; relever le code HTTP et le temps d'échec. Redémarrer Voiture et vérifier la reprise via Eureka ou Consul. Pour suivre les ressources, relever les métriques des processus Java avec le Gestionnaire des tâches ou `Get-Process java` pendant chaque palier. Les chiffres doivent provenir des mesures réelles, sans remplir le tableau avec des estimations.
