package com.flexina.rustlearn.data

val Ch19Unsafe = Chapter(
    id = "c19",
    title = "19 · unsafe Rust",
    subtitle = "Pointeurs bruts, invariants, FFI.",
    pdfSection = "JOUR 4 : APRÈS-MIDI — Rust unsafe",
    lessons = listOf(
        Lesson(
            id = "c19-l1",
            title = "Ce que unsafe autorise",
            goal = "Savoir exactement ce que le mot-clé désactive.",
            pdfSection = "JOUR 4 : APRÈS-MIDI — Unsafe",
            blocks = listOf(
                Block.P(
                    "`unsafe` ne désactive **pas** le système de types. Il autorise quatre opérations seulement, " +
                        "que le compilateur refuse ailleurs : déréférencer un pointeur brut, appeler une fonction " +
                        "`unsafe fn`, accéder à un champ `static mut`, et implémenter `unsafe trait`."
                ),
                Block.Code(
                    """
                    fn main() {
                        let v = 5;
                        let p: *const i32 = &v;

                        // println!("{}", *p);   // ERREUR hors bloc unsafe

                        unsafe {
                            println!("{}", *p);   // autorisé ici
                        }
                    }
                    """.trimIndent(),
                    caption = "sortie : 5",
                ),
                Block.Tip(
                    "unsafe est une promesse",
                    "Écrire `unsafe` ne garantit rien : c'est **toi** qui promets au compilateur que les invariants " +
                        "sont respectés. Si tu mens, le programme a un comportement indéfini — comme en C.",
                ),
            ),
        ),
        Lesson(
            id = "c19-l2",
            title = "Les invariants à respecter",
            goal = "Connaître la checklist avant d'écrire du unsafe.",
            pdfSection = "JOUR 4 : APRÈS-MIDI — Les règles de votre type",
            blocks = listOf(
                Block.P("Avant de déréférencer un pointeur brut, vérifie que :"),
                Block.Numbered(
                    listOf(
                        "Il est **non nul**.",
                        "Il est **aligné** correctement pour son type.",
                        "Il pointe vers une mémoire **initialisée**.",
                        "Il est **dans les limites** de l'allocation (pas dépassement).",
                        "L'aliasing respecte les règles : soit une seule référence mutable, soit plusieurs lectures.",
                    )
                ),
                Block.Warn(
                    "L'UB peut attendre",
                    "Un invariant violé aujourd'hui peut ne provoquer un plantage que bien plus tard, ailleurs dans " +
                        "le programme. C'est pour cela que le unsafe se raisonne **à la construction**, pas au débogage.",
                ),
                Block.Tip(
                    "Encapsuler le unsafe",
                    "La bonne pratique : confine le `unsafe` dans une petite fonction, et expose au reste du code " +
                        "une API sûre qui vérifie les préconditions. Le unsafe reste local et auditable.",
                ),
            ),
        ),
        Lesson(
            id = "c19-l3",
            title = "FFI : la frontière avec C",
            goal = "Exporter du Rust vers du code C.",
            pdfSection = "JOUR 4 : APRÈS-MIDI — FFI",
            blocks = listOf(
                Block.P(
                    "Pour qu'un appel C retrouve ta fonction Rust, il faut lui donner un nom stable " +
                        "(`#[no_mangle]`) et une convention d'appel C (`extern \"C\"`)."
                ),
                Block.Code(
                    """
                    #[no_mangle]
                    pub extern "C" fn ajouter(a: i32, b: i32) -> i32 {
                        a + b
                    }
                    """.trimIndent(),
                    caption = "le symbole `ajouter` devient appelable depuis du C",
                ),
                Block.Warn(
                    "Ne pas laisser panicker à travers la frontière",
                    "Un panic qui traverse du code C est du comportement indéfini. Il faut attraper les erreurs " +
                        "à la frontière FFI, par exemple avec `catch_unwind`, et renvoyer un code d'erreur.",
                ),
                Block.Tip(
                    "Une crate existe déjà",
                    "Pour lier du C existant, `bindgen` génère les bindings Rust automatiquement à partir des " +
                        "en-têtes. Écrire les bindings à la main est réservé aux cas particuliers.",
                ),
            ),
        ),
    ),
    exercises = listOf(
        Exercise.Choice(
            id = "c19-e1",
            title = "Portée de unsafe",
            prompt = "Que désactive exactement le mot-clé unsafe ?",
            explanation = "Il autorise quatre opérations : déréférence de pointeur brut, appel de unsafe fn, " +
                "accès à static mut, et implémentation de unsafe trait. Le système de types reste actif.",
            options = listOf(
                "Quatre opérations précises : pointeurs bruts, unsafe fn, static mut, unsafe trait",
                "Toutes les vérifications de types",
                "Le borrow checker uniquement",
                "Les tests unitaires",
            ),
            correct = 0,
        ),
        Exercise.Predict(
            id = "c19-e2",
            title = "Déréférence d'un pointeur",
            prompt = "Qu'affiche ce programme ? Écris la sortie exacte.",
            explanation = "Le pointeur brut pointe vers v qui vaut 5. Dans le bloc unsafe, la déréférence donne 5.",
            code = """
                fn main() {
                    let v = 5;
                    let p: *const i32 = &v;
                    unsafe {
                        println!("{}", *p);
                    }
                }
            """.trimIndent(),
            expected = "5",
        ),
        Exercise.FillBlanks(
            id = "c19-e3",
            title = "Encadrer le unsafe",
            prompt = "Complète le mot-clé qui autorise la déréférence du pointeur brut.",
            explanation = "La déréference d'un pointeur brut n'est permise que dans un bloc unsafe.",
            template = "___ {\n    println!(\"{}\", *p);\n}",
            answers = listOf(listOf("unsafe")),
        ),
        Exercise.WriteCode(
            id = "c19-e4",
            title = "Pointeur brut",
            prompt = "Crée un pointeur brut vers une variable valant 9, puis affiche la valeur déréférencée dans un bloc unsafe.",
            explanation = "On crée la variable, on en prend l'adresse en pointeur brut, puis on déréférence dans unsafe.",
            starter = "fn main() {\n    \n}\n",
            expectedStdout = "9",
            hint = "let v = 9; let p: *const i32 = &v; unsafe { println!(\"{}\", *p); }",
            solution = """
                fn main() {
                    let v = 9;
                    let p: *const i32 = &v;
                    unsafe {
                        println!("{}", *p);
                    }
                }
            """.trimIndent(),
        ),
        Exercise.OrderLines(
            id = "c19-e5",
            title = "Exporter vers C",
            prompt = "Remets les lignes dans l'ordre pour exporter une fonction vers le C.",
            explanation = "Les deux attributs précèdent la signature : #[no_mangle] pour le nom, extern \"C\" pour l'ABI.",
            lines = listOf(
                "#[no_mangle]",
                "pub extern \"C\" fn ajouter(a: i32, b: i32) -> i32 {",
                "    a + b",
                "}",
            ),
        ),
    ),
)