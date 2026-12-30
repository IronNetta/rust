package com.flexina.rustlearn.data

val Ch17Concurrency = Chapter(
    id = "c17",
    title = "17 · Concurrence",
    subtitle = "Threads, channels, Mutex, Arc, Send et Sync.",
    pdfSection = null,
    lessons = listOf(
        Lesson(
            id = "c17-l1",
            title = "Lancer des threads",
            goal = "Exécuter du code en parallèle et récupérer les résultats.",
            pdfSection = null,
            blocks = listOf(
                Block.P(
                    "Rust garantit l'absence de **data race** à la compilation : deux threads ne peuvent pas " +
                        "accéder à la même mémoire de façon non sûre. C'est la caractéristique distinctive du langage."
                ),
                Block.Code(
                    """
                    use std::thread;

                    fn main() {
                        let handles: Vec<_> = (1..=4)
                            .map(|i| thread::spawn(move || i * i))
                            .collect();

                        for h in handles {
                            println!("{}", h.join().unwrap());
                        }
                    }
                    """.trimIndent(),
                    caption = "sortie : 1 4 9 16 (ordre non garanti)",
                ),
                Block.P(
                    "`move` déplace les variables capturées dans le thread. Sans `move`, le thread emprunterait " +
                        "des valeurs dont la durée de vie ne serait pas garantie.",
                ),
                Block.Tip(
                    "join() attend le résultat",
                    "`h.join()` bloque jusqu'à la fin du thread et renvoie ce qu'il a produit, ou la panique " +
                        "s'il a échoué. C'est ainsi qu'on récupère proprement le résultat d'un thread.",
                ),
            ),
        ),
        Lesson(
            id = "c17-l2",
            title = "Channels : communiquer au lieu de partager",
            goal = "Transférer des données entre threads sans verrou.",
            pdfSection = null,
            blocks = listOf(
                Block.P(
                    "Le message dit « ne commute pas, communique ». Un **channel** envoie des valeurs d'un thread " +
                        "à un autre : la propriété est déplacée, donc pas de partage possible."
                ),
                Block.Code(
                    """
                    use std::sync::mpsc;
                    use std::thread;

                    fn main() {
                        let (tx, rx) = mpsc::channel();

                        thread::spawn(move || {
                            tx.send(42).unwrap();
                        });

                        println!("{}", rx.recv().unwrap());
                    }
                    """.trimIndent(),
                    caption = "sortie : 42",
                ),
                Block.Code(
                    """
                    // Envoyer plusieurs valeurs, puis itérer tant que le canal est ouvert
                    for valeur in rx {
                        println!("{valeur}");
                    }
                    """.trimIndent(),
                    caption = "l'itération s'arrête quand tous les émetteurs sont abandonnés",
                ),
            ),
        ),
        Lesson(
            id = "c17-l3",
            title = "Mutex, Arc et les traits Send / Sync",
            goal = "Partager un état mutabile de façon sûre entre threads.",
            pdfSection = null,
            blocks = listOf(
                Block.Code(
                    """
                    use std::sync::{Arc, Mutex};
                    use std::thread;

                    fn main() {
                        let compteur = Arc::new(Mutex::new(0));
                        let mut handles = vec![];

                        for _ in 0..4 {
                            let c = Arc::clone(&compteur);
                            handles.push(thread::spawn(move || {
                                *c.lock().unwrap() += 1;
                            }));
                        }

                        for h in handles {
                            h.join().unwrap();
                        }

                        println!("{}", *compteur.lock().unwrap());
                    }
                    """.trimIndent(),
                    caption = "sortie : 4",
                ),
                Block.Terms(
                    listOf(
                        "Send" to "Le type peut être transféré d'un thread à un autre.",
                        "Sync" to "Le type peut être référencé depuis plusieurs threads à la fois (&T est Sync si T est Sync).",
                        "Arc<Mutex<T>>" to "Le duo standard pour un état partagé et mutable entre threads.",
                    )
                ),
                Block.Warn(
                    "lock() peut échouer",
                    "`lock()` renvoie un Result : si un thread a paniqué en gardant le verrou, le verrou est " +
                        "« empoisonné » (poisoned) et lock échoue. Ignorer cette possibilité est une erreur classique.",
                ),
            ),
        ),
    ),
    exercises = listOf(
        Exercise.Choice(
            id = "c17-e1",
            title = "Trait Send",
            prompt = "Quel trait indique qu'un type peut être transféré d'un thread à un autre ?",
            explanation = "`Send`. Et `Sync` signifie que le type peut être référencé depuis plusieurs threads à la fois. " +
                "Ces deux traits sont ce qui rend Rust sûr face aux data races.",
            options = listOf("Send", "Sync", "Copy", "Clone"),
            correct = 0,
        ),
        Exercise.Predict(
            id = "c17-e2",
            title = "Résultat d'un thread",
            prompt = "Qu'affiche ce programme ? Écris la sortie exacte.",
            explanation = "Le thread renvoie 4 × 4 = 16, et join() récupère cette valeur.",
            code = """
                use std::thread;

                fn main() {
                    let h = thread::spawn(|| 4 * 4);
                    println!("{}", h.join().unwrap());
                }
            """.trimIndent(),
            expected = "16",
        ),
        Exercise.FillBlanks(
            id = "c17-e3",
            title = "Verrouiller",
            prompt = "Complète la méthode qui prend le verrou du Mutex pour accéder à la valeur.",
            explanation = "`lock()` prend le verrou et renvoie un Result ; on déréférence avec * pour lire ou écrire la valeur.",
            template = "*c.___().unwrap() += 1;",
            answers = listOf(listOf("lock")),
        ),
        Exercise.WriteCode(
            id = "c17-e4",
            title = "Thread et résultat",
            prompt = "Lance un thread qui renvoie 21, puis affiche le résultat récupéré avec join.",
            explanation = "`thread::spawn` retourne un JoinHandle ; `join().unwrap()` donne la valeur produite par le thread.",
            starter = "use std::thread;\n\nfn main() {\n    \n}\n",
            expectedStdout = "21",
            hint = "let h = thread::spawn(|| 21); println!(\"{}\", h.join().unwrap());",
            solution = """
                use std::thread;

                fn main() {
                    let h = thread::spawn(|| 21);
                    println!("{}", h.join().unwrap());
                }
            """.trimIndent(),
        ),
        Exercise.OrderLines(
            id = "c17-e5",
            title = "Créer un channel",
            prompt = "Remets les lignes dans l'ordre pour établir la communication entre threads.",
            explanation = "On importe `mpsc`, on crée le channel (tx, rx), un thread envoie par tx, puis on reçoit par rx.",
            lines = listOf(
                "use std::{sync::mpsc, thread};",
                "let (tx, rx) = mpsc::channel();",
                "thread::spawn(move || tx.send(42).unwrap());",
                "println!(\"{}\", rx.recv().unwrap());",
            ),
        ),
    ),
)