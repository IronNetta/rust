package com.flexina.rustlearn.data

val Ch20Ecosystem = Chapter(
    id = "c20",
    title = "20 · Écosystème",
    subtitle = "Cargo, crates.io, outils, la suite du parcours.",
    pdfSection = "Avant-propos — Utiliser Cargo · L'écosystème Rust",
    lessons = listOf(
        Lesson(
            id = "c20-l1",
            title = "Cargo en pratique",
            goal = "Gérer ses dépendances et ses profils de compilation.",
            pdfSection = "Avant-propos — Utiliser Cargo",
            blocks = listOf(
                Block.P(
                    "Le `Cargo.toml` déclare le projet et ses dépendances. C'est lui que cargo lit à chaque " +
                        "commande : il télécharge, compile et met en cache ce qui est nécessaire."
                ),
                Block.Code(
                    """
                    [package]
                    name = "mon-projet"
                    version = "0.1.0"
                    edition = "2021"

                    [dependencies]
                    serde = { version = "1", features = ["derive"] }
                    """.trimIndent(),
                    caption = "les dépendances se déclarent ici",
                ),
                Block.Code(
                    """
                    cargo add serde        # ajoute une dépendance au Cargo.toml
                    cargo remove serde     # la retire
                    cargo update           # met à jour selon les contraintes
                    cargo tree             # affiche l'arbre des dépendances
                    """.trimIndent()
                ),
                Block.Tip(
                    "Debug contre release",
                    "Debug compile vite et garde les vérifications. Release optimise fortement et met le binaire dans " +
                        "`target/release/`. Pour mesurer des performances, toujours `--release`.",
                ),
            ),
        ),
        Lesson(
            id = "c20-l2",
            title = "L'écosystème des outils",
            goal = "Connaître les outils qui accompagnent Rust au quotidien.",
            pdfSection = "Avant-propos — L'écosystème Rust",
            blocks = listOf(
                Block.Terms(
                    listOf(
                        "crates.io" to "Le dépôt officiel de paquets Rust. C'est là qu'on publie et qu'on trouve des bibliothèques.",
                        "docs.rs" to "La documentation générée automatiquement de la plupart des crates publiées.",
                        "cargo doc --open" to "Génère et ouvre la documentation du projet local, dépendances incluses.",
                        "rust-analyzer" to "Le serveur de langage utilisé par la plupart des éditeurs : autocomplétion, navigation.",
                        "rustfmt / clippy" to "Formatage automatique et analyse statique idiomatique.",
                    )
                ),
                Block.Code(
                    """
                    cargo doc --open      # documentations locales et dépendances
                    cargo fmt             # formate
                    cargo clippy          # analyse et propose
                    cargo audit           # cherche les dépendances vulnérables
                    """.trimIndent()
                ),
            ),
        ),
        Lesson(
            id = "c20-l3",
            title = "Continuer l'apprentissage",
            goal = "Savoir où aller après ce cours.",
            pdfSection = "Avant-propos — Suivre le cours",
            blocks = listOf(
                Block.P(
                    "Tu maîtrises maintenant les fondations de Rust : propriété, emprunts, traits, génériques, " +
                        "gestion des erreurs et concurrence. La suite passe par la pratique."
                ),
                Block.Numbered(
                    listOf(
                        "**Le Rust Book** — la référence officielle, plus détaillée sur chaque point.",
                        "**Rust by Example** — des exemples exécutables pour chaque concept.",
                        "**Rustlings** — des exercices à compléter en local, très efficaces pour ancrer la propriété.",
                        "**Comprehensive Rust** — le cours dont ce PDF est la traduction française, avec ses filières " +
                            "spécialisées (Android, Chromium, bare-metal, concurrency).",
                    )
                ),
                Block.Tip(
                    "Le meilleur moyen de progresser",
                    "Écris un vrai petit projet : une CLI, un parseur, un jeu. C'est en confrontant le borrow " +
                        "checker à un code qui « doit marcher » qu'on apprend le plus vite.",
                ),
            ),
        ),
    ),
    exercises = listOf(
        Exercise.Choice(
            id = "c20-e1",
            title = "Trouver une crate",
            prompt = "Où cherche-t-on une bibliothèque Rust publiée ?",
            explanation = "crates.io est le dépôt officiel. docs.rs héberge la documentation générée de la plupart de ces crates.",
            options = listOf("crates.io", "npmjs.com", "packagist.org", "pkg.go.dev"),
            correct = 0,
        ),
        Exercise.FillBlanks(
            id = "c20-e2",
            title = "Ajouter une dépendance",
            prompt = "Complète la commande cargo qui ajoute une dépendance au Cargo.toml.",
            explanation = "`cargo add <nom>` modifie le Cargo.toml et télécharge la crate. C'est plus sûr que d'éditer le fichier à la main.",
            template = "cargo ___ serde",
            answers = listOf(listOf("add")),
        ),
        Exercise.Choice(
            id = "c20-e3",
            title = "Documentations locales",
            prompt = "Quelle commande génère et ouvre la documentation du projet et de ses dépendances ?",
            explanation = "`cargo doc --open` compile la documentation Rustdoc et lance un serveur local pour la consulter.",
            options = listOf("cargo doc --open", "cargo man", "cargo help", "cargo readme"),
            correct = 0,
        ),
        Exercise.OrderLines(
            id = "c20-e4",
            title = "Déclarer une dépendance",
            prompt = "Remets les lignes dans l'ordre pour déclarer une dépendance dans Cargo.toml.",
            explanation = "La section [dependencies] d'abord, puis la ligne nom = { version, features }.",
            lines = listOf(
                "[dependencies]",
                "serde = { version = \"1\", features = [\"derive\"] }",
            ),
        ),
    ),
)