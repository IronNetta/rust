package com.flexina.rustlearn.data

val Ch15Modules = Chapter(
    id = "c15",
    title = "15 · Modules et crates",
    subtitle = "mod, use, pub, visibilité, Cargo.",
    pdfSection = "JOUR 4 : MATIN — Modules",
    lessons = listOf(
        Lesson(
            id = "c15-l1",
            title = "Organiser son code avec mod",
            goal = "Découper un programme en parties nommées.",
            pdfSection = "JOUR 4 : MATIN — Modules",
            blocks = listOf(
                Block.P(
                    "Un **module** est un espace de nommage. Il permet de regrouper des fonctions, structs et " +
                        "constantes, et de les appeler par un chemin lisible."
                ),
                Block.Code(
                    """
                    mod geometrie {
                        pub fn aire_rectangle(largeur: u32, hauteur: u32) -> u32 {
                            largeur * hauteur
                        }

                        pub mod interne {
                            pub fn aide() -> &'static str {
                                "depuis le module interne"
                            }
                        }
                    }

                    fn main() {
                        println!("{}", geometrie::aire_rectangle(3, 4));
                        println!("{}", geometrie::interne::aide());
                    }
                    """.trimIndent(),
                    caption = "on accède aux éléments par le chemin ::",
                ),
                Block.P(
                    "Hors d'un fichier unique, l'arborescence des modules suit celle des dossiers : " +
                        "`src/geometrie.rs` ou `src/geometrie/mod.rs` correspondent tous deux au module `geometrie`.",
                ),
            ),
        ),
        Lesson(
            id = "c15-l2",
            title = "Visibilité : pub et encapsulation",
            goal = "Contrôler ce qui est accessible depuis l'extérieur.",
            pdfSection = "JOUR 4 : MATIN — Visibilité",
            blocks = listOf(
                Block.P(
                    "Par défaut, **tout est privé**. `pub` rend un élément accessible depuis l'extérieur du module. " +
                        "C'est l'inverse de C : on expose volontairement, au lieu d'exposer tout par défaut."
                ),
                Block.Code(
                    """
                    mod compteur {
                        pub fn visible() -> &'static str {
                            "publique"
                        }

                        fn cachee() -> &'static str {
                            "privee"
                        }

                        pub fn utiliser() -> &'static str {
                            cachee()   // OK : visible depuis le module courant
                        }
                    }

                    fn main() {
                        println!("{}", compteur::visible());
                        println!("{}", compteur::utiliser());
                        // compteur::cachee();  // ERREUR : privée
                    }
                    """.trimIndent()
                ),
                Block.Tip(
                    "Le bon réflexe",
                    "Rend private par défaut, et pub seulement ce qui compose l'API. " +
                        "Tu peux ensuite changer l'implémentation interne sans casser tes utilisateurs.",
                ),
            ),
        ),
        Lesson(
            id = "c15-l3",
            title = "use, super et self",
            goal = "Importer et référencer des chemins sans les répéter.",
            pdfSection = "JOUR 4 : MATIN — use, super, self",
            blocks = listOf(
                Block.Code(
                    """
                    use std::collections::HashMap;
                    use std::fmt::{self, Display};

                    mod a {
                        pub mod b {
                            pub fn texte() -> &'static str {
                                "depuis a::b"
                            }
                        }
                    }

                    fn main() {
                        let mut m: HashMap<String, i32> = HashMap::new();
                        m.insert(String::from("cle"), 1);
                        println!("{:?}", m.get("cle"));
                        println!("{}", a::b::texte());
                    }
                    """.trimIndent()
                ),
                Block.Terms(
                    listOf(
                        "use" to "Importe un chemin et le rend disponible sous un nom court.",
                        "super" to "Remonte d'un niveau dans l'arborescence des modules.",
                        "self" to "Le module courant.",
                        "pub use" to "Réexporte un élément : l'API peut rester plate même si l'interne est imbriqué.",
                    )
                ),
            ),
        ),
    ),
    exercises = listOf(
        Exercise.Choice(
            id = "c15-e1",
            title = "Rendre public",
            prompt = "Quel mot-clé rend un élément accessible depuis l'extérieur de son module ?",
            explanation = "`pub`. Par défaut tout est privé en Rust : c'est l'inverse de C, où tout était public par défaut.",
            options = listOf("pub", "public", "open", "export"),
            correct = 0,
        ),
        Exercise.Predict(
            id = "c15-e2",
            title = "Chemin de module",
            prompt = "Qu'affiche ce programme ? Écris la sortie exacte.",
            explanation = "On appelle la fonction du module geo avec le chemin geo::aire(3, 4), soit 3 × 4 = 12.",
            code = """
                mod geo {
                    pub fn aire(l: u32, h: u32) -> u32 {
                        l * h
                    }
                }

                fn main() {
                    println!("{}", geo::aire(3, 4));
                }
            """.trimIndent(),
            expected = "12",
        ),
        Exercise.FillBlanks(
            id = "c15-e3",
            title = "Réimporter le parent",
            prompt = "Complète l'instruction qui réimporte tout le module parent dans le module de tests.",
            explanation = "`use super::*;` importe tout ce que le module parent expose, ce qui est la convention pour les tests.",
            template = "#[cfg(test)]\nmod tests {\n    ___;\n}",
            answers = listOf(listOf("use super::*")),
        ),
        Exercise.WriteCode(
            id = "c15-e4",
            title = "Créer un module",
            prompt = "Crée un module `maths` contenant une fonction `aire(l: u32, h: u32) -> u32` qui renvoie l × h, puis affiche aire(3, 4).",
            explanation = "Le module regroupe la fonction, qu'on appelle ensuite par le chemin maths::aire(3, 4).",
            starter = "mod maths {\n    \n}\n\nfn main() {\n    \n}\n",
            expectedStdout = "12",
            hint = "Dans le module : pub fn aire(l: u32, h: u32) -> u32 { l * h } puis println!(\"{}\", maths::aire(3, 4));",
            solution = """
                mod maths {
                    pub fn aire(l: u32, h: u32) -> u32 {
                        l * h
                    }
                }

                fn main() {
                    println!("{}", maths::aire(3, 4));
                }
            """.trimIndent(),
        ),
        Exercise.OrderLines(
            id = "c15-e5",
            title = "Déclarer un module",
            prompt = "Remets les lignes dans l'ordre pour déclarer un module valide.",
            explanation = "Le mot-clé mod, le nom, les accolades, puis la fonction publique à l'intérieur.",
            lines = listOf(
                "mod outils {",
                "    pub fn aide() -> &'static str {",
                "        \"bonjour\"",
                "    }",
                "}",
            ),
        ),
    ),
)