# Apprendre Rust

Une application Android pour apprendre Rust en français, en pratiquant : des leçons courtes,
des exercices corrigés tout de suite, puis de vrais projets à construire sur ton ordinateur.

<p align="center">
  <img src="docs/images/accueil.png" width="24%" alt="Accueil : progression, révision des erreurs et chapitres">
  <img src="docs/images/lecon.png" width="24%" alt="Une leçon sur les commandes cargo">
  <img src="docs/images/qcm.png" width="24%" alt="Un QCM corrigé avec son explication">
  <img src="docs/images/projets.png" width="24%" alt="L'onglet Projets">
</p>

**Sommaire** : [Contenu](#contenu) · [Installation](#installation) · [Utilisation](#utilisation) ·
[Dépannage](#dépannage) · [Développement](#développement) ·
[Licence](#licence)

## Contenu

- **20 chapitres, 60 leçons et 98 exercices**, de `cargo new` à l'asynchrone et à `unsafe`
- **4 projets guidés** qui s'enchaînent : outil en ligne de commande, API REST, site web, application PC
- **Un Playground** pour écrire et exécuter du Rust depuis le téléphone
- **La révision des erreurs**, la recherche de leçons et le suivi de la progression

Le cours est adapté de [*Comprehensive Rust*](https://google.github.io/comprehensive-rust/), développé par l'équipe
Android de Google et publié sous licence [CC BY 4.0](https://creativecommons.org/licenses/by/4.0/deed.fr). Une
[traduction française en PDF](Comprehensive-Rust-francais.pdf), sous la même licence, est jointe. Cette application
n'est ni affiliée à Google ni approuvée par Google.

## Installation

### Le plus simple : télécharger l'APK

Il te faut un téléphone sous **Android 8.0 ou plus récent**. Aucun ordinateur n'est nécessaire.

1. Sur le téléphone, ouvre la [dernière version](https://github.com/IronNetta/rust/releases/latest) et télécharge
   le fichier `.apk`.
2. Ouvre le fichier et autorise ton navigateur à installer des applications quand Android le demande.
3. Appuie sur **Installer**. Android peut avertir que l'application ne vient pas du Play Store : c'est normal ici.

Pour mettre à jour, installe la nouvelle version par-dessus l'ancienne : ta progression est conservée.

### Compiler depuis un ordinateur

Cette méthode sert à modifier l'application, ou à la construire soi-même sous Windows, Linux ou macOS.

**Il te faut :**

- un téléphone sous **Android 8.0 ou plus récent** et un câble USB qui transmet les données
- un ordinateur sous Windows, Linux ou macOS, avec quelques Go libres
- une connexion internet pour la première compilation

#### 1. Préparer le téléphone

1. Ouvre **Paramètres > À propos du téléphone** et appuie 7 fois sur **Numéro de build**.
   Son emplacement varie selon les marques.
2. Dans les **Options pour les développeurs**, active **Débogage USB**
   (et **Installer via USB** si l'option existe).
3. Branche le téléphone et accepte la demande d'autorisation qui s'affiche.

#### 2. Installer les outils

Il faut Git, un JDK (17 ou 21) et Android Studio, qui fournit le SDK Android.

<details>
<summary><b>Windows</b></summary>

Dans PowerShell :

```powershell
winget install Git.Git
winget install EclipseAdoptium.Temurin.21.JDK
winget install Google.AndroidStudio
```

Ferme puis rouvre PowerShell, et indique où se trouve le SDK :

```powershell
setx ANDROID_HOME "$env:LOCALAPPDATA\Android\Sdk"
```

Rouvre PowerShell une dernière fois pour que ce réglage soit pris en compte.
Si le téléphone n'est pas détecté plus tard, installe le pilote USB de sa marque.

</details>

<details>
<summary><b>Linux</b> (Ubuntu, Debian)</summary>

```sh
sudo apt install git openjdk-21-jdk
sudo snap install android-studio --classic
echo 'export ANDROID_HOME="$HOME/Android/Sdk"' >> ~/.bashrc
source ~/.bashrc
```

Si le paquet `openjdk-21-jdk` n'existe pas sur ta version, prends `openjdk-17-jdk`.
Sans `snap`, télécharge Android Studio depuis [son site](https://developer.android.com/studio).

Pour que le téléphone soit accessible en USB :

```sh
sudo apt install android-sdk-platform-tools-common
sudo usermod -aG plugdev "$USER"
```

Ferme ta session et rouvre-la ensuite.

</details>

<details>
<summary><b>macOS</b></summary>

Avec [Homebrew](https://brew.sh/fr/) :

```sh
brew install git
brew install --cask temurin@21 android-studio
echo 'export ANDROID_HOME="$HOME/Library/Android/sdk"' >> ~/.zshrc
source ~/.zshrc
```

</details>

**Sur les trois systèmes**, lance ensuite Android Studio une fois et suis l'assistant : il télécharge le SDK
et te fait accepter les licences.

#### 3. Récupérer le code

```sh
git clone https://github.com/IronNetta/rust.git
cd rust
```

#### 4. Compiler et installer

**Avec Android Studio** : ouvre le dossier `rust`, attends la fin de la synchronisation, choisis ton téléphone
dans la barre du haut et clique sur **Run** ▶.

**Ou dans un terminal**, téléphone branché :

| Système | Commande |
| --- | --- |
| Windows | `.\gradlew.bat installDebug` |
| Linux, macOS | `./gradlew installDebug` |

La première compilation prend plusieurs minutes. L'application apparaît ensuite parmi celles du téléphone, et
le câble n'est plus nécessaire.

**Sans câble**, lance la même commande avec `assembleDebug`, puis copie
`app/build/outputs/apk/debug/app-debug.apk` sur le téléphone et ouvre-le. Android demandera d'autoriser
l'installation depuis cette source.

#### Mettre à jour

```sh
git pull
```

Relance ensuite la commande d'installation. Ta progression est conservée.

## Utilisation

L'application a quatre onglets et suit le thème clair ou sombre du téléphone.

### Cours

L'accueil propose toujours la suite avec **Commencer** ou **Reprendre**. Chaque chapitre contient des leçons, puis
des exercices. Dans une leçon, le bouton ▶ d'un exemple l'ouvre dans un éditeur pour le modifier et l'exécuter.

Il y a cinq types d'exercices :

| Exercice | Ce qu'il faut faire |
| --- | --- |
| QCM | Choisir la bonne réponse |
| Trous à remplir | Compléter un morceau de code |
| Prédire la sortie | Écrire exactement ce qu'affiche le programme |
| Remettre en ordre | Replacer les lignes d'un programme |
| Code | Écrire un programme, compilé et exécuté pour de vrai |

Après chaque réponse, une explication s'affiche. Les exercices ratés reviennent dans **Réviser mes erreurs**, sur
l'accueil.

<p align="center">
  <img src="docs/images/remettre-en-ordre.png" width="24%" alt="Remettre des lignes de code en ordre">
  <img src="docs/images/ecrire-du-code.png" width="24%" alt="Écrire un programme Rust">
  <img src="docs/images/playground.png" width="24%" alt="Le Playground">
  <img src="docs/images/progression.png" width="24%" alt="La progression, en thème clair">
</p>

### Projets

Les projets se débloquent quand **toutes les leçons et tous les exercices** du cours sont terminés. Le code s'écrit
sur l'ordinateur ; l'application sert de guide, étape par étape, avec les fichiers à créer, les commandes à lancer et
le résultat attendu.

<img src="docs/images/etape-projet.png" width="24%" align="right" alt="Une étape de projet avec une commande et un fichier">

| Projet | Étapes | Outils principaux |
| --- | --- | --- |
| 1. Outil en ligne de commande | 8 | `clap`, `serde` |
| 2. API REST | 9 | `axum`, `sqlx`, SQLite |
| 3. Site web | 8 | `askama`, sessions |
| 4. Application PC | 7 | `egui`, `ureq` |

Le projet 3 prolonge l'API du projet 2, et le projet 4 s'y connecte : fais-les dans l'ordre. Le bouton de partage
d'un fichier permet d'envoyer son code vers ton ordinateur.

Il te faudra [Rust](https://www.rust-lang.org/fr/tools/install) sur l'ordinateur. Prévois au moins 1 Go libre pour le
projet 4.

<br clear="right">

### Playground

Un éditeur libre pour essayer une idée. Le brouillon est conservé d'une fois à l'autre.

### Progression

Le pourcentage du cours, les bonnes réponses, les jours d'affilée et l'avancement par chapitre. C'est aussi là que
se trouve **Réinitialiser la progression**.

### Connexion et données

- Les leçons et les autres exercices fonctionnent **hors ligne**. Seule l'exécution de code demande internet.
- Le code exécuté est envoyé à <https://play.rust-lang.org>, le Playground officiel de Rust : n'y mets rien de
  confidentiel.
- La progression est enregistrée sur le téléphone, sans compte. La sauvegarde Android peut l'inclure si elle est
  activée. Désinstaller l'application l'efface du téléphone.

## Dépannage

| Problème | Solution |
| --- | --- |
| `SDK location not found` | Vérifie `ANDROID_HOME`, rouvre le terminal, ou ouvre une fois le projet dans Android Studio. |
| `No connected devices!` | Vérifie le débogage USB et l'autorisation sur l'écran du téléphone, puis essaie un autre câble. |
| `licences have not been accepted` | Dans Android Studio : **Settings > Languages & Frameworks > Android SDK**, installe *Android 15 (API 35)* et accepte les licences. |
| `Unsupported class file major version` | Ton JDK est trop récent pour Gradle : utilise le 17 ou le 21. |
| `INSTALL_FAILED_UPDATE_INCOMPATIBLE` | L'app installée vient d'une autre source (APK téléchargé ou autre ordinateur). Il faut la désinstaller d'abord, ce qui **efface la progression**. |
| Le code ne s'exécute pas dans l'app | Vérifie la connexion du téléphone. |

## Développement

L'application est écrite en Kotlin avec Jetpack Compose et Material 3.

```text
app/src/main/java/com/flexina/rustlearn/
├── data/       contenu du cours et des projets, recherche, calcul de la progression
├── exercise/   correction des réponses, éditeur, coloration du code
├── net/        appel au Playground Rust
├── progress/   sauvegarde de la progression (DataStore)
└── ui/         écrans, composants et thème
```

Sous Windows, remplace `./gradlew` par `.\gradlew.bat`.

```sh
./gradlew assembleDebug         # crée l'APK de développement
./gradlew assembleRelease       # crée l'APK à publier
./gradlew testDebugUnitTest     # lance les tests
```

Si `rustc` est installé, les tests compilent aussi les programmes du cours. Deux variables d'environnement ajoutent des
vérifications (syntaxe Linux et macOS) :

```sh
# Enregistre des captures des écrans dans un dossier
RUSTLEARN_SHOTS=/un/dossier ./gradlew testDebugUnitTest

# Construit vraiment chaque étape des projets (cargo, curl, internet et port 3000 libre)
RUSTLEARN_PROJECTS=1 ./gradlew testDebugUnitTest --tests '*ProjectBuildTest*'
```

`RUSTLEARN_PROJECTS=p3` ne vérifie que le projet 3.

## Licence

Le code de l'application est sous [licence MIT](LICENSE) : tu peux l'utiliser, le modifier et le redistribuer en gardant
la mention d'origine.

Le PDF et les textes du cours, adaptés de *Comprehensive Rust*, restent sous licence
[CC BY 4.0](https://creativecommons.org/licenses/by/4.0/deed.fr).
