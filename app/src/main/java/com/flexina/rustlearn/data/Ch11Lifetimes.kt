package com.flexina.rustlearn.data

val Ch11Lifetimes = Chapter(
    id = "c11",
    title = "11 · Durées de vie",
    subtitle = "Annoter, retourner, élimination.",
    pdfSection = "JOUR 3 : APRÈS-MIDI — Durées de vie",
    lessons = listOf(
        Lesson(
            id = "c11-l1",
            title = "Pourquoi annoter des durées de vie",
            goal = "Comprendre ce que le compilateur te demande quand il refuse une référence.",
            pdfSection = "JOUR 3 : APRÈS-MIDI — Durées de vie",
            blocks = listOf(
                Block.P(
                    "Une **durée de vie** est la plage de programme pendant laquelle une valeur est valide. " +
                        "Le plus souvent le compilateur la devine tout seul. Il te demande une annotation " +
                        "quand une fonction **rend** une référence."
                ),
                Block.Code(
                    """
                    // Erreur : le compilateur ne sait pas laquelle des deux références survit
                    // fn longest(x: &str, y: &str) -> &str { ... }

                    // Corrigé : les deux entrées et la sortie partagent la même durée 'a
                    fn longest<'a>(x: &'a str, y: &'a str) -> &'a str {
                        if x.len() > y.len() { x } else { y }
                    }

                    fn main() {
                        let s1 = String::from("long");
                        let s2 = String::from("court");
                        println!("{}", longest(&s1, &s2));
                    }
                    """.trimIndent(),
                    caption = "sortie : court (5 lettres contre 4)",
                ),
                Block.Tip(
                    "Ce que dit 'a",
                    "L'annotation ne change **rien** à l'exécution. Elle ne fait que promettre au compilateur : " +
                        "« la référence rendue ne vivra pas plus longtemps que les deux références reçues ». " +
                        "C'est une information pour le borrow checker, pas pour le programme.",
                ),
            ),
        ),
        Lesson(
            id = "c11-l2",
            title = "Élimination des durées de vie",
            goal = "Savoir quand une annotation est inutile.",
            pdfSection = "JOUR 3 : APRÈS-MIDI — Élimination des durées de vie",
            blocks = listOf(
                Block.P(
                    "Le compilateur applique trois règles d'**élimination** (elision). Si l'une s'applique, " +
                        "tu n'as rien à annoter — et c'est le cas le plus fréquent."
                ),
                Block.Numbered(
                    listOf(
                        "Chaque paramètre de référence a sa propre durée de vie.",
                        "S'il n'y a qu'**une** référence en entrée, sa durée de vie est propagée à la sortie.",
                        "Dans une méthode, c'est la durée de vie de `&self` qui est propagée à la sortie. " +
                            "Si aucune règle ne détermine la sortie, il faut annoter.",
                    )
                ),
                Block.Code(
                    """
                    // Rien à annoter : une seule référence en entrée
                    fn premiere(s: &String) -> &str {
                        &s[0..1]
                    }

                    // Rien à annoter non plus : la sortie n'est pas une référence
                    fn longueur(s: &String) -> usize {
                        s.len()
                    }
                    """.trimIndent()
                ),
                Block.Warn(
                    "Ne pas sur-annoter",
                    "Mettre des `'a` partout est du bruit. Si le compilateur compile sans annotation, " +
                        "c'est qu'il n'en a pas besoin. N'ajoute une durée de vie que sur une erreur qui le demande.",
                ),
            ),
        ),
        Lesson(
            id = "c11-l3",
            title = "Durées de vie dans les structures",
            goal = "Stocker une référence dans un type sans laisser de référence pendante.",
            pdfSection = "JOUR 3 : APRÈS-MIDI — Durées de vie dans les structures de données",
            blocks = listOf(
                Block.P(
                    "Quand une struct contient une référence, elle doit dire **jusqu'à quand** cette référence " +
                        "est valide. Sinon elle pourrait pointer vers de la mémoire détruite."
                ),
                Block.Code(
                    """
                    struct Extrait<'a> {
                        partie: &'a str,
                    }

                    impl<'a> Extrait<'a> {
                        fn nouveau(texte: &'a str) -> Extrait<'a> {
                            Extrait { partie: texte }
                        }
                    }

                    fn main() {
                        let texte = String::from("extrait de texte");
                        let e = Extrait::nouveau(&texte);
                        println!("{}", e.partie);
                    }
                    """.trimIndent()
                ),
                Block.P(
                    "Le `'a` vit à trois endroits : après le nom de la struct, dans la liste des paramètres " +
                        "de l'impl, et sur le type du champ. C'est la même durée de vie partout.",
                ),
                Block.Tip(
                    "Souvent, un String suffit",
                    "Si la struct doit vivre plus longtemps que la chaîne d'origine, stocke un `String` " +
                        "(possédé) plutôt qu'une référence. C'est plus simple et ça évite toute annotation.",
                ),
            ),
        ),
    ),
    exercises = listOf(
        Exercise.Choice(
            id = "c11-e1",
            title = "Signification de 'a",
            prompt = "Que fait l'annotation `'a` dans `fn longest<'a>(x: &'a str) -> &'a str` ?",
            explanation = "Elle lie la durée de vie de la sortie à celle de l'entrée pour le borrow checker. " +
                "Elle n'a aucun effet sur le code généré ni sur les performances.",
            options = listOf(
                "Elle lie les durées de vie pour le vérificateur d'emprunts, sans effet à l'exécution",
                "Elle alloue la chaîne plus longtemps",
                "Elle rend la fonction asynchrone",
                "Elle interdit la modification de la chaîne",
            ),
            correct = 0,
        ),
        Exercise.Predict(
            id = "c11-e2",
            title = "La plus longue",
            prompt = "Qu'affiche ce programme ? Écris la sortie exacte.",
            explanation = "longest compare les longueurs : \"court\" fait 5 caractères, \"long\" en fait 4. " +
                "C'est donc \"court\" qui est retourné.",
            code = """
                fn longest<'a>(x: &'a str, y: &'a str) -> &'a str {
                    if x.len() > y.len() { x } else { y }
                }

                fn main() {
                    let s1 = String::from("long");
                    let s2 = String::from("court");
                    println!("{}", longest(&s1, &s2));
                }
            """.trimIndent(),
            expected = "court",
        ),
        Exercise.FillBlanks(
            id = "c11-e3",
            title = "Annoter la sortie",
            prompt = "Complète l'annotation de durée de vie sur le type de retour.",
            explanation = "La sortie doit porter la même durée de vie que l'entrée : `-> &'a str`.",
            template = "fn longest<'a>(x: &'a str, y: &'a str) -> &___ str {\n    x\n}",
            answers = listOf(listOf("'a")),
        ),
        Exercise.WriteCode(
            id = "c11-e4",
            title = "Retourner une référence",
            prompt = "Écris une fonction `plus_long` qui renvoie la plus longue de deux chaînes, et affiche le résultat pour \"bonjour\" et \"salut\".",
            explanation = "Il faut annoter `'a` sur les deux entrées et sur la sortie, sinon le compilateur refuse.",
            starter = "fn plus_long<'a>(x: &'a str, y: &'a str) -> &'a str {\n    \n}\n\nfn main() {\n    println!(\"{}\", plus_long(\"bonjour\", \"salut\"));\n}\n",
            expectedStdout = "bonjour",
            hint = "if x.len() > y.len() { x } else { y }",
            solution = """
                fn plus_long<'a>(x: &'a str, y: &'a str) -> &'a str {
                    if x.len() > y.len() { x } else { y }
                }

                fn main() {
                    println!("{}", plus_long("bonjour", "salut"));
                }
            """.trimIndent(),
        ),
        Exercise.OrderLines(
            id = "c11-e5",
            title = "Struct avec référence",
            prompt = "Remets les lignes dans l'ordre pour déclarer une struct contenant une référence.",
            explanation = "Le `'a` doit apparaître après le nom de la struct ET sur le type du champ.",
            lines = listOf(
                "struct Extrait<'a> {",
                "    partie: &'a str,",
                "}",
            ),
        ),
    ),
)