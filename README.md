# Currency Converter

Application Android (Kotlin, Views, View Binding) qui convertit un montant d'une devise vers une autre à partir de taux fixes (l'euro sert de devise pivot).

## Fonctionnalités

- Deux `Spinner` (source / cible) alimentés par `R.array.devises` : USD, EUR, TND, GBP, JPY, CAD
- Clavier numérique personnalisé (`TableLayout` 4 × 3), sans clavier système
- Touche `C` : remet le montant à 0 et vide le résultat
- Bouton « Convertir » : résultat arrondi à 2 décimales
- Bouton d'inversion des deux devises (relance la conversion si un résultat est affiché)
- Règles de gestion : un seul point décimal, 10 caractères maximum, Toast si montant nul, même devise = même montant
- Orientation bloquée en portrait

## Conversion

```
montant en EUR = montant / taux(source)
résultat       = montant en EUR × taux(cible)
```

Taux fixes pour 1 EUR (exercice uniquement, ne reflètent pas le cours réel) :
EUR 1.00 · USD 1.17 · TND 3.40 · GBP 0.87 · JPY 172.50 · CAD 1.62

## Cas de test

| Montant | Source | Cible | Résultat attendu |
|---------|--------|-------|------------------|
| 120 | USD | EUR | 102.56 |
| 100 | EUR | TND | 340.00 |
| 50 | GBP | USD | 67.24 |
| 10 | EUR | EUR | 10.00 |

Les captures d'écran sont à placer dans le dossier `screenshots/`.

## Lancer le projet

1. Ouvrir le dossier dans Android Studio (synchronisation Gradle automatique).
2. Lancer sur un émulateur ou un appareil (API 24 minimum).
