package com.flexina.rustlearn.data

val Ch18Async = Chapter(
    id = "c18",
    title = "18 · Asynchrone",
    subtitle = "async, await, futures, exécuteurs.",
    pdfSection = null,
    lessons = listOf(
        Lesson(
            id = "c18-l1",
            title = "async et await : du code qui suspend",
            goal = "Écrire du code asynchrone qui n'bloque pas le thread.",
            pdfSection = null,
            blocks = listOf(
                Block.P(
                    "L'asynchrone sert aux opérations **lentes** : réseau, disque, minuterie. Au lieu de bloquer " +
                        "le thread en attendant, on le rend disponible pour autre chose."
                ),
                Block.Code(
                    """
                    async fn calculer() -> u32 {
                        42
                    }

                    #[tokio::main]
                    async fn main() {
                        let r = calculer().await;
                        println!("{r}");
                    }
                    """.trimIndent(),
                    caption = "un async fn renvoie un Future, pas une valeur",
                ),
                Block.P(
                    "`async` transforme la fonction en machine à états. `.await` **suspend** la tâche courante " +
                        "jusqu'à ce que le future soit prêt — sans bloquer le thread sous-jacent.",
                ),
                Block.Warn(
                    "async ne rend pas plus rapide",
                    "L'asynchrone n'accélère pas le calcul : il évite d'attendre en idle. " +
                        "Pour du CPU intensif, c'est des threads (chapitre 17) qu'il faut, pas des tâches async.",
                ),
            ),
        ),
        Lesson(
            id = "c18-l2",
            title = "Un future a besoin d'un exécuteur",
            goal = "Comprendre pourquoi Rust n'a pas d'async dans la bibliothèque standard.",
            pdfSection = null,
            blocks = listOf(
                Block.P(
                    "La bibliothèque standard définit le trait `Future` mais **pas d'exécuteur**. " +
                        "C'est un choix : tu choisis ton exécuteur (tokio, async-std, smol) plutôt qu'un imposé."
                ),
                Block.Terms(
                    listOf(
                        "Future" to "Une valeur qui produira un résultat plus tard. Elle est paresseuse : rien ne se passe tant qu'on ne l'active pas.",
                        "Exécuteur" to "Le moteur qui fait avancer les futures sur des threads (tokio, smol, async-std).",
                        "Task" to "Une unité de travail exécutée de façon coopérative par l'exécuteur.",
                    )
                ),
                Block.Code(
                    """
                    // Sans exécuteur, rien ne s'exécute :
                    let f = calculer();          // créer un future ne le lance pas
                    // il faut un runtime pour l'exécuter
                    """.trimIndent()
                ),
            ),
        ),
        Lesson(
            id = "c18-l3",
            title = "Lancer plusieurs tâches",
            goal = "Exécuter des opérations asynchrones en parallèle.",
            pdfSection = null,
            blocks = listOf(
                Block.Code(
                    """
                    #[tokio::main]
                    async fn main() {
                        // join! : attendre plusieurs futures ensemble
                        let (a, b) = tokio::join!(calculer(), calculer());
                        println!("{a} {b}");

                        // spawn : tâches indépendantes, exécutées en parallèle
                        let t = tokio::spawn(calculer());
                        println!("{}", t.await.unwrap());
                    }
                    """.trimIndent()
                ),
                Block.Tip(
                    "select! pour la première réponse",
                    "`tokio::select!` attend **le premier** future prêt et annule les autres. " +
                        "Indispensable pour les délais (timeout) et les requêtes avec secours (fallback).",
                ),
                Block.Warn(
                    "Bloquer dans du code async",
                    "Appeler une fonction bloquante (une boucle lourde, un `sleep` synchrone) dans une tâche async " +
                        "gèle tout l'exécuteur. Il faut soit une version async, soit `spawn_blocking`.",
                ),
            ),
        ),
    ),
    exercises = listOf(
        Exercise.Choice(
            id = "c18-e1",
            title = "Rôle de await",
            prompt = "Que fait `.await` sur un future ?",
            explanation = "Il suspend la tâche courante jusqu'à ce que le future soit prêt, sans bloquer le thread. " +
                "D'autres tâches peuvent ainsi tourner pendant l'attente.",
            options = listOf(
                "Suspendre la tâche jusqu'à ce que le future soit prêt",
                "Créer un nouveau thread",
                "Copier la valeur du future",
                "Annuler le future",
            ),
            correct = 0,
        ),
        Exercise.Predict(
            id = "c18-e2",
            title = "Await d'une fonction simple",
            prompt = "Qu'affiche ce programme ? Écris la sortie exacte.",
            explanation = "Le async fn renvoie 42 ; .await en extrait la valeur, qui est ensuite affichée.",
            code = """
                async fn calculer() -> u32 {
                    42
                }

                #[tokio::main]
                async fn main() {
                    let r = calculer().await;
                    println!("{r}");
                }
            """.trimIndent(),
            expected = "42",
        ),
        Exercise.FillBlanks(
            id = "c18-e3",
            title = "Déclarer du code asynchrone",
            prompt = "Complète le mot-clé qui déclare une fonction asynchrone.",
            explanation = "`async fn` déclare une fonction qui renvoie un Future. L'appelant utilisera `.await`.",
            template = "___ fn calculer() -> u32 {\n    42\n}",
            answers = listOf(listOf("async")),
        ),
        Exercise.OrderLines(
            id = "c18-e4",
            title = "Attendre deux futures",
            prompt = "Remets les lignes dans l'ordre pour attendre deux futures ensemble.",
            explanation = "On crée les deux appels, puis join! les attend simultanément et déstructure le résultat.",
            lines = listOf(
                "let a = calculer();",
                "let b = calculer();",
                "let (x, y) = tokio::join!(a, b);",
            ),
            interchangeable = listOf(setOf(0, 1)),
        ),
    ),
)