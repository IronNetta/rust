package com.flexina.rustlearn.data

val Ch07Structs = Chapter(
    id = "c07",
    title = "07 · Structures",
    subtitle = "Structs nommées, tuples, unitaires, méthodes.",
    pdfSection = "JOUR 1 : APRÈS-MIDI — Types définis par l'utilisateur",
    lessons = listOf(
        Lesson(
            id = "c07-l1",
            title = "Déclarer et utiliser une struct",
            goal = "Regrouper des données liées dans un type maison.",
            pdfSection = "JOUR 1 : APRÈS-MIDI — Structs nommées",
            blocks = listOf(
                Block.Code(
                    """
                    #[derive(Debug)]
                    struct Utilisateur {
                        nom: String,
                        age: u32,
                    }

                    fn main() {
                        let u = Utilisateur {
                            nom: String::from("Ada"),
                            age: 36,
                        };
                        println!("{} a {} ans", u.nom, u.age);
                    }
                    """.trimIndent(),
                    caption = "`#[derive(Debug)]` permet d'afficher la struct avec {:?}",
                ),
                Block.P(
                    "Chaque struct est un **type distinct** : " +
                        "Deux structs avec les mêmes champs ne sont pas interchangeables — c'est volontaire, " +
                        "cela évite les confusions de types."
                ),
                Block.Tip(
                    "Shorthand",
                    "Si une variable porte le même nom que le champ, on peut l'écrire en raccourci : " +
                        "`let nom = \"Ada\"; let u = Utilisateur { nom, age: 36 };`",
                ),
            ),
        ),
        Lesson(
            id = "c07-l2",
            title = "Méthodes avec impl",
            goal = "Attacher du comportement à tes types.",
            pdfSection = "JOUR 1 : APRÈS-MIDI — Structs nommées",
            blocks = listOf(
                Block.P(
                    "Un bloc `impl` regroupe les méthodes d'un type. La première paramètre indique " +
                        "ce que la méthode fait de la valeur :"
                ),
                Block.Terms(
                    listOf(
                        "&self" to "Emprunt en lecture. La méthode ne modifie rien. Cas le plus courant.",
                        "&mut self" to "Emprunt en écriture. La méthode peut modifier la valeur.",
                        "self" to "Prend la propriété. La valeur est consommée par la méthode.",
                        "NomSansSelf" to "Pas de self : c'est une fonction associée, comme un constructeur.",
                    )
                ),
                Block.Code(
                    """
                    #[derive(Debug)]
                    struct Compteur {
                        valeur: i32,
                    }

                    impl Compteur {
                        fn nouveau() -> Self {
                            Self { valeur: 0 }
                        }

                        fn incrementer(&mut self) {
                            self.valeur += 1;
                        }

                        fn valeur(&self) -> i32 {
                            self.valeur
                        }
                    }

                    fn main() {
                        let mut c = Compteur::nouveau();
                        c.incrementer();
                        c.incrementer();
                        println!("{}", c.valeur());
                    }
                    """.trimIndent(),
                    caption = "résultat : 2",
                ),
            ),
        ),
        Lesson(
            id = "c07-l3",
            title = "Autres formes de structs",
            goal = "Connaître les structs tuples, unitaires et l'update syntax.",
            pdfSection = "JOUR 1 : APRÈS-MIDI — Structs nommées",
            blocks = listOf(
                Block.Code(
                    """
                    struct Point(i32, i32);        // struct tuple
                    struct Marque;                  // struct unitaire

                    #[derive(Debug, Clone)]
                    struct Config {
                        nom: String,
                        verbose: bool,
                    }

                    fn main() {
                        let p = Point(3, 4);
                        println!("{} {}", p.0, p.1);

                        let base = Config { nom: String::from("app"), verbose: false };
                        let detaillee = Config { verbose: true, ..base };  // update syntax
                        println!("{:?}", detaillee);
                    }
                    """.trimIndent()
                ),
                Block.P(
                    "La syntaxe `..base` recopie les champs manquants depuis une autre valeur. " +
                        "Très pratique pour créer des variantes d'une configuration par défaut.",
                ),
                Block.Tip(
                    "Constructeur associé",
                    "Par convention, on nomme `nouveau` (ou `new`) la fonction associée qui construit la valeur. " +
                        "Ce n'est pas un mot-clé : c'est une simple fonction sans `self`.",
                ),
            ),
        ),
    ),
    exercises = listOf(
        Exercise.Choice(
            id = "c07-e1",
            title = "Mot-clé des méthodes",
            prompt = "Quel mot-clé introduit un bloc de méthodes pour un type ?",
            explanation = "`impl` (pour « implementation »). À l'intérieur, on définit les méthodes et fonctions associées du type.",
            options = listOf("impl", "struct", "trait", "fn"),
            correct = 0,
        ),
        Exercise.Predict(
            id = "c07-e2",
            title = "Accès aux champs",
            prompt = "Qu'affiche ce programme ? Écris la sortie exacte.",
            explanation = "On accède aux champs par point. On accède à une struct tuple par index : p.0 et p.1.",
            code = """
                struct Point(i32, i32);

                fn main() {
                    let p = Point(3, 4);
                    println!("{}", p.0 + p.1);
                }
            """.trimIndent(),
            expected = "7",
        ),
        Exercise.FillBlanks(
            id = "c07-e3",
            title = "Méthode en écriture",
            prompt = "Complète le paramètre pour que la méthode puisse modifier la valeur.",
            explanation = "`&mut self` donne un emprunt mutable : la méthode peut modifier les champs de la struct.",
            template = "impl Compteur {\n    fn incrementer(___) {\n        self.valeur += 1;\n    }\n}",
            answers = listOf(listOf("&mut self")),
        ),
        Exercise.WriteCode(
            id = "c07-e4",
            title = "Créer une struct",
            prompt = "Crée une struct `Animal` avec un champ `nom: String`, instancie-la avec \"Rex\" et affiche le nom.",
            explanation = "On déclare la struct, on l'instancie avec la syntaxe `Animal { nom: ... }`, " +
                "puis on accède au champ par point.",
            starter = "struct Animal {\n    nom: String,\n}\n\nfn main() {\n    \n}\n",
            expectedStdout = "Rex",
            hint = "let a = Animal { nom: String::from(\"Rex\") }; puis println!(\"{}\", a.nom);",
            solution = """
                struct Animal {
                    nom: String,
                }

                fn main() {
                    let a = Animal { nom: String::from("Rex") };
                    println!("{}", a.nom);
                }
            """.trimIndent(),
        ),
        Exercise.OrderLines(
            id = "c07-e5",
            title = "Struct et méthode",
            prompt = "Remets les lignes dans l'ordre : déclaration, impl, puis main.",
            explanation = "On déclare le type, puis son bloc impl, puis on l'utilise dans main.",
            lines = listOf(
                "struct Carre { cote: u32 }",
                "impl Carre {",
                "    fn aire(&self) -> u32 { self.cote * self.cote }",
                "}",
                "fn main() {",
                "    let c = Carre { cote: 3 };",
                "    println!(\"{}\", c.aire());",
                "} // fin de main",
            ),
        ),
    ),
)