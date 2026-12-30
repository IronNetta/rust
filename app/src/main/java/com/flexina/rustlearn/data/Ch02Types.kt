package com.flexina.rustlearn.data

val Ch02Types = Chapter(
    id = "c02",
    title = "02 · Types et fonctions",
    subtitle = "Types scalaires, tuples, tableaux, fonctions.",
    pdfSection = "JOUR 1 : MATIN — Types et valeurs · Fonctions",
    lessons = listOf(
        Lesson(
            id = "c02-l1",
            title = "Les types de base",
            goal = "Connaître les types scalaires et savoir quand annoter.",
            pdfSection = "JOUR 1 : MATIN — Types et valeurs",
            blocks = listOf(
                Block.P(
                    "Rust est **statiquement typé** : chaque valeur a un type fixé à la compilation. " +
                        "Mais tu n'as pas besoin d'annoter partout — le compilateur infère presque tout."
                ),
                Block.Terms(
                    listOf(
                        "i32, i64…" to "Entiers signés. Le `i` vient de « integer », le nombre est la taille en bits.",
                        "u32, u8…" to "Entiers non signés : de 0 à 2^n - 1.",
                        "f64" to "Flottante 64 bits. C'est le type par défaut des nombres à virgule.",
                        "bool" to "`true` ou `false`.",
                        "char" to "Un caractère unicode sur 4 octets, noté 'a' avec des guillemets simples.",
                    )
                ),
                Block.Code(
                    """
                    let x = 5;          // inféré : i32
                    let y: u8 = 200;    // annoté : tient dans u8 (0..=255)
                    let pi = 3.14;      // inféré : f64
                    let actif = true;   // bool
                    let lettre = 'a';   // char
                    """.trimIndent()
                ),
                Block.Warn(
                    "Débordement d'entier",
                    "En mode debug, un dépassement provoque un panic. En mode release, la valeur reboucle " +
                        "silencieusement. Pour un comportement explicite, utilise `checked_add`, " +
                        "`wrapping_add` ou `overflowing_add`.",
                ),
                Block.Tip(
                    "Réflexe",
                    "Laisse le compilateur inférer, sauf si tu as besoin d'une taille précise " +
                        "(u8 pour un octet, i64 pour un grand compteur) ou d'un entier non signé.",
                ),
            ),
        ),
        Lesson(
            id = "c02-l2",
            title = "Tuples et tableaux",
            goal = "Regrouper plusieurs valeurs et itérer dessus sans peur.",
            pdfSection = "JOUR 1 : APRÈS-MIDI — Tuples et tableaux",
            blocks = listOf(
                Block.P(
                    "Un **tuple** groupe un nombre fixe de valeurs de types possiblement différents. " +
                        "On peut le déstructurer en une seule ligne."
                ),
                Block.Code(
                    """
                    let personne = ("Ada", 36);
                    let (nom, age) = personne;
                    println!("{nom} a {age} ans");
                    println!("deuxième : {}", personne.1);
                    """.trimIndent()
                ),
                Block.P("Un **tableau** a une taille fixe connue à la compilation : `[T; N]`."),
                Block.Code(
                    """
                    let notes = [12.0, 15.5, 9.0];
                    println!("premier : {}", notes[0]);
                    println!("taille : {}", notes.len());

                    // Accès sûr : renvoie Option, pas de panic
                    match notes.get(5) {
                        Some(v) => println!("{v}"),
                        None => println!("indice absent"),
                    }
                    """.trimIndent()
                ),
                Block.Warn(
                    "Indices hors limites",
                    "`notes[10]` panique à l'exécution si l'indice n'existe pas. C'est volontaire : " +
                        "Rust préfère un plantage immédiat à un accès mémoire invalide. " +
                        "Utilise `.get(i)` quand l'indice peut manquer.",
                ),
            ),
        ),
        Lesson(
            id = "c02-l3",
            title = "Écrire des fonctions",
            goal = "Déclarer une fonction typée et comprendre la valeur de retour implicite.",
            pdfSection = "JOUR 1 : MATIN — Fonctions",
            blocks = listOf(
                Block.Code(
                    """
                    fn somme(a: i32, b: i32) -> i32 {
                        a + b
                    }

                    fn bonjour() {
                        println!("bonjour");
                    }
                    """.trimIndent(),
                    caption = "chaque paramètre est typé ; pas de point-virgule = valeur de retour",
                ),
                Block.P(
                    "Le type de retour s'écrit après `->`. Si la fonction ne renvoie rien, " +
                        "on omet simplement la partie `-> T`.",
                ),
                Block.P(
                    "Une fonction peut aussi renvoyer une fonction ou accepter des génériques — " +
                        "mais on le verra aux chapitres 10 et 16.",
                ),
                Block.Tip(
                    "Expression, pas instruction",
                    "`a + b` sans `;` est une expression : sa valeur devient le retour de la fonction. " +
                        "Ajouter le `;` la transforme en instruction et la fonction ne renvoie plus rien.",
                ),
            ),
        ),
    ),
    exercises = listOf(
        Exercise.Choice(
            id = "c02-e1",
            title = "Type par défaut",
            prompt = "Quel est le type d'un entier non annoté comme `let n = 5;` ?",
            explanation = "Sans annotation, un entier prend le type `i32`. " +
                "Un décimal prend `f64`. Annotations possibles : i8..i128, u8..u128, isize, usize.",
            options = listOf("i32", "isize", "u8", "i64"),
            correct = 0,
        ),
        Exercise.Predict(
            id = "c02-e2",
            title = "Somme d'un tableau",
            prompt = "Qu'affiche ce programme ? Écris la sortie exacte.",
            explanation = "La boucle parcourt les trois valeurs du tableau : 10 + 20 + 30 = 60.",
            code = """
                fn main() {
                    let v = [10, 20, 30];
                    let mut total = 0;
                    for x in v {
                        total += x;
                    }
                    println!("{total}");
                }
            """.trimIndent(),
            expected = "60",
        ),
        Exercise.FillBlanks(
            id = "c02-e3",
            title = "Signature d'une fonction",
            prompt = "Complète le type de retour pour que la fonction renvoie le carré.",
            explanation = "Le corps renvoie `x * x`, un entier. Le type de retour s'annonce après `->`.",
            template = "fn carre(x: i32) -> ___ {\n    x * x\n}",
            answers = listOf(listOf("i32")),
        ),
        Exercise.WriteCode(
            id = "c02-e4",
            title = "Double et affichage",
            prompt = "Écris une fonction `double` qui renvoie le double de son argument, puis affiche le double de 21.",
            explanation = "La fonction renvoie 42, que `println!` affiche. Sans `;` après `n * 2`, c'est la valeur de retour.",
            starter = "fn double(n: i32) -> i32 {\n    \n}\n\nfn main() {\n    \n}\n",
            expectedStdout = "42",
            hint = "Dans double : `n * 2` sans point-virgule. Dans main : `println!(\"{}\", double(21));`",
            solution = """
                fn double(n: i32) -> i32 {
                    n * 2
                }

                fn main() {
                    println!("{}", double(21));
                }
            """.trimIndent(),
        ),
        Exercise.OrderLines(
            id = "c02-e5",
            title = "Assembler une fonction",
            prompt = "Remets les lignes dans l'ordre pour former une fonction valide.",
            explanation = "La signature d'abord, puis le corps entre accolades. La dernière expression est le retour.",
            lines = listOf(
                "fn triple(x: i32) -> i32 {",
                "    x * 3",
                "}",
            ),
        ),
    ),
)