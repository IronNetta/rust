package com.flexina.rustlearn.data

val Ch03Flow = Chapter(
    id = "c03",
    title = "03 · Contrôle du flux",
    subtitle = "if, loop, while, for, break et continue.",
    pdfSection = "JOUR 1 : MATIN — Bases du contrôle de flux",
    lessons = listOf(
        Lesson(
            id = "c03-l1",
            title = "if et match : des expressions",
            goal = "Utiliser les conditions comme valeurs, pas seulement comme branches.",
            pdfSection = "JOUR 1 : MATIN — Bases du contrôle de flux",
            blocks = listOf(
                Block.P(
                    "En Rust, `if` est une **expression** : elle renvoie une valeur. " +
                        "Toutes ses branches doivent donc avoir le même type."
                ),
                Block.Code(
                    """
                    let x = 7;
                    let sign = if x > 0 { "positif" } else { "négatif ou nul" };
                    println!("{sign}");
                    """.trimIndent()
                ),
                Block.P(
                    "`match` va plus loin : il correspond une valeur à plusieurs motifs et le compilateur " +
                        "vérifie que **tous** les cas sont couverts. Oublier un cas est une erreur, pas un avertissement."
                ),
                Block.Code(
                    """
                    let n = 3;
                    let nom = match n {
                        1 => "un",
                        2 => "deux",
                        3 => "trois",
                        _ => "autre",
                    };
                    println!("{nom}");
                    """.trimIndent(),
                    caption = "`_` capture tout le reste : c'est lui qui rend le match exhaustif",
                ),
                Block.Tip(
                    "Pourquoi ça compte",
                    "Parce que `match` est exhaustif, le compilateur t'alerte dès que tu ajoutes un cas à un enum : " +
                        "plus de bugs « cas oublié ». C'est l'un des piliers de la robustesse de Rust.",
                ),
            ),
        ),
        Lesson(
            id = "c03-l2",
            title = "Les trois boucles",
            goal = "Choisir la bonne boucle et itérer proprement sur des plages.",
            pdfSection = "JOUR 1 : MATIN — Bases du contrôle de flux",
            blocks = listOf(
                Block.Terms(
                    listOf(
                        "loop" to "Boucle infinie jusqu'à un `break`. Peut renvoyer une valeur.",
                        "while" to "Boucle tant qu'une condition est vraie.",
                        "for" to "Boucle sur un itérable : plages, tableaux, Vec, intervalles.",
                    )
                ),
                Block.Code(
                    """
                    // for : la forme la plus courante
                    for i in 0..5 {
                        println!("{i}");   // 0 1 2 3 4
                    }

                    // ..= inclut la dernière borne
                    for i in 1..=3 {
                        println!("{i}");   // 1 2 3
                    }

                    // while
                    let mut compteur = 0;
                    while compteur < 3 {
                        compteur += 1;
                    }

                    // loop : infinie jusqu'au break
                    let mut essais = 0;
                    loop {
                        essais += 1;
                        if essais == 5 { break; }
                    }
                    """.trimIndent()
                ),
                Block.P(
                    "Pour itérer sur un tableau en connaissant l'index, combine `iter()` et `enumerate()` : " +
                        "cela évite les accès manuels et donc les panics d'indice."
                ),
                Block.Code(
                    """
                    let langs = ["rust", "go", "swift"];
                    for (i, lang) in langs.iter().enumerate() {
                        println!("{i}: {lang}");
                    }
                    """.trimIndent()
                ),
            ),
        ),
        Lesson(
            id = "c03-l3",
            title = "break, continue et étiquettes",
            goal = "Sortir d'une boucle avec une valeur et nommer les boucles imbriquées.",
            pdfSection = "JOUR 1 : MATIN — Bases du contrôle de flux",
            blocks = listOf(
                Block.P(
                    "`break` peut **renvoyer une valeur**, ce qui en fait une expression. " +
                        "C'est très pratique pour sortir d'une `loop` avec un résultat."
                ),
                Block.Code(
                    """
                    let mut n = 0;
                    let premier_pair = loop {
                        n += 1;
                        if n % 2 == 0 {
                            break n;   // la valeur de break devient le retour
                        }
                    };
                    println!("premier pair : {premier_pair}");
                    """.trimIndent()
                ),
                Block.P("`continue` passe à l'itération suivante sans terminer la boucle."),
                Block.P(
                    "Quand deux boucles sont imbriquées, `break` ne sort que de la plus interne. " +
                        "Pour sortir des deux, on donne une **étiquette** à la boucle externe."
                ),
                Block.Code(
                    """
                    'recherche: for i in 0..5 {
                        for j in 0..5 {
                            if i * j == 6 {
                                break 'recherche;   // sort des deux boucles
                            }
                        }
                    }
                    """.trimIndent()
                ),
            ),
        ),
    ),
    exercises = listOf(
        Exercise.Choice(
            id = "c03-e1",
            title = "Boucle infinie",
            prompt = "Quelle boucle tourne indéfiniment tant qu'on ne dit pas `break` ?",
            explanation = "`loop` est la boucle infinie de Rust. `while` s'arrête quand la condition devient fausse, " +
                "`for` s'arrête quand l'itérateur est épuisé.",
            options = listOf("loop", "while", "for", "if"),
            correct = 0,
        ),
        Exercise.Predict(
            id = "c03-e2",
            title = "Compteur pair",
            prompt = "Qu'affiche ce programme ? Écris la sortie exacte.",
            explanation = "n vaut 0, puis 2, puis 4. À 4, la condition `n < 5` est encore vraie donc on incrémente une fois " +
                "de plus : n vaut 6 et la boucle s'arrête.",
            code = """
                fn main() {
                    let mut n = 0;
                    while n < 5 {
                        n += 2;
                    }
                    println!("{n}");
                }
            """.trimIndent(),
            expected = "6",
        ),
        Exercise.FillBlanks(
            id = "c03-e3",
            title = "Incrémenter",
            prompt = "Complète l'opérateur pour que la boucle incrémente n à chaque tour.",
            explanation = "`+=` additionne et réaffecte en une écriture. Sans `mut`, la variable ne pourrait pas changer.",
            template = "let mut n = 0;\nwhile n < 3 {\n    n ___ 1;\n}",
            answers = listOf(listOf("+=")),
        ),
        Exercise.WriteCode(
            id = "c03-e4",
            title = "Afficher 1 à 5",
            prompt = "Affiche les nombres de 1 à 5, un par ligne.",
            explanation = "`for i in 1..=5` parcourt 1, 2, 3, 4 puis 5 : `..=` inclut la dernière borne.",
            starter = "fn main() {\n    \n}\n",
            expectedStdout = "1\n2\n3\n4\n5",
            hint = "La plage inclusive s'écrit 1..=5, et println!(\"{i}\") dans la boucle.",
            solution = """
                fn main() {
                    for i in 1..=5 {
                        println!("{i}");
                    }
                }
            """.trimIndent(),
        ),
        Exercise.OrderLines(
            id = "c03-e5",
            title = "Boucle avec break",
            prompt = "Remets les lignes dans l'ordre pour former une boucle qui s'arrête à 3.",
            explanation = "La condition du `if` garde le `break` à l'intérieur : sans elle la boucle serait infinie.",
            lines = listOf(
                "let mut i = 0;",
                "loop {",
                "    i += 1;",
                "    if i == 3 { break; }",
                "}",
            ),
        ),
    ),
)