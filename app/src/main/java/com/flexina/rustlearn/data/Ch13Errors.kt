package com.flexina.rustlearn.data

val Ch13Errors = Chapter(
    id = "c13",
    title = "13 · Gestion des erreurs",
    subtitle = "Panics, Result, opérateur try, erreurs personnalisées.",
    pdfSection = "JOUR 4 : APRÈS-MIDI — Gestion des erreurs",
    lessons = listOf(
        Lesson(
            id = "c13-l1",
            title = "Panics : les erreurs irrécupérables",
            goal = "Savoir quand un programme a le droit de s'arrêter.",
            pdfSection = "JOUR 4 : APRÈS-MIDI — Panics",
            blocks = listOf(
                Block.P(
                    "Un **panic** arrête le programme immédiatement. C'est réservé aux situations où continuer n'a " +
                        "aucun sens : bug du programme, invariant violé, index hors limites."
                ),
                Block.Code(
                    """
                    let v = vec![1, 2, 3];
                    println!("{}", v[10]);   // panic : index hors limites

                    // Mieux : gérer l'absence
                    match v.get(10) {
                        Some(x) => println!("{x}"),
                        None => println!("index absent"),
                    }
                    """.trimIndent()
                ),
                Block.Tip(
                    "Panique = bug, pas erreur métier",
                    "Un fichier manquant, une clé absente ou une réseau coupé ne sont **pas** des panics : " +
                        "ce sont des erreurs attendues, à renvoyer avec `Result`. " +
                        "Réserve le panic à ce qui ne devrait jamais arriver.",
                ),
            ),
        ),
        Lesson(
            id = "c13-l2",
            title = "Result : les erreurs récupérables",
            goal = "Renvoyer une erreur au lieu de planter.",
            pdfSection = "JOUR 4 : APRÈS-MIDI — Result",
            blocks = listOf(
                Block.P(
                    "`Result<T, E>` a deux variantes : `Ok(valeur)` et `Err(erreur)`. " +
                        "La signature d'une fonction le dit explicitement : c'est visible à la lecture."
                ),
                Block.Code(
                    """
                    use std::num::ParseIntError;

                    fn parser(s: &str) -> Result<i32, ParseIntError> {
                        s.trim().parse()
                    }

                    fn main() {
                        match parser("42") {
                            Ok(n) => println!("valeur : {n}"),
                            Err(e) => println!("erreur : {e}"),
                        }
                    }
                    """.trimIndent(),
                    caption = "sortie : valeur : 42",
                ),
                Block.P(
                    "Pour les cas où l'échec est impossible, on raccourcit : `unwrap()` (panique) ou " +
                        "`expect(\"message\")` (panique avec un message utile). À réserver aux tests et aux prototypes."
                ),
            ),
        ),
        Lesson(
            id = "c13-l3",
            title = "L'opérateur ? et les erreurs personnalisées",
            goal = "Propager une erreur sans imbriquer de match.",
            pdfSection = "JOUR 4 : APRÈS-MIDI — Opérateur try",
            blocks = listOf(
                Block.P(
                    "`?` veut dire : « si c'est `Err`, renvoie immédiatement l'erreur ; sinon, dépaquette la valeur ». " +
                        "Cela évite d'écrire un `match` à chaque appel."
                ),
                Block.Code(
                    """
                    use std::error::Error;

                    fn charge(path: &str) -> Result<i32, Box<dyn Error>> {
                        let brut = std::fs::read_to_string(path)?;
                        let n: i32 = brut.trim().parse()?;
                        Ok(n)
                    }

                    fn main() {
                        match charge("nombre.txt") {
                            Ok(n) => println!("{n}"),
                            Err(e) => eprintln!("échec : {e}"),
                        }
                    }
                    """.trimIndent(),
                    caption = "deux `?` enchaînés : Box<dyn Error> accepte les deux types d'erreur",
                ),
                Block.P(
                    "Pour une erreur métier riche, on déclare une enum dédiée et on l'implémente avec " +
                        "`std::error::Error` (ou la crate `thiserror`, très utilisée en pratique)."
                ),
                Block.Code(
                    """
                    #[derive(Debug)]
                    enum ErreurApp {
                        FichierManquant,
                        NombreInvalide(String),
                    }

                    impl std::fmt::Display for ErreurApp {
                        fn fmt(&self, f: &mut std::fmt::Formatter) -> std::fmt::Result {
                            match self {
                                ErreurApp::FichierManquant => write!(f, "fichier manquant"),
                                ErreurApp::NombreInvalide(s) => write!(f, "nombre invalide : {s}"),
                            }
                        }
                    }

                    impl std::error::Error for ErreurApp {}
                    """.trimIndent()
                ),
            ),
        ),
    ),
    exercises = listOf(
        Exercise.Choice(
            id = "c13-e1",
            title = "Erreur récupérable",
            prompt = "Quel type renvoie une erreur que l'appelant peut traiter ?",
            explanation = "`Result<T, E>` : Ok porte la valeur, Err porte l'erreur. `panic!` arrête le programme, " +
                "ce qui n'est pas « récupérable ».",
            options = listOf("Result<T, E>", "Option<T>", "panic!", "Box<dyn Error>"),
            correct = 0,
        ),
        Exercise.Predict(
            id = "c13-e2",
            title = "Parse réussi",
            prompt = "Qu'affiche ce programme ? Écris la sortie exacte.",
            explanation = "\"42\" se convertit correctement en i32 : le Result est Ok et son contenu est 42. " +
                "L'affichage de Ok(42) avec {:?} donne exactement Ok(42).",
            code = """
                fn main() {
                    let n: Result<i32, _> = "42".parse();
                    println!("{:?}", n);
                }
            """.trimIndent(),
            expected = "Ok(42)",
        ),
        Exercise.FillBlanks(
            id = "c13-e3",
            title = "Propager une erreur",
            prompt = "Complète l'opérateur placé après parse() pour propager l'erreur.",
            explanation = "`?` dépaquette le Ok ou renvoie l'Err de la fonction courante. Sans lui, il faudrait un match.",
            template = "let n: i32 = s.parse()___;",
            answers = listOf(listOf("?")),
        ),
        Exercise.WriteCode(
            id = "c13-e4",
            title = "Convertir et afficher",
            prompt = "Convertis la chaîne \"7\" en nombre et affiche sa valeur avec unwrap.",
            explanation = "`\"7\".parse()` renvoie un Result. `unwrap()` en extrait la valeur ; ici la conversion réussira.",
            starter = "fn main() {\n    \n}\n",
            expectedStdout = "7",
            hint = "let n: i32 = \"7\".parse().unwrap(); puis println!(\"{n}\");",
            solution = """
                fn main() {
                    let n: i32 = "7".parse().unwrap();
                    println!("{n}");
                }
            """.trimIndent(),
        ),
        Exercise.OrderLines(
            id = "c13-e5",
            title = "Une fonction qui renvoie un Result",
            prompt = "Remets les lignes dans l'ordre pour former une fonction valide.",
            explanation = "Signature avec Result, puis le corps : `parse()` renvoie déjà un Result, puis la fermeture.",
            lines = listOf(
                "fn lire_nombre() -> Result<i32, std::num::ParseIntError> {",
                "    \"42\".parse()",
                "}",
            ),
        ),
    ),
)