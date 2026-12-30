package com.flexina.rustlearn.data

val Ch08Enums = Chapter(
    id = "c08",
    title = "08 · Énumérations",
    subtitle = "enum, Option, alias, const, static.",
    pdfSection = "JOUR 1 : APRÈS-MIDI — Types définis par l'utilisateur · Enums",
    lessons = listOf(
        Lesson(
            id = "c08-l1",
            title = "enum : des variants qui portent des données",
            goal = "Modéliser « une ou l'autre » chose avec des données attachées.",
            pdfSection = "JOUR 1 : APRÈS-MIDI — Enums",
            blocks = listOf(
                Block.P(
                    "Une enum Rust n'est pas une simple liste de constantes : **chaque variant peut porter " +
                        "ses propres données**."
                ),
                Block.Code(
                    """
                    #[derive(Debug)]
                    enum Message {
                        Texte(String),
                        Email { de: String, sujet: String },
                        Ping,
                    }

                    fn main() {
                        let m = Message::Texte(String::from("salut"));
                        match m {
                            Message::Texte(t) => println!("texte: {t}"),
                            Message::Email { de, .. } => println!("email de {de}"),
                            Message::Ping => println!("ping"),
                        }
                    }
                    """.trimIndent()
                ),
                Block.Tip(
                    "Pourquoi c'est puissant",
                    "Un seul type exprime « texte OU email OU ping », chacun avec ses données. " +
                        "Comme `match` est exhaustif, le compilateur t'alerte si tu oublies un cas.",
                ),
            ),
        ),
        Lesson(
            id = "c08-l2",
            title = "Option : dire « il n'y a pas de valeur »",
            goal = "Remplacer les null par un type que le compilateur force à traiter.",
            pdfSection = "JOUR 2 : APRÈS-MIDI — Option",
            blocks = listOf(
                Block.P("Rust n'a pas de `null`. À la place, `Option<T>` oblige à gérer le cas absent."),
                Block.Code(
                    """
                    fn diviser(a: i32, b: i32) -> Option<i32> {
                        if b == 0 { None } else { Some(a / b) }
                    }

                    fn main() {
                        println!("{:?}", diviser(10, 2));
                        match diviser(10, 0) {
                            Some(v) => println!("résultat: {v}"),
                            None => println!("division impossible"),
                        }
                    }
                    """.trimIndent()
                ),
                Block.Code(
                    """
                    let v = diviser(10, 2).unwrap();       // panique si None
                    let v2 = diviser(10, 2).unwrap_or(0);  // valeur par défaut
                    if let Some(x) = diviser(10, 2) {
                        println!("{x}");
                    }
                    """.trimIndent(),
                    caption = "unwrap() panique : réserve-le aux cas où l'absence est vraiment impossible",
                ),
                Block.Warn(
                    "Le vrai risque",
                    "`unwrap()` est commode mais transforme une absence de valeur en crash. " +
                        "Préfère `match`, `if let` ou `unwrap_or` : le cas None reste visible dans ton code.",
                ),
            ),
        ),
        Lesson(
            id = "c08-l3",
            title = "Alias, const et static",
            goal = "Nommer des types et déclarer des constantes.",
            pdfSection = "JOUR 1 : APRÈS-MIDI — Alias de type · Const · Static",
            blocks = listOf(
                Block.Code(
                    """
                    type Identifiant = u64;           // alias de type
                    const TAILLE_MAX: usize = 100;    // constante, typage obligatoire
                    static NOM: &str = "app";         // une seule instance en mémoire

                    fn main() {
                        let id: Identifiant = 42;
                        println!("{id} {TAILLE_MAX} {NOM}");
                    }
                    """.trimIndent()
                ),
                Block.Terms(
                    listOf(
                        "type" to "Donne un second nom à un type existant. Purement cosmétique.",
                        "const" to "Valeur connue à la compilation, typée obligatoirement. Peut exister en plusieurs copies.",
                        "static" to "Une seule instance en mémoire, qui vit toute la durée du programme.",
                    )
                ),
            ),
        ),
    ),
    exercises = listOf(
        Exercise.Choice(
            id = "c08-e1",
            title = "Option contre null",
            prompt = "Quel est l'avantage principal d'Option<T> face à un null classique ?",
            explanation = "Le compilateur t'oblige à traiter le cas None avant d'utiliser la valeur. " +
                "Avec un null, l'absence ne se manifeste qu'à l'exécution, souvent trop tard.",
            options = listOf(
                "Il occupe moins de mémoire",
                "Le compilateur force à traiter le cas absent",
                "Il est plus rapide à exécuter",
                "Il permet les pointeurs nuls",
            ),
            correct = 1,
        ),
        Exercise.Predict(
            id = "c08-e2",
            title = "Matcher un enum",
            prompt = "Qu'affiche ce programme ? Écris la sortie exacte.",
            explanation = "Le match correspond au variant Texte et déstructure son contenu : t vaut \"salut\".",
            code = """
                enum Message {
                    Texte(String),
                    Ping,
                }

                fn main() {
                    let m = Message::Texte(String::from("salut"));
                    match m {
                        Message::Texte(t) => println!("texte: {t}"),
                        Message::Ping => println!("ping"),
                    }
                }
            """.trimIndent(),
            expected = "texte: salut",
        ),
        Exercise.FillBlanks(
            id = "c08-e3",
            title = "Cas absent",
            prompt = "Complète pour renvoyer l'absence de résultat quand le diviseur est nul.",
            explanation = "`None` est le variant d'Option qui signifie l'absence de valeur. `Some(v)` porte la valeur.",
            template = "fn diviser(a: i32, b: i32) -> Option<i32> {\n    if b == 0 { ___ } else { Some(a / b) }\n}",
            answers = listOf(listOf("None")),
        ),
        Exercise.WriteCode(
            id = "c08-e4",
            title = "Utiliser unwrap_or",
            prompt = "La liste `v` est vide. Récupère son premier élément avec `first()`, remplace l'absence de valeur par -1 grâce à `unwrap_or`, puis affiche le résultat.",
            explanation = "Sur une collection vide, `first()` renvoie None. `unwrap_or(-1)` fournit alors la valeur par défaut.",
            starter = "fn main() {\n    let v: Vec<i32> = vec![];\n    \n}\n",
            expectedStdout = "-1",
            hint = "let x = v.first().copied().unwrap_or(-1); puis println!(\"{x}\");",
            solution = """
                fn main() {
                    let v: Vec<i32> = vec![];
                    let x = v.first().copied().unwrap_or(-1);
                    println!("{x}");
                }
            """.trimIndent(),
        ),
        Exercise.OrderLines(
            id = "c08-e5",
            title = "Déclarer un enum",
            prompt = "Remets les lignes dans l'ordre pour déclarer une enum valide.",
            explanation = "Le mot-clé enum, puis les variants séparés par des virgules, puis les accolades.",
            lines = listOf(
                "enum Reponse {",
                "    Oui,",
                "    Non,",
                "}",
            ),
            interchangeable = listOf(setOf(1, 2)),
        ),
    ),
)