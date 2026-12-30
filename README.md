# Apprendre Rust

Application Android (Kotlin, Jetpack Compose) pour apprendre Rust en français en pratiquant,
d'après *Comprehensive Rust* (`Comprehensive-Rust-francais.pdf`).

- Leçons avec coloration syntaxique, recherche et exemples à essayer directement
- QCM, trous à remplir, lignes à remettre en ordre, prédiction de sortie, écriture de code
- Projets guidés à réaliser sur ordinateur (outil en ligne de commande, API REST, site web, application PC), débloqués une fois le cours terminé
- Révision des exercices ratés, jours d'affilée, progression enregistrée sur l'appareil
- Playground : le code est compilé par <https://play.rust-lang.org> (connexion requise)

## Développement

```sh
./gradlew assembleDebug       # app/build/outputs/apk/debug/app-debug.apk
./gradlew testDebugUnitTest
```

Les tests compilent les programmes du cours si `rustc` est installé ; sinon cette partie est ignorée.
Pour enregistrer des captures des écrans : `RUSTLEARN_SHOTS=/un/dossier ./gradlew testDebugUnitTest`.

`RUSTLEARN_PROJECTS=1 ./gradlew testDebugUnitTest --tests '*ProjectBuildTest*'` suit chaque étape des projets
pour de vrai (cargo, curl, réseau et port 3000 libre requis).
