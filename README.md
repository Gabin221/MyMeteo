# MyMeteo - Widget Météo Trajet

Un widget Android minimaliste et intelligent conçu pour les habitants de **Besançon** (et d'ailleurs). Au lieu de donner la météo de toute la journée, il se concentre uniquement sur vos créneaux de trajet (ex: aller/retour au travail) pour vous dire si vous devez prendre un parapluie.

## ✨ Fonctionnalités
- **Focus Trajet** : Configurez vos heures de départ et de retour (ex: 7h-8h et 17h-18h).
- **Logique Prédictive** : Le soir, le widget bascule automatiquement sur les prévisions du lendemain matin.
- **Design Glassmorphism** : Interface semi-transparente moderne qui s'adapte à tous les fonds d'écran.
- **Open-Meteo API** : Utilise des données météo précises sans clé API complexe.
- **Configurable** : Latitude et Longitude modifiables pour s'adapter à votre ville (réglé par défaut sur Besançon).

## 🛠️ Installation
1. Clonez le dépôt.
2. Ouvrez le projet dans **Android Studio Ladybug** (ou version ultérieure).
3. Compilez sur votre smartphone (Target SDK 36 / Android 16).
4. Ajoutez vos créneaux horaires dans l'application.
5. Posez le widget sur votre écran d'accueil.

## 🚀 Stack Technique
- **Language** : Kotlin
- **Asynchronisme** : Kotlin Coroutines
- **UI** : XML / RemoteViews (Widget)
- **Réseau** : URL.readText (Simple & Efficace)
- **Persistance** : SharedPreferences & JSON
