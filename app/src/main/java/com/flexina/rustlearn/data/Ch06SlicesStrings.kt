package com.flexina.rustlearn.data

val Ch06SlicesStrings = Chapter(
    id = "c06",
    title = "06 · Slices et chaînes",
    subtitle = "Références, slices, String et &str.",
    pdfSection = "JOUR 1 : APRÈS-MIDI — Références · Slices · Chaînes",
    lessons = listOf(
        Lesson(
            id = "c06-l1",
            title = "String et &str : la vraie différence",
            goal = "Ne plus confondre la chaîne possédée et la chaîne empruntée.",
            pdfSection = "JOUR 1 : APRÈS-MIDI — Chaînes de caractères",
            blocks = listOf(
                Block.P(
                    "Rust a **deux** types de chaîne, et les confondre est la source d'erreur n°1 du débutant."
                ),
                Block.Terms(
                    listOf(
                        "String" to "Chaîne possédée, sur le tas, redimensionnable. Elle a un propriétaire et peut être modifiée.",
                        "&str" to "Chaîne empruntée, slice de données en lecture seule. Elle n'alloue rien.",
                    )
                ),
                Block.Code(
                    """
                    let possedee = String::from("hello");   // String
                    let empruntee: &str = &possedee;         // &str

                    let litteral: &str = "monde";            // &str, stockée dans le binaire
                    println!("{empruntee} {litteral}");
                    """.trimIndent()
                ),
                Block.P(
                    "Un littéral comme `\"monde\"` est déjà un `&str` : il est écrit dans le binaire pour toute " +
                        "la durée du programme. `String` sert quand tu construis ou modifies une chaîne à l'exécution."
                ),
                Block.Code(
                    """
                    let mut phrase = String::from("bonjour");
                    phrase.push_str(", monde");   // String : modifiable
                    phrase.push('!');

                    let mot = String::from("rust");
                    let premiere = &mot[0..1];    // slice : &str
                    println!("{phrase} / {premiere}");
                    """.trimIndent()
                ),
                Block.Warn(
                    "Indexer une chaîne",
                    "`&mot[0..1]` panique si les bornes tombent au milieu d'un caractère unicode multioctet. " +
                        "Pour parcourir une chaîne caractère par caractère, utilise `mot.chars()`.",
                ),
            ),
        ),
        Lesson(
            id = "c06-l2",
            title = "Les slices",
            goal = "Comprendre ce qu'est une slice au-delà des chaînes.",
            pdfSection = "JOUR 1 : APRÈS-MIDI — Slices",
            blocks = listOf(
                Block.P(
                    "Une **slice** est une référence à une suite contiguë d'éléments, sans en posséder la propriété. " +
                        "La plus connue est `&str`, mais il existe des slices pour tout tableau."
                ),
                Block.Code(
                    """
                    let notes = [10, 20, 30, 40];
                    let milieu: &[i32] = &notes[1..3];   // slice de [20, 30]
                    println!("{:?}", milieu);
                    println!("premier : {}", milieu[0]);
                    """.trimIndent()
                ),
                Block.P(
                    "Le type s'écrit `&[T]` pour un tableau, `&[T]` pour une chaîne (`&str` est le sucre de `&[u8]`). " +
                        "Une slice ne connaît pas sa longueur au compile-time : c'est pour cela qu'on ne peut pas " +
                        "créer un tableau de slices de tailles différentes sans trucs."
                ),
                Block.Tip(
                    "Quand utiliser une slice",
                    "Dès qu'une fonction n'a besoin que de **lire** une partie d'un tableau ou d'une chaîne, " +
                        "prends une slice en paramètre : `fn somme(v: &[i32])`. Ça marche pour un tableau, un Vec " +
                        "ou une slice existante, sans copie.",
                ),
            ),
        ),
        Lesson(
            id = "c06-l3",
            title = "Méthodes utiles des chaînes",
            goal = "Manipuler des chaînes sans se battre contre le borrow checker.",
            pdfSection = "JOUR 1 : APRÈS-MIDI — Chaînes de caractères",
            blocks = listOf(
                Block.Code(
                    """
                    let s = String::from("  Bonjour à tous  ");
                    println!("{}", s.trim());                 // enlève les espaces
                    println!("{}", s.to_uppercase());         // nouvelle String
                    println!("{}", s.len());                  // nombre d'octets
                    println!("{}", s.chars().count());        // nombre de caractères

                    for mot in s.split(' ') {
                        println!("mot: '{mot}'");
                    }

                    let remplace = s.replace("tous", "tout le monde");
                    println!("{remplace}");
                    """.trimIndent()
                ),
                Block.P(
                    "Attention : `len()` compte des **octets**, pas des caractères. Pour du texte avec des accents " +
                        "ou des emojis, utilise `chars().count()`.",
                ),
                Block.Code(
                    """
                    let mot = String::from("être");
                    println!("octets : {}", mot.len());        // 6
                    println!("caractères : {}", mot.chars().count()); // 4
                    """.trimIndent()
                ),
            ),
        ),
    ),
    exercises = listOf(
        Exercise.Choice(
            id = "c06-e1",
            title = "Type d'un littéral",
            prompt = "Quel est le type de `let x = \"bonjour\";` ?",
            explanation = "Un littéral de chaîne est stocké dans le binaire et emprunté pour toute la durée du programme : " +
                "c'est un `&str`, pas un `String`.",
            options = listOf("&str", "String", "&String", "char"),
            correct = 0,
        ),
        Exercise.Predict(
            id = "c06-e2",
            title = "Octets contre caractères",
            prompt = "Qu'affiche ce programme ? Écris la sortie exacte.",
            explanation = "« être » fait 4 caractères mais 5 octets en UTF-8 : le « ê » en prend 2, " +
                "les autres lettres 1 chacune. `len()` compte les octets, `chars().count()` les caractères.",
            code = """
                fn main() {
                    let mot = String::from("être");
                    println!("{}", mot.len());
                    println!("{}", mot.chars().count());
                }
            """.trimIndent(),
            expected = "5\n4",
        ),
        Exercise.FillBlanks(
            id = "c06-e3",
            title = "Emprunter une chaîne",
            prompt = "Complète pour créer une slice de la chaîne existante.",
            explanation = "`&mot[0..1]` crée une slice de type &str pointant sur le début de la chaîne, sans copie.",
            template = "let mot = String::from(\"hi\");\nlet debut = ___mot[0..1];",
            answers = listOf(listOf("&")),
        ),
        Exercise.WriteCode(
            id = "c06-e4",
            title = "Majuscules",
            prompt = "Crée un String contenant \"rust\" et affiche sa version en majuscules.",
            explanation = "`to_uppercase()` renvoie une nouvelle String en majuscules, sans modifier l'originale.",
            starter = "fn main() {\n    \n}\n",
            expectedStdout = "RUST",
            hint = "let s = String::from(\"rust\"); puis println!(\"{}\", s.to_uppercase());",
            solution = """
                fn main() {
                    let s = String::from("rust");
                    println!("{}", s.to_uppercase());
                }
            """.trimIndent(),
        ),
        Exercise.OrderLines(
            id = "c06-e5",
            title = "Possédée puis empruntée",
            prompt = "Remets les lignes dans l'ordre : créer la chaîne, l'emprunter, l'afficher.",
            explanation = "On crée d'abord le String possédé, puis on en crée la référence, puis on l'affiche.",
            lines = listOf(
                "let mot = String::from(\"rust\");",
                "let r: &str = &mot;",
                "println!(\"{r}\");",
            ),
        ),
    ),
)