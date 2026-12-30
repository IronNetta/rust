package com.flexina.rustlearn.data

val Project01Cli = Chapter(
    id = "p1",
    title = "Projet 1 · Outil en ligne de commande",
    subtitle = "Un gestionnaire de tâches dans ton terminal, avec clap et serde.",
    pdfSection = null,
    lessons = listOf(
        Lesson(
            id = "p1-l1",
            title = "Créer le projet",
            goal = "Partir d'un projet cargo vide qui compile et s'exécute.",
            pdfSection = null,
            blocks = listOf(
                Block.P("Tu vas construire `taches`, un petit gestionnaire de tâches qui s'utilise dans le terminal. À la fin, tu taperas `taches ajouter \"Acheter du pain\"` depuis n'importe quel dossier."),
                Block.Tip(
                    "Comment suivre un projet",
                    "Tout se passe **sur ton ordinateur** : l'app sert de guide. Le bouton partager d'un fichier te permet de l'envoyer sur ton PC (mail, messagerie, Drive…), mais taper le code soi-même reste la meilleure façon d'apprendre.",
                ),
                Block.P("Il te faut Rust (`rustup`, vu au chapitre 01) et un éditeur, par exemple VS Code avec l'extension **rust-analyzer**. Ouvre un terminal et crée le projet :"),
                Block.Shell(
                    command = """
                        cargo new taches
                        cd taches
                        """.trimIndent(),
                ),
                Block.P("cargo a déjà écrit un petit programme. Vérifie que tout compile :"),
                Block.Shell(
                    command = """
                        cargo run
                        """.trimIndent(),
                    output = """
                        Hello, world!
                        """.trimIndent(),
                ),
            ),
        ),
        Lesson(
            id = "p1-l2",
            title = "Modéliser une tâche",
            goal = "Représenter une tâche par un type, dans son propre module.",
            pdfSection = null,
            blocks = listOf(
                Block.P("Avant de penser aux commandes, on décrit la donnée. Une tâche a un numéro, un titre et un état. Crée ce nouveau fichier :"),
                Block.FileEdit(
                    path = "src/tache.rs",
                    text = """
                        use std::fmt;

                        #[derive(Debug, Clone, PartialEq)]
                        pub struct Tache {
                            pub id: u32,
                            pub titre: String,
                            pub faite: bool,
                        }

                        impl fmt::Display for Tache {
                            fn fmt(&self, f: &mut fmt::Formatter) -> fmt::Result {
                                let coche = if self.faite { "x" } else { " " };
                                write!(f, "[{coche}] {} - {}", self.id, self.titre)
                            }
                        }
                        """.trimIndent(),
                    action = FileAction.Write,
                ),
                Block.P("Implémenter `Display` dit à Rust comment afficher la tâche avec `{}`. Le format n'existe ainsi qu'à **un seul** endroit."),
                Block.P("Remplace maintenant tout le contenu de `main.rs` :"),
                Block.FileEdit(
                    path = "src/main.rs",
                    text = """
                        mod tache;

                        use tache::Tache;

                        fn main() {
                            let tache = Tache {
                                id: 1,
                                titre: String::from("Acheter du pain"),
                                faite: false,
                            };
                            println!("{tache}");
                        }
                        """.trimIndent(),
                    action = FileAction.Write,
                ),
                Block.Shell(
                    command = """
                        cargo run
                        """.trimIndent(),
                    output = """
                        [ ] 1 - Acheter du pain
                        """.trimIndent(),
                ),
                Block.Tip(
                    "À toi de jouer",
                    "Passe `faite` à `true` et relance : la case doit se cocher.",
                ),
            ),
        ),
        Lesson(
            id = "p1-l3",
            title = "Lire les commandes",
            goal = "Transformer ce que tape l'utilisateur en valeurs Rust.",
            pdfSection = null,
            blocks = listOf(
                Block.P("Ajoute `clap`, la bibliothèque de référence pour lire les arguments d'un programme. La feature `derive` permet de décrire les commandes avec de simples structs et enums."),
                Block.Shell(
                    command = """
                        cargo add clap@4 --features derive
                        """.trimIndent(),
                ),
                Block.P("La prochaine compilation sera plus longue : cargo télécharge et construit clap."),
                Block.P("Avec clap, chaque **variant** de l'enum devient une sous-commande, et ses champs deviennent des arguments. Les commentaires `///` servent de texte d'aide."),
                Block.FileEdit(
                    path = "src/main.rs",
                    text = """
                        mod tache;

                        use clap::{Parser, Subcommand};
                        use tache::Tache;

                        /// Gestionnaire de tâches en ligne de commande
                        #[derive(Parser)]
                        struct Cli {
                            #[command(subcommand)]
                            commande: Commande,
                        }

                        #[derive(Subcommand)]
                        enum Commande {
                            /// Ajoute une tâche
                            Ajouter { titre: String },
                            /// Affiche toutes les tâches
                            Lister,
                        }

                        fn main() {
                            let cli = Cli::parse();
                            match cli.commande {
                                Commande::Ajouter { titre } => {
                                    let tache = Tache { id: 1, titre, faite: false };
                                    println!("Ajoutée : {tache}");
                                }
                                Commande::Lister => println!("Rien à afficher pour l'instant"),
                            }
                        }
                        """.trimIndent(),
                    action = FileAction.Write,
                ),
                Block.P("Avec `cargo run`, les arguments destinés à **ton** programme se placent après `--` :"),
                Block.Shell(
                    command = """
                        cargo run -- ajouter "Acheter du pain"
                        """.trimIndent(),
                    output = """
                        Ajoutée : [ ] 1 - Acheter du pain
                        """.trimIndent(),
                ),
                Block.P("L'aide est générée toute seule :"),
                Block.Shell(
                    command = """
                        cargo run -- --help
                        """.trimIndent(),
                    output = """
                        Gestionnaire de tâches en ligne de commande
                          ajouter  Ajoute une tâche
                          lister   Affiche toutes les tâches
                        """.trimIndent(),
                ),
                Block.Warn(
                    "La tâche est oubliée",
                    "Le programme se termine et sa mémoire disparaît avec lui. Il faut écrire les tâches dans un fichier : c'est l'étape suivante.",
                ),
            ),
        ),
        Lesson(
            id = "p1-l4",
            title = "Sauvegarder en JSON",
            goal = "Retrouver ses tâches d'une exécution à l'autre.",
            pdfSection = null,
            blocks = listOf(
                Block.P("`serde` convertit des types Rust vers un format et inversement ; `serde_json` lui apprend le JSON."),
                Block.Shell(
                    command = """
                        cargo add serde@1 --features derive
                        cargo add serde_json@1
                        """.trimIndent(),
                ),
                Block.P("Deux dérivations suffisent à rendre `Tache` convertible :"),
                Block.FileEdit(
                    path = "src/tache.rs",
                    text = """
                        use serde::{Deserialize, Serialize};
                        use std::fmt;

                        #[derive(Debug, Clone, PartialEq, Serialize, Deserialize)]
                        pub struct Tache {
                            pub id: u32,
                            pub titre: String,
                            pub faite: bool,
                        }

                        impl fmt::Display for Tache {
                            fn fmt(&self, f: &mut fmt::Formatter) -> fmt::Result {
                                let coche = if self.faite { "x" } else { " " };
                                write!(f, "[{coche}] {} - {}", self.id, self.titre)
                            }
                        }
                        """.trimIndent(),
                    action = FileAction.Write,
                ),
                Block.P("Un nouveau module s'occupe du fichier, et de rien d'autre :"),
                Block.FileEdit(
                    path = "src/stockage.rs",
                    text = """
                        use crate::tache::Tache;
                        use std::{error::Error, fs, path::Path};

                        pub fn charger(chemin: &Path) -> Result<Vec<Tache>, Box<dyn Error>> {
                            // Premier lancement : pas encore de fichier, donc aucune tâche.
                            if !chemin.exists() {
                                return Ok(Vec::new());
                            }
                            let texte = fs::read_to_string(chemin)?;
                            Ok(serde_json::from_str(&texte)?)
                        }

                        pub fn enregistrer(chemin: &Path, taches: &[Tache]) -> Result<(), Box<dyn Error>> {
                            let texte = serde_json::to_string_pretty(taches)?;
                            fs::write(chemin, texte)?;
                            Ok(())
                        }
                        """.trimIndent(),
                    action = FileAction.Write,
                ),
                Block.P("Dans `main.rs`, `main` renvoie maintenant un `Result`, ce qui permet d'utiliser `?` :"),
                Block.FileEdit(
                    path = "src/main.rs",
                    text = """
                        mod stockage;
                        mod tache;

                        use clap::{Parser, Subcommand};
                        use std::{error::Error, path::Path};
                        use tache::Tache;

                        /// Gestionnaire de tâches en ligne de commande
                        #[derive(Parser)]
                        struct Cli {
                            #[command(subcommand)]
                            commande: Commande,
                        }

                        #[derive(Subcommand)]
                        enum Commande {
                            /// Ajoute une tâche
                            Ajouter { titre: String },
                            /// Affiche toutes les tâches
                            Lister,
                        }

                        fn main() -> Result<(), Box<dyn Error>> {
                            let cli = Cli::parse();
                            let chemin = Path::new("taches.json");
                            let mut taches = stockage::charger(chemin)?;

                            match cli.commande {
                                Commande::Ajouter { titre } => {
                                    let id = taches.iter().map(|t| t.id).max().unwrap_or(0) + 1;
                                    let tache = Tache { id, titre, faite: false };
                                    println!("Ajoutée : {tache}");
                                    taches.push(tache);
                                    stockage::enregistrer(chemin, &taches)?;
                                }
                                Commande::Lister => {
                                    for tache in &taches {
                                        println!("{tache}");
                                    }
                                }
                            }
                            Ok(())
                        }
                        """.trimIndent(),
                    action = FileAction.Write,
                ),
                Block.Shell(
                    command = """
                        cargo run -- ajouter "Acheter du pain"
                        cargo run -- ajouter "Apprendre Rust"
                        cargo run -- lister
                        """.trimIndent(),
                    output = """
                        [ ] 1 - Acheter du pain
                        [ ] 2 - Apprendre Rust
                        """.trimIndent(),
                ),
                Block.P("Ouvre `taches.json` dans ton éditeur : tes données y sont, lisibles."),
                Block.Tip(
                    "Pourquoi le plus grand numéro + 1 ?",
                    "Prendre `taches.len() + 1` donnerait deux fois le même numéro après une suppression.",
                ),
            ),
        ),
        Lesson(
            id = "p1-l5",
            title = "Terminer et supprimer",
            goal = "Isoler la logique dans un type et compléter les commandes.",
            pdfSection = null,
            blocks = listOf(
                Block.P("`main` commence à trop en faire. On déplace les règles (choisir un numéro, retrouver une tâche) dans un type `Liste`, qui ne connaît ni le terminal ni le fichier."),
                Block.FileEdit(
                    path = "src/liste.rs",
                    text = """
                        use crate::tache::Tache;

                        pub struct Liste {
                            pub taches: Vec<Tache>,
                        }

                        impl Liste {
                            pub fn ajouter(&mut self, titre: &str) -> &Tache {
                                let id = self.taches.iter().map(|t| t.id).max().unwrap_or(0) + 1;
                                self.taches.push(Tache { id, titre: titre.to_string(), faite: false });
                                &self.taches[self.taches.len() - 1]
                            }

                            /// Renvoie None si aucune tâche ne porte ce numéro.
                            pub fn terminer(&mut self, id: u32) -> Option<&Tache> {
                                let tache = self.taches.iter_mut().find(|t| t.id == id)?;
                                tache.faite = true;
                                Some(tache)
                            }

                            pub fn supprimer(&mut self, id: u32) -> Option<Tache> {
                                let position = self.taches.iter().position(|t| t.id == id)?;
                                Some(self.taches.remove(position))
                            }
                        }
                        """.trimIndent(),
                    action = FileAction.Write,
                ),
                Block.P("Remarque le `?` sur une `Option` : si la recherche donne `None`, la fonction renvoie `None` aussitôt."),
                Block.FileEdit(
                    path = "src/main.rs",
                    text = """
                        mod liste;
                        mod stockage;
                        mod tache;

                        use clap::{Parser, Subcommand};
                        use liste::Liste;
                        use std::{error::Error, path::Path};

                        /// Gestionnaire de tâches en ligne de commande
                        #[derive(Parser)]
                        struct Cli {
                            #[command(subcommand)]
                            commande: Commande,
                        }

                        #[derive(Subcommand)]
                        enum Commande {
                            /// Ajoute une tâche
                            Ajouter { titre: String },
                            /// Affiche toutes les tâches
                            Lister,
                            /// Marque une tâche comme faite
                            Terminer { id: u32 },
                            /// Supprime une tâche
                            Supprimer { id: u32 },
                        }

                        fn main() -> Result<(), Box<dyn Error>> {
                            let cli = Cli::parse();
                            let chemin = Path::new("taches.json");
                            let mut liste = Liste { taches: stockage::charger(chemin)? };

                            match cli.commande {
                                Commande::Ajouter { titre } => println!("Ajoutée : {}", liste.ajouter(&titre)),
                                Commande::Lister => {
                                    for tache in &liste.taches {
                                        println!("{tache}");
                                    }
                                }
                                Commande::Terminer { id } => match liste.terminer(id) {
                                    Some(tache) => println!("Terminée : {tache}"),
                                    None => println!("Aucune tâche numéro {id}"),
                                },
                                Commande::Supprimer { id } => match liste.supprimer(id) {
                                    Some(tache) => println!("Supprimée : {tache}"),
                                    None => println!("Aucune tâche numéro {id}"),
                                },
                            }

                            stockage::enregistrer(chemin, &liste.taches)
                        }
                        """.trimIndent(),
                    action = FileAction.Write,
                ),
                Block.Shell(
                    command = """
                        cargo run -- terminer 1
                        """.trimIndent(),
                    output = """
                        Terminée : [x] 1 - Acheter du pain
                        """.trimIndent(),
                ),
                Block.Shell(
                    command = """
                        cargo run -- supprimer 2
                        """.trimIndent(),
                    output = """
                        Supprimée : [ ] 2 - Apprendre Rust
                        """.trimIndent(),
                ),
                Block.Shell(
                    command = """
                        cargo run -- terminer 99
                        """.trimIndent(),
                    output = """
                        Aucune tâche numéro 99
                        """.trimIndent(),
                ),
                Block.Tip(
                    "clap valide pour toi",
                    "Essaie `cargo run -- terminer abc` : comme `id` est un `u32`, clap refuse et explique pourquoi, sans une ligne de code de ta part.",
                ),
            ),
        ),
        Lesson(
            id = "p1-l6",
            title = "Des erreurs propres",
            goal = "Remplacer Box<dyn Error> par un type d'erreur précis.",
            pdfSection = null,
            blocks = listOf(
                Block.P("« Aucune tâche numéro 99 » s'affiche, mais le programme se termine comme si tout allait bien. Un script qui l'appelle ne peut pas savoir qu'il a échoué. On crée un vrai type d'erreur avec `thiserror` :"),
                Block.Shell(
                    command = """
                        cargo add thiserror@2
                        """.trimIndent(),
                ),
                Block.FileEdit(
                    path = "src/erreur.rs",
                    text = """
                        use thiserror::Error;

                        #[derive(Debug, Error)]
                        pub enum Erreur {
                            #[error("aucune tâche numéro {0}")]
                            Introuvable(u32),
                            #[error("le titre est vide")]
                            TitreVide,
                            #[error("impossible d'accéder au fichier : {0}")]
                            Fichier(#[from] std::io::Error),
                            #[error("le fichier de tâches est illisible : {0}")]
                            Format(#[from] serde_json::Error),
                        }
                        """.trimIndent(),
                    action = FileAction.Write,
                ),
                Block.P("`#[error]` écrit le message, et `#[from]` permet à `?` de convertir l'erreur d'origine automatiquement."),
                Block.FileEdit(
                    path = "src/stockage.rs",
                    text = """
                        use crate::{erreur::Erreur, tache::Tache};
                        use std::{fs, path::Path};

                        pub fn charger(chemin: &Path) -> Result<Vec<Tache>, Erreur> {
                            // Premier lancement : pas encore de fichier, donc aucune tâche.
                            if !chemin.exists() {
                                return Ok(Vec::new());
                            }
                            let texte = fs::read_to_string(chemin)?;
                            Ok(serde_json::from_str(&texte)?)
                        }

                        pub fn enregistrer(chemin: &Path, taches: &[Tache]) -> Result<(), Erreur> {
                            let texte = serde_json::to_string_pretty(taches)?;
                            fs::write(chemin, texte)?;
                            Ok(())
                        }
                        """.trimIndent(),
                    action = FileAction.Write,
                ),
                Block.FileEdit(
                    path = "src/liste.rs",
                    text = """
                        use crate::{erreur::Erreur, tache::Tache};

                        pub struct Liste {
                            pub taches: Vec<Tache>,
                        }

                        impl Liste {
                            pub fn ajouter(&mut self, titre: &str) -> Result<&Tache, Erreur> {
                                let titre = titre.trim();
                                if titre.is_empty() {
                                    return Err(Erreur::TitreVide);
                                }
                                let id = self.taches.iter().map(|t| t.id).max().unwrap_or(0) + 1;
                                self.taches.push(Tache { id, titre: titre.to_string(), faite: false });
                                Ok(&self.taches[self.taches.len() - 1])
                            }

                            pub fn terminer(&mut self, id: u32) -> Result<&Tache, Erreur> {
                                let tache = self
                                    .taches
                                    .iter_mut()
                                    .find(|t| t.id == id)
                                    .ok_or(Erreur::Introuvable(id))?;
                                tache.faite = true;
                                Ok(tache)
                            }

                            pub fn supprimer(&mut self, id: u32) -> Result<Tache, Erreur> {
                                let position = self
                                    .taches
                                    .iter()
                                    .position(|t| t.id == id)
                                    .ok_or(Erreur::Introuvable(id))?;
                                Ok(self.taches.remove(position))
                            }
                        }
                        """.trimIndent(),
                    action = FileAction.Write,
                ),
                Block.P("`main` affiche l'erreur sur la sortie d'erreur et renvoie un **code de sortie** différent de zéro :"),
                Block.FileEdit(
                    path = "src/main.rs",
                    text = """
                        mod erreur;
                        mod liste;
                        mod stockage;
                        mod tache;

                        use clap::{Parser, Subcommand};
                        use erreur::Erreur;
                        use liste::Liste;
                        use std::{path::Path, process::ExitCode};

                        /// Gestionnaire de tâches en ligne de commande
                        #[derive(Parser)]
                        struct Cli {
                            #[command(subcommand)]
                            commande: Commande,
                        }

                        #[derive(Subcommand)]
                        enum Commande {
                            /// Ajoute une tâche
                            Ajouter { titre: String },
                            /// Affiche toutes les tâches
                            Lister,
                            /// Marque une tâche comme faite
                            Terminer { id: u32 },
                            /// Supprime une tâche
                            Supprimer { id: u32 },
                        }

                        fn main() -> ExitCode {
                            match executer(Cli::parse()) {
                                Ok(()) => ExitCode::SUCCESS,
                                Err(erreur) => {
                                    eprintln!("Erreur : {erreur}");
                                    ExitCode::FAILURE
                                }
                            }
                        }

                        fn executer(cli: Cli) -> Result<(), Erreur> {
                            let chemin = Path::new("taches.json");
                            let mut liste = Liste { taches: stockage::charger(chemin)? };

                            match cli.commande {
                                Commande::Ajouter { titre } => println!("Ajoutée : {}", liste.ajouter(&titre)?),
                                Commande::Lister => {
                                    for tache in &liste.taches {
                                        println!("{tache}");
                                    }
                                }
                                Commande::Terminer { id } => println!("Terminée : {}", liste.terminer(id)?),
                                Commande::Supprimer { id } => println!("Supprimée : {}", liste.supprimer(id)?),
                            }

                            stockage::enregistrer(chemin, &liste.taches)
                        }
                        """.trimIndent(),
                    action = FileAction.Write,
                ),
                Block.Shell(
                    command = """
                        cargo run -- terminer 99
                        """.trimIndent(),
                    output = """
                        Erreur : aucune tâche numéro 99
                        """.trimIndent(),
                ),
                Block.Shell(
                    command = """
                        cargo run -- ajouter "   "
                        """.trimIndent(),
                    output = """
                        Erreur : le titre est vide
                        """.trimIndent(),
                ),
            ),
        ),
        Lesson(
            id = "p1-l7",
            title = "Tester la logique",
            goal = "Vérifier les règles automatiquement, sans terminal ni fichier.",
            pdfSection = null,
            blocks = listOf(
                Block.P("Comme `Liste` ne dépend de rien d'extérieur, la tester est facile. Ajoute ce bloc **à la fin** de `src/liste.rs`, sans toucher au reste :"),
                Block.FileEdit(
                    path = "src/liste.rs",
                    text = """
                        #[cfg(test)]
                        mod tests {
                            use super::*;

                            fn liste_de_deux() -> Liste {
                                let mut liste = Liste { taches: Vec::new() };
                                liste.ajouter("un").unwrap();
                                liste.ajouter("deux").unwrap();
                                liste
                            }

                            #[test]
                            fn les_numeros_se_suivent() {
                                let liste = liste_de_deux();
                                let ids: Vec<u32> = liste.taches.iter().map(|t| t.id).collect();
                                assert_eq!(ids, vec![1, 2]);
                            }

                            #[test]
                            fn un_numero_existant_n_est_pas_repris() {
                                let mut liste = liste_de_deux();
                                liste.supprimer(1).unwrap();
                                assert_eq!(liste.ajouter("trois").unwrap().id, 3);
                            }

                            #[test]
                            fn un_titre_vide_est_refuse() {
                                let mut liste = liste_de_deux();
                                assert!(matches!(liste.ajouter("  "), Err(Erreur::TitreVide)));
                                assert_eq!(liste.taches.len(), 2);
                            }

                            #[test]
                            fn terminer_une_tache_inconnue_echoue() {
                                let mut liste = liste_de_deux();
                                assert!(matches!(liste.terminer(9), Err(Erreur::Introuvable(9))));
                            }
                        }
                        """.trimIndent(),
                    action = FileAction.Append,
                ),
                Block.Shell(
                    command = """
                        cargo test
                        """.trimIndent(),
                    output = """
                        test result: ok. 4 passed; 0 failed
                        """.trimIndent(),
                ),
                Block.Tip(
                    "Teste tes tests",
                    "Remplace un instant le calcul du numéro par `self.taches.len() as u32 + 1` et relance : un test doit échouer. Un test qui ne peut pas échouer ne sert à rien.",
                ),
            ),
        ),
        Lesson(
            id = "p1-l8",
            title = "Installer ton outil",
            goal = "Utiliser ton programme comme n'importe quelle commande.",
            pdfSection = null,
            blocks = listOf(
                Block.P("Il reste un détail : le fichier est créé dans le dossier courant, donc chaque dossier aurait sa propre liste. On le place dans ton dossier personnel, sauf si la variable `TACHES_FICHIER` indique autre chose. Dans `src/main.rs`, remplace ces deux lignes :"),
                Block.FileEdit(
                    path = "src/main.rs",
                    text = """
                        |use std::{env, path::PathBuf, process::ExitCode};
                        """.trimMargin(),
                    action = FileAction.Replace("""
                        |use std::{path::Path, process::ExitCode};
                        """.trimMargin()),
                ),
                Block.FileEdit(
                    path = "src/main.rs",
                    text = """
                        |    let chemin = &chemin_du_fichier();
                        """.trimMargin(),
                    action = FileAction.Replace("""
                        |    let chemin = Path::new("taches.json");
                        """.trimMargin()),
                ),
                Block.P("Puis ajoute cette fonction à la fin du fichier :"),
                Block.FileEdit(
                    path = "src/main.rs",
                    text = """
                        fn chemin_du_fichier() -> PathBuf {
                            if let Some(chemin) = env::var_os("TACHES_FICHIER") {
                                return PathBuf::from(chemin);
                            }
                            let dossier = env::home_dir().unwrap_or_default();
                            dossier.join("taches.json")
                        }
                        """.trimIndent(),
                    action = FileAction.Append,
                ),
                Block.P("Vérifie avec un fichier d'essai (sous Windows, utilise Git Bash pour cette syntaxe) :"),
                Block.Shell(
                    command = """
                        TACHES_FICHIER=essai.json cargo run -- ajouter "Premier essai"
                        """.trimIndent(),
                    output = """
                        Ajoutée : [ ] 1 - Premier essai
                        """.trimIndent(),
                ),
                Block.P("Puis installe la version optimisée. Elle est placée dans le dossier de cargo, déjà accessible depuis ton terminal :"),
                Block.Shell(
                    command = """
                        cargo install --path .
                        """.trimIndent(),
                    kind = ShellKind.Install,
                ),
                Block.P("Tu peux maintenant taper `taches lister` partout."),
                Block.Tip(
                    "Pour aller plus loin",
                    "Ajoute une option `--faites` à `lister` pour n'afficher que les tâches terminées, une date d'échéance avec `chrono`, ou des couleurs avec `owo-colors`.",
                ),
            ),
        ),
    ),
    exercises = listOf(
        Exercise.Choice(
            id = "p1-e1",
            title = "Arguments du programme",
            prompt = "Comment passer `lister` à ton programme avec cargo ?",
            explanation = "Tout ce qui suit `--` est transmis à ton programme. Sans lui, cargo essaie d'interpréter les options lui-même.",
            options = listOf("cargo run -- lister", "cargo lister", "cargo build lister", "cargo test -- lister"),
            correct = 0,
        ),
        Exercise.FillBlanks(
            id = "p1-e2",
            title = "Décrire les commandes",
            prompt = "Complète la dérivation qui transforme cette enum en sous-commandes clap.",
            explanation = "`Subcommand` se dérive sur l'enum des commandes, `Parser` sur la struct principale.",
            template = "#[derive(___)]\nenum Commande {\n    Lister,\n}",
            answers = listOf(listOf("Subcommand", "clap::Subcommand")),
        ),
        Exercise.WriteCode(
            id = "p1-e3",
            title = "Choisir le prochain numéro",
            prompt = "Complète `prochain_id` : le plus grand numéro plus 1, ou 1 si la liste est vide.",
            explanation = "`max()` renvoie une Option, car une liste vide n'a pas de maximum. `unwrap_or(0)` règle ce cas.",
            starter = "fn prochain_id(ids: &[u32]) -> u32 {\n    \n}\n\nfn main() {\n    println!(\"{}\", prochain_id(&[]));\n    println!(\"{}\", prochain_id(&[1, 5, 3]));\n}\n",
            expectedStdout = "1\n6",
            hint = "Pars de `ids.iter().max()`, puis `copied()` et `unwrap_or(0)`.",
            solution = """
                fn prochain_id(ids: &[u32]) -> u32 {
                    ids.iter().max().copied().unwrap_or(0) + 1
                }

                fn main() {
                    println!("{}", prochain_id(&[]));
                    println!("{}", prochain_id(&[1, 5, 3]));
                }
            """.trimIndent(),
        ),
        Exercise.Predict(
            id = "p1-e4",
            title = "? sur une Option",
            prompt = "Qu'affiche ce programme ? Écris la sortie exacte.",
            explanation = "Pour 9, `position` donne None : `?` quitte la fonction aussitôt en renvoyant None.",
            code = """
                fn rang(ids: &[u32], id: u32) -> Option<usize> {
                    let position = ids.iter().position(|x| *x == id)?;
                    Some(position + 1)
                }

                fn main() {
                    println!("{:?}", rang(&[4, 7], 7));
                    println!("{:?}", rang(&[4, 7], 9));
                }
            """.trimIndent(),
            expected = "Some(2)\nNone",
        ),
        Exercise.Choice(
            id = "p1-e5",
            title = "Code de sortie",
            prompt = "Pourquoi renvoyer `ExitCode::FAILURE` en cas d'erreur ?",
            explanation = "Un code différent de zéro signale l'échec : `taches terminer 99 && echo ok` n'affichera pas ok.",
            options = listOf(
                "Pour qu'un script qui lance le programme sache qu'il a échoué",
                "Pour afficher le message en rouge",
                "Pour relancer le programme automatiquement",
                "Pour effacer le fichier abîmé",
            ),
            correct = 0,
        ),
    ),
)
