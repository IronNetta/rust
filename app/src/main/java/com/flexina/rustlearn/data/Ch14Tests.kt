package com.flexina.rustlearn.data

val Ch14Tests = Chapter(
    id = "c14",
    title = "14 · Tests",
    subtitle = "Tests unitaires, asserts, Clippy.",
    pdfSection = "JOUR 4 : MATIN — Tests",
    lessons = listOf(
        Lesson(
            id = "c14-l1",
            title = "Écrire un test unitaire",
            goal = "Tester une fonction directement dans le même fichier.",
            pdfSection = "JOUR 4 : MATIN — Tests unitaires",
            blocks = listOf(
                Block.P(
                    "Un test Rust est simplement une fonction annotée `#[test]`, placée dans un module " +
                        "`#[cfg(test)]` — ce module n'est compilé qu'en mode test."
                ),
                Block.Code(
                    """
                    pub fn somme(a: i32, b: i32) -> i32 {
                        a + b
                    }

                    #[cfg(test)]
                    mod tests {
                        use super::*;

                        #[test]
                        fn teste_somme() {
                            assert_eq!(somme(2, 3), 5);
                        }
                    }
                    """.trimIndent(),
                    caption = "`use super::*;` réimporte tout ce que le module parent expose",
                ),
                Block.Code(
                    """
                    cargo test
                    """.trimIndent(),
                    caption = "compile et lance tous les tests du projet",
                ),
            ),
        ),
        Lesson(
            id = "c14-l2",
            title = "Asserts et paniques attendues",
            goal = "Vérifier des valeurs et vérifier qu'un panique se produit bien.",
            pdfSection = "JOUR 4 : MATIN — Tests",
            blocks = listOf(
                Block.Terms(
                    listOf(
                        "assert!(cond)" to "Échoue si la condition est fausse.",
                        "assert_eq!(a, b)" to "Échoue si a != b, et affiche les deux valeurs comparées.",
                        "assert_ne!(a, b)" to "Échoue si a == b.",
                        "#[should_panic]" to "Le test réussit seulement si le code panique.",
                    )
                ),
                Block.Code(
                    """
                    pub fn moyenne(v: &[i32]) -> i32 {
                        assert!(!v.is_empty(), "vide");
                        v.iter().sum::<i32>() / v.len() as i32
                    }

                    #[cfg(test)]
                    mod tests {
                        use super::*;

                        #[test]
                        fn teste_moyenne() {
                            assert_eq!(moyenne(&[2, 4]), 3);
                        }

                        #[test]
                        #[should_panic(expected = "vide")]
                        fn teste_vide() {
                            moyenne(&[]);
                        }
                    }
                    """.trimIndent()
                ),
                Block.Tip(
                    "Un test documente",
                    "Un `assert_eq!` raconte ce que la fonction doit faire mieux que n'importe quel commentaire. " +
                        "Et si tu changes le comportement par erreur, le test le détecte immédiatement.",
                ),
            ),
        ),
        Lesson(
            id = "c14-l3",
            title = "Clippy et lints du compilateur",
            goal = "Utiliser les outils qui améliorent la qualité du code.",
            pdfSection = "JOUR 4 : MATIN — Lints du compilateur et Clippy",
            blocks = listOf(
                Block.P(
                    "Le compilateur Rust émet déjà des avertissements utiles. **Clippy** va plus loin : " +
                        "plus de 600 lints qui proposent des écritures plus idiomatiques."
                ),
                Block.Code(
                    """
                    cargo clippy              # analyse le projet
                    cargo clippy -- -D warnings   # transforme les avertissements en erreur
                    cargo fmt                 # formate selon les conventions officielles
                    """.trimIndent()
                ),
                Block.Tip(
                    "À mettre dans la CI",
                    "`cargo clippy -- -D warnings` combiné à `cargo fmt --check` est le duo standard pour " +
                        "empêcher du code non conforme d'arriver sur la branche principale.",
                ),
            ),
        ),
    ),
    exercises = listOf(
        Exercise.Choice(
            id = "c14-e1",
            title = "Annoter un test",
            prompt = "Quel attribut marque une fonction comme étant un test ?",
            explanation = "`#[test]`. Le compilateur la compile uniquement en mode test et cargo test la lance.",
            options = listOf("#[test]", "#[cfg(test)]", "#[should_panic]", "#[unit]"),
            correct = 0,
        ),
        Exercise.Choice(
            id = "c14-e2",
            title = "Rôle de #[cfg(test)]",
            prompt = "À quoi sert l'attribut `#[cfg(test)]` sur le module de tests ?",
            explanation = "Le module n'est compilé qu'en mode test. Dans le binaire de production, il disparaît : " +
                "les tests n'alourdissent pas le programme final.",
            options = listOf(
                "Le module n'est compilé qu'en mode test",
                "Le module est toujours compilé",
                "Le module devient public",
                "Le module est supprimé du dépôt",
            ),
            correct = 0,
        ),
        Exercise.FillBlanks(
            id = "c14-e3",
            title = "Comparer deux valeurs",
            prompt = "Complète la macro qui compare deux valeurs et échoue si elles diffèrent.",
            explanation = "`assert_eq!` compare avec `==` et affiche les deux valeurs en cas d'échec, ce qui facilite le diagnostic.",
            template = "#[test]\nfn teste() {\n    ___(somme(2, 3), 5);\n}",
            answers = listOf(listOf("assert_eq!")),
        ),
        Exercise.WriteCode(
            id = "c14-e4",
            title = "Tester une fonction",
            prompt = "Écris une fonction `carre` qui renvoie le carré de son argument, puis affiche le carré de 6.",
            explanation = "En pratique, tu l'entourerais d'un `#[test]` avec assert_eq!(carre(6), 36). " +
                "Ici on affiche le résultat pour le voir dans le playground.",
            starter = "fn carre(x: i32) -> i32 {\n    \n}\n\nfn main() {\n    \n}\n",
            expectedStdout = "36",
            hint = "x * x dans la fonction, puis println!(\"{}\", carre(6));",
            solution = """
                fn carre(x: i32) -> i32 {
                    x * x
                }

                fn main() {
                    println!("{}", carre(6));
                }
            """.trimIndent(),
        ),
        Exercise.OrderLines(
            id = "c14-e5",
            title = "Structure d'un test",
            prompt = "Remets les lignes dans l'ordre pour former un module de test valide.",
            explanation = "Le module porte #[cfg(test)], la fonction porte #[test], puis le corps avec l'assert.",
            lines = listOf(
                "#[cfg(test)]",
                "mod tests {",
                "    #[test]",
                "    fn teste_somme() {",
                "        assert_eq!(somme(2, 3), 5);",
                "    }",
                "}",
            ),
        ),
    ),
)