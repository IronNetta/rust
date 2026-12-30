package com.flexina.rustlearn.data

val Ch04Ownership = Chapter(
    id = "c04",
    title = "04 · Propriété",
    subtitle = "Déplacement, clone, types Copy, Drop.",
    pdfSection = "JOUR 3 : MATIN — Gestion de la mémoire · Propriété",
    lessons = listOf(
        Lesson(
            id = "c04-l1",
            title = "La règle de la propriété",
            goal = "Comprendre pourquoi Rust libère la mémoire sans ramasse-miettes.",
            pdfSection = "JOUR 3 : MATIN — Propriété",
            blocks = listOf(
                Block.P(
                    "La propriété est l'idée centrale de Rust. Elle tient en trois règles :"
                ),
                Block.Numbered(
                    listOf(
                        "Chaque valeur a un **propriétaire** (owner) : une variable.",
                        "Il ne peut y avoir qu'**un seul** propriétaire à la fois.",
                        "Quand le propriétaire sort de la portée (scope), la valeur est **détruite**.",
                    )
                ),
                Block.P(
                    "Quand tu affectes une valeur qui n'est pas `Copy` à une autre variable, " +
                        "la propriété est **déplacée** (moved). L'ancienne variable devient invalidée : " +
                        "le compilateur refuse que tu l'utilises."
                ),
                Block.Code(
                    """
                    let s1 = String::from("hello");
                    let s2 = s1;              // s1 est déplacé vers s2
                    // println!("{s1}");      // ERREUR : s1 n'existe plus
                    println!("{s2}");         // OK
                    """.trimIndent(),
                    caption = "après le déplacement, seule s2 possède la chaîne",
                ),
                Block.Tip(
                    "Pourquoi c'est génial",
                    "Comme une seule variable possède la valeur, personne d'autre ne peut la libérer en même temps. " +
                        "Les bugs de « double free » et les pointeurs pendants disparaissent **à la compilation**, " +
                        "sans surcoût d'exécution.",
                ),
            ),
        ),
        Lesson(
            id = "c04-l2",
            title = "Déplacer, copier, cloner",
            goal = "Savoir quand une valeur est copiée et quand elle est déplacée.",
            pdfSection = "JOUR 3 : MATIN — Propriété",
            blocks = listOf(
                Block.P(
                    "Les types simples stockés sur la pile sont `Copy` : les affecter **copie** la valeur " +
                        "au lieu de la déplacer, et l'originale reste utilisable."
                ),
                Block.Terms(
                    listOf(
                        "Copy" to "Entiers, flottants, bool, char, tuples et tableaux de types Copy.",
                        "Pas Copy" to "String, Vec, HashMap, structs personnalisées : tout ce qui vit sur le tas.",
                        "clone()" to "Duplique explicitement la valeur, avec une nouvelle allocation mémoire.",
                    )
                ),
                Block.Code(
                    """
                    let x = 5;
                    let y = x;               // i32 est Copy : x reste valide
                    println!("x = {x}, y = {y}");

                    let mot = String::from("rust");
                    let copie = mot.clone(); // nouvelle allocation
                    println!("{mot} / {copie}");
                    """.trimIndent()
                ),
                Block.Warn(
                    "Clone n'est pas gratuit",
                    "`clone()` alloue de la mémoire et recopie les octets. Ce n'est pas une erreur, " +
                        "mais l'utiliser par réflexe masque les déplacements. Demande-toi d'abord si tu as " +
                        "vraiment besoin de deux valeurs distinctes.",
                ),
            ),
        ),
        Lesson(
            id = "c04-l3",
            title = "Propriété et fonctions",
            goal = "Savoir qui possède quoi quand on passe ou renvoie une valeur.",
            pdfSection = "JOUR 3 : MATIN — Propriété",
            blocks = listOf(
                Block.P(
                    "Passer une valeur à une fonction fonctionne comme une affectation : " +
                        "la propriété entre dans la fonction et quitte l'appelant."
                ),
                Block.Code(
                    """
                    fn prend_cle(f: String) {
                        println!("{f}");
                    }   // f est détruit ici

                    fn rend_cle() -> String {
                        String::from("valeur")
                    }

                    fn main() {
                        prend_cle(String::from("données"));
                        // prend_cle("données");  // ERREUR : ce n'est pas un String
                        let v = rend_cle();
                        println!("{v}");
                    }
                    """.trimIndent()
                ),
                Block.P(
                    "Si tu veux garder la valeur après l'appel, il faut **emprunter** la valeur " +
                        "plutôt que la déplacer. C'est le sujet du chapitre suivant.",
                ),
                Block.Tip(
                    "Réflexe",
                    "Une fonction qui « utilise » une donnée devrait plutôt prendre une référence `&T`. " +
                        "Réserve le passage par valeur aux types `Copy` ou quand la fonction en a vraiment besoin.",
                ),
            ),
        ),
    ),
    exercises = listOf(
        Exercise.Choice(
            id = "c04-e1",
            title = "Après un déplacement",
            prompt = "Après `let s2 = s1;` où `s1` est un String, que devient `s1` ?",
            explanation = "String n'est pas Copy : l'affectation déplace la propriété. " +
                "s1 est invalidée et toute utilisation provoque une erreur de compilation.",
            options = listOf(
                "s1 reste utilisable normalement",
                "s1 est invalidée : le compilateur refuse de l'utiliser",
                "s1 devient une copie automatique",
                "s1 pointe vers la même mémoire sans erreur",
            ),
            correct = 1,
        ),
        Exercise.Predict(
            id = "c04-e2",
            title = "Types Copy",
            prompt = "Qu'affiche ce programme ? Écris la sortie exacte.",
            explanation = "i32 est Copy : `let b = a;` copie la valeur et `a` reste utilisable. " +
                "Les deux affichent 5.",
            code = """
                fn main() {
                    let a = 5;
                    let b = a;
                    println!("a = {a}, b = {b}");
                }
            """.trimIndent(),
            expected = "a = 5, b = 5",
        ),
        Exercise.FillBlanks(
            id = "c04-e3",
            title = "Dupliquer une chaîne",
            prompt = "Complète pour obtenir une vraie copie indépendante de la chaîne.",
            explanation = "`clone()` duplique explicitement la valeur avec une nouvelle allocation. " +
                "Sans cela, l'affectation déplacerait la propriété.",
            template = "let mot = String::from(\"hi\");\nlet copie = mot.___();",
            answers = listOf(listOf("clone")),
        ),
        Exercise.WriteCode(
            id = "c04-e4",
            title = "Créer et afficher",
            prompt = "Crée une variable `mot` de type String contenant \"Bonjour\", puis affiche-la.",
            explanation = "`String::from(...)` alloue une chaîne sur le tas. `println!` l'affiche.",
            starter = "fn main() {\n    \n}\n",
            expectedStdout = "Bonjour",
            hint = "let mot = String::from(\"Bonjour\"); puis println!(\"{mot}\");",
            solution = """
                fn main() {
                    let mot = String::from("Bonjour");
                    println!("{mot}");
                }
            """.trimIndent(),
        ),
        Exercise.OrderLines(
            id = "c04-e5",
            title = "Une fonction qui prend la propriété",
            prompt = "Remets les lignes dans l'ordre pour former une fonction valide.",
            explanation = "La signature d'abord, puis le corps. Le paramètre est typé `String` : " +
                "la fonction en prend la propriété.",
            lines = listOf(
                "fn consomme(f: String) {",
                "    println!(\"{f}\");",
                "}",
            ),
        ),
    ),
)