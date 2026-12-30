package com.flexina.rustlearn.data

val Ch09PatternMatching = Chapter(
    id = "c09",
    title = "09 · Pattern matching",
    subtitle = "match, if let, while let, let else.",
    pdfSection = "JOUR 2 : MATIN — Correspondance de motifs",
    lessons = listOf(
        Lesson(
            id = "c09-l1",
            title = "match : motifs et gardes",
            goal = "Écrire un match exhaustif et filtrer avec des conditions.",
            pdfSection = "JOUR 2 : MATIN — Correspondance de motifs",
            blocks = listOf(
                Block.P(
                    "Un motif n'est pas une simple valeur : c'est un **patron** que la valeur est comparée. " +
                        "Le compilateur vérifie que tous les cas possibles sont couverts."
                ),
                Block.Code(
                    """
                    enum Couleur { Rouge, Vert, Bleu }

                    fn decrire(c: Couleur) -> &'static str {
                        match c {
                            Couleur::Rouge => "rouge",
                            Couleur::Vert => "vert",
                            Couleur::Bleu => "bleu",
                        }
                    }
                    """.trimIndent(),
                    caption = "retirer un variant casse la compilation : le match n'est plus exhaustif",
                ),
                Block.P(
                    "Une **garde** (`if condition`) affine un motif. Elle s'écrit après la valeur et avant `=>`."
                ),
                Block.Code(
                    """
                    let n = 7;
                    match n {
                        0 => println!("zéro"),
                        i if i < 0 => println!("négatif"),
                        i if i % 2 == 0 => println!("pair"),
                        _ => println!("impair"),
                    }
                    """.trimIndent(),
                    caption = "sortie : impair",
                ),
                Block.Tip(
                    "L'ordre compte",
                    "Les motifs sont testés de haut en bas. Place les plus spécifiques avant les plus généraux, " +
                        "sinon un motif large avalera les cas qu'il aurait dû laisser passer.",
                ),
            ),
        ),
        Lesson(
            id = "c09-l2",
            title = "if let, while let et let else",
            goal = "Traiter un seul cas sans écrire un match complet.",
            pdfSection = "JOUR 2 : MATIN — Contrôle de flux avec let",
            blocks = listOf(
                Block.P(
                    "`if let` est un raccourci quand un seul motif t'intéresse et que tu ignorent les autres."
                ),
                Block.Code(
                    """
                    let algo = Some(5);

                    if let Some(v) = algo {
                        println!("valeur: {v}");
                    }

                    // let else : on sort du bloc si le motif ne correspond pas
                    let Some(v) = algo else {
                        println!("pas de valeur");
                        return;
                    };
                    println!("{v}");   // v est garanti non-None ici
                    """.trimIndent()
                ),
                Block.P(
                    "`while let` boucle tant qu'un motif correspond — typique pour consommer une pile ou " +
                        "parcourir un itérateur tant qu'il rend quelque chose."
                ),
                Block.Code(
                    """
                    let mut pile = vec![1, 2, 3];
                    while let Some(top) = pile.pop() {
                        println!("dépile {top}");
                    }
                    """.trimIndent(),
                    caption = "sortie : dépile 3, dépile 2, dépile 1",
                ),
                Block.Tip(
                    "let else évite l'imbrication",
                    "Sans `let else`, il faudrait imbriquer un `if let` dans un `match` ou appeler `unwrap()`. " +
                        "Avec `let else`, la branche d'échec sort tout de suite et le code utile reste au même niveau.",
                ),
            ),
        ),
        Lesson(
            id = "c09-l3",
            title = "Motifs avancés",
            goal = "Déstructurer, tester des plages et regrouper des motifs.",
            pdfSection = "JOUR 2 : MATIN — Correspondance de motifs",
            blocks = listOf(
                Block.Code(
                    """
                    // Déstructuration d'un tuple
                    let (a, b) = (1, 2);
                    println!("{a} {b}");

                    // Plages
                    let note = 85;
                    match note {
                        0..=59 => println!("insuffisant"),
                        60..=79 => println!("passable"),
                        80..=100 => println!("bien"),
                        _ => println!("hors borne"),
                    }

                    // Plusieurs motifs avec |
                    let x = 2;
                    match x {
                        1 | 2 | 3 => println!("petit"),
                        _ => println!("grand"),
                    }
                    """.trimIndent()
                ),
                Block.P(
                    "On peut aussi déstructurer des structs et des enums directement dans un motif, " +
                        "avec `..` pour ignorer les champs qui ne servent pas."
                ),
                Block.Code(
                    """
                    struct Point { x: i32, y: i32 }

                    let p = Point { x: 3, y: 4 };
                    match p {
                        Point { x: 0, y } => println!("sur l'axe y à {y}"),
                        Point { x, y: 0 } => println!("sur l'axe x à {x}"),
                        Point { x, y } => println!("({x}, {y})"),
                    }
                    """.trimIndent()
                ),
            ),
        ),
    ),
    exercises = listOf(
        Exercise.Choice(
            id = "c09-e1",
            title = "Exhaustivité",
            prompt = "Qu'est-ce qui rend un match exhaustif sur un enum à trois variants ?",
            explanation = "Couvrir les trois variants, ou ajouter un motif `_` qui capture tout le reste. " +
                "Sans l'un ou l'autre, le compilateur refuse.",
            options = listOf(
                "Ajouter un motif `_` ou couvrir tous les variants",
                "Mettre un unwrap() au début",
                "Utiliser if let à la place",
                "Rien : match est toujours exhaustif",
            ),
            correct = 0,
        ),
        Exercise.Predict(
            id = "c09-e2",
            title = "Avec une garde",
            prompt = "Qu'affiche ce programme ? Écris la sortie exacte.",
            explanation = "n vaut 7. Il n'est ni 0, ni négatif, ni pair (7 % 2 = 1). Il tombe donc sur le motif `_`.",
            code = """
                fn main() {
                    let n = 7;
                    match n {
                        0 => println!("zero"),
                        i if i < 0 => println!("negatif"),
                        i if i % 2 == 0 => println!("pair"),
                        _ => println!("impair"),
                    }
                }
            """.trimIndent(),
            expected = "impair",
        ),
        Exercise.FillBlanks(
            id = "c09-e3",
            title = "Raccourci if let",
            prompt = "Complète le mot-clé pour tester un seul motif sans match complet.",
            explanation = "`if let Some(v) = x` n'exécute le bloc que si le motif correspond, sans exiger l'exhaustivité.",
            template = "let x = Some(1);\n___ let Some(v) = x {\n    println!(\"{v}\");\n}",
            answers = listOf(listOf("if")),
        ),
        Exercise.WriteCode(
            id = "c09-e4",
            title = "Matcher une valeur",
            prompt = "Écris un match sur la valeur 2 qui affiche \"deux\" (et \"autre\" pour n'importe quelle autre valeur).",
            explanation = "Chaque branche est `motif => expression`. Le `_` capture tout ce qu'aucun autre motif n'a capturé.",
            starter = "fn main() {\n    \n}\n",
            expectedStdout = "deux",
            hint = "match 2 { 1 => println!(\"un\"), 2 => println!(\"deux\"), _ => println!(\"autre\") }",
            solution = """
                fn main() {
                    match 2 {
                        2 => println!("deux"),
                        _ => println!("autre"),
                    }
                }
            """.trimIndent(),
        ),
        Exercise.OrderLines(
            id = "c09-e5",
            title = "Un match complet",
            prompt = "Remets les lignes dans l'ordre pour former un match valide sur une enum.",
            explanation = "Le match sur la valeur, puis chaque variante suivie de =>, puis le motif général.",
            lines = listOf(
                "match c {",
                "    Couleur::Rouge => \"rouge\",",
                "    Couleur::Bleu => \"bleu\",",
                "    _ => \"autre\",",
                "}",
            ),
            interchangeable = listOf(setOf(1, 2)),
        ),
    ),
)