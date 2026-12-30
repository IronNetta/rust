package com.flexina.rustlearn.data

val Ch10GenericsTraits = Chapter(
    id = "c10",
    title = "10 · Génériques et traits",
    subtitle = "Génériques, traits, impl Trait, dyn Trait.",
    pdfSection = "JOUR 2 : MATIN — Méthodes et traits · Génériques",
    lessons = listOf(
        Lesson(
            id = "c10-l1",
            title = "Fonctions génériques",
            goal = "Écrire du code qui marche pour plusieurs types, sans duplication.",
            pdfSection = "JOUR 2 : MATIN — Génériques",
            blocks = listOf(
                Block.P(
                    "Un **générique** est un type paramétré. Au lieu d'écrire une fonction par type, " +
                        "on écrit une fois pour toutes, et le compilateur génère le code adapté à chaque usage."
                ),
                Block.Code(
                    """
                    fn plus_grand<T: PartialOrd>(a: T, b: T) -> T {
                        if a > b { a } else { b }
                    }

                    fn main() {
                        println!("{}", plus_grand(3, 7));
                        println!("{}", plus_grand('a', 'z'));
                    }
                    """.trimIndent(),
                    caption = "<T> déclare le paramètre ; : PartialOrd est la contrainte de trait",
                ),
                Block.P(
                    "Sans contrainte, un type générique ne peut rien d'autre que stocker et comparer son " +
                        "identité. `PartialOrd` autorise l'opérateur `>`.",
                ),
                Block.Tip(
                    "Monomorphisation",
                    "Rust ne paie pas d'abstraction : chaque type utilisé génère sa propre version compilée de " +
                        "la fonction. Zéro coût d'exécution par rapport à du code écrit à la main.",
                ),
            ),
        ),
        Lesson(
            id = "c10-l2",
            title = "Traits : partager du comportement",
            goal = "Définir un comportement commun et l'implémenter pour plusieurs types.",
            pdfSection = "JOUR 2 : MATIN — Méthodes et traits",
            blocks = listOf(
                Block.P(
                    "Un **trait** déclare un ensemble de méthodes que les types peuvent implémenter. " +
                        "C'est l'équivalent Rust des interfaces, mais bien plus puissant."
                ),
                Block.Code(
                    """
                    trait Saluer {
                        fn saluer(&self) -> String;
                    }

                    struct Chien;
                    struct Chat;

                    impl Saluer for Chien {
                        fn saluer(&self) -> String { String::from("Wouf") }
                    }

                    impl Saluer for Chat {
                        fn saluer(&self) -> String { String::from("Miaou") }
                    }

                    fn faire_saluer<T: Saluer>(animal: &T) {
                        println!("{}", animal.saluer());
                    }

                    fn main() {
                        faire_saluer(&Chien);
                        faire_saluer(&Chat);
                    }
                    """.trimIndent()
                ),
                Block.Terms(
                    listOf(
                        "derive" to "Implémente automatiquement des traits simples : Debug, Clone, Copy, Default, PartialEq.",
                        "supertraits" to "Un trait peut exiger qu'un autre soit déjà implémenté (: Iterator).",
                        "types associés" to "Un trait peut déclarer un type que l'implémentation doit choisir.",
                    )
                ),
            ),
        ),
        Lesson(
            id = "c10-l3",
            title = "impl Trait et dyn Trait",
            goal = "Choisir entre polymorphisme statique et dispatch dynamique.",
            pdfSection = "JOUR 2 : MATIN — Génériques",
            blocks = listOf(
                Block.P(
                    "`impl Trait` accepte (en paramètre) ou cache (en retour) un type concret tout en gardant le " +
                        "polymorphisme statique : rapide, mais un seul type concret par appel."
                ),
                Block.Code(
                    """
                    fn compter(iterateur: impl Iterator<Item = i32>) -> usize {
                        iterateur.count()
                    }

                    fn main() {
                        let v = vec![1, 2, 3];
                        println!("{}", compter(v.into_iter()));
                    }
                    """.trimIndent(),
                    caption = "sortie : 3",
                ),
                Block.P(
                    "`dyn Trait` (dispatch dynamique) permet de mélanger plusieurs implémentations dans " +
                        "la même collection, via un pointeur virtuel. Coût : une indirection par appel."
                ),
                Block.Code(
                    """
                    fn fabriquer() -> Vec<Box<dyn Saluer>> {
                        vec![Box::new(Chien), Box::new(Chat)]
                    }
                    """.trimIndent()
                ),
                Block.Tip(
                    "Le réflexe",
                    "Prends `impl Trait` par défaut : plus rapide et plus flexible. Passe à `dyn Trait` seulement " +
                        "quand tu as besoin d'une collection hétérogène ou de stocker des types inconnus à la compilation.",
                ),
            ),
        ),
    ),
    exercises = listOf(
        Exercise.Choice(
            id = "c10-e1",
            title = "Rôle des génériques",
            prompt = "À quoi sert `<T>` dans `fn identite<T>(v: T) -> T` ?",
            explanation = "T est un paramètre de type : la fonction marche pour n'importe quel type, " +
                "et le compilateur génère le code adapté à chaque usage.",
            options = listOf(
                "Déclarer un paramètre de type",
                "Déclarer une constante",
                "Rendre la fonction asynchrone",
                "Limiter la fonction à un seul type",
            ),
            correct = 0,
        ),
        Exercise.Predict(
            id = "c10-e2",
            title = "Fonction générique",
            prompt = "Qu'affiche ce programme ? Écris la sortie exacte.",
            explanation = "La fonction générique renvoie sa valeur telle quelle. Le compilateur instancie T = i32.",
            code = """
                fn identite<T>(v: T) -> T {
                    v
                }

                fn main() {
                    println!("{}", identite(42));
                }
            """.trimIndent(),
            expected = "42",
        ),
        Exercise.FillBlanks(
            id = "c10-e3",
            title = "Contrainte de trait",
            prompt = "Complète la contrainte pour autoriser la comparaison avec >.",
            explanation = "Sans contrainte, un type générique ne peut pas être comparé. `PartialOrd` apporte l'opérateur `>`.",
            template = "fn plus_grand<T: ___>(a: T, b: T) -> T {\n    if a > b { a } else { b }\n}",
            answers = listOf(listOf("PartialOrd", "Ord", "std::cmp::PartialOrd", "std::cmp::Ord")),
        ),
        Exercise.WriteCode(
            id = "c10-e4",
            title = "Implémenter un trait",
            prompt = "Définis un trait `Dire` avec la méthode `dire(&self) -> String`, implémente-le pour une struct `Dog`, et affiche \"Woof\".",
            explanation = "On déclare le trait, on l'implémente pour le type avec `impl Trait for Type`, puis on appelle la méthode.",
            starter = "trait Dire {\n    fn dire(&self) -> String;\n}\n\nstruct Dog;\n\nfn main() {\n    \n}\n",
            expectedStdout = "Woof",
            hint = "impl Dire for Dog { fn dire(&self) -> String { String::from(\"Woof\") } } puis println!(\"{}\", Dog.dire());",
            solution = """
                trait Dire {
                    fn dire(&self) -> String;
                }

                struct Dog;

                impl Dire for Dog {
                    fn dire(&self) -> String {
                        String::from("Woof")
                    }
                }

                fn main() {
                    println!("{}", Dog.dire());
                }
            """.trimIndent(),
        ),
        Exercise.OrderLines(
            id = "c10-e5",
            title = "Déclarer un trait",
            prompt = "Remets les lignes dans l'ordre pour déclarer un trait valide.",
            explanation = "Le mot-clé trait, le nom, les signatures des méthodes entre accolades, avec point-virgule.",
            lines = listOf(
                "trait Saluer {",
                "    fn saluer(&self) -> String;",
                "}",
            ),
        ),
    ),
)