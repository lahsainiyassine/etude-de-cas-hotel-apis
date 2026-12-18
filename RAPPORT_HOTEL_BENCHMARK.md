# Étude de Cas : Analyse Scalabilité/Performance des APIs Modernes — Gestion d'Hôtel

## Architecture & Modèle de Données
- **Entités :** `Client` (`id`, `nom`, `prenom`, `email`, `telephone`), `Chambre` (`id`, `type`, `prix`, `disponible`), `Reservation` (`client`, `chambre`, `dateDebut`, `dateFin`, `preferences`).
- **APIs comparées :** REST, SOAP (XML), GraphQL, gRPC (Protobuf).
- **Protocole de test :** charges `10`, `100`, `500`, `1000` requêtes concurrentes ; payloads `1 KB`, `10 KB`, `100 KB` ; 3 répétitions ; monitoring Prometheus + Grafana.

## Synthèse Comparative (Grille des 7 Tableaux)
1. **Latence (ms) :** gRPC (Protobuf/HTTP2) < REST (JSON) < GraphQL (parsing AST) < SOAP (XML/enveloppe).
2. **Débit (req/s) :** gRPC offre le débit le plus élevé sous forte concurrence (500–1000 req), suivi de REST.
3. **CPU (%) & Mémoire (MB) :** SOAP consomme le plus de CPU/RAM (sérialisation XML), gRPC le moins (binaire Protobuf).
4. **Simplicité d'implémentation :** REST est le plus rapide à mettre en place et outiller, suivi de GraphQL, gRPC puis SOAP.
5. **Sécurité :** Tous supportent TLS/SSL + OAuth2/JWT ; SOAP dispose en plus de WS-Security natif ; GraphQL nécessite une protection contre la profondeur des requêtes.
6. **Recommandation :**
   - **Microservices internes haute performance :** gRPC
   - **APIs publiques / Web / Mobile standards :** REST
   - **Agrégation front-end flexible :** GraphQL
   - **Systèmes bancaires / legacy WS-Security :** SOAP
