package com.flexina.rustlearn.data

val Project02Api = Chapter(
    id = "p2",
    title = "Projet 2 · API REST",
    subtitle = "Les tâches sur le réseau, avec axum, SQLite et un accès protégé.",
    pdfSection = null,
    lessons = listOf(
        Lesson(
            id = "p2-l1",
            title = "Un premier serveur",
            goal = "Répondre à une requête HTTP avec axum.",
            pdfSection = null,
            blocks = listOf(
                Block.P("Une **API** est un programme qui attend des requêtes et répond des données, ici en JSON. Un site, une app mobile ou un logiciel PC pourront ensuite s'en servir. Tu vas exposer les tâches du projet 1 sur le réseau."),
                Block.Shell(
                    command = """
                        cargo new taches-api
                        cd taches-api
                        cargo add axum@0.8
                        cargo add tokio@1 --features full
                        """.trimIndent(),
                ),
                Block.P("`axum` gère le HTTP, `tokio` est l'exécuteur asynchrone qui fait tourner le tout."),
                Block.FileEdit(
                    path = "src/main.rs",
                    text = """
                        use axum::{routing::get, Router};

                        #[tokio::main]
                        async fn main() {
                            let app = Router::new().route("/sante", get(sante));

                            let ecoute = tokio::net::TcpListener::bind("127.0.0.1:3000").await.unwrap();
                            println!("API démarrée sur http://127.0.0.1:3000");
                            axum::serve(ecoute, app).await.unwrap();
                        }

                        async fn sante() -> &'static str {
                            "ok"
                        }
                        """.trimIndent(),
                    action = FileAction.Write,
                ),
                Block.P("Le `Router` associe une **adresse** et une **méthode** (ici GET) à une fonction async, appelée handler. Lance le serveur : il occupe le terminal jusqu'à ce que tu l'arrêtes avec Ctrl+C."),
                Block.Shell(
                    command = """
                        cargo run
                        """.trimIndent(),
                    kind = ShellKind.Server,
                ),
                Block.P("Ouvre un **second terminal** pour l'interroger, ou va sur cette adresse dans ton navigateur :"),
                Block.Shell(
                    command = """
                        curl -s http://127.0.0.1:3000/sante
                        """.trimIndent(),
                    output = """
                        ok
                        """.trimIndent(),
                ),
                Block.Warn(
                    "À chaque modification",
                    "Le serveur ne se recharge pas tout seul : arrête-le avec Ctrl+C, puis relance `cargo run`.",
                ),
            ),
        ),
        Lesson(
            id = "p2-l2",
            title = "Renvoyer du JSON",
            goal = "Partager des données entre les requêtes et les convertir en JSON.",
            pdfSection = null,
            blocks = listOf(
                Block.Shell(
                    command = """
                        cargo add serde@1 --features derive
                        """.trimIndent(),
                ),
                Block.FileEdit(
                    path = "src/modele.rs",
                    text = """
                        use serde::Serialize;

                        #[derive(Debug, Clone, Serialize)]
                        pub struct Tache {
                            pub id: i64,
                            pub titre: String,
                            pub faite: bool,
                        }
                        """.trimIndent(),
                    action = FileAction.Write,
                ),
                Block.P("Plusieurs requêtes arrivent en même temps, peut-être sur des threads différents. L'état partagé est donc dans un `Arc<Mutex<…>>`, vu au chapitre 17. axum le donne aux handlers qui déclarent un paramètre `State`."),
                Block.FileEdit(
                    path = "src/main.rs",
                    text = """
                        mod modele;

                        use axum::{extract::State, routing::get, Json, Router};
                        use modele::Tache;
                        use std::sync::{Arc, Mutex};

                        type Etat = Arc<Mutex<Vec<Tache>>>;

                        #[tokio::main]
                        async fn main() {
                            let exemple = Tache { id: 1, titre: "Apprendre axum".to_string(), faite: false };
                            let etat: Etat = Arc::new(Mutex::new(vec![exemple]));

                            let app = Router::new()
                                .route("/sante", get(sante))
                                .route("/taches", get(lister))
                                .with_state(etat);

                            let ecoute = tokio::net::TcpListener::bind("127.0.0.1:3000").await.unwrap();
                            println!("API démarrée sur http://127.0.0.1:3000");
                            axum::serve(ecoute, app).await.unwrap();
                        }

                        async fn sante() -> &'static str {
                            "ok"
                        }

                        async fn lister(State(etat): State<Etat>) -> Json<Vec<Tache>> {
                            let taches = etat.lock().unwrap();
                            Json(taches.clone())
                        }
                        """.trimIndent(),
                    action = FileAction.Write,
                ),
                Block.Shell(
                    command = """
                        cargo run
                        """.trimIndent(),
                    kind = ShellKind.Server,
                ),
                Block.Shell(
                    command = """
                        curl -s http://127.0.0.1:3000/taches
                        """.trimIndent(),
                    output = """
                        [{"id":1,"titre":"Apprendre axum","faite":false}]
                        """.trimIndent(),
                ),
                Block.Tip(
                    "Le type dit tout",
                    "`Json<Vec<Tache>>` en retour suffit : axum convertit en JSON et ajoute l'en-tête `Content-Type`.",
                ),
            ),
        ),
        Lesson(
            id = "p2-l3",
            title = "Créer une tâche",
            goal = "Recevoir du JSON avec POST et répondre 201.",
            pdfSection = null,
            blocks = listOf(
                Block.P("On ne fait pas envoyer l'`id` ni `faite` par le client : c'est au serveur de les choisir. D'où un second type, réservé à la création."),
                Block.FileEdit(
                    path = "src/modele.rs",
                    text = """
                        use serde::{Deserialize, Serialize};

                        #[derive(Debug, Clone, Serialize)]
                        pub struct Tache {
                            pub id: i64,
                            pub titre: String,
                            pub faite: bool,
                        }

                        #[derive(Debug, Deserialize)]
                        pub struct NouvelleTache {
                            pub titre: String,
                        }
                        """.trimIndent(),
                    action = FileAction.Write,
                ),
                Block.P("Les handlers partent dans leur propre module, pour garder un `main.rs` court :"),
                Block.FileEdit(
                    path = "src/routes.rs",
                    text = """
                        use crate::modele::{NouvelleTache, Tache};
                        use axum::{extract::State, http::StatusCode, routing::get, Json, Router};
                        use std::sync::{Arc, Mutex};

                        pub type Etat = Arc<Mutex<Vec<Tache>>>;

                        pub fn application(etat: Etat) -> Router {
                            Router::new()
                                .route("/sante", get(sante))
                                .route("/taches", get(lister).post(creer))
                                .with_state(etat)
                        }

                        async fn sante() -> &'static str {
                            "ok"
                        }

                        async fn lister(State(etat): State<Etat>) -> Json<Vec<Tache>> {
                            let taches = etat.lock().unwrap();
                            Json(taches.clone())
                        }

                        async fn creer(
                            State(etat): State<Etat>,
                            Json(nouvelle): Json<NouvelleTache>,
                        ) -> (StatusCode, Json<Tache>) {
                            let mut taches = etat.lock().unwrap();
                            let id = taches.iter().map(|t| t.id).max().unwrap_or(0) + 1;
                            let tache = Tache { id, titre: nouvelle.titre, faite: false };
                            taches.push(tache.clone());
                            (StatusCode::CREATED, Json(tache))
                        }
                        """.trimIndent(),
                    action = FileAction.Write,
                ),
                Block.FileEdit(
                    path = "src/main.rs",
                    text = """
                        mod modele;
                        mod routes;

                        use std::sync::{Arc, Mutex};

                        #[tokio::main]
                        async fn main() {
                            let app = routes::application(Arc::new(Mutex::new(Vec::new())));

                            let ecoute = tokio::net::TcpListener::bind("127.0.0.1:3000").await.unwrap();
                            println!("API démarrée sur http://127.0.0.1:3000");
                            axum::serve(ecoute, app).await.unwrap();
                        }
                        """.trimIndent(),
                    action = FileAction.Write,
                ),
                Block.Shell(
                    command = """
                        cargo run
                        """.trimIndent(),
                    kind = ShellKind.Server,
                ),
                Block.P("`-i` affiche aussi le statut et les en-têtes de la réponse, et `--json` envoie un corps JSON en POST :"),
                Block.Shell(
                    command = """
                        curl -s -i --json '{"titre":"Acheter du pain"}' http://127.0.0.1:3000/taches
                        """.trimIndent(),
                    output = """
                        HTTP/1.1 201 Created
                        {"id":1,"titre":"Acheter du pain","faite":false}
                        """.trimIndent(),
                ),
                Block.Warn(
                    "Json doit être le dernier paramètre",
                    "Le corps d'une requête ne se lit qu'une fois : l'extracteur qui le consomme (`Json`) se place toujours en dernier. Sinon, l'erreur de compilation parle d'un trait `Handler` non implémenté.",
                ),
            ),
        ),
        Lesson(
            id = "p2-l4",
            title = "Des erreurs claires",
            goal = "Répondre 404 ou 400 avec un message JSON.",
            pdfSection = null,
            blocks = listOf(
                Block.P("Une bonne API explique ce qui ne va pas, toujours sous la même forme. On crée un type d'erreur que axum sait transformer en réponse :"),
                Block.FileEdit(
                    path = "src/erreur.rs",
                    text = """
                        use axum::{
                            http::StatusCode,
                            response::{IntoResponse, Response},
                            Json,
                        };
                        use serde::Serialize;

                        #[derive(Debug)]
                        pub enum ApiErreur {
                            Introuvable,
                            Invalide(&'static str),
                        }

                        #[derive(Serialize)]
                        struct Corps {
                            erreur: &'static str,
                        }

                        impl IntoResponse for ApiErreur {
                            fn into_response(self) -> Response {
                                let (statut, erreur) = match self {
                                    ApiErreur::Introuvable => (StatusCode::NOT_FOUND, "tâche introuvable"),
                                    ApiErreur::Invalide(raison) => (StatusCode::BAD_REQUEST, raison),
                                };
                                (statut, Json(Corps { erreur })).into_response()
                            }
                        }
                        """.trimIndent(),
                    action = FileAction.Write,
                ),
                Block.P("Un handler peut alors renvoyer `Result<_, ApiErreur>`. On en profite pour ajouter la lecture d'une seule tâche : `{id}` dans l'adresse est récupéré par `Path`."),
                Block.FileEdit(
                    path = "src/routes.rs",
                    text = """
                        use crate::{
                            erreur::ApiErreur,
                            modele::{NouvelleTache, Tache},
                        };
                        use axum::{
                            extract::{Path, State},
                            http::StatusCode,
                            routing::get,
                            Json, Router,
                        };
                        use std::sync::{Arc, Mutex};

                        pub type Etat = Arc<Mutex<Vec<Tache>>>;

                        pub fn application(etat: Etat) -> Router {
                            Router::new()
                                .route("/sante", get(sante))
                                .route("/taches", get(lister).post(creer))
                                .route("/taches/{id}", get(lire))
                                .with_state(etat)
                        }

                        async fn sante() -> &'static str {
                            "ok"
                        }

                        async fn lister(State(etat): State<Etat>) -> Json<Vec<Tache>> {
                            let taches = etat.lock().unwrap();
                            Json(taches.clone())
                        }

                        async fn lire(
                            State(etat): State<Etat>,
                            Path(id): Path<i64>,
                        ) -> Result<Json<Tache>, ApiErreur> {
                            let taches = etat.lock().unwrap();
                            let tache = taches.iter().find(|t| t.id == id).ok_or(ApiErreur::Introuvable)?;
                            Ok(Json(tache.clone()))
                        }

                        async fn creer(
                            State(etat): State<Etat>,
                            Json(nouvelle): Json<NouvelleTache>,
                        ) -> Result<(StatusCode, Json<Tache>), ApiErreur> {
                            let titre = titre_valide(&nouvelle.titre)?;
                            let mut taches = etat.lock().unwrap();
                            let id = taches.iter().map(|t| t.id).max().unwrap_or(0) + 1;
                            let tache = Tache { id, titre, faite: false };
                            taches.push(tache.clone());
                            Ok((StatusCode::CREATED, Json(tache)))
                        }

                        fn titre_valide(titre: &str) -> Result<String, ApiErreur> {
                            let titre = titre.trim();
                            if titre.is_empty() {
                                return Err(ApiErreur::Invalide("le titre est vide"));
                            }
                            if titre.chars().count() > 200 {
                                return Err(ApiErreur::Invalide("le titre dépasse 200 caractères"));
                            }
                            Ok(titre.to_string())
                        }
                        """.trimIndent(),
                    action = FileAction.Write,
                ),
                Block.P("Déclare le nouveau module dans `src/main.rs` :"),
                Block.FileEdit(
                    path = "src/main.rs",
                    text = """
                        |mod erreur;
                        |mod modele;
                        """.trimMargin(),
                    action = FileAction.Replace("""
                        |mod modele;
                        """.trimMargin()),
                ),
                Block.Shell(
                    command = """
                        cargo run
                        """.trimIndent(),
                    kind = ShellKind.Server,
                ),
                Block.Shell(
                    command = """
                        curl -s -i http://127.0.0.1:3000/taches/99
                        """.trimIndent(),
                    output = """
                        HTTP/1.1 404 Not Found
                        {"erreur":"tâche introuvable"}
                        """.trimIndent(),
                ),
                Block.Shell(
                    command = """
                        curl -s -i --json '{"titre":"  "}' http://127.0.0.1:3000/taches
                        """.trimIndent(),
                    output = """
                        HTTP/1.1 400 Bad Request
                        {"erreur":"le titre est vide"}
                        """.trimIndent(),
                ),
                Block.Tip(
                    "Ne fais jamais confiance au client",
                    "Même si ton site vérifie le formulaire, n'importe qui peut appeler l'API avec curl. La validation qui compte est celle du serveur.",
                ),
            ),
        ),
        Lesson(
            id = "p2-l5",
            title = "Une base de données",
            goal = "Conserver les tâches dans SQLite avec sqlx.",
            pdfSection = null,
            blocks = listOf(
                Block.P("Pour l'instant, tout disparaît quand le serveur s'arrête. SQLite est une base complète dans un simple fichier, sans rien à installer."),
                Block.Shell(
                    command = """
                        cargo add sqlx@0.9 --no-default-features --features runtime-tokio,sqlite,derive
                        """.trimIndent(),
                ),
                Block.P("`FromRow` permet à sqlx de remplir une `Tache` depuis une ligne de la table :"),
                Block.FileEdit(
                    path = "src/modele.rs",
                    text = """
                        use serde::{Deserialize, Serialize};
                        use sqlx::FromRow;

                        #[derive(Debug, Clone, Serialize, FromRow)]
                        pub struct Tache {
                            pub id: i64,
                            pub titre: String,
                            pub faite: bool,
                        }

                        #[derive(Debug, Deserialize)]
                        pub struct NouvelleTache {
                            pub titre: String,
                        }
                        """.trimIndent(),
                    action = FileAction.Write,
                ),
                Block.FileEdit(
                    path = "src/base.rs",
                    text = """
                        use sqlx::sqlite::{SqliteConnectOptions, SqlitePool, SqlitePoolOptions};
                        use std::str::FromStr;

                        pub async fn ouvrir(url: &str) -> Result<SqlitePool, sqlx::Error> {
                            let options = SqliteConnectOptions::from_str(url)?.create_if_missing(true);
                            // Une seule connexion : largement assez ici, et indispensable
                            // pour une base en mémoire, qui n'existe que dans sa connexion.
                            let base = SqlitePoolOptions::new()
                                .max_connections(1)
                                .connect_with(options)
                                .await?;

                            sqlx::query(
                                "CREATE TABLE IF NOT EXISTS taches (
                                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                                    titre TEXT NOT NULL,
                                    faite BOOLEAN NOT NULL DEFAULT FALSE
                                )",
                            )
                            .execute(&base)
                            .await?;

                            Ok(base)
                        }
                        """.trimIndent(),
                    action = FileAction.Write,
                ),
                Block.P("Une panne de base ne doit pas révéler de détails internes : on les écrit dans le terminal, et le client reçoit une erreur 500 neutre."),
                Block.FileEdit(
                    path = "src/erreur.rs",
                    text = """
                        use axum::{
                            http::StatusCode,
                            response::{IntoResponse, Response},
                            Json,
                        };
                        use serde::Serialize;

                        #[derive(Debug)]
                        pub enum ApiErreur {
                            Introuvable,
                            Invalide(&'static str),
                            Interne(sqlx::Error),
                        }

                        impl From<sqlx::Error> for ApiErreur {
                            fn from(erreur: sqlx::Error) -> Self {
                                ApiErreur::Interne(erreur)
                            }
                        }

                        #[derive(Serialize)]
                        struct Corps {
                            erreur: &'static str,
                        }

                        impl IntoResponse for ApiErreur {
                            fn into_response(self) -> Response {
                                let (statut, erreur) = match self {
                                    ApiErreur::Introuvable => (StatusCode::NOT_FOUND, "tâche introuvable"),
                                    ApiErreur::Invalide(raison) => (StatusCode::BAD_REQUEST, raison),
                                    ApiErreur::Interne(detail) => {
                                        eprintln!("Erreur de base de données : {detail}");
                                        (StatusCode::INTERNAL_SERVER_ERROR, "erreur interne")
                                    }
                                };
                                (statut, Json(Corps { erreur })).into_response()
                            }
                        }
                        """.trimIndent(),
                    action = FileAction.Write,
                ),
                Block.P("L'état devient la base elle-même. Plus besoin de `Mutex` : `SqlitePool` est fait pour être partagé."),
                Block.FileEdit(
                    path = "src/routes.rs",
                    text = """
                        use crate::{
                            erreur::ApiErreur,
                            modele::{NouvelleTache, Tache},
                        };
                        use axum::{
                            extract::{Path, State},
                            http::StatusCode,
                            routing::get,
                            Json, Router,
                        };
                        use sqlx::SqlitePool;

                        pub fn application(base: SqlitePool) -> Router {
                            Router::new()
                                .route("/sante", get(sante))
                                .route("/taches", get(lister).post(creer))
                                .route("/taches/{id}", get(lire))
                                .with_state(base)
                        }

                        async fn sante() -> &'static str {
                            "ok"
                        }

                        async fn lister(State(base): State<SqlitePool>) -> Result<Json<Vec<Tache>>, ApiErreur> {
                            let taches = sqlx::query_as("SELECT id, titre, faite FROM taches ORDER BY id")
                                .fetch_all(&base)
                                .await?;
                            Ok(Json(taches))
                        }

                        async fn lire(
                            State(base): State<SqlitePool>,
                            Path(id): Path<i64>,
                        ) -> Result<Json<Tache>, ApiErreur> {
                            let tache = sqlx::query_as("SELECT id, titre, faite FROM taches WHERE id = ?")
                                .bind(id)
                                .fetch_optional(&base)
                                .await?;
                            tache.map(Json).ok_or(ApiErreur::Introuvable)
                        }

                        async fn creer(
                            State(base): State<SqlitePool>,
                            Json(nouvelle): Json<NouvelleTache>,
                        ) -> Result<(StatusCode, Json<Tache>), ApiErreur> {
                            let titre = titre_valide(&nouvelle.titre)?;
                            let tache = sqlx::query_as("INSERT INTO taches (titre) VALUES (?) RETURNING id, titre, faite")
                                .bind(titre)
                                .fetch_one(&base)
                                .await?;
                            Ok((StatusCode::CREATED, Json(tache)))
                        }

                        fn titre_valide(titre: &str) -> Result<String, ApiErreur> {
                            let titre = titre.trim();
                            if titre.is_empty() {
                                return Err(ApiErreur::Invalide("le titre est vide"));
                            }
                            if titre.chars().count() > 200 {
                                return Err(ApiErreur::Invalide("le titre dépasse 200 caractères"));
                            }
                            Ok(titre.to_string())
                        }
                        """.trimIndent(),
                    action = FileAction.Write,
                ),
                Block.FileEdit(
                    path = "src/main.rs",
                    text = """
                        mod base;
                        mod erreur;
                        mod modele;
                        mod routes;

                        #[tokio::main]
                        async fn main() {
                            let base = base::ouvrir("sqlite:taches.db").await.expect("base inaccessible");
                            let app = routes::application(base);

                            let ecoute = tokio::net::TcpListener::bind("127.0.0.1:3000").await.unwrap();
                            println!("API démarrée sur http://127.0.0.1:3000");
                            axum::serve(ecoute, app).await.unwrap();
                        }
                        """.trimIndent(),
                    action = FileAction.Write,
                ),
                Block.Shell(
                    command = """
                        cargo run
                        """.trimIndent(),
                    kind = ShellKind.Server,
                ),
                Block.Shell(
                    command = """
                        curl -s --json '{"titre":"Survivre au redémarrage"}' http://127.0.0.1:3000/taches
                        """.trimIndent(),
                    output = """
                        {"id":1,"titre":"Survivre au redémarrage","faite":false}
                        """.trimIndent(),
                ),
                Block.P("Arrête le serveur, relance-le, puis demande `/taches` : la tâche est toujours là."),
                Block.Warn(
                    "Jamais de format! dans une requête SQL",
                    "Le `?` suivi de `bind` transmet la valeur **à part** de la requête. Coller le texte avec `format!` laisserait un utilisateur glisser son propre SQL : c'est l'injection SQL.",
                ),
            ),
        ),
        Lesson(
            id = "p2-l6",
            title = "Modifier et supprimer",
            goal = "Compléter l'API avec PATCH et DELETE.",
            pdfSection = null,
            blocks = listOf(
                Block.P("`PATCH` modifie une partie d'une ressource. Les champs sont donc des `Option` : un champ absent du JSON reste inchangé. Ajoute ce type à la fin de `src/modele.rs` :"),
                Block.FileEdit(
                    path = "src/modele.rs",
                    text = """
                        #[derive(Debug, Deserialize)]
                        pub struct ModificationTache {
                            pub titre: Option<String>,
                            pub faite: Option<bool>,
                        }
                        """.trimIndent(),
                    action = FileAction.Append,
                ),
                Block.P("Dans `src/routes.rs`, mets à jour l'import et la route :"),
                Block.FileEdit(
                    path = "src/routes.rs",
                    text = """
                        |    modele::{ModificationTache, NouvelleTache, Tache},
                        """.trimMargin(),
                    action = FileAction.Replace("""
                        |    modele::{NouvelleTache, Tache},
                        """.trimMargin()),
                ),
                Block.FileEdit(
                    path = "src/routes.rs",
                    text = """
                        |        .route("/taches/{id}", get(lire).patch(modifier).delete(supprimer))
                        """.trimMargin(),
                    action = FileAction.Replace("""
                        |        .route("/taches/{id}", get(lire))
                        """.trimMargin()),
                ),
                Block.P("Puis ajoute les deux handlers à la fin du fichier :"),
                Block.FileEdit(
                    path = "src/routes.rs",
                    text = """
                        async fn modifier(
                            State(base): State<SqlitePool>,
                            Path(id): Path<i64>,
                            Json(modification): Json<ModificationTache>,
                        ) -> Result<Json<Tache>, ApiErreur> {
                            let titre = match modification.titre {
                                Some(titre) => Some(titre_valide(&titre)?),
                                None => None,
                            };
                            // COALESCE garde l'ancienne valeur quand la nouvelle est absente.
                            let tache = sqlx::query_as(
                                "UPDATE taches SET titre = COALESCE(?, titre), faite = COALESCE(?, faite)
                                 WHERE id = ? RETURNING id, titre, faite",
                            )
                            .bind(titre)
                            .bind(modification.faite)
                            .bind(id)
                            .fetch_optional(&base)
                            .await?;
                            tache.map(Json).ok_or(ApiErreur::Introuvable)
                        }

                        async fn supprimer(
                            State(base): State<SqlitePool>,
                            Path(id): Path<i64>,
                        ) -> Result<StatusCode, ApiErreur> {
                            let resultat = sqlx::query("DELETE FROM taches WHERE id = ?")
                                .bind(id)
                                .execute(&base)
                                .await?;
                            if resultat.rows_affected() == 0 {
                                return Err(ApiErreur::Introuvable);
                            }
                            Ok(StatusCode::NO_CONTENT)
                        }
                        """.trimIndent(),
                    action = FileAction.Append,
                ),
                Block.Shell(
                    command = """
                        cargo run
                        """.trimIndent(),
                    kind = ShellKind.Server,
                ),
                Block.Shell(
                    command = """
                        curl -s -X PATCH --json '{"faite":true}' http://127.0.0.1:3000/taches/1
                        """.trimIndent(),
                    output = """
                        {"id":1,"titre":"Survivre au redémarrage","faite":true}
                        """.trimIndent(),
                ),
                Block.Shell(
                    command = """
                        curl -s -i -X DELETE http://127.0.0.1:3000/taches/1
                        """.trimIndent(),
                    output = """
                        HTTP/1.1 204 No Content
                        """.trimIndent(),
                ),
                Block.Tip(
                    "Tu as un CRUD complet",
                    "Create, Read, Update, Delete : la plupart des API sont des variations de ces quatre opérations.",
                ),
            ),
        ),
        Lesson(
            id = "p2-l7",
            title = "Protéger l'accès",
            goal = "Exiger un jeton secret avec un middleware.",
            pdfSection = null,
            blocks = listOf(
                Block.P("Un **middleware** s'exécute avant les handlers. Celui-ci vérifie l'en-tête `Authorization` ; sans le bon jeton, la requête n'atteint jamais tes routes."),
                Block.FileEdit(
                    path = "src/auth.rs",
                    text = """
                        use crate::erreur::ApiErreur;
                        use axum::{
                            extract::{Request, State},
                            http::header::AUTHORIZATION,
                            middleware::Next,
                            response::Response,
                        };
                        use std::sync::Arc;

                        pub async fn exiger_jeton(
                            State(attendu): State<Arc<str>>,
                            requete: Request,
                            suite: Next,
                        ) -> Result<Response, ApiErreur> {
                            let recu = requete
                                .headers()
                                .get(AUTHORIZATION)
                                .and_then(|valeur| valeur.to_str().ok())
                                .and_then(|valeur| valeur.strip_prefix("Bearer "));

                            if recu != Some(&*attendu) {
                                return Err(ApiErreur::NonAutorise);
                            }
                            Ok(suite.run(requete).await)
                        }
                        """.trimIndent(),
                    action = FileAction.Write,
                ),
                Block.P("Ajoute le nouveau cas dans `src/erreur.rs`, à deux endroits :"),
                Block.FileEdit(
                    path = "src/erreur.rs",
                    text = """
                        |    Introuvable,
                        |    NonAutorise,
                        |    Invalide(&'static str),
                        """.trimMargin(),
                    action = FileAction.Replace("""
                        |    Introuvable,
                        |    Invalide(&'static str),
                        """.trimMargin()),
                ),
                Block.FileEdit(
                    path = "src/erreur.rs",
                    text = """
                        |            ApiErreur::NonAutorise => (StatusCode::UNAUTHORIZED, "jeton absent ou invalide"),
                        |            ApiErreur::Invalide(raison) =>
                        """.trimMargin(),
                    action = FileAction.Replace("""
                        |            ApiErreur::Invalide(raison) =>
                        """.trimMargin()),
                ),
                Block.P("Dans `src/routes.rs`, le jeton protège les tâches, mais `/sante` reste publique :"),
                Block.FileEdit(
                    path = "src/routes.rs",
                    text = """
                        |pub fn application(base: SqlitePool, jeton: &str) -> Router {
                        |    let protegees = Router::new()
                        |        .route("/taches", get(lister).post(creer))
                        |        .route("/taches/{id}", get(lire).patch(modifier).delete(supprimer))
                        |        .route_layer(from_fn_with_state(Arc::from(jeton), exiger_jeton))
                        |        .with_state(base);
                        |
                        |    Router::new().route("/sante", get(sante)).merge(protegees)
                        |}
                        """.trimMargin(),
                    action = FileAction.Replace("""
                        |pub fn application(base: SqlitePool) -> Router {
                        |    Router::new()
                        |        .route("/sante", get(sante))
                        |        .route("/taches", get(lister).post(creer))
                        |        .route("/taches/{id}", get(lire).patch(modifier).delete(supprimer))
                        |        .with_state(base)
                        |}
                        """.trimMargin()),
                ),
                Block.FileEdit(
                    path = "src/routes.rs",
                    text = """
                        |use crate::{
                        |    auth::exiger_jeton,
                        |    erreur::ApiErreur,
                        """.trimMargin(),
                    action = FileAction.Replace("""
                        |use crate::{
                        |    erreur::ApiErreur,
                        """.trimMargin()),
                ),
                Block.FileEdit(
                    path = "src/routes.rs",
                    text = """
                        |    http::StatusCode,
                        |    middleware::from_fn_with_state,
                        |    routing::get,
                        |    Json, Router,
                        |};
                        |use sqlx::SqlitePool;
                        |use std::sync::Arc;
                        """.trimMargin(),
                    action = FileAction.Replace("""
                        |    http::StatusCode,
                        |    routing::get,
                        |    Json, Router,
                        |};
                        |use sqlx::SqlitePool;
                        """.trimMargin()),
                ),
                Block.P("Le jeton vient d'une variable d'environnement. S'il manque, le serveur refuse de démarrer plutôt que de rester ouvert à tous :"),
                Block.FileEdit(
                    path = "src/main.rs",
                    text = """
                        mod auth;
                        mod base;
                        mod erreur;
                        mod modele;
                        mod routes;

                        #[tokio::main]
                        async fn main() {
                            let jeton = std::env::var("API_JETON").expect("définis la variable API_JETON");
                            assert!(!jeton.is_empty(), "API_JETON est vide");

                            let base = base::ouvrir("sqlite:taches.db").await.expect("base inaccessible");
                            let app = routes::application(base, &jeton);

                            let ecoute = tokio::net::TcpListener::bind("127.0.0.1:3000").await.unwrap();
                            println!("API démarrée sur http://127.0.0.1:3000");
                            axum::serve(ecoute, app).await.unwrap();
                        }
                        """.trimIndent(),
                    action = FileAction.Write,
                ),
                Block.Shell(
                    command = """
                        API_JETON=secret cargo run
                        """.trimIndent(),
                    kind = ShellKind.Server,
                ),
                Block.Shell(
                    command = """
                        curl -s -i http://127.0.0.1:3000/taches
                        """.trimIndent(),
                    output = """
                        HTTP/1.1 401 Unauthorized
                        {"erreur":"jeton absent ou invalide"}
                        """.trimIndent(),
                ),
                Block.Shell(
                    command = """
                        curl -s -i -H "Authorization: Bearer secret" http://127.0.0.1:3000/taches
                        """.trimIndent(),
                    output = """
                        HTTP/1.1 200 OK
                        []
                        """.trimIndent(),
                ),
                Block.Warn(
                    "Un secret ne va jamais dans le code",
                    "Écrit dans un fichier source, il finirait dans l'historique Git. Pour de vrais utilisateurs, il faudra aussi des comptes avec des mots de passe hachés (crate `argon2`) ; un jeton unique convient à une API personnelle.",
                ),
            ),
        ),
        Lesson(
            id = "p2-l8",
            title = "Tester l'API",
            goal = "Envoyer de fausses requêtes au routeur, sans ouvrir de port.",
            pdfSection = null,
            blocks = listOf(
                Block.P("Un `Router` axum est un service : on lui donne une requête, il rend une réponse. `oneshot`, fourni par `tower`, fait exactement cela. Avec une base en mémoire, chaque test part de zéro."),
                Block.Shell(
                    command = """
                        cargo add --dev tower@0.5 --features util
                        cargo add --dev serde_json@1
                        """.trimIndent(),
                ),
                Block.FileEdit(
                    path = "src/tests.rs",
                    text = """
                        use crate::{base, routes};
                        use axum::{
                            body::{to_bytes, Body},
                            http::{Request, StatusCode},
                            Router,
                        };
                        use serde_json::{json, Value};
                        use tower::ServiceExt;

                        async fn application() -> Router {
                            let base = base::ouvrir("sqlite::memory:").await.unwrap();
                            routes::application(base, "test")
                        }

                        async fn appeler(app: &Router, methode: &str, uri: &str, corps: Value) -> (StatusCode, Value) {
                            let requete = Request::builder()
                                .method(methode)
                                .uri(uri)
                                .header("Authorization", "Bearer test")
                                .header("Content-Type", "application/json")
                                .body(Body::from(corps.to_string()))
                                .unwrap();
                            let reponse = app.clone().oneshot(requete).await.unwrap();
                            let statut = reponse.status();
                            let octets = to_bytes(reponse.into_body(), 100_000).await.unwrap();
                            // Une réponse 204 n'a pas de corps.
                            (statut, serde_json::from_slice(&octets).unwrap_or(Value::Null))
                        }

                        #[tokio::test]
                        async fn creer_puis_modifier_puis_supprimer() {
                            let app = application().await;

                            let (statut, tache) = appeler(&app, "POST", "/taches", json!({ "titre": " Lire " })).await;
                            assert_eq!(statut, StatusCode::CREATED);
                            assert_eq!(tache, json!({ "id": 1, "titre": "Lire", "faite": false }));

                            let (_, tache) = appeler(&app, "PATCH", "/taches/1", json!({ "faite": true })).await;
                            assert_eq!(tache, json!({ "id": 1, "titre": "Lire", "faite": true }));

                            let (statut, _) = appeler(&app, "DELETE", "/taches/1", Value::Null).await;
                            assert_eq!(statut, StatusCode::NO_CONTENT);
                            let (statut, _) = appeler(&app, "GET", "/taches/1", Value::Null).await;
                            assert_eq!(statut, StatusCode::NOT_FOUND);
                        }

                        #[tokio::test]
                        async fn un_titre_vide_est_refuse() {
                            let app = application().await;
                            let (statut, corps) = appeler(&app, "POST", "/taches", json!({ "titre": "" })).await;
                            assert_eq!(statut, StatusCode::BAD_REQUEST);
                            assert_eq!(corps["erreur"], "le titre est vide");
                        }

                        #[tokio::test]
                        async fn sans_jeton_l_acces_est_refuse() {
                            let requete = Request::get("/taches").body(Body::empty()).unwrap();
                            let reponse = application().await.oneshot(requete).await.unwrap();
                            assert_eq!(reponse.status(), StatusCode::UNAUTHORIZED);
                        }
                        """.trimIndent(),
                    action = FileAction.Write,
                ),
                Block.P("Déclare ce module dans `src/main.rs`, compilé seulement pendant les tests :"),
                Block.FileEdit(
                    path = "src/main.rs",
                    text = """
                        |mod routes;
                        |#[cfg(test)]
                        |mod tests;
                        """.trimMargin(),
                    action = FileAction.Replace("""
                        |mod routes;
                        """.trimMargin()),
                ),
                Block.Shell(
                    command = """
                        cargo test
                        """.trimIndent(),
                    output = """
                        test result: ok. 3 passed; 0 failed
                        """.trimIndent(),
                ),
                Block.Tip(
                    "Le test le plus important",
                    "Celui du jeton : si un jour tu déplaces une route hors de la protection, il t'avertira avant tes utilisateurs.",
                ),
            ),
        ),
        Lesson(
            id = "p2-l9",
            title = "Mettre en ligne",
            goal = "Préparer une version configurable et optimisée.",
            pdfSection = null,
            blocks = listOf(
                Block.P("Un hébergeur choisit lui-même le port et l'emplacement des données. On lit donc ces réglages dans l'environnement, avec des valeurs par défaut pour ton PC."),
                Block.FileEdit(
                    path = "src/main.rs",
                    text = """
                        mod auth;
                        mod base;
                        mod erreur;
                        mod modele;
                        mod routes;
                        #[cfg(test)]
                        mod tests;

                        use std::env;

                        #[tokio::main]
                        async fn main() {
                            let jeton = env::var("API_JETON").expect("définis la variable API_JETON");
                            assert!(!jeton.is_empty(), "API_JETON est vide");
                            let adresse = env::var("API_ADRESSE").unwrap_or("127.0.0.1:3000".to_string());
                            let url = env::var("API_BASE").unwrap_or("sqlite:taches.db".to_string());

                            let base = base::ouvrir(&url).await.expect("base inaccessible");
                            let app = routes::application(base, &jeton);

                            let ecoute = tokio::net::TcpListener::bind(&adresse).await.expect("adresse indisponible");
                            println!("API démarrée sur http://{adresse}");
                            axum::serve(ecoute, app).await.unwrap();
                        }
                        """.trimIndent(),
                    action = FileAction.Write,
                ),
                Block.P("Compile en mode optimisé, puis lance directement l'exécutable produit :"),
                Block.Shell(
                    command = """
                        cargo build --release
                        """.trimIndent(),
                ),
                Block.Shell(
                    command = """
                        API_JETON=secret API_BASE=sqlite:prod.db ./target/release/taches-api
                        """.trimIndent(),
                    kind = ShellKind.Server,
                ),
                Block.Shell(
                    command = """
                        curl -s http://127.0.0.1:3000/sante
                        """.trimIndent(),
                    output = """
                        ok
                        """.trimIndent(),
                ),
                Block.P("Beaucoup d'hébergeurs acceptent une image **Docker**. La première partie compile, la seconde ne garde que l'exécutable :"),
                Block.FileEdit(
                    path = "Dockerfile",
                    text = """
                        FROM rust:1-bookworm AS construction
                        WORKDIR /app
                        COPY . .
                        RUN cargo build --release

                        FROM debian:bookworm-slim
                        COPY --from=construction /app/target/release/taches-api /usr/local/bin/taches-api
                        ENV API_ADRESSE=0.0.0.0:3000
                        ENV API_BASE=sqlite:/donnees/taches.db
                        VOLUME /donnees
                        EXPOSE 3000
                        CMD ["taches-api"]
                        """.trimIndent(),
                    action = FileAction.Write,
                ),
                Block.FileEdit(
                    path = ".dockerignore",
                    text = """
                        target
                        *.db
                        """.trimIndent(),
                    action = FileAction.Write,
                ),
                Block.Warn(
                    "Avant d'ouvrir au public",
                    "• Sers l'API en **HTTPS** : l'hébergeur ou un proxy comme Caddy s'en charge. Sans lui, le jeton circule en clair.\n• Définis `API_JETON` chez l'hébergeur, avec une longue valeur aléatoire.\n• `0.0.0.0` signifie « accepte les connexions de l'extérieur » : ne l'utilise pas par défaut sur ton PC.",
                ),
                Block.Tip(
                    "La suite",
                    "Ton API est prête à recevoir un site web ou une application de bureau. Tu peux aussi ajouter un filtre `/taches?faite=true` avec l'extracteur `Query`, ou des journaux avec `tracing`.",
                ),
            ),
        ),
    ),
    exercises = listOf(
        Exercise.Choice(
            id = "p2-e1",
            title = "Le bon statut",
            prompt = "Que répondre quand la tâche demandée n'existe pas ?",
            explanation = "404 signifie « introuvable ». 400 vise une requête mal formée, 401 un accès sans identification, 500 une panne du serveur.",
            options = listOf("404 Not Found", "400 Bad Request", "401 Unauthorized", "500 Internal Server Error"),
            correct = 0,
        ),
        Exercise.FillBlanks(
            id = "p2-e2",
            title = "Lire l'identifiant",
            prompt = "Complète l'extracteur qui récupère `{id}` depuis l'adresse.",
            explanation = "`Path` lit les parties variables de l'adresse. `State` donne l'état partagé, `Json` lit le corps.",
            template = "async fn lire(___(id): ___<i64>) -> String {\n    format!(\"tâche {id}\")\n}",
            answers = listOf(listOf("Path"), listOf("Path")),
        ),
        Exercise.WriteCode(
            id = "p2-e3",
            title = "Valider un titre",
            prompt = "Complète `titre_valide` : retire les espaces autour, et renvoie l'erreur `vide` s'il ne reste rien.",
            explanation = "On nettoie d'abord avec `trim()`, on vérifie ensuite. Dans l'autre ordre, \"   \" passerait.",
            starter = "fn titre_valide(titre: &str) -> Result<String, String> {\n    \n}\n\nfn main() {\n    println!(\"{:?}\", titre_valide(\"  Lire \"));\n    println!(\"{:?}\", titre_valide(\"   \"));\n}\n",
            expectedStdout = "Ok(\"Lire\")\nErr(\"vide\")",
            hint = "`let titre = titre.trim();` puis un `if titre.is_empty()` qui renvoie `Err(\"vide\".to_string())`.",
            solution = """
                fn titre_valide(titre: &str) -> Result<String, String> {
                    let titre = titre.trim();
                    if titre.is_empty() {
                        return Err("vide".to_string());
                    }
                    Ok(titre.to_string())
                }

                fn main() {
                    println!("{:?}", titre_valide("  Lire "));
                    println!("{:?}", titre_valide("   "));
                }
            """.trimIndent(),
        ),
        Exercise.Choice(
            id = "p2-e4",
            title = "Injection SQL",
            prompt = "Quelle écriture est sûre avec un `titre` envoyé par un utilisateur ?",
            explanation = "Avec `?` et `bind`, la valeur voyage à part et n'est jamais lue comme du SQL.",
            options = listOf(
                "query(\"… WHERE titre = ?\").bind(titre)",
                "query(format!(\"… WHERE titre = '{titre}'\"))",
                "query(\"… WHERE titre = \" + titre)",
                "Toutes, si le titre n'est pas vide",
            ),
            correct = 0,
        ),
        Exercise.Predict(
            id = "p2-e5",
            title = "Lire le jeton",
            prompt = "Qu'affiche ce programme ? Écris la sortie exacte.",
            explanation = "`strip_prefix` renvoie Some(reste) si le préfixe est présent, sinon None.",
            code = """
                fn main() {
                    println!("{:?}", "Bearer abc".strip_prefix("Bearer "));
                    println!("{:?}", "abc".strip_prefix("Bearer "));
                }
            """.trimIndent(),
            expected = "Some(\"abc\")\nNone",
        ),
    ),
)
