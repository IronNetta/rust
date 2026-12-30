package com.flexina.rustlearn.data

val Ch12Collections = Chapter(
    id = "c12",
    title = "12 · Collections et itérateurs",
    subtitle = "Vec, HashMap, String, itérateurs, closures.",
    pdfSection = "JOUR 2 : APRÈS-MIDI — Bibliothèque standard · JOUR 4 : MATIN — Itérateurs",
    lessons = listOf(
        Lesson(
            id = "c12-l1",
            title = "Vec et HashMap",
            goal = "Manipuler les deux collections principales de Rust.",
            pdfSection = "JOUR 2 : APRÈS-MIDI — Vec · HashMap",
            blocks = listOf(
                Block.Code(
                    """
                    let mut v = Vec::new();
                    v.push(1);
                    v.push(2);
                    v.push(3);

                    let rapide = vec![10, 20, 30];   // macro : plus court

                    println!("{:?}", v);
                    println!("longueur : {}", v.len());
                    println!("dernier : {:?}", v.last());
                    """.trimIndent()
                ),
                Block.P(
                    "`HashMap<K, V>` associe des clés à des valeurs. L'insertion et la lecture sont en O(1) moyen."
                ),
                Block.Code(
                    """
                    use std::collections::HashMap;

                    let mut notes = HashMap::new();
                    notes.insert("ada", 36);
                    notes.insert("alan", 41);

                    match notes.get("ada") {
                        Some(age) => println!("ada a {age} ans"),
                        None => println!("absent"),
                    }

                    for (nom, age) in &notes {
                        println!("{nom} -> {age}");
                    }
                    """.trimIndent()
                ),
                Block.Tip(
                    "get() renvoie une Option",
                    "`notes[\"ada\"]` panique si la clé manque ; `notes.get(\"ada\")` renvoie `Option`. " +
                        "Le second est presque toujours le bon choix.",
                ),
            ),
        ),
        Lesson(
            id = "c12-l2",
            title = "Itérateurs et chaînage",
            goal = "Transformer des collections sans boucle explicite.",
            pdfSection = "JOUR 4 : MATIN — Itérateurs",
            blocks = listOf(
                Block.P(
                    "Un **itérateur** parcourt une collection element par element. La plupart ont une forme " +
                        "`map`, `filter`, `fold` : on enchaîne les transformations, puis on termine par `collect`."
                ),
                Block.Code(
                    """
                    let v = vec![1, 2, 3, 4, 5];

                    let pairs: Vec<i32> = v.iter().copied().filter(|x| x % 2 == 0).collect();
                    let carres: Vec<i32> = v.iter().map(|x| x * x).collect();
                    let somme: i32 = v.iter().sum();
                    let produit: i32 = v.iter().product();

                    println!("pairs  : {pairs:?}");
                    println!("carres : {carres:?}");
                    println!("somme  : {somme}");
                    """.trimIndent(),
                    caption = "sortie : pairs: [2, 4] / carres: [1, 4, 9, 16, 25] / somme: 15",
                ),
                Block.Numbered(
                    listOf(
                        "`iter()` parcourt par référence (`&T`), `into_iter()` consomme la collection.",
                        "`iter_mut()` parcourt par référence mutable (`&mut T`).",
                        "`enumerate()` ajoute l'index, `take(n)` s'arrête après n éléments.",
                    )
                ),
                Block.Tip(
                    "collect() décide du type",
                    "Le type final de `collect()` se déduit du contexte. Si le compilateur ne devine pas, " +
                        "aide-le : `.collect::<Vec<i32>>()`.",
                ),
            ),
        ),
        Lesson(
            id = "c12-l3",
            title = "Closures",
            goal = "Écrire de petites fonctions anonymes qui capturent l'environnement.",
            pdfSection = "JOUR 2 : APRÈS-MIDI — Closures",
            blocks = listOf(
                Block.Code(
                    """
                    let double = |x: i32| x * 2;
                    println!("{}", double(21));

                    let texte = String::from("rust");
                    let affiche = || println!("texte: {texte}");
                    affiche();

                    let mots = vec!["pomme", "figue", "cerise"];
                    let longs: Vec<&str> = mots.into_iter().filter(|m| m.len() > 4).collect();
                    println!("{longs:?}");
                    """.trimIndent()
                ),
                Block.P(
                    "Une closure **capture** les variables de son environnement. Selon comment elle est utilisée, " +
                        "elle capture par emprunt partagé (`&T`), par emprunt mutable (`&mut T`) ou par déplacement."
                ),
                Block.Terms(
                    listOf(
                        "Fn" to "Capture par emprunt partagé. La closure peut être appelée plusieurs fois.",
                        "FnMut" to "Capture par emprunt mutable. Elle modifie son environnement.",
                        "FnOnce" to "Capture par déplacement. Elle ne peut être appelée qu'une seule fois.",
                    )
                ),
            ),
        ),
    ),
    exercises = listOf(
        Exercise.Choice(
            id = "c12-e1",
            title = "Créer un Vec",
            prompt = "Quelle macro crée un Vec contenant directement des éléments ?",
            explanation = "`vec![1, 2, 3]` construit le Vec en une expression. `Vec::new()` crée un Vec vide qu'il faut remplir avec push.",
            options = listOf("vec![]", "list![]", "array![]", "hash![]"),
            correct = 0,
        ),
        Exercise.Predict(
            id = "c12-e2",
            title = "Somme d'itérateur",
            prompt = "Qu'affiche ce programme ? Écris la sortie exacte.",
            explanation = "iter().sum() additionne tous les éléments : 1 + 2 + 3 + 4 = 10.",
            code = """
                fn main() {
                    let v = vec![1, 2, 3, 4];
                    let s: i32 = v.iter().sum();
                    println!("{s}");
                }
            """.trimIndent(),
            expected = "10",
        ),
        Exercise.FillBlanks(
            id = "c12-e3",
            title = "Filtrer",
            prompt = "Complète la méthode qui garde seulement les éléments vérifiant la condition.",
            explanation = "`filter` ne garde que les éléments pour lesquels la closure renvoie true.",
            template = "let pairs: Vec<i32> = v.iter().copied().___(|x| x % 2 == 0).collect();",
            answers = listOf(listOf("filter")),
        ),
        Exercise.WriteCode(
            id = "c12-e4",
            title = "Trier un Vec",
            prompt = "Crée un Vec contenant 3, 1, 2, trie-le, puis affiche-le.",
            explanation = "`sort()` trie le Vec en place (il faut `mut`). L'affichage avec {:?} donne la forme [1, 2, 3].",
            starter = "fn main() {\n    let mut v = vec![3, 1, 2];\n    \n}\n",
            expectedStdout = "[1, 2, 3]",
            hint = "v.sort(); puis println!(\"{v:?}\");",
            solution = """
                fn main() {
                    let mut v = vec![3, 1, 2];
                    v.sort();
                    println!("{v:?}");
                }
            """.trimIndent(),
        ),
        Exercise.OrderLines(
            id = "c12-e5",
            title = "Chaîner des itérateurs",
            prompt = "Remets les lignes dans l'ordre pour former un chaînage valide.",
            explanation = "On part de la collection, on itère, on transforme, puis on collect dans le type final.",
            lines = listOf(
                "let doubles: Vec<i32> = v",
                "    .iter()",
                "    .map(|x| x * 2)",
                "    .collect();",
            ),
        ),
    ),
)