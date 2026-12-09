# Échéance

Application Android (Java, XML, ViewBinding) qui aide les étudiants à ne plus manquer une date limite :
elle range les devoirs par matière, les classe par urgence et les ajoute au calendrier du téléphone.

Mini-projet final L3 GLSI, ISIM Médenine, A.U. 2026-27.

## Fonctionnalités

- Matières : ajout, modification, suppression (les devoirs liés sont supprimés en cascade).
- Devoirs : titre, description, date limite, durée estimée (1 à 100 h), statut terminé.
- Jours restants (« Aujourd'hui », « Demain », « Dans N jours », « En retard de N jours »), tri par urgence.
- Charge de travail restante (somme des heures des devoirs non terminés).
- Ajout de la date limite au calendrier et partage d'un devoir (Intents implicites).
- Recherche par titre, thème sombre, mode de tri mémorisés.
- Français et anglais, portrait et paysage.

## Architecture

```
tn.isim.echeance
├── ui          activités et adapters
├── viewmodel   MatiereViewModel, DevoirViewModel, UrgencesViewModel
├── data
│   ├── entity  Matiere, Devoir, DevoirAvecMatiere
│   ├── dao     MatiereDao, DevoirDao
│   └── database AppDatabase (Room)
└── util        DateUtils, PrefsManager, IntentHelper, EcheanceFormatter
```

Activité → ViewModel → Repository → DAO → Room. Un écran ne parle jamais directement à la base.

## Lancer le projet

Ouvrir le dossier dans Android Studio, synchroniser Gradle, lancer `app` sur un émulateur (API 24 minimum).
