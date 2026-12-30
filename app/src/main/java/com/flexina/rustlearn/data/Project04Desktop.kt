package com.flexina.rustlearn.data

val Project04Desktop = Chapter(
    id = "p4",
    title = "Projet 4 · Application PC",
    subtitle = "Une fenêtre egui reliée à ton API, pour Windows, macOS et Linux.",
    pdfSection = null,
    lessons = listOf(
        Lesson(
            id = "p4-l1",
            title = "Ouvrir une fenêtre",
            goal = "Afficher une première interface avec egui.",
            pdfSection = null,
            blocks = listOf(
                Block.P("Dernier projet : une vraie application de bureau, pour Windows, macOS ou Linux, qui gère les tâches de ton API. Reviens dans le dossier qui contient `taches-api`, puis crée un projet voisin :"),
                Block.Shell(
                    command = """
                        cargo new taches-bureau
                        cd taches-bureau
                        cargo add eframe@0.38 --no-default-features --features default_fonts,glow,clipboard,accesskit,x11,wayland
                        """.trimIndent(),
                ),
                Block.P("`egui` dessine les boutons et le texte, `eframe` crée la fenêtre. La liste de features choisit un moteur graphique léger ; `x11` et `wayland` ne servent que sous Linux."),
                Block.FileEdit(
                    path = "src/main.rs",
                    text = """
                        use eframe::egui;

                        fn main() -> eframe::Result {
                            let mut clics = 0;
                            eframe::run_ui_native("Mes tâches", Default::default(), move |ui, _| {
                                egui::CentralPanel::default().show(ui, |ui| {
                                    ui.heading("Mes tâches");
                                    if ui.button("Clique-moi").clicked() {
                                        clics += 1;
                                    }
                                    ui.label(format!("{clics} clics"));
                                });
                            })
                        }
                        """.trimIndent(),
                    action = FileAction.Write,
                ),
                Block.P("La première compilation prend une à deux minutes et environ 500 Mo sur le disque."),
                Block.Shell(
                    command = """
                        cargo run
                        """.trimIndent(),
                    kind = ShellKind.Window,
                ),
                Block.P("Une fenêtre s'ouvre avec un bouton et un compteur."),
                Block.Tip(
                    "Le mode immédiat",
                    "Cette fonction est rappelée à **chaque image** : elle redessine tout à partir des variables. Il n'y a pas de bouton à créer puis à mettre à jour ; `ui.button(…)` le dessine et dit aussitôt s'il vient d'être cliqué.",
                ),
            ),
        ),
        Lesson(
            id = "p4-l2",
            title = "Une liste de tâches",
            goal = "Garder l'état de l'application dans une struct.",
            pdfSection = null,
            blocks = listOf(
                Block.FileEdit(
                    path = "src/modele.rs",
                    text = """
                        #[derive(Debug, Clone, PartialEq)]
                        pub struct Tache {
                            pub id: i64,
                            pub titre: String,
                            pub faite: bool,
                        }
                        """.trimIndent(),
                    action = FileAction.Write,
                ),
                Block.P("Une struct contient tout ce que la fenêtre doit retenir d'une image à l'autre, y compris le texte en cours de frappe :"),
                Block.FileEdit(
                    path = "src/liste.rs",
                    text = """
                        use crate::modele::Tache;
                        use eframe::egui;

                        #[derive(Default)]
                        pub struct Liste {
                            taches: Vec<Tache>,
                            saisie: String,
                        }

                        impl eframe::App for Liste {
                            fn ui(&mut self, ui: &mut egui::Ui, _: &mut eframe::Frame) {
                                egui::CentralPanel::default().show(ui, |ui| self.contenu(ui));
                            }
                        }

                        impl Liste {
                            pub fn contenu(&mut self, ui: &mut egui::Ui) {
                                ui.heading("Mes tâches");

                                ui.horizontal(|ui| {
                                    let etiquette = ui.label("Nouvelle tâche");
                                    let champ = ui
                                        .add(egui::TextEdit::singleline(&mut self.saisie).desired_width(180.0))
                                        .labelled_by(etiquette.id);
                                    let entree = champ.lost_focus() && ui.input(|i| i.key_pressed(egui::Key::Enter));
                                    if ui.button("Ajouter").clicked() || entree {
                                        self.ajouter();
                                        champ.request_focus();
                                    }
                                });

                                let mut a_supprimer = None;
                                egui::ScrollArea::vertical().show(ui, |ui| {
                                    for tache in &mut self.taches {
                                        ui.horizontal(|ui| {
                                            ui.checkbox(&mut tache.faite, &tache.titre);
                                            if ui.small_button("Supprimer").clicked() {
                                                a_supprimer = Some(tache.id);
                                            }
                                        });
                                    }
                                });
                                // Après la boucle : on ne modifie pas une liste pendant qu'on la parcourt.
                                if let Some(id) = a_supprimer {
                                    self.taches.retain(|t| t.id != id);
                                }
                            }

                            fn ajouter(&mut self) {
                                let titre = self.saisie.trim().to_string();
                                if titre.is_empty() {
                                    return;
                                }
                                let id = self.taches.iter().map(|t| t.id).max().unwrap_or(0) + 1;
                                self.taches.push(Tache { id, titre, faite: false });
                                self.saisie.clear();
                            }
                        }
                        """.trimIndent(),
                    action = FileAction.Write,
                ),
                Block.FileEdit(
                    path = "src/main.rs",
                    text = """
                        mod liste;
                        mod modele;

                        use liste::Liste;

                        fn main() -> eframe::Result {
                            eframe::run_native(
                                "Mes tâches",
                                Default::default(),
                                Box::new(|_| Ok(Box::new(Liste::default()))),
                            )
                        }
                        """.trimIndent(),
                    action = FileAction.Write,
                ),
                Block.Shell(
                    command = """
                        cargo run
                        """.trimIndent(),
                    kind = ShellKind.Window,
                ),
                Block.P("Ajoute, coche et supprime des tâches. Tout fonctionne, mais tout disparaît à la fermeture : il est temps d'utiliser l'API."),
                Block.P("`labelled_by` relie le champ à son étiquette : un lecteur d'écran peut ainsi l'annoncer."),
                Block.Tip(
                    "Le borrow checker t'a aidé",
                    "Appeler `self.taches.retain(…)` **dans** la boucle ne compilerait pas. Dans d'autres langages, cette erreur se découvre en plein usage. Essaie pour lire le message.",
                ),
            ),
        ),
        Lesson(
            id = "p4-l3",
            title = "Interroger l'API",
            goal = "Écrire un client HTTP et afficher les vraies tâches.",
            pdfSection = null,
            blocks = listOf(
                Block.Shell(
                    command = """
                        cargo add serde@1 --features derive
                        cargo add ureq@3 --features json
                        cargo add thiserror@2
                        """.trimIndent(),
                ),
                Block.P("`ureq` est un client HTTP simple, sans asynchrone. `Tache` doit maintenant se lire depuis du JSON :"),
                Block.FileEdit(
                    path = "src/modele.rs",
                    text = """
                        use serde::Deserialize;

                        #[derive(Debug, Clone, PartialEq, Deserialize)]
                        pub struct Tache {
                            pub id: i64,
                            pub titre: String,
                            pub faite: bool,
                        }
                        """.trimIndent(),
                    action = FileAction.Write,
                ),
                Block.FileEdit(
                    path = "src/client.rs",
                    text = """
                        use crate::modele::Tache;
                        use serde::{de::DeserializeOwned, Deserialize};
                        use std::time::Duration;
                        use thiserror::Error;
                        use ureq::{http::Response, Agent, Body};

                        #[derive(Debug, Error)]
                        pub enum Erreur {
                            #[error("API injoignable : {0}")]
                            Reseau(#[from] ureq::Error),
                            #[error("{0}")]
                            Refus(String),
                        }

                        /// Forme des erreurs renvoyées par l'API.
                        #[derive(Deserialize)]
                        struct Corps {
                            erreur: String,
                        }

                        pub struct Client {
                            agent: Agent,
                            adresse: String,
                            autorisation: String,
                        }

                        impl Client {
                            pub fn nouveau(adresse: &str, jeton: &str) -> Self {
                                let agent = Agent::config_builder()
                                    .timeout_global(Some(Duration::from_secs(10)))
                                    // On lit nous-mêmes les réponses 4xx, pour récupérer leur message.
                                    .http_status_as_error(false)
                                    .build()
                                    .new_agent();
                                Client {
                                    agent,
                                    adresse: adresse.trim_end_matches('/').to_string(),
                                    autorisation: format!("Bearer {jeton}"),
                                }
                            }

                            pub fn lister(&self) -> Result<Vec<Tache>, Erreur> {
                                let reponse = self
                                    .agent
                                    .get(format!("{}/taches", self.adresse))
                                    .header("Authorization", &self.autorisation)
                                    .call()?;
                                lire(reponse)
                            }
                        }

                        fn lire<T: DeserializeOwned>(reponse: Response<Body>) -> Result<T, Erreur> {
                            Ok(verifier(reponse)?.body_mut().read_json()?)
                        }

                        fn verifier(mut reponse: Response<Body>) -> Result<Response<Body>, Erreur> {
                            if reponse.status().is_success() {
                                return Ok(reponse);
                            }
                            let message = match reponse.body_mut().read_json::<Corps>() {
                                Ok(corps) => corps.erreur,
                                Err(_) => format!("réponse inattendue ({})", reponse.status()),
                            };
                            Err(Erreur::Refus(message))
                        }
                        """.trimIndent(),
                    action = FileAction.Write,
                ),
                Block.P("`lire` est générique : elle servira pour une liste comme pour une seule tâche. Pour commencer, on charge les tâches avant d'ouvrir la fenêtre :"),
                Block.FileEdit(
                    path = "src/liste.rs",
                    text = """
                        |impl Liste {
                        |    pub fn nouvelle(taches: Vec<Tache>) -> Self {
                        |        Liste { taches, saisie: String::new() }
                        |    }
                        |
                        |    pub fn contenu
                        """.trimMargin(),
                    action = FileAction.Replace("""
                        |impl Liste {
                        |    pub fn contenu
                        """.trimMargin()),
                ),
                Block.FileEdit(
                    path = "src/liste.rs",
                    text = """
                        |pub struct Liste {
                        """.trimMargin(),
                    action = FileAction.Replace("""
                        |#[derive(Default)]
                        |pub struct Liste {
                        """.trimMargin()),
                ),
                Block.FileEdit(
                    path = "src/main.rs",
                    text = """
                        mod client;
                        mod liste;
                        mod modele;

                        use client::Client;
                        use liste::Liste;
                        use std::{env, error::Error};

                        fn main() -> Result<(), Box<dyn Error>> {
                            let jeton = env::var("TACHES_JETON").unwrap_or_default();
                            let client = Client::nouveau("http://127.0.0.1:3000", &jeton);
                            let taches = client.lister()?;

                            eframe::run_native(
                                "Mes tâches",
                                Default::default(),
                                Box::new(|_| Ok(Box::new(Liste::nouvelle(taches)))),
                            )?;
                            Ok(())
                        }
                        """.trimIndent(),
                    action = FileAction.Write,
                ),
                Block.P("Dans un second terminal, lance l'API du projet 3 :"),
                Block.Shell(
                    command = """
                        cd ../taches-api
                        API_JETON=secret SITE_MOT_DE_PASSE=ouvre-toi ./target/release/taches-api
                        """.trimIndent(),
                    kind = ShellKind.Server,
                ),
                Block.P("Ajoute une tâche avec curl ou depuis ton site, puis lance l'application :"),
                Block.Shell(
                    command = """
                        TACHES_JETON=secret cargo run
                        """.trimIndent(),
                    kind = ShellKind.Window,
                ),
                Block.P("Les tâches de ton site apparaissent dans la fenêtre."),
                Block.Warn(
                    "Une approche encore naïve",
                    "Si l'API met 5 secondes à répondre, la fenêtre s'ouvre 5 secondes plus tard. Et si on appelait le réseau au clic d'un bouton, toute l'interface se **figerait** pendant l'attente. L'étape suivante règle ce problème.",
                ),
            ),
        ),
        Lesson(
            id = "p4-l4",
            title = "Ne jamais figer la fenêtre",
            goal = "Confier le réseau à un thread et communiquer par messages.",
            pdfSection = null,
            blocks = listOf(
                Block.P("Le thread de la fenêtre dessine, un second thread parle à l'API. Ils s'échangent des messages par deux channels, vus au chapitre 17 : les **demandes** dans un sens, les **réponses** dans l'autre."),
                Block.P("D'abord, complète le client avec les autres opérations :"),
                Block.FileEdit(
                    path = "src/client.rs",
                    text = """
                        |        lire(reponse)
                        |    }
                        |
                        |    pub fn creer(&self, titre: &str) -> Result<Tache, Erreur> {
                        |        let reponse = self
                        |            .agent
                        |            .post(format!("{}/taches", self.adresse))
                        |            .header("Authorization", &self.autorisation)
                        |            .send_json(NouvelleTache { titre })?;
                        |        lire(reponse)
                        |    }
                        |
                        |    pub fn cocher(&self, id: i64, faite: bool) -> Result<Tache, Erreur> {
                        |        let reponse = self
                        |            .agent
                        |            .patch(format!("{}/taches/{id}", self.adresse))
                        |            .header("Authorization", &self.autorisation)
                        |            .send_json(Etat { faite })?;
                        |        lire(reponse)
                        |    }
                        |
                        |    pub fn supprimer(&self, id: i64) -> Result<(), Erreur> {
                        |        let reponse = self
                        |            .agent
                        |            .delete(format!("{}/taches/{id}", self.adresse))
                        |            .header("Authorization", &self.autorisation)
                        |            .call()?;
                        |        verifier(reponse)?;
                        |        Ok(())
                        |    }
                        |}
                        |
                        |#[derive(Serialize)]
                        |struct NouvelleTache<'a> {
                        |    titre: &'a str,
                        |}
                        |
                        |#[derive(Serialize)]
                        |struct Etat {
                        |    faite: bool,
                        |}
                        """.trimMargin(),
                    action = FileAction.Replace("""
                        |        lire(reponse)
                        |    }
                        |}
                        """.trimMargin()),
                ),
                Block.FileEdit(
                    path = "src/client.rs",
                    text = """
                        |use serde::{de::DeserializeOwned, Deserialize, Serialize};
                        """.trimMargin(),
                    action = FileAction.Replace("""
                        |use serde::{de::DeserializeOwned, Deserialize};
                        """.trimMargin()),
                ),
                Block.P("Puis le thread de travail. Après chaque action il recharge la liste : l'écran montre ainsi toujours ce que contient vraiment l'API."),
                Block.FileEdit(
                    path = "src/travail.rs",
                    text = """
                        use crate::{
                            client::{Client, Erreur},
                            modele::Tache,
                        };
                        use eframe::egui;
                        use std::{
                            sync::mpsc::{channel, Receiver, Sender},
                            thread,
                        };

                        #[derive(Debug, PartialEq)]
                        pub enum Demande {
                            Actualiser,
                            Ajouter(String),
                            Cocher { id: i64, faite: bool },
                            Supprimer(i64),
                        }

                        pub type Reponse = Result<Vec<Tache>, String>;

                        pub fn demarrer(client: Client, ctx: egui::Context) -> (Sender<Demande>, Receiver<Reponse>) {
                            let (demandes, a_traiter) = channel();
                            let (resultats, reponses) = channel();
                            thread::spawn(move || {
                                // La boucle s'arrête quand la fenêtre abandonne son côté du channel.
                                for demande in a_traiter {
                                    let reponse = traiter(&client, demande).map_err(|erreur| erreur.to_string());
                                    if resultats.send(reponse).is_err() {
                                        break;
                                    }
                                    // Sans cela, egui attendrait un mouvement de souris pour redessiner.
                                    ctx.request_repaint();
                                }
                            });
                            (demandes, reponses)
                        }

                        fn traiter(client: &Client, demande: Demande) -> Result<Vec<Tache>, Erreur> {
                            match demande {
                                Demande::Actualiser => {}
                                Demande::Ajouter(titre) => {
                                    client.creer(&titre)?;
                                }
                                Demande::Cocher { id, faite } => {
                                    client.cocher(id, faite)?;
                                }
                                Demande::Supprimer(id) => client.supprimer(id)?,
                            }
                            client.lister()
                        }
                        """.trimIndent(),
                    action = FileAction.Write,
                ),
                Block.P("L'interface ne fait plus qu'envoyer des demandes et afficher la dernière réponse reçue. `try_recv` n'attend jamais : s'il n'y a rien, on dessine et on repassera à l'image suivante."),
                Block.FileEdit(
                    path = "src/liste.rs",
                    text = """
                        use crate::{
                            modele::Tache,
                            travail::{Demande, Reponse},
                        };
                        use eframe::egui;
                        use std::sync::mpsc::{Receiver, Sender};

                        pub struct Liste {
                            taches: Vec<Tache>,
                            saisie: String,
                            erreur: Option<String>,
                            en_attente: usize,
                            demandes: Sender<Demande>,
                            reponses: Receiver<Reponse>,
                        }

                        impl eframe::App for Liste {
                            fn ui(&mut self, ui: &mut egui::Ui, _: &mut eframe::Frame) {
                                egui::CentralPanel::default().show(ui, |ui| self.contenu(ui));
                            }
                        }

                        impl Liste {
                            pub fn nouvelle(demandes: Sender<Demande>, reponses: Receiver<Reponse>) -> Self {
                                let mut liste = Liste {
                                    taches: Vec::new(),
                                    saisie: String::new(),
                                    erreur: None,
                                    en_attente: 0,
                                    demandes,
                                    reponses,
                                };
                                liste.demander(Demande::Actualiser);
                                liste
                            }

                            pub fn contenu(&mut self, ui: &mut egui::Ui) {
                                self.recevoir();

                                ui.horizontal(|ui| {
                                    ui.heading("Mes tâches");
                                    if ui.button("Actualiser").clicked() {
                                        self.demander(Demande::Actualiser);
                                    }
                                    if self.en_attente > 0 {
                                        ui.label("Chargement…");
                                    }
                                });
                                if let Some(erreur) = &self.erreur {
                                    ui.colored_label(ui.visuals().error_fg_color, erreur);
                                }

                                ui.horizontal(|ui| {
                                    let etiquette = ui.label("Nouvelle tâche");
                                    let champ = ui
                                        .add(egui::TextEdit::singleline(&mut self.saisie).desired_width(180.0))
                                        .labelled_by(etiquette.id);
                                    let entree = champ.lost_focus() && ui.input(|i| i.key_pressed(egui::Key::Enter));
                                    if ui.button("Ajouter").clicked() || entree {
                                        self.ajouter();
                                        champ.request_focus();
                                    }
                                });

                                let mut demande = None;
                                egui::ScrollArea::vertical().show(ui, |ui| {
                                    for tache in &self.taches {
                                        ui.horizontal(|ui| {
                                            let mut faite = tache.faite;
                                            if ui.checkbox(&mut faite, &tache.titre).changed() {
                                                demande = Some(Demande::Cocher { id: tache.id, faite });
                                            }
                                            if ui.small_button("Supprimer").clicked() {
                                                demande = Some(Demande::Supprimer(tache.id));
                                            }
                                        });
                                    }
                                });
                                if let Some(demande) = demande {
                                    self.demander(demande);
                                }
                            }

                            fn recevoir(&mut self) {
                                while let Ok(reponse) = self.reponses.try_recv() {
                                    self.en_attente = self.en_attente.saturating_sub(1);
                                    match reponse {
                                        Ok(taches) => {
                                            self.taches = taches;
                                            self.erreur = None;
                                        }
                                        Err(message) => self.erreur = Some(message),
                                    }
                                }
                            }

                            fn demander(&mut self, demande: Demande) {
                                match self.demandes.send(demande) {
                                    Ok(()) => self.en_attente += 1,
                                    Err(_) => self.erreur = Some("le thread réseau s'est arrêté".to_string()),
                                }
                            }

                            fn ajouter(&mut self) {
                                let titre = self.saisie.trim().to_string();
                                if !titre.is_empty() {
                                    self.demander(Demande::Ajouter(titre));
                                    self.saisie.clear();
                                }
                            }
                        }
                        """.trimIndent(),
                    action = FileAction.Write,
                ),
                Block.FileEdit(
                    path = "src/main.rs",
                    text = """
                        mod client;
                        mod liste;
                        mod modele;
                        mod travail;

                        use client::Client;
                        use liste::Liste;
                        use std::env;

                        fn main() -> eframe::Result {
                            let jeton = env::var("TACHES_JETON").unwrap_or_default();
                            let client = Client::nouveau("http://127.0.0.1:3000", &jeton);

                            eframe::run_native(
                                "Mes tâches",
                                Default::default(),
                                Box::new(|contexte| {
                                    let (demandes, reponses) = travail::demarrer(client, contexte.egui_ctx.clone());
                                    Ok(Box::new(Liste::nouvelle(demandes, reponses)))
                                }),
                            )
                        }
                        """.trimIndent(),
                    action = FileAction.Write,
                ),
                Block.P("Un test vérifie que le client et l'API se comprennent. Il a besoin de l'API lancée, donc `#[ignore]` l'écarte des tests habituels :"),
                Block.FileEdit(
                    path = "src/client.rs",
                    text = """
                        #[cfg(test)]
                        mod tests {
                            use super::*;

                            #[test]
                            #[ignore = "demande l'API lancée avec API_JETON=secret"]
                            fn parcours_complet_avec_l_api() {
                                let client = Client::nouveau("http://127.0.0.1:3000/", "secret");
                                let tache = client.creer("Test du client").unwrap();
                                assert!(client.cocher(tache.id, true).unwrap().faite);
                                client.supprimer(tache.id).unwrap();
                                assert!(client.lister().unwrap().iter().all(|t| t.id != tache.id));

                                let refus = client.supprimer(tache.id).unwrap_err();
                                assert_eq!(refus.to_string(), "tâche introuvable");
                                let intrus = Client::nouveau("http://127.0.0.1:3000", "faux");
                                assert_eq!(intrus.lister().unwrap_err().to_string(), "jeton absent ou invalide");
                            }
                        }
                        """.trimIndent(),
                    action = FileAction.Append,
                ),
                Block.P("Avec l'API toujours lancée dans l'autre terminal :"),
                Block.Shell(
                    command = """
                        cd ../taches-api
                        API_JETON=secret SITE_MOT_DE_PASSE=ouvre-toi ./target/release/taches-api
                        """.trimIndent(),
                    kind = ShellKind.Server,
                ),
                Block.Shell(
                    command = """
                        cargo test -- --ignored
                        """.trimIndent(),
                    output = """
                        test result: ok. 1 passed; 0 failed
                        """.trimIndent(),
                ),
                Block.Shell(
                    command = """
                        TACHES_JETON=secret cargo run
                        """.trimIndent(),
                    kind = ShellKind.Window,
                ),
                Block.Tip(
                    "Fais l'expérience",
                    "Arrête l'API et clique sur Actualiser : un message d'erreur s'affiche, et la fenêtre reste utilisable. Relance l'API, actualise : tout revient.",
                ),
            ),
        ),
        Lesson(
            id = "p4-l5",
            title = "Un écran de connexion",
            goal = "Demander l'adresse et le jeton au lancement.",
            pdfSection = null,
            blocks = listOf(
                Block.P("Une application lancée d'un double-clic ne reçoit pas de variable d'environnement. On ajoute un écran qui demande où se connecter, et une struct `Application` qui choisit l'écran à montrer."),
                Block.FileEdit(
                    path = "src/application.rs",
                    text = """
                        use crate::{client::Client, liste::Liste, travail};
                        use eframe::egui;

                        pub struct Application {
                            adresse: String,
                            jeton: String,
                            /// None tant que l'utilisateur n'est pas connecté.
                            liste: Option<Liste>,
                        }

                        impl Default for Application {
                            fn default() -> Self {
                                Application {
                                    adresse: "http://127.0.0.1:3000".to_string(),
                                    jeton: String::new(),
                                    liste: None,
                                }
                            }
                        }

                        impl eframe::App for Application {
                            fn ui(&mut self, ui: &mut egui::Ui, _: &mut eframe::Frame) {
                                egui::CentralPanel::default().show(ui, |ui| self.contenu(ui));
                            }
                        }

                        impl Application {
                            pub fn contenu(&mut self, ui: &mut egui::Ui) {
                                let Some(liste) = &mut self.liste else {
                                    self.connexion(ui);
                                    return;
                                };
                                liste.contenu(ui);
                                ui.separator();
                                if ui.button("Se déconnecter").clicked() {
                                    self.liste = None;
                                    self.jeton.clear();
                                }
                            }

                            fn connexion(&mut self, ui: &mut egui::Ui) {
                                ui.heading("Connexion");
                                let adresse = ui.label("Adresse de l'API");
                                ui.text_edit_singleline(&mut self.adresse).labelled_by(adresse.id);
                                let jeton = ui.label("Jeton");
                                ui.add(egui::TextEdit::singleline(&mut self.jeton).password(true))
                                    .labelled_by(jeton.id);

                                let rempli = !self.adresse.trim().is_empty() && !self.jeton.is_empty();
                                if ui.add_enabled(rempli, egui::Button::new("Se connecter")).clicked() {
                                    let client = Client::nouveau(self.adresse.trim(), &self.jeton);
                                    let (demandes, reponses) = travail::demarrer(client, ui.ctx().clone());
                                    self.liste = Some(Liste::nouvelle(demandes, reponses));
                                }
                            }
                        }
                        """.trimIndent(),
                    action = FileAction.Write,
                ),
                Block.P("Mettre `liste` à `None` suffit à tout arrêter : le channel est détruit, donc la boucle du thread se termine. C'est `Drop`, vu au chapitre 04, qui travaille pour toi."),
                Block.P("`Liste` n'est plus l'application principale. Dans `src/liste.rs`, retire ce bloc :"),
                Block.FileEdit(
                    path = "src/liste.rs",
                    text = """
                        |impl Liste {
                        """.trimMargin(),
                    action = FileAction.Replace("""
                        |impl eframe::App for Liste {
                        |    fn ui(&mut self, ui: &mut egui::Ui, _: &mut eframe::Frame) {
                        |        egui::CentralPanel::default().show(ui, |ui| self.contenu(ui));
                        |    }
                        |}
                        |
                        |impl Liste {
                        """.trimMargin()),
                ),
                Block.P("La liste défile dans un espace qui remplirait toute la fenêtre. Laisse de la place au bouton du bas :"),
                Block.FileEdit(
                    path = "src/liste.rs",
                    text = """
                        |        let hauteur = (ui.available_height() - 40.0).max(80.0);
                        |        egui::ScrollArea::vertical().max_height(hauteur).show(ui, |ui| {
                        """.trimMargin(),
                    action = FileAction.Replace("""
                        |        egui::ScrollArea::vertical().show(ui, |ui| {
                        """.trimMargin()),
                ),
                Block.FileEdit(
                    path = "src/main.rs",
                    text = """
                        mod application;
                        mod client;
                        mod liste;
                        mod modele;
                        mod travail;

                        use application::Application;
                        use eframe::egui;

                        fn main() -> eframe::Result {
                            let options = eframe::NativeOptions {
                                viewport: egui::ViewportBuilder::default()
                                    .with_inner_size([420.0, 520.0])
                                    .with_min_inner_size([320.0, 240.0]),
                                ..Default::default()
                            };
                            eframe::run_native(
                                "Mes tâches",
                                options,
                                Box::new(|_| Ok(Box::new(Application::default()))),
                            )
                        }
                        """.trimIndent(),
                    action = FileAction.Write,
                ),
                Block.Shell(
                    command = """
                        cargo run
                        """.trimIndent(),
                    kind = ShellKind.Window,
                ),
                Block.P("Connecte-toi avec le jeton `secret`. Avec un mauvais jeton, le message de l'API s'affiche."),
                Block.Warn(
                    "Le jeton n'est pas enregistré",
                    "C'est voulu : dans un simple fichier, n'importe quel programme pourrait le lire. Pour le retenir, utilise le trousseau du système avec la crate `keyring`.",
                ),
            ),
        ),
        Lesson(
            id = "p4-l6",
            title = "Tester l'interface",
            goal = "Simuler des clics, sans fenêtre ni réseau.",
            pdfSection = null,
            blocks = listOf(
                Block.P("`egui_kittest` exécute l'interface en mémoire et retrouve les éléments par leur texte, comme un utilisateur. Le test tient l'autre bout des channels : il joue le rôle du réseau."),
                Block.Shell(
                    command = """
                        cargo add --dev egui_kittest@0.38
                        """.trimIndent(),
                ),
                Block.FileEdit(
                    path = "src/liste.rs",
                    text = """
                        #[cfg(test)]
                        mod tests {
                            use super::*;
                            use egui_kittest::{kittest::Queryable, Harness};
                            use std::sync::mpsc::channel;

                            /// La fenêtre, les demandes qu'elle envoie, et de quoi lui répondre.
                            fn ouvrir() -> (Harness<'static, Liste>, Receiver<Demande>, Sender<Reponse>) {
                                let (demandes, recues) = channel();
                                let (resultats, reponses) = channel();
                                let liste = Liste::nouvelle(demandes, reponses);
                                let fenetre = Harness::new_ui_state(|ui, liste: &mut Liste| liste.contenu(ui), liste);
                                assert_eq!(recues.try_recv(), Ok(Demande::Actualiser));
                                (fenetre, recues, resultats)
                            }

                            fn lire() -> Tache {
                                Tache { id: 7, titre: "Lire".to_string(), faite: false }
                            }

                            #[test]
                            fn cocher_envoie_une_demande() {
                                let (mut fenetre, recues, resultats) = ouvrir();
                                resultats.send(Ok(vec![lire()])).unwrap();
                                fenetre.run();
                                fenetre.get_by_label("Lire").click();
                                fenetre.run();
                                assert_eq!(recues.try_recv(), Ok(Demande::Cocher { id: 7, faite: true }));
                            }

                            #[test]
                            fn un_titre_vide_n_est_pas_envoye() {
                                let (mut fenetre, recues, _resultats) = ouvrir();
                                fenetre.state_mut().saisie = "   ".to_string();
                                fenetre.get_by_label("Ajouter").click();
                                fenetre.run();
                                assert!(recues.try_recv().is_err());

                                fenetre.state_mut().saisie = " Courir ".to_string();
                                fenetre.get_by_label("Ajouter").click();
                                fenetre.run();
                                assert_eq!(recues.try_recv(), Ok(Demande::Ajouter("Courir".to_string())));
                            }

                            #[test]
                            fn une_erreur_garde_les_taches_affichees() {
                                let (mut fenetre, _recues, resultats) = ouvrir();
                                resultats.send(Ok(vec![lire()])).unwrap();
                                resultats.send(Err("API injoignable".to_string())).unwrap();
                                fenetre.run();
                                fenetre.get_by_label("API injoignable");
                                fenetre.get_by_label("Lire");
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
                        test result: ok. 3 passed; 0 failed; 1 ignored
                        """.trimIndent(),
                ),
                Block.Tip(
                    "Un contrôle offert",
                    "Retire `labelled_by` et relance : les tests échouent, car egui_kittest vérifie aussi que chaque champ a un nom lisible par un lecteur d'écran.",
                ),
                Block.Tip(
                    "L'architecture paie",
                    "Séparer l'interface du réseau évitait de figer la fenêtre. Cela permet aussi de tester chaque moitié sans l'autre.",
                ),
            ),
        ),
        Lesson(
            id = "p4-l7",
            title = "Créer l'exécutable",
            goal = "Produire un programme à distribuer, sans cargo ni terminal.",
            pdfSection = null,
            blocks = listOf(
                Block.P("Sous Windows, un programme Rust ouvre aussi une console noire. Cette ligne, à mettre **tout en haut** de `src/main.rs`, la supprime dans la version finale :"),
                Block.FileEdit(
                    path = "src/main.rs",
                    text = """
                        |#![cfg_attr(not(debug_assertions), windows_subsystem = "windows")]
                        |
                        |mod application;
                        """.trimMargin(),
                    action = FileAction.Replace("""
                        |mod application;
                        """.trimMargin()),
                ),
                Block.P("Et ce réglage allège l'exécutable en retirant les informations de débogage :"),
                Block.FileEdit(
                    path = "Cargo.toml",
                    text = """
                        [profile.release]
                        strip = true
                        """.trimIndent(),
                    action = FileAction.Append,
                ),
                Block.Shell(
                    command = """
                        cargo build --release
                        ls target/release/taches-bureau
                        """.trimIndent(),
                    output = """
                        target/release/taches-bureau
                        """.trimIndent(),
                ),
                Block.P("Sous Windows, le fichier s'appelle `taches-bureau.exe`. Il se suffit à lui-même : copie-le où tu veux et lance-le d'un double-clic."),
                Block.P("Sous macOS, on distribue plutôt une application `.app`, avec son icône. `cargo-bundle` la fabrique :"),
                Block.Shell(
                    command = """
                        cargo install cargo-bundle
                        cargo bundle --release
                        """.trimIndent(),
                    kind = ShellKind.Install,
                ),
                Block.Warn(
                    "Un exécutable par système",
                    "Compile sur Windows pour Windows, sur macOS pour macOS. GitHub Actions peut le faire pour les trois systèmes à chaque version. Sans signature payante, Windows et macOS avertiront l'utilisateur au premier lancement.",
                ),
                Block.Tip(
                    "Tu as fait le tour",
                    "Un outil en ligne de commande, une API, un site et une application de bureau : tu as construit un système complet en Rust. Choisis maintenant un problème **à toi** et recommence.",
                ),
            ),
        ),
    ),
    exercises = listOf(
        Exercise.Choice(
            id = "p4-e1",
            title = "Le mode immédiat",
            prompt = "Avec egui, quand le code de l'interface s'exécute-t-il ?",
            explanation = "Tout est redessiné à partir de l'état. C'est pour cela qu'un calcul long ou un appel réseau à cet endroit fige la fenêtre.",
            options = listOf(
                "À chaque image dessinée",
                "Une seule fois, au lancement",
                "Seulement quand un bouton est cliqué",
                "Dans un thread séparé",
            ),
            correct = 0,
        ),
        Exercise.WriteCode(
            id = "p4-e2",
            title = "Un thread de travail",
            prompt = "Complète le thread : pour chaque nombre reçu dans `a_traiter`, envoie son double dans `resultats`.",
            explanation = "La boucle `for` sur un Receiver attend les messages et s'arrête quand l'émetteur est détruit, ici avec `drop`.",
            starter = "use std::{sync::mpsc::channel, thread};\n\nfn main() {\n    let (demandes, a_traiter) = channel::<i32>();\n    let (resultats, reponses) = channel();\n    thread::spawn(move || {\n        \n    });\n    demandes.send(4).unwrap();\n    demandes.send(10).unwrap();\n    drop(demandes);\n    for reponse in reponses {\n        println!(\"{reponse}\");\n    }\n}\n",
            expectedStdout = "8\n20",
            hint = "`for n in a_traiter { … }`, avec `resultats.send(n * 2).unwrap();` à l'intérieur.",
            solution = """
                use std::{sync::mpsc::channel, thread};

                fn main() {
                    let (demandes, a_traiter) = channel::<i32>();
                    let (resultats, reponses) = channel();
                    thread::spawn(move || {
                        for n in a_traiter {
                            resultats.send(n * 2).unwrap();
                        }
                    });
                    demandes.send(4).unwrap();
                    demandes.send(10).unwrap();
                    drop(demandes);
                    for reponse in reponses {
                        println!("{reponse}");
                    }
                }
            """.trimIndent(),
        ),
        Exercise.FillBlanks(
            id = "p4-e3",
            title = "Recevoir sans attendre",
            prompt = "Complète la méthode qui lit un message **sans bloquer** la fenêtre.",
            explanation = "`recv` attend un message, `try_recv` rend la main tout de suite, avec une erreur s'il n'y a rien.",
            template = "while let Ok(reponse) = self.reponses.___() {\n    self.appliquer(reponse);\n}",
            answers = listOf(listOf("try_recv")),
        ),
        Exercise.Predict(
            id = "p4-e4",
            title = "Rien à recevoir",
            prompt = "Qu'affiche ce programme ? Écris la sortie exacte.",
            explanation = "Le premier `try_recv` trouve 1. Le second ne trouve rien et renvoie Err, sans attendre.",
            code = """
                use std::sync::mpsc::channel;

                fn main() {
                    let (envoi, reception) = channel();
                    envoi.send(1).unwrap();
                    println!("{:?}", reception.try_recv().ok());
                    println!("{:?}", reception.try_recv().ok());
                }
            """.trimIndent(),
            expected = "Some(1)\nNone",
        ),
        Exercise.Choice(
            id = "p4-e5",
            title = "Demander un nouveau dessin",
            prompt = "Pourquoi le thread réseau appelle-t-il `ctx.request_repaint()` ?",
            explanation = "egui se met en veille quand rien ne bouge, pour économiser la batterie. Il faut le réveiller quand une réponse arrive.",
            options = listOf(
                "Pour qu'egui affiche la réponse sans attendre une action de l'utilisateur",
                "Pour fermer la connexion au serveur",
                "Pour vider le channel",
                "Pour changer de thème",
            ),
            correct = 0,
        ),
    ),
)
