package com.flexina.rustlearn.data

val Ch16SmartPointers = Chapter(
    id = "c16",
    title = "16 · Pointeurs malins",
    subtitle = "Box, Rc, Cell, RefCell, objets de trait possédés.",
    pdfSection = "JOUR 3 : MATIN — Pointeurs malins",
    lessons = listOf(
        Lesson(
            id = "c16-l1",
            title = "Box : allouer sur le tas",
            goal = "Stocker une valeur de taille inconnue à la compilation.",
            pdfSection = "JOUR 3 : MATIN — Box",
            blocks = listOf(
                Block.P(
                    "Une **struct récursive** — qui se contient elle-même — aurait une taille infinie. " +
                        "`Box<T>` place la valeur sur le tas et ne laisse sur la pile qu'un pointeur de taille fixe."
                ),
                Block.Code(
                    """
                    #[derive(Debug)]
                    enum Liste {
                        Vide,
                        Noeud(i32, Box<Liste>),
                    }

                    fn main() {
                        let b = Box::new(5);
                        println!("{b}");

                        let l = Liste::Noeud(1, Box::new(Liste::Noeud(2, Box::new(Liste::Vide))));
                        println!("{:?}", l);
                    }
                    """.trimIndent(),
                    caption = "Box rend la récursion possible : chaque maillon a une taille fixe",
                ),
                Block.Tip(
                    "Déréférencement transparent",
                    "`*b` donne la valeur pointée, mais la plupart du temps Rust le fait tout seul : " +
                        "on peut passer `&b` là où une `&i32` est attendue.",
                ),
            ),
        ),
        Lesson(
            id = "c16-l2",
            title = "Rc et Arc : propriété partagée",
            goal = "Partager une valeur entre plusieurs propriétaires.",
            pdfSection = "JOUR 3 : MATIN — Rc",
            blocks = listOf(
                Block.P(
                    "La règle « un seul propriétaire » empêche parfois le partage. `Rc<T>` (single-thread) " +
                        "et `Arc<T>` (multi-thread) comptabilisent le nombre de propriétaires."
                ),
                Block.Code(
                    """
                    use std::rc::Rc;

                    let a = Rc::new(5);
                    let b = Rc::clone(&a);      // clone du pointeur, pas de la valeur
                    let c = Rc::clone(&a);

                    println!("propriétaires : {}", Rc::strong_count(&a));
                    println!("valeurs : {} {} {}", a, b, c);
                    """.trimIndent(),
                    caption = "sortie : propriétaires : 3",
                ),
                Block.Terms(
                    listOf(
                        "Rc<T>" to "Comptage de références pour un seul thread. Pas sûre entre threads.",
                        "Arc<T>" to "Atomic Reference Counting : la même chose, sûre entre threads.",
                        "Weak<T>" to "Référence qui ne compte pas, pour éviter les cycles de référence.",
                    )
                ),
                Block.Warn(
                    "Rc::clone n'est pas gratuit",
                    "`Rc::clone` incrémente un compteur, ce qui n'est pas nul. Et un cycle `Rc` (A pointe vers B " +
                        "et B pointe vers A) fuit la mémoire : il faut `Weak` pour le casser.",
                ),
            ),
        ),
        Lesson(
            id = "c16-l3",
            title = "Cell et RefCell : mutabilité intérieure",
            goal = "Modifier une valeur même à travers une référence immuable.",
            pdfSection = "JOUR 3 : APRÈS-MIDI — Mutabilité intérieure",
            blocks = listOf(
                Block.P(
                    "Les règles d'emprunt vérifient le partage **à la compilation**. La mutabilité intérieure " +
                        "déplace la vérification **à l'exécution** : on peut modifier via une `&T`."
                ),
                Block.Code(
                    """
                    use std::cell::RefCell;

                    let valeurs = RefCell::new(vec![1, 2, 3]);

                    valeurs.borrow_mut().push(4);
                    println!("{:?}", valeurs.borrow());

                    // Deux emprunts mutables simultanés paniquent à l'exécution :
                    // let a = valeurs.borrow_mut();
                    // let b = valeurs.borrow_mut();   // panic ici
                    """.trimIndent(),
                    caption = "sortie : [1, 2, 3, 4]",
                ),
                Block.Terms(
                    listOf(
                        "Cell<T>" to "Pour les types Copy. get() et set() par valeur, sans emprunt.",
                        "RefCell<T>" to "Pour tout type. borrow() et borrow_mut() vérifient à l'exécution.",
                        "UnsafeCell<T>" to "La brique sous-jacente ; c'est elle qui autorise l'aliasing mutable.",
                    )
                ),
                Block.Warn(
                    "Panic possible",
                    "Deux `borrow_mut()` simultanés paniquent au lieu de ne pas compiler. " +
                        "C'est le prix de la mutabilité intérieure : la garantie passe du compilateur à l'exécution.",
                ),
            ),
        ),
    ),
    exercises = listOf(
        Exercise.Choice(
            id = "c16-e1",
            title = "Pourquoi Box",
            prompt = "Quand a-t-on besoin d'un Box<T> ?",
            explanation = "Pour une valeur de taille inconnue à la compilation (récursion) ou pour déplacer " +
                "une grosse valeur sur le tas sans la copier.",
            options = listOf(
                "Une struct récursive, ou une valeur trop grosse pour la pile",
                "Toujours, pour la vitesse",
                "Pour partager entre threads",
                "Pour rendre une variable mutable",
            ),
            correct = 0,
        ),
        Exercise.Predict(
            id = "c16-e2",
            title = "Comptage de références",
            prompt = "Qu'affiche ce programme ? Écris la sortie exacte.",
            explanation = "Rc::clone incrémente le compteur de propriétaires : a, b et c partagent la même valeur, " +
                "donc strong_count vaut 3.",
            code = """
                use std::rc::Rc;

                fn main() {
                    let a = Rc::new(5);
                    let b = Rc::clone(&a);
                    let _c = Rc::clone(&a);
                    println!("{}", Rc::strong_count(&a));
                }
            """.trimIndent(),
            expected = "3",
        ),
        Exercise.FillBlanks(
            id = "c16-e3",
            title = "Emprunter mutablement",
            prompt = "Complète la méthode qui emprunte la valeur de façon mutable.",
            explanation = "`borrow_mut()` prend un emprunt mutable vérifié à l'exécution ; `borrow()` est en lecture seule.",
            template = "valeurs.___().push(4);",
            answers = listOf(listOf("borrow_mut")),
        ),
        Exercise.WriteCode(
            id = "c16-e4",
            title = "Allouer sur le tas",
            prompt = "Crée un Box contenant la valeur 7 et affiche-le.",
            explanation = "`Box::new(7)` alloue sur le tas. L'affichage se fait par déréférencement automatique.",
            starter = "fn main() {\n    \n}\n",
            expectedStdout = "7",
            hint = "let b = Box::new(7); puis println!(\"{b}\");",
            solution = """
                fn main() {
                    let b = Box::new(7);
                    println!("{b}");
                }
            """.trimIndent(),
        ),
        Exercise.OrderLines(
            id = "c16-e5",
            title = "Partager avec Rc",
            prompt = "Remets les lignes dans l'ordre pour partager une valeur avec Rc.",
            explanation = "On importe Rc, on crée la valeur, puis on clone le pointeur (pas la valeur).",
            lines = listOf(
                "use std::rc::Rc;",
                "let a = Rc::new(5);",
                "let b = Rc::clone(&a);",
            ),
        ),
    ),
)