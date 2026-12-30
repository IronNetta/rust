package com.flexina.rustlearn.data

val Ch01Basics = Chapter(
    id = "c01",
    title = "01 · Premiers pas",
    subtitle = "Installer Rust, lancer cargo, comprendre hello world.",
    pdfSection = "JOUR 1 : MATIN — Bienvenue · Bonjour, le monde",
    lessons = listOf(
        Lesson(
            id = "c01-l1",
            title = "Installer Rust et créer un projet",
            goal = "Savoir d'où viennent rustc, cargo et rustup, et lancer un premier programme.",
            pdfSection = "JOUR 1 : MATIN — Bienvenue",
            blocks = listOf(
                Block.P(
                    "Rust ne s'installe pas avec un seul outil mais avec **rustup**, le gestionnaire de versions. " +
                        "Il installe à ta place trois choses qui travaillent ensemble."
                ),
                Block.Terms(
                    listOf(
                        "rustup" to "Télécharge et installe Rust. Il gère aussi les versions et les cibles de compilation.",
                        "rustc" to "Le compilateur Rust. Tu l'utilises rarement directement : c'est cargo qui l'appelle.",
                        "cargo" to "Le gestionnaire de projet et de paquets. Il compile, teste, documente et publie.",
                    )
                ),
                Block.Code(
                    """
                    # Installer Rust (macOS, Linux, WSL)
                    curl --proto '=https' --tlsv1.2 -sSf https://sh.rustup.rs | sh

                    # Vérifier que tout est là
                    rustc --version
                    cargo --version
                    """.trimIndent()
                ),
                Block.P("Une fois installé, on crée un projet et on le lance :"),
                Block.Code(
                    """
                    cargo new bonjour
                    cd bonjour
                    cargo run
                    """.trimIndent(),
                    caption = "créer, ouvrir, exécuter",
                ),
                Block.Console(
                    """
                    Creating binary (application) `bonjour` package
                         Finished `dev` profile [unoptimized + debuginfo] target(s) in 0.18s
                         Running `target/debug/bonjour`
                    Bonjour, world!
                    """.trimIndent(),
                    caption = "cargo run fait tout : il compile puis exécute",
                ),
                Block.Tip(
                    "À retenir",
                    "Tape `cargo run` à la place de `rustc main.rs`. Cargo s'occupe de la compilation, " +
                        "des dépendances et du dossier de sortie. C'est le réflexe du quotidien.",
                ),
            ),
        ),
        Lesson(
            id = "c01-l2",
            title = "Anatomie d'un programme",
            goal = "Lire un programme Rust de haut en bas et comprendre macros et expressions.",
            pdfSection = "JOUR 1 : MATIN — Bonjour, le monde",
            blocks = listOf(
                Block.Code(
                    """
                    fn main() {
                        println!("Bonjour, monde !");
                    }
                    """.trimIndent(),
                    caption = "le programme le plus court possible",
                ),
                Block.P(
                    "`fn` déclare une fonction. `main` est le point d'entrée : le système d'exploitation " +
                        "l'appelle tout seul au démarrage. Pas de `void`, pas de `int argc` : Rust va droit au but."
                ),
                Block.P(
                    "`println!` se termine par un point d'exclamation : ce n'est **pas** une fonction mais une " +
                        "**macro**. Elle est étendue au moment de la compilation, ce qui lui permet de vérifier " +
                        "le nombre et le type des arguments que tu ne connais qu'à la compilation."
                ),
                Block.Tip(
                    "Macro ou fonction ?",
                    "Le `!` après le nom tranche : `println!`, `vec!`, `format!`, `assert_eq!` sont des macros. " +
                        "Une macro peut accepter un nombre variable d'arguments, d'autres macros, ou même du code.",
                ),
                Block.P(
                    "En Rust, presque tout est une **expression**. Une expression qui se termine par un point-virgule " +
                        "devient une instruction et ne renvoie plus rien."
                ),
                Block.Code(
                    """
                    let x = 5;          // instruction : on laisse une valeur
                    let y = {           // expression : le bloc renvoie 10
                        let a = 4;
                        a + 6
                    };
                    println!("x = {x}, y = {y}");
                    """.trimIndent(),
                ),
                Block.Console("x = 5, y = 10", caption = "sortie"),
                Block.Warn(
                    "Piège classique",
                    "Oublier le point-virgule à la fin d'une fonction change sa valeur de retour. " +
                        "`{ 42 }` renvoie 42, `{ 42; }` ne renvoie rien. Le compilateur te le dira, mais " +
                        "mieux vaut le savoir d'avance.",
                ),
            ),
        ),
        Lesson(
            id = "c01-l3",
            title = "Les commandes cargo du quotidien",
            goal = "Connaître les six commandes cargo à taper tous les jours.",
            pdfSection = "Avant-propos — Utiliser Cargo",
            blocks = listOf(
                Block.Terms(
                    listOf(
                        "cargo run" to "Compile puis exécute le programme.",
                        "cargo build" to "Compile seulement. Ajoute --release pour une version optimisée.",
                        "cargo check" to "Vérifie que ça compile sans générer de binaire. Très rapide.",
                        "cargo test" to "Lance tous les tests du projet.",
                        "cargo fmt" to "Formate le code aux conventions officielles.",
                        "cargo clippy" to "Analyse le code et propose des améliorations idiomatiques.",
                    )
                ),
                Block.Code(
                    """
                    cargo check      # est-ce que ça compile ?
                    cargo run        # exécute en mode debug
                    cargo build --release   # optimisé, dans target/release/
                    cargo test       # lance les tests
                    cargo fmt && cargo clippy   # propre et idiomatique
                    """.trimIndent(),
                ),
                Block.P(
                    "Le mode **debug** compile vite et garde les vérifications de débogage. " +
                        "Le mode **release** optimise fortement mais compile plus lentement. " +
                        "Pour mesurer des performances, utilise toujours `--release`."
                ),
            ),
        ),
    ),
    exercises = listOf(
        Exercise.Choice(
            id = "c01-e1",
            title = "Créer un projet",
            prompt = "Quelle commande crée un nouveau projet binaire Rust ?",
            explanation = "`cargo new` crée la structure du projet avec son Cargo.toml et son src/main.rs. " +
                "`rustup` installe Rust, `rustc` compile un fichier unique.",
            options = listOf("cargo new bonjour", "rustup new bonjour", "rustc bonjour.rs", "cargo install bonjour"),
            correct = 0,
        ),
        Exercise.FillBlanks(
            id = "c01-e2",
            title = "Le point d'entrée",
            prompt = "Complète pour que ce programme soit un programme Rust valide.",
            explanation = "`fn main()` est la fonction appelée automatiquement au démarrage d'un programme Rust.",
            template = "fn ___() {\n    println!(\"Bonjour\");\n}",
            answers = listOf(listOf("main")),
        ),
        Exercise.Predict(
            id = "c01-e3",
            title = "Somme de 1 à 4",
            prompt = "Qu'affiche ce programme ? Écris exactement la sortie.",
            explanation = "La boucle `for i in 1..=4` parcourt 1, 2, 3 puis 4 (les bornes sont inclusives grâce à `..=`). " +
                "La somme vaut 10.",
            code = """
                fn main() {
                    let mut total = 0;
                    for i in 1..=4 {
                        total += i;
                    }
                    println!("{total}");
                }
            """.trimIndent(),
            expected = "10",
        ),
        Exercise.OrderLines(
            id = "c01-e4",
            title = "Une fonction qui renvoie",
            prompt = "Remets les lignes dans l'ordre pour former une fonction valide qui renvoie le double.",
            explanation = "En Rust, la dernière expression d'un bloc sans point-virgule est sa valeur de retour. " +
                "Ici `x * 2` n'a pas de `;` : c'est bien ça que la fonction renvoie.",
            lines = listOf(
                "fn double(x: i32) -> i32 {",
                "    x * 2",
                "}",
            ),
        ),
        Exercise.WriteCode(
            id = "c01-e5",
            title = "Écrire ton premier programme",
            prompt = "Écris un programme qui affiche exactement : Bonjour, Rust !",
            explanation = "`println!` affiche une ligne sur la sortie standard. C'est la macro de base de tout programme Rust.",
            starter = "fn main() {\n    \n}\n",
            expectedStdout = "Bonjour, Rust !",
            hint = "La macro s'écrit println!(\"texte\"); avec un point d'exclamation après le nom.",
            solution = """
                fn main() {
                    println!("Bonjour, Rust !");
                }
            """.trimIndent(),
        ),
    ),
)