package com.flexina.rustlearn.data

val Ch05Borrowing = Chapter(
    id = "c05",
    title = "05 · Emprunts",
    subtitle = "Références, emprunts mutables, vérification.",
    pdfSection = "JOUR 3 : APRÈS-MIDI — Emprunt",
    lessons = listOf(
        Lesson(
            id = "c05-l1",
            title = "Emprunter avec des références",
            goal = "Utiliser une valeur sans en prendre la propriété.",
            pdfSection = "JOUR 3 : APRÈS-MIDI — Emprunt",
            blocks = listOf(
                Block.P(
                    "Un **emprunt** permet d'utiliser une valeur sans en prendre la propriété. " +
                        "On écrit sa référence avec `&`, et on peut rendre l'emprunt mutable avec `&mut`."
                ),
                Block.Code(
                    """
                    let s = String::from("hello");
                    let r1 = &s;          // emprunt partagé : lecture seule
                    let r2 = &s;          // un second emprunt partagé : OK
                    println!("{r1} {r2}");

                    let mut m = String::from("hello");
                    let rm = &mut m;      // emprunt mutable : lecture + écriture
                    rm.push_str(" world");
                    println!("{rm}");
                    """.trimIndent()
                ),
                Block.Terms(
                    listOf(
                        "&T" to "Référence partagée. Lecture seule, et plusieurs peuvent coexister.",
                        "&mut T" to "Référence mutable. Lecture et écriture, mais une seule à la fois.",
                        "déréférencement" to "`*r` donne accès à la valeur pointée. Le compilateur le fait souvent tout seul.",
                    )
                ),
            ),
        ),
        Lesson(
            id = "c05-l2",
            title = "Les règles d'emprunt",
            goal = "Retenir les deux règles que le borrow checker vérifie.",
            pdfSection = "JOUR 3 : APRÈS-MIDI — Emprunt",
            blocks = listOf(
                Block.P("Le borrow checker applique deux règles simples :"),
                Block.Numbered(
                    listOf(
                        "Tu peux avoir **soit** un nombre quelconque de références partagées `&T`, " +
                            "**soit** une seule référence mutable `&mut T` — jamais les deux en même temps.",
                        "Un emprunt doit vivre **moins longtemps** que la valeur empruntée. " +
                            "La valeur ne peut pas être détruite tant qu'un emprunt est actif.",
                    )
                ),
                Block.Code(
                    """
                    let mut v = String::from("hello");
                    let r = &v;           // emprunt partagé
                    // let m = &mut v;    // ERREUR : un &mut coexisterait avec &
                    println!("{r}");
                    println!("{v}");      // OK : r n'est plus utilisé après
                    """.trimIndent(),
                    caption = "l'emprunt partagé meurt quand il n'est plus utilisé",
                ),
                Block.Tip(
                    "Pas de surcoût",
                    "Ces vérifications ont lieu **à la compilation**. En exécution, une référence est " +
                        "juste un pointeur : aucun coût par rapport à C ou C++.",
                ),
            ),
        ),
        Lesson(
            id = "c05-l3",
            title = "Références pendantes",
            goal = "Comprendre ce que le borrow checker empêche exactement.",
            pdfSection = "JOUR 3 : APRÈS-MIDI — Emprunt",
            blocks = listOf(
                Block.P(
                    "Une **référence pendante** (dangling reference) pointe vers une mémoire qui a déjà été libérée. " +
                        "En C, cela provoque des comportements indéfinis sournois. En Rust, le compilateur refuse."
                ),
                Block.Code(
                    """
                    // ERREUR de compilation : la référence survivrait à la valeur
                    fn mauvais() -> &String {
                        let s = String::from("au revoir");
                        &s        // s est détruit à la fin de la fonction
                    }
                    """.trimIndent(),
                    caption = "`s` est détruit à la fermeture ; la référence ne pointerait plus que du vide",
                ),
                Block.P(
                    "La correction consiste à **rendre la propriété** plutôt qu'une référence, " +
                        "ou à passer la durée de vie en paramètre (chapitre 11)."
                ),
                Block.Code(
                    """
                    fn correct() -> String {
                        let s = String::from("au revoir");
                        s          // on rend la propriété
                    }
                    """.trimIndent()
                ),
                Block.Warn(
                    "Le message d'erreur fait peur",
                    "Au début, les erreurs du borrow checker semblent obscures. Lis toujours la première ligne : " +
                        "elle dit **quelle** valeur est empruntée et **quelle** opération la bloque. " +
                        "Le plus souvent, il suffit de décaler une ligne ou de rendre la valeur plutôt que l'emprunter.",
                ),
            ),
        ),
    ),
    exercises = listOf(
        Exercise.Choice(
            id = "c05-e1",
            title = "Emprunts mutables",
            prompt = "Combien de références mutables `&mut` peuvent exister en même temps sur une même valeur ?",
            explanation = "Une seule. C'est la règle qui garantit qu'aucune autre référence ne peut lire " +
                "pendant qu'on écrit : pas de data race possible.",
            options = listOf("Une seule", "Autant que tu veux", "Deux", "Aucune"),
            correct = 0,
        ),
        Exercise.Predict(
            id = "c05-e2",
            title = "Fonction qui emprunte",
            prompt = "Qu'affiche ce programme ? Écris la sortie exacte.",
            explanation = "La fonction reçoit une référence et la déréférence pour multiplier. " +
                "21 × 2 = 42, et `n` reste propriétaire de sa valeur.",
            code = """
                fn double(x: &i32) -> i32 {
                    x * 2
                }

                fn main() {
                    let n = 21;
                    println!("{}", double(&n));
                }
            """.trimIndent(),
            expected = "42",
        ),
        Exercise.FillBlanks(
            id = "c05-e3",
            title = "Créer un emprunt",
            prompt = "Complète pour emprunter `s` sans en prendre la propriété.",
            explanation = "`&` crée une référence partagée. La variable `s` garde sa propriété et reste utilisable après.",
            template = "let s = String::from(\"hi\");\nlet r = ___s;",
            answers = listOf(listOf("&")),
        ),
        Exercise.WriteCode(
            id = "c05-e4",
            title = "Longueur d'une chaîne empruntée",
            prompt = "Complète la fonction pour qu'elle renvoie la longueur de la chaîne empruntée, puis exécute.",
            explanation = "`s.len()` renvoie le nombre d'octets de la chaîne. La fonction emprunte via `&String` " +
                "donc l'appelant garde la propriété.",
            starter = "fn longueur(s: &String) -> usize {\n    \n}\n\nfn main() {\n    println!(\"{}\", longueur(&String::from(\"rust\")));\n}\n",
            expectedStdout = "4",
            hint = "Dans la fonction : `s.len()` sans point-virgule.",
            solution = """
                fn longueur(s: &String) -> usize {
                    s.len()
                }

                fn main() {
                    println!("{}", longueur(&String::from("rust")));
                }
            """.trimIndent(),
        ),
        Exercise.OrderLines(
            id = "c05-e5",
            title = "Emprunter puis relâcher",
            prompt = "Remets les lignes dans l'ordre : on emprunte, on affiche, puis on réutilise la valeur.",
            explanation = "L'emprunt partagé doit être terminé avant de passer à une opération incompatible. " +
                "Ici l'affichage utilise r, puis v redevient libre.",
            lines = listOf(
                "let v = String::from(\"hi\");",
                "let r = &v;",
                "println!(\"{r}\");",
                "println!(\"{v}\");",
            ),
        ),
    ),
)