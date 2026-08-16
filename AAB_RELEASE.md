# Publier OneRent sur Google Play

## Technique (projet)

- `applicationId` = **`com.onerent.android`**
- `compileSdk` / `targetSdk` = **36**
- AAB : `./gradlew bundleRelease`
- Sortie : `app/build/outputs/bundle/release/app-release.aab`

## Signature

```bash
cp keystore.properties.example keystore.properties
# Éditer + placer release.keystore à la racine
./gradlew bundleRelease
```

## Google Sign-In

Dans `local.properties` :

```
GOOGLE_WEB_CLIENT_ID=xxxxx.apps.googleusercontent.com
```

## Privacy / Terms

Fichiers dans `docs/`. Activer GitHub Pages (branch `/docs`).

- https://kameltalbi.github.io/RentOne-Android/privacy.html
- https://kameltalbi.github.io/RentOne-Android/terms.html

## Abonnements Play Console

| ID produit | Plan |
|------------|------|
| `onerent_investor_monthly` | Investor |
| `onerent_pro_monthly` | Pro |

## Checklist

- [ ] Pages privacy / terms en ligne
- [ ] Produits d’abonnement créés
- [ ] GOOGLE_WEB_CLIENT_ID renseigné
- [ ] Fiche Play (icône 512, captures, description)
- [ ] Data safety + classification
- [ ] Sauvegarder `release.keystore` hors du repo
