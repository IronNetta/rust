package com.flexina.rustlearn.data

val Project03Web = Chapter(
    id = "p3",
    title = "Projet 3 · Site web",
    subtitle = "Les tâches dans le navigateur, avec des formulaires et une connexion.",
    pdfSection = null,
    lessons = listOf(
        Lesson(
            id = "p3-l1",
            title = "Une première page",
            goal = "Servir du HTML généré par un modèle, avec sa feuille de style.",
            pdfSection = null,
            blocks = listOf(
                Block.P("Tu vas ajouter un **site** à ton API : les mêmes tâches, mais dans le navigateur. Tout se passe dans le projet `taches-api` ; le site et l'API partageront le même programme et la même base."),
                Block.Shell(
                    command = """
                        cd taches-api
                        cargo add askama@0.16
                        """.trimIndent(),
                ),
                Block.P("`askama` remplit des fichiers HTML avec des valeurs Rust. Il les vérifie **à la compilation** : une variable mal écrite dans une page empêche le programme de compiler."),
                Block.P("Ce premier modèle contient ce que toutes les pages ont en commun. Chaque page remplira le bloc `contenu`."),
                Block.FileEdit(
                    path = "templates/base.html",
                    text = """
                        <!DOCTYPE html>
                        <html lang="fr">
                        <head>
                          <meta charset="utf-8">
                          <meta name="viewport" content="width=device-width, initial-scale=1">
                          <title>Mes tâches</title>
                          <link rel="stylesheet" href="/style.css">
                        </head>
                        <body>
                          <main>
                            {% block contenu %}{% endblock %}
                          </main>
                        </body>
                        </html>
                        """.trimIndent(),
                    action = FileAction.Write,
                ),
                Block.FileEdit(
                    path = "templates/accueil.html",
                    text = """
                        {% extends "base.html" %}
                        {% block contenu %}
                        <h1>Mes tâches</h1>
                        <p>{{ message }}</p>
                        {% endblock %}
                        """.trimIndent(),
                    action = FileAction.Write,
                ),
                Block.FileEdit(
                    path = "static/style.css",
                    text = """
                        :root { color-scheme: light dark; }
                        body { font-family: system-ui, sans-serif; margin: 0; }
                        main { max-width: 36rem; margin: 2rem auto; padding: 0 1rem; }
                        ul { list-style: none; padding: 0; }
                        li { display: flex; gap: .75rem; align-items: center; padding: .5rem 0; }
                        li .titre { flex: 1; overflow-wrap: anywhere; }
                        li.faite .titre { text-decoration: line-through; opacity: .6; }
                        form { display: flex; gap: .5rem; margin: 0; }
                        input { flex: 1; min-width: 0; padding: .6rem; font: inherit; }
                        button { padding: .6rem .9rem; font: inherit; cursor: pointer; }
                        .erreur { color: #c8431f; }
                        """.trimIndent(),
                    action = FileAction.Write,
                ),
                Block.P("`{{ message }}` affiche une valeur, `{% … %}` contient une instruction. Côté Rust, une struct décrit ce dont la page a besoin :"),
                Block.FileEdit(
                    path = "src/web.rs",
                    text = """
                        use askama::Template;
                        use axum::{
                            http::{header::CONTENT_TYPE, StatusCode},
                            response::{Html, IntoResponse},
                            routing::get,
                            Router,
                        };

                        #[derive(Template)]
                        #[template(path = "accueil.html")]
                        struct Accueil {
                            message: &'static str,
                        }

                        pub fn pages() -> Router {
                            Router::new()
                                .route("/", get(accueil))
                                .route("/style.css", get(style))
                        }

                        async fn accueil() -> Result<Html<String>, StatusCode> {
                            let page = Accueil { message: "Bienvenue sur ton site" };
                            page.render()
                                .map(Html)
                                .map_err(|_| StatusCode::INTERNAL_SERVER_ERROR)
                        }

                        async fn style() -> impl IntoResponse {
                            ([(CONTENT_TYPE, "text/css")], include_str!("../static/style.css"))
                        }
                        """.trimIndent(),
                    action = FileAction.Write,
                ),
                Block.P("`include_str!` copie le fichier **dans** l'exécutable : rien d'autre à déployer. Il reste à brancher les pages dans `src/main.rs` :"),
                Block.FileEdit(
                    path = "src/main.rs",
                    text = """
                        |mod tests;
                        |mod web;
                        """.trimMargin(),
                    action = FileAction.Replace("""
                        |mod tests;
                        """.trimMargin()),
                ),
                Block.FileEdit(
                    path = "src/main.rs",
                    text = """
                        |    let app = routes::application(base, &jeton).merge(web::pages());
                        """.trimMargin(),
                    action = FileAction.Replace("""
                        |    let app = routes::application(base, &jeton);
                        """.trimMargin()),
                ),
                Block.Shell(
                    command = """
                        API_JETON=secret cargo run
                        """.trimIndent(),
                    kind = ShellKind.Server,
                ),
                Block.P("Ouvre http://127.0.0.1:3000 dans ton navigateur. Dans un second terminal, tu peux aussi voir le HTML reçu :"),
                Block.Shell(
                    command = """
                        curl -s http://127.0.0.1:3000/
                        """.trimIndent(),
                    output = """
                        <h1>Mes tâches</h1>
                        <p>Bienvenue sur ton site</p>
                        """.trimIndent(),
                ),
            ),
        ),
        Lesson(
            id = "p3-l2",
            title = "Partager la logique",
            goal = "Utiliser les mêmes fonctions pour l'API et pour le site.",
            pdfSection = null,
            blocks = listOf(
                Block.P("Le site a besoin de lister, créer et modifier des tâches, comme l'API. Recopier les requêtes SQL serait une erreur : à la première correction oubliée d'un côté, les deux se contrediraient. On les déplace dans un module commun, qui ne connaît ni JSON ni HTML."),
                Block.FileEdit(
                    path = "src/depot.rs",
                    text = """
                        use crate::{
                            erreur::ApiErreur,
                            modele::{ModificationTache, Tache},
                        };
                        use sqlx::SqlitePool;

                        pub async fn lister(base: &SqlitePool) -> Result<Vec<Tache>, ApiErreur> {
                            let taches = sqlx::query_as("SELECT id, titre, faite FROM taches ORDER BY id")
                                .fetch_all(base)
                                .await?;
                            Ok(taches)
                        }

                        pub async fn lire(base: &SqlitePool, id: i64) -> Result<Tache, ApiErreur> {
                            sqlx::query_as("SELECT id, titre, faite FROM taches WHERE id = ?")
                                .bind(id)
                                .fetch_optional(base)
                                .await?
                                .ok_or(ApiErreur::Introuvable)
                        }

                        pub async fn creer(base: &SqlitePool, titre: &str) -> Result<Tache, ApiErreur> {
                            let titre = titre_valide(titre)?;
                            let tache = sqlx::query_as("INSERT INTO taches (titre) VALUES (?) RETURNING id, titre, faite")
                                .bind(titre)
                                .fetch_one(base)
                                .await?;
                            Ok(tache)
                        }

                        pub async fn modifier(
                            base: &SqlitePool,
                            id: i64,
                            modification: ModificationTache,
                        ) -> Result<Tache, ApiErreur> {
                            let titre = match modification.titre {
                                Some(titre) => Some(titre_valide(&titre)?),
                                None => None,
                            };
                            // COALESCE garde l'ancienne valeur quand la nouvelle est absente.
                            sqlx::query_as(
                                "UPDATE taches SET titre = COALESCE(?, titre), faite = COALESCE(?, faite)
                                 WHERE id = ? RETURNING id, titre, faite",
                            )
                            .bind(titre)
                            .bind(modification.faite)
                            .bind(id)
                            .fetch_optional(base)
                            .await?
                            .ok_or(ApiErreur::Introuvable)
                        }

                        pub async fn supprimer(base: &SqlitePool, id: i64) -> Result<(), ApiErreur> {
                            let resultat = sqlx::query("DELETE FROM taches WHERE id = ?")
                                .bind(id)
                                .execute(base)
                                .await?;
                            if resultat.rows_affected() == 0 {
                                return Err(ApiErreur::Introuvable);
                            }
                            Ok(())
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
                Block.P("Les handlers de l'API ne font plus que traduire entre HTTP et ces fonctions :"),
                Block.FileEdit(
                    path = "src/routes.rs",
                    text = """
                        use crate::{
                            auth::exiger_jeton,
                            depot,
                            erreur::ApiErreur,
                            modele::{ModificationTache, NouvelleTache, Tache},
                        };
                        use axum::{
                            extract::{Path, State},
                            http::StatusCode,
                            middleware::from_fn_with_state,
                            routing::get,
                            Json, Router,
                        };
                        use sqlx::SqlitePool;
                        use std::sync::Arc;

                        pub fn application(base: SqlitePool, jeton: &str) -> Router {
                            let protegees = Router::new()
                                .route("/taches", get(lister).post(creer))
                                .route("/taches/{id}", get(lire).patch(modifier).delete(supprimer))
                                .route_layer(from_fn_with_state(Arc::from(jeton), exiger_jeton))
                                .with_state(base);

                            Router::new().route("/sante", get(sante)).merge(protegees)
                        }

                        async fn sante() -> &'static str {
                            "ok"
                        }

                        async fn lister(State(base): State<SqlitePool>) -> Result<Json<Vec<Tache>>, ApiErreur> {
                            Ok(Json(depot::lister(&base).await?))
                        }

                        async fn lire(
                            State(base): State<SqlitePool>,
                            Path(id): Path<i64>,
                        ) -> Result<Json<Tache>, ApiErreur> {
                            Ok(Json(depot::lire(&base, id).await?))
                        }

                        async fn creer(
                            State(base): State<SqlitePool>,
                            Json(nouvelle): Json<NouvelleTache>,
                        ) -> Result<(StatusCode, Json<Tache>), ApiErreur> {
                            let tache = depot::creer(&base, &nouvelle.titre).await?;
                            Ok((StatusCode::CREATED, Json(tache)))
                        }

                        async fn modifier(
                            State(base): State<SqlitePool>,
                            Path(id): Path<i64>,
                            Json(modification): Json<ModificationTache>,
                        ) -> Result<Json<Tache>, ApiErreur> {
                            Ok(Json(depot::modifier(&base, id, modification).await?))
                        }

                        async fn supprimer(
                            State(base): State<SqlitePool>,
                            Path(id): Path<i64>,
                        ) -> Result<StatusCode, ApiErreur> {
                            depot::supprimer(&base, id).await?;
                            Ok(StatusCode::NO_CONTENT)
                        }
                        """.trimIndent(),
                    action = FileAction.Write,
                ),
                Block.FileEdit(
                    path = "src/main.rs",
                    text = """
                        |mod base;
                        |mod depot;
                        """.trimMargin(),
                    action = FileAction.Replace("""
                        |mod base;
                        """.trimMargin()),
                ),
                Block.P("Rien n'a changé vu de l'extérieur. Comment en être sûr ? Avec les tests du projet 2, toujours valables :"),
                Block.Shell(
                    command = """
                        cargo test
                        """.trimIndent(),
                    output = """
                        test result: ok. 3 passed; 0 failed
                        """.trimIndent(),
                ),
                Block.Tip(
                    "C'est ça, un refactoring",
                    "Changer l'organisation du code **sans** changer son comportement. Sans tests, on croise les doigts ; avec, on vérifie en quelques secondes.",
                ),
            ),
        ),
        Lesson(
            id = "p3-l3",
            title = "Afficher les tâches",
            goal = "Remplir la page avec la base, et montrer de vraies pages d'erreur.",
            pdfSection = null,
            blocks = listOf(
                Block.P("Un visiteur ne doit pas recevoir une erreur en JSON. On sépare donc le **contenu** de l'erreur (statut et message) de sa **présentation** :"),
                Block.FileEdit(
                    path = "src/erreur.rs",
                    text = """
                        |impl ApiErreur {
                        |    /// Statut HTTP et message, à présenter en JSON ou en HTML.
                        |    pub fn details(&self) -> (StatusCode, &'static str) {
                        |        match self {
                        """.trimMargin(),
                    action = FileAction.Replace("""
                        |impl IntoResponse for ApiErreur {
                        |    fn into_response(self) -> Response {
                        |        let (statut, erreur) = match self {
                        """.trimMargin()),
                ),
                Block.FileEdit(
                    path = "src/erreur.rs",
                    text = """
                        |        }
                        |    }
                        |}
                        |
                        |impl IntoResponse for ApiErreur {
                        |    fn into_response(self) -> Response {
                        |        let (statut, erreur) = self.details();
                        |        (statut, Json(Corps { erreur })).into_response()
                        |    }
                        |}
                        """.trimMargin(),
                    action = FileAction.Replace("""
                        |        };
                        |        (statut, Json(Corps { erreur })).into_response()
                        |    }
                        |}
                        """.trimMargin()),
                ),
                Block.FileEdit(
                    path = "templates/accueil.html",
                    text = """
                        {% extends "base.html" %}
                        {% block contenu %}
                        <h1>Mes tâches</h1>
                        <ul>
                          {% for tache in taches %}
                          <li{% if tache.faite %} class="faite"{% endif %}>
                            <span class="titre">{{ tache.titre }}</span>
                          </li>
                          {% else %}
                          <li>Rien à faire !</li>
                          {% endfor %}
                        </ul>
                        {% endblock %}
                        """.trimIndent(),
                    action = FileAction.Write,
                ),
                Block.P("Le `{% else %}` d'une boucle s'affiche quand la liste est vide."),
                Block.FileEdit(
                    path = "templates/erreur.html",
                    text = """
                        {% extends "base.html" %}
                        {% block contenu %}
                        <h1>Oups</h1>
                        <p class="erreur">{{ message }}</p>
                        <p><a href="/">Retour à l'accueil</a></p>
                        {% endblock %}
                        """.trimIndent(),
                    action = FileAction.Write,
                ),
                Block.FileEdit(
                    path = "src/web.rs",
                    text = """
                        use crate::{depot, erreur::ApiErreur, modele::Tache};
                        use askama::Template;
                        use axum::{
                            extract::State,
                            http::{header::CONTENT_TYPE, StatusCode},
                            response::{Html, IntoResponse, Response},
                            routing::get,
                            Router,
                        };
                        use sqlx::SqlitePool;

                        #[derive(Template)]
                        #[template(path = "accueil.html")]
                        struct Accueil {
                            taches: Vec<Tache>,
                        }

                        #[derive(Template)]
                        #[template(path = "erreur.html")]
                        struct Erreur {
                            message: &'static str,
                        }

                        /// Une ApiErreur présentée en HTML plutôt qu'en JSON.
                        struct PageErreur(ApiErreur);

                        impl From<ApiErreur> for PageErreur {
                            fn from(erreur: ApiErreur) -> Self {
                                PageErreur(erreur)
                            }
                        }

                        impl IntoResponse for PageErreur {
                            fn into_response(self) -> Response {
                                let (statut, message) = self.0.details();
                                (statut, afficher(Erreur { message })).into_response()
                            }
                        }

                        pub fn pages(base: SqlitePool) -> Router {
                            Router::new()
                                .route("/", get(accueil))
                                .route("/style.css", get(style))
                                .with_state(base)
                        }

                        fn afficher(page: impl Template) -> Response {
                            match page.render() {
                                Ok(html) => Html(html).into_response(),
                                Err(erreur) => {
                                    eprintln!("Erreur de modèle : {erreur}");
                                    StatusCode::INTERNAL_SERVER_ERROR.into_response()
                                }
                            }
                        }

                        async fn accueil(State(base): State<SqlitePool>) -> Result<Response, PageErreur> {
                            let taches = depot::lister(&base).await?;
                            Ok(afficher(Accueil { taches }))
                        }

                        async fn style() -> impl IntoResponse {
                            ([(CONTENT_TYPE, "text/css")], include_str!("../static/style.css"))
                        }
                        """.trimIndent(),
                    action = FileAction.Write,
                ),
                Block.FileEdit(
                    path = "src/main.rs",
                    text = """
                        |    let app = routes::application(base.clone(), &jeton).merge(web::pages(base));
                        """.trimMargin(),
                    action = FileAction.Replace("""
                        |    let app = routes::application(base, &jeton).merge(web::pages());
                        """.trimMargin()),
                ),
                Block.Shell(
                    command = """
                        API_JETON=secret API_BASE=sqlite:site.db cargo run
                        """.trimIndent(),
                    kind = ShellKind.Server,
                ),
                Block.P("Ajoute une tâche par l'API, avec un titre un peu particulier, puis regarde la page :"),
                Block.Shell(
                    command = """
                        curl -s -H "Authorization: Bearer secret" --json '{"titre":"<b>Lire</b>"}' http://127.0.0.1:3000/taches
                        curl -s http://127.0.0.1:3000/
                        """.trimIndent(),
                    output = """
                        <span class="titre">&#60;b&#62;Lire&#60;/b&#62;</span>
                        """.trimIndent(),
                ),
                Block.Tip(
                    "askama te protège",
                    "Les `<` sont devenus `&#60;` : le navigateur affiche le texte au lieu de l'exécuter. Sans cet **échappement**, un titre contenant `<script>` lancerait du code chez tes visiteurs : c'est la faille XSS. N'utilise jamais le filtre `|safe` sur un texte venu d'un utilisateur.",
                ),
                Block.Warn(
                    "La page est encore publique",
                    "N'importe qui pouvant joindre ton PC verrait tes tâches. Ce n'est pas gênant sur `127.0.0.1`, et on ajoute une connexion avant la mise en ligne.",
                ),
            ),
        ),
        Lesson(
            id = "p3-l4",
            title = "Un formulaire",
            goal = "Ajouter une tâche depuis le navigateur.",
            pdfSection = null,
            blocks = listOf(
                Block.P("Un formulaire HTML envoie ses champs dans une requête POST. L'extracteur `Form` les lit, comme `Json` le fait pour l'API, et la même struct `NouvelleTache` convient."),
                Block.FileEdit(
                    path = "templates/accueil.html",
                    text = """
                        {% extends "base.html" %}
                        {% block contenu %}
                        <h1>Mes tâches</h1>
                        {% if let Some(message) = erreur %}
                        <p class="erreur">{{ message }}</p>
                        {% endif %}
                        <form method="post" action="/ajouter">
                          <input name="titre" aria-label="Nouvelle tâche" placeholder="Nouvelle tâche" maxlength="200" required autofocus>
                          <button>Ajouter</button>
                        </form>
                        <ul>
                          {% for tache in taches %}
                          <li{% if tache.faite %} class="faite"{% endif %}>
                            <span class="titre">{{ tache.titre }}</span>
                          </li>
                          {% else %}
                          <li>Rien à faire !</li>
                          {% endfor %}
                        </ul>
                        {% endblock %}
                        """.trimIndent(),
                    action = FileAction.Write,
                ),
                Block.FileEdit(
                    path = "src/web.rs",
                    text = """
                        |    taches: Vec<Tache>,
                        |    erreur: Option<&'static str>,
                        |}
                        """.trimMargin(),
                    action = FileAction.Replace("""
                        |    taches: Vec<Tache>,
                        |}
                        """.trimMargin()),
                ),
                Block.FileEdit(
                    path = "src/web.rs",
                    text = """
                        |use crate::{
                        |    depot,
                        |    erreur::ApiErreur,
                        |    modele::{NouvelleTache, Tache},
                        |};
                        """.trimMargin(),
                    action = FileAction.Replace("""
                        |use crate::{depot, erreur::ApiErreur, modele::Tache};
                        """.trimMargin()),
                ),
                Block.FileEdit(
                    path = "src/web.rs",
                    text = """
                        |    response::{Html, IntoResponse, Redirect, Response},
                        |    routing::{get, post},
                        |    Form, Router,
                        |};
                        """.trimMargin(),
                    action = FileAction.Replace("""
                        |    response::{Html, IntoResponse, Response},
                        |    routing::get,
                        |    Router,
                        |};
                        """.trimMargin()),
                ),
                Block.FileEdit(
                    path = "src/web.rs",
                    text = """
                        |        .route("/", get(accueil))
                        |        .route("/ajouter", post(ajouter))
                        """.trimMargin(),
                    action = FileAction.Replace("""
                        |        .route("/", get(accueil))
                        """.trimMargin()),
                ),
                Block.FileEdit(
                    path = "src/web.rs",
                    text = """
                        |    Ok(afficher(Accueil { taches, erreur: None }))
                        |}
                        |
                        |async fn ajouter(
                        |    State(base): State<SqlitePool>,
                        |    Form(nouvelle): Form<NouvelleTache>,
                        |) -> Result<Response, PageErreur> {
                        |    match depot::creer(&base, &nouvelle.titre).await {
                        |        Ok(_) => Ok(Redirect::to("/").into_response()),
                        |        // Erreur de saisie : on réaffiche la page avec l'explication.
                        |        Err(ApiErreur::Invalide(raison)) => {
                        |            let taches = depot::lister(&base).await?;
                        |            let page = afficher(Accueil { taches, erreur: Some(raison) });
                        |            Ok((StatusCode::BAD_REQUEST, page).into_response())
                        |        }
                        |        Err(autre) => Err(autre.into()),
                        |    }
                        |}
                        """.trimMargin(),
                    action = FileAction.Replace("""
                        |    Ok(afficher(Accueil { taches }))
                        |}
                        """.trimMargin()),
                ),
                Block.Shell(
                    command = """
                        API_JETON=secret API_BASE=sqlite:site.db cargo run
                        """.trimIndent(),
                    kind = ShellKind.Server,
                ),
                Block.P("Essaie dans le navigateur. Avec curl, `-d` envoie un formulaire :"),
                Block.Shell(
                    command = """
                        curl -s -i -d "titre=Arroser les plantes" http://127.0.0.1:3000/ajouter
                        """.trimIndent(),
                    output = """
                        HTTP/1.1 303 See Other
                        location: /
                        """.trimIndent(),
                ),
                Block.Shell(
                    command = """
                        curl -s -d "titre=" http://127.0.0.1:3000/ajouter
                        """.trimIndent(),
                    output = """
                        <p class="erreur">le titre est vide</p>
                        <span class="titre">Arroser les plantes</span>
                        """.trimIndent(),
                ),
                Block.Tip(
                    "Pourquoi rediriger ?",
                    "Si on affichait la page directement après le POST, recharger le navigateur renverrait le formulaire et créerait la tâche une seconde fois. La redirection 303 évite ce piège classique.",
                ),
            ),
        ),
        Lesson(
            id = "p3-l5",
            title = "Cocher et supprimer",
            goal = "Agir sur une tâche avec de petits formulaires.",
            pdfSection = null,
            blocks = listOf(
                Block.P("Un formulaire HTML ne connaît que GET et POST, pas PATCH ni DELETE. Chaque bouton devient donc un mini-formulaire POST vers sa propre adresse."),
                Block.FileEdit(
                    path = "templates/accueil.html",
                    text = """
                        |    <form method="post" action="/etat/{{ tache.id }}">
                        |      <input type="hidden" name="faite" value="{{ !tache.faite }}">
                        |      <button aria-label="{% if tache.faite %}Rouvrir{% else %}Terminer{% endif %}">{% if tache.faite %}↺{% else %}✓{% endif %}</button>
                        |    </form>
                        |    <span class="titre">{{ tache.titre }}</span>
                        |    <form method="post" action="/supprimer/{{ tache.id }}">
                        |      <button aria-label="Supprimer">✕</button>
                        |    </form>
                        """.trimMargin(),
                    action = FileAction.Replace("""
                        |    <span class="titre">{{ tache.titre }}</span>
                        """.trimMargin()),
                ),
                Block.P("Le champ caché envoie l'état **voulu**, pas « inverse l'état ». Un double clic n'annule donc pas l'action."),
                Block.P("`ModificationTache` accepte déjà un formulaire où seul `faite` est présent :"),
                Block.FileEdit(
                    path = "src/web.rs",
                    text = """
                        |    modele::{ModificationTache, NouvelleTache, Tache},
                        """.trimMargin(),
                    action = FileAction.Replace("""
                        |    modele::{NouvelleTache, Tache},
                        """.trimMargin()),
                ),
                Block.FileEdit(
                    path = "src/web.rs",
                    text = """
                        |    extract::{Path, State},
                        """.trimMargin(),
                    action = FileAction.Replace("""
                        |    extract::State,
                        """.trimMargin()),
                ),
                Block.FileEdit(
                    path = "src/web.rs",
                    text = """
                        |        .route("/ajouter", post(ajouter))
                        |        .route("/etat/{id}", post(changer_etat))
                        |        .route("/supprimer/{id}", post(supprimer))
                        """.trimMargin(),
                    action = FileAction.Replace("""
                        |        .route("/ajouter", post(ajouter))
                        """.trimMargin()),
                ),
                Block.FileEdit(
                    path = "src/web.rs",
                    text = """
                        async fn changer_etat(
                            State(base): State<SqlitePool>,
                            Path(id): Path<i64>,
                            Form(modification): Form<ModificationTache>,
                        ) -> Result<Redirect, PageErreur> {
                            depot::modifier(&base, id, modification).await?;
                            Ok(Redirect::to("/"))
                        }

                        async fn supprimer(
                            State(base): State<SqlitePool>,
                            Path(id): Path<i64>,
                        ) -> Result<Redirect, PageErreur> {
                            depot::supprimer(&base, id).await?;
                            Ok(Redirect::to("/"))
                        }
                        """.trimIndent(),
                    action = FileAction.Append,
                ),
                Block.Shell(
                    command = """
                        API_JETON=secret API_BASE=sqlite:site.db cargo run
                        """.trimIndent(),
                    kind = ShellKind.Server,
                ),
                Block.Shell(
                    command = """
                        curl -s -L -d "faite=true" http://127.0.0.1:3000/etat/1
                        """.trimIndent(),
                    output = """
                        <li class="faite">
                        """.trimIndent(),
                ),
                Block.Shell(
                    command = """
                        curl -s -i -X POST http://127.0.0.1:3000/supprimer/99
                        """.trimIndent(),
                    output = """
                        HTTP/1.1 404 Not Found
                        <p class="erreur">tâche introuvable</p>
                        """.trimIndent(),
                ),
                Block.Warn(
                    "Jamais d'action derrière un lien",
                    "Un lien fait un GET, que les navigateurs et moteurs de recherche peuvent ouvrir tout seuls. Tout ce qui **modifie** des données doit passer par POST.",
                ),
            ),
        ),
        Lesson(
            id = "p3-l6",
            title = "Se connecter",
            goal = "Protéger le site avec un mot de passe et une session.",
            pdfSection = null,
            blocks = listOf(
                Block.P("Un navigateur ne sait pas envoyer ton jeton d'API. À la connexion, le serveur crée une **session** : un identifiant impossible à deviner, gardé en base et confié au navigateur dans un **cookie**, qu'il renvoie ensuite à chaque requête."),
                Block.Shell(
                    command = """
                        cargo add axum-extra@0.12 --features cookie
                        cargo add uuid@1 --features v4
                        """.trimIndent(),
                ),
                Block.P("Ajoute la table dans `src/base.rs` :"),
                Block.FileEdit(
                    path = "src/base.rs",
                    text = """
                        |    sqlx::query(
                        |        "CREATE TABLE IF NOT EXISTS sessions (
                        |            id TEXT PRIMARY KEY,
                        |            expire INTEGER NOT NULL
                        |        )",
                        |    )
                        |    .execute(&base)
                        |    .await?;
                        |
                        |    Ok(base)
                        """.trimMargin(),
                    action = FileAction.Replace("""
                        |    Ok(base)
                        """.trimMargin()),
                ),
                Block.FileEdit(
                    path = "src/session.rs",
                    text = """
                        use crate::{erreur::ApiErreur, web::Site};
                        use axum::{
                            extract::{Request, State},
                            middleware::Next,
                            response::{IntoResponse, Redirect, Response},
                        };
                        use axum_extra::extract::{
                            cookie::{Cookie, SameSite},
                            CookieJar,
                        };
                        use sqlx::SqlitePool;
                        use uuid::Uuid;

                        const NOM: &str = "session";
                        const UNE_SEMAINE: i64 = 7 * 24 * 3600;

                        pub async fn ouvrir(base: &SqlitePool) -> Result<Cookie<'static>, ApiErreur> {
                            let id = Uuid::new_v4().to_string();
                            sqlx::query("DELETE FROM sessions WHERE expire <= unixepoch()")
                                .execute(base)
                                .await?;
                            sqlx::query("INSERT INTO sessions (id, expire) VALUES (?, unixepoch() + ?)")
                                .bind(&id)
                                .bind(UNE_SEMAINE)
                                .execute(base)
                                .await?;
                            Ok(Cookie::build((NOM, id))
                                .path("/")
                                .http_only(true)
                                .same_site(SameSite::Lax)
                                .build())
                        }

                        pub async fn fermer(base: &SqlitePool, cookies: CookieJar) -> Result<CookieJar, ApiErreur> {
                            if let Some(cookie) = cookies.get(NOM) {
                                sqlx::query("DELETE FROM sessions WHERE id = ?")
                                    .bind(cookie.value())
                                    .execute(base)
                                    .await?;
                            }
                            Ok(cookies.remove(Cookie::build(NOM).path("/")))
                        }

                        async fn est_valide(base: &SqlitePool, cookies: &CookieJar) -> Result<bool, ApiErreur> {
                            let Some(cookie) = cookies.get(NOM) else {
                                return Ok(false);
                            };
                            let valide = sqlx::query_scalar(
                                "SELECT EXISTS (SELECT 1 FROM sessions WHERE id = ? AND expire > unixepoch())",
                            )
                            .bind(cookie.value())
                            .fetch_one(base)
                            .await?;
                            Ok(valide)
                        }

                        /// Middleware : sans session valide, direction la page de connexion.
                        pub async fn exiger_session(
                            State(site): State<Site>,
                            cookies: CookieJar,
                            requete: Request,
                            suite: Next,
                        ) -> Response {
                            match est_valide(&site.base, &cookies).await {
                                Ok(true) => suite.run(requete).await,
                                Ok(false) => Redirect::to("/connexion").into_response(),
                                Err(erreur) => erreur.into_response(),
                            }
                        }
                        """.trimIndent(),
                    action = FileAction.Write,
                ),
                Block.Tip(
                    "Deux protections en deux lignes",
                    "`http_only` interdit à JavaScript de lire le cookie. `SameSite::Lax` empêche un **autre** site d'envoyer tes formulaires à ta place (attaque CSRF).",
                ),
                Block.FileEdit(
                    path = "templates/connexion.html",
                    text = """
                        {% extends "base.html" %}
                        {% block contenu %}
                        <h1>Connexion</h1>
                        {% if refuse %}
                        <p class="erreur">Mot de passe incorrect</p>
                        {% endif %}
                        <form method="post" action="/connexion">
                          <input type="password" name="mot_de_passe" aria-label="Mot de passe" placeholder="Mot de passe" autocomplete="current-password" required autofocus>
                          <button>Entrer</button>
                        </form>
                        {% endblock %}
                        """.trimIndent(),
                    action = FileAction.Write,
                ),
                Block.P("Sur l'accueil, ajoute un bouton pour sortir :"),
                Block.FileEdit(
                    path = "templates/accueil.html",
                    text = """
                        |</ul>
                        |<form method="post" action="/deconnexion">
                        |  <button>Se déconnecter</button>
                        |</form>
                        |{% endblock %}
                        """.trimMargin(),
                    action = FileAction.Replace("""
                        |</ul>
                        |{% endblock %}
                        """.trimMargin()),
                ),
                Block.P("Les pages ont maintenant deux informations à partager : la base et le mot de passe. On les réunit dans `Site`, et chaque handler y prend ce qu'il lui faut."),
                Block.FileEdit(
                    path = "src/web.rs",
                    text = """
                        use crate::{
                            depot,
                            erreur::ApiErreur,
                            modele::{ModificationTache, NouvelleTache, Tache},
                            session,
                        };
                        use askama::Template;
                        use axum::{
                            extract::{FromRef, Path, State},
                            http::{header::CONTENT_TYPE, StatusCode},
                            middleware::from_fn_with_state,
                            response::{Html, IntoResponse, Redirect, Response},
                            routing::{get, post},
                            Form, Router,
                        };
                        use axum_extra::extract::CookieJar;
                        use serde::Deserialize;
                        use sqlx::SqlitePool;
                        use std::sync::Arc;

                        #[derive(Clone, FromRef)]
                        pub struct Site {
                            pub base: SqlitePool,
                            pub mot_de_passe: Arc<str>,
                        }

                        #[derive(Template)]
                        #[template(path = "accueil.html")]
                        struct Accueil {
                            taches: Vec<Tache>,
                            erreur: Option<&'static str>,
                        }

                        #[derive(Template)]
                        #[template(path = "connexion.html")]
                        struct Connexion {
                            refuse: bool,
                        }

                        #[derive(Template)]
                        #[template(path = "erreur.html")]
                        struct Erreur {
                            message: &'static str,
                        }

                        #[derive(Deserialize)]
                        struct Identification {
                            mot_de_passe: String,
                        }

                        /// Une ApiErreur présentée en HTML plutôt qu'en JSON.
                        struct PageErreur(ApiErreur);

                        impl From<ApiErreur> for PageErreur {
                            fn from(erreur: ApiErreur) -> Self {
                                PageErreur(erreur)
                            }
                        }

                        impl IntoResponse for PageErreur {
                            fn into_response(self) -> Response {
                                let (statut, message) = self.0.details();
                                (statut, afficher(Erreur { message })).into_response()
                            }
                        }

                        pub fn pages(site: Site) -> Router {
                            let privees = Router::new()
                                .route("/", get(accueil))
                                .route("/ajouter", post(ajouter))
                                .route("/etat/{id}", post(changer_etat))
                                .route("/supprimer/{id}", post(supprimer))
                                .route("/deconnexion", post(se_deconnecter))
                                .route_layer(from_fn_with_state(site.clone(), session::exiger_session));

                            Router::new()
                                .route("/connexion", get(formulaire).post(se_connecter))
                                .route("/style.css", get(style))
                                .merge(privees)
                                .with_state(site)
                        }

                        fn afficher(page: impl Template) -> Response {
                            match page.render() {
                                Ok(html) => Html(html).into_response(),
                                Err(erreur) => {
                                    eprintln!("Erreur de modèle : {erreur}");
                                    StatusCode::INTERNAL_SERVER_ERROR.into_response()
                                }
                            }
                        }

                        async fn formulaire() -> Response {
                            afficher(Connexion { refuse: false })
                        }

                        async fn se_connecter(
                            State(site): State<Site>,
                            cookies: CookieJar,
                            Form(saisie): Form<Identification>,
                        ) -> Result<Response, PageErreur> {
                            if saisie.mot_de_passe != *site.mot_de_passe {
                                let page = afficher(Connexion { refuse: true });
                                return Ok((StatusCode::UNAUTHORIZED, page).into_response());
                            }
                            let cookie = session::ouvrir(&site.base).await?;
                            Ok((cookies.add(cookie), Redirect::to("/")).into_response())
                        }

                        async fn se_deconnecter(
                            State(base): State<SqlitePool>,
                            cookies: CookieJar,
                        ) -> Result<(CookieJar, Redirect), PageErreur> {
                            let cookies = session::fermer(&base, cookies).await?;
                            Ok((cookies, Redirect::to("/connexion")))
                        }

                        async fn accueil(State(base): State<SqlitePool>) -> Result<Response, PageErreur> {
                            let taches = depot::lister(&base).await?;
                            Ok(afficher(Accueil { taches, erreur: None }))
                        }

                        async fn ajouter(
                            State(base): State<SqlitePool>,
                            Form(nouvelle): Form<NouvelleTache>,
                        ) -> Result<Response, PageErreur> {
                            match depot::creer(&base, &nouvelle.titre).await {
                                Ok(_) => Ok(Redirect::to("/").into_response()),
                                // Erreur de saisie : on réaffiche la page avec l'explication.
                                Err(ApiErreur::Invalide(raison)) => {
                                    let taches = depot::lister(&base).await?;
                                    let page = afficher(Accueil { taches, erreur: Some(raison) });
                                    Ok((StatusCode::BAD_REQUEST, page).into_response())
                                }
                                Err(autre) => Err(autre.into()),
                            }
                        }

                        async fn changer_etat(
                            State(base): State<SqlitePool>,
                            Path(id): Path<i64>,
                            Form(modification): Form<ModificationTache>,
                        ) -> Result<Redirect, PageErreur> {
                            depot::modifier(&base, id, modification).await?;
                            Ok(Redirect::to("/"))
                        }

                        async fn supprimer(
                            State(base): State<SqlitePool>,
                            Path(id): Path<i64>,
                        ) -> Result<Redirect, PageErreur> {
                            depot::supprimer(&base, id).await?;
                            Ok(Redirect::to("/"))
                        }

                        async fn style() -> impl IntoResponse {
                            ([(CONTENT_TYPE, "text/css")], include_str!("../static/style.css"))
                        }
                        """.trimIndent(),
                    action = FileAction.Write,
                ),
                Block.P("`FromRef` permet à un handler de demander seulement `State<SqlitePool>`, sans connaître tout `Site`. La dérivation vient d'une feature d'axum :"),
                Block.Shell(
                    command = """
                        cargo add axum@0.8 --features macros
                        """.trimIndent(),
                ),
                Block.FileEdit(
                    path = "src/main.rs",
                    text = """
                        mod auth;
                        mod base;
                        mod depot;
                        mod erreur;
                        mod modele;
                        mod routes;
                        mod session;
                        #[cfg(test)]
                        mod tests;
                        mod web;

                        use std::env;

                        #[tokio::main]
                        async fn main() {
                            let jeton = secret("API_JETON");
                            let mot_de_passe = secret("SITE_MOT_DE_PASSE");
                            let adresse = env::var("API_ADRESSE").unwrap_or("127.0.0.1:3000".to_string());
                            let url = env::var("API_BASE").unwrap_or("sqlite:taches.db".to_string());

                            let base = base::ouvrir(&url).await.expect("base inaccessible");
                            let site = web::Site { base: base.clone(), mot_de_passe: mot_de_passe.into() };
                            let app = routes::application(base, &jeton).merge(web::pages(site));

                            let ecoute = tokio::net::TcpListener::bind(&adresse).await.expect("adresse indisponible");
                            println!("API et site démarrés sur http://{adresse}");
                            axum::serve(ecoute, app).await.unwrap();
                        }

                        /// Mieux vaut refuser de démarrer que tourner sans protection.
                        fn secret(nom: &str) -> String {
                            let valeur = env::var(nom).unwrap_or_default();
                            assert!(!valeur.is_empty(), "définis la variable {nom}");
                            valeur
                        }
                        """.trimIndent(),
                    action = FileAction.Write,
                ),
                Block.Shell(
                    command = """
                        API_JETON=secret SITE_MOT_DE_PASSE=ouvre-toi API_BASE=sqlite:site.db cargo run
                        """.trimIndent(),
                    kind = ShellKind.Server,
                ),
                Block.P("Sans session, l'accueil renvoie vers la connexion :"),
                Block.Shell(
                    command = """
                        curl -s -i http://127.0.0.1:3000/
                        """.trimIndent(),
                    output = """
                        HTTP/1.1 303 See Other
                        location: /connexion
                        """.trimIndent(),
                ),
                Block.P("`-c` enregistre les cookies reçus dans un fichier, `-b` les renvoie, comme le fait un navigateur :"),
                Block.Shell(
                    command = """
                        curl -s -i -c cookies.txt -d "mot_de_passe=ouvre-toi" http://127.0.0.1:3000/connexion
                        curl -s -b cookies.txt http://127.0.0.1:3000/
                        """.trimIndent(),
                    output = """
                        HttpOnly; SameSite=Lax; Path=/
                        <h1>Mes tâches</h1>
                        Se déconnecter
                        """.trimIndent(),
                ),
            ),
        ),
        Lesson(
            id = "p3-l7",
            title = "Tester le site",
            goal = "Vérifier la connexion et l'affichage sans navigateur.",
            pdfSection = null,
            blocks = listOf(
                Block.P("Même technique que pour l'API : on envoie de fausses requêtes au routeur, et on regarde la réponse."),
                Block.FileEdit(
                    path = "src/tests_web.rs",
                    text = """
                        use crate::{base, web};
                        use axum::{
                            body::{to_bytes, Body},
                            http::{header, Request, StatusCode},
                            Router,
                        };
                        use tower::ServiceExt;

                        struct Reponse {
                            statut: StatusCode,
                            cookie: String,
                            page: String,
                        }

                        async fn site() -> Router {
                            let base = base::ouvrir("sqlite::memory:").await.unwrap();
                            web::pages(web::Site { base, mot_de_passe: "test".into() })
                        }

                        async fn envoyer(site: &Router, methode: &str, uri: &str, cookie: &str, corps: &str) -> Reponse {
                            let requete = Request::builder()
                                .method(methode)
                                .uri(uri)
                                .header(header::COOKIE, cookie)
                                .header(header::CONTENT_TYPE, "application/x-www-form-urlencoded")
                                .body(Body::from(corps.to_string()))
                                .unwrap();
                            let reponse = site.clone().oneshot(requete).await.unwrap();
                            let cookie = match reponse.headers().get(header::SET_COOKIE) {
                                // On ne garde que « session=… », sans les attributs.
                                Some(valeur) => valeur.to_str().unwrap().split(';').next().unwrap().to_string(),
                                None => String::new(),
                            };
                            let statut = reponse.status();
                            let octets = to_bytes(reponse.into_body(), 100_000).await.unwrap();
                            Reponse { statut, cookie, page: String::from_utf8(octets.to_vec()).unwrap() }
                        }

                        async fn connecter(site: &Router) -> String {
                            envoyer(site, "POST", "/connexion", "", "mot_de_passe=test").await.cookie
                        }

                        #[tokio::test]
                        async fn sans_session_rien_n_est_accessible() {
                            let site = site().await;
                            for (methode, uri) in [("GET", "/"), ("POST", "/ajouter"), ("POST", "/supprimer/1")] {
                                for cookie in ["", "session=invente"] {
                                    let reponse = envoyer(&site, methode, uri, cookie, "titre=x").await;
                                    assert_eq!(reponse.statut, StatusCode::SEE_OTHER, "{methode} {uri}");
                                    assert_eq!(reponse.page, "");
                                }
                            }
                        }

                        #[tokio::test]
                        async fn un_mauvais_mot_de_passe_n_ouvre_pas_de_session() {
                            let reponse = envoyer(&site().await, "POST", "/connexion", "", "mot_de_passe=non").await;
                            assert_eq!(reponse.statut, StatusCode::UNAUTHORIZED);
                            assert_eq!(reponse.cookie, "");
                        }

                        #[tokio::test]
                        async fn le_html_saisi_est_echappe() {
                            let site = site().await;
                            let cookie = connecter(&site).await;
                            envoyer(&site, "POST", "/ajouter", &cookie, "titre=<script>").await;
                            let page = envoyer(&site, "GET", "/", &cookie, "").await.page;
                            assert!(page.contains("&#60;script&#62;"));
                            assert!(!page.contains("<script>"));
                        }

                        #[tokio::test]
                        async fn la_deconnexion_ferme_la_session() {
                            let site = site().await;
                            let cookie = connecter(&site).await;
                            assert_eq!(envoyer(&site, "GET", "/", &cookie, "").await.statut, StatusCode::OK);
                            envoyer(&site, "POST", "/deconnexion", &cookie, "").await;
                            assert_eq!(envoyer(&site, "GET", "/", &cookie, "").await.statut, StatusCode::SEE_OTHER);
                        }
                        """.trimIndent(),
                    action = FileAction.Write,
                ),
                Block.FileEdit(
                    path = "src/main.rs",
                    text = """
                        |mod tests;
                        |#[cfg(test)]
                        |mod tests_web;
                        """.trimMargin(),
                    action = FileAction.Replace("""
                        |mod tests;
                        """.trimMargin()),
                ),
                Block.Shell(
                    command = """
                        cargo test
                        """.trimIndent(),
                    output = """
                        test result: ok. 7 passed; 0 failed
                        """.trimIndent(),
                ),
                Block.Tip(
                    "Pourquoi tester un cookie inventé ?",
                    "Vérifier qu'on entre avec la bonne clé ne suffit pas : il faut aussi vérifier qu'une fausse clé est refusée. Les tests de sécurité portent surtout sur ce qui doit **échouer**.",
                ),
            ),
        ),
        Lesson(
            id = "p3-l8",
            title = "Mettre le site en ligne",
            goal = "Régler le cookie pour HTTPS et produire la version finale.",
            pdfSection = null,
            blocks = listOf(
                Block.P("En ligne, ton site sera en HTTPS. L'attribut `Secure` interdit alors au navigateur d'envoyer le cookie sur une connexion non chiffrée. Sur ton PC, sans HTTPS, il gênerait : on le rend réglable."),
                Block.FileEdit(
                    path = "src/session.rs",
                    text = """
                        |pub async fn ouvrir(base: &SqlitePool) -> Result<Cookie<'static>, ApiErreur> {
                        |    let https = std::env::var("SITE_HTTPS").is_ok_and(|valeur| valeur == "1");
                        """.trimMargin(),
                    action = FileAction.Replace("""
                        |pub async fn ouvrir(base: &SqlitePool) -> Result<Cookie<'static>, ApiErreur> {
                        """.trimMargin()),
                ),
                Block.FileEdit(
                    path = "src/session.rs",
                    text = """
                        |        .http_only(true)
                        |        .secure(https)
                        """.trimMargin(),
                    action = FileAction.Replace("""
                        |        .http_only(true)
                        """.trimMargin()),
                ),
                Block.Shell(
                    command = """
                        cargo build --release
                        """.trimIndent(),
                ),
                Block.Shell(
                    command = """
                        SITE_HTTPS=1 API_JETON=secret SITE_MOT_DE_PASSE=ouvre-toi API_BASE=sqlite:prod.db ./target/release/taches-api
                        """.trimIndent(),
                    kind = ShellKind.Server,
                ),
                Block.Shell(
                    command = """
                        curl -s -i -d "mot_de_passe=ouvre-toi" http://127.0.0.1:3000/connexion
                        """.trimIndent(),
                    output = """
                        HttpOnly; SameSite=Lax; Secure; Path=/
                        """.trimIndent(),
                ),
                Block.P("Les modèles et le CSS sont dans l'exécutable : le `Dockerfile` du projet 2 convient sans changement."),
                Block.Warn(
                    "Chez ton hébergeur",
                    "• Définis `API_JETON`, `SITE_MOT_DE_PASSE` (long et unique) et `SITE_HTTPS=1`.\n• Limite les essais de connexion, par exemple avec la crate `tower_governor` ou ton proxy.\n• Pour plusieurs utilisateurs, il faudra une table de comptes et des mots de passe hachés avec `argon2`.",
                ),
                Block.Tip(
                    "Pour aller plus loin",
                    "Affiche d'abord les tâches à faire, ajoute une page pour modifier un titre, ou découvre `htmx` pour cocher une tâche sans recharger la page. Pour écrire aussi le code du navigateur en Rust, regarde `leptos`.",
                ),
            ),
        ),
    ),
    exercises = listOf(
        Exercise.Choice(
            id = "p3-e1",
            title = "Rediriger après un POST",
            prompt = "Pourquoi répondre par une redirection après l'ajout d'une tâche ?",
            explanation = "Après une redirection 303, le navigateur affiche une page obtenue par GET. La recharger ne renvoie plus le formulaire.",
            options = listOf(
                "Pour que recharger la page n'ajoute pas la tâche une seconde fois",
                "Parce qu'un POST ne peut pas renvoyer de HTML",
                "Pour que la page s'affiche plus vite",
                "Pour cacher l'adresse du serveur",
            ),
            correct = 0,
        ),
        Exercise.WriteCode(
            id = "p3-e2",
            title = "Échapper du HTML",
            prompt = "Complète `echapper` : remplace `&` par `&amp;`, `<` par `&lt;` et `>` par `&gt;`.",
            explanation = "Le `&` doit être traité en premier, sinon on abîmerait les `&lt;` que l'on vient de créer. askama fait ce travail pour toi.",
            starter = "fn echapper(texte: &str) -> String {\n    \n}\n\nfn main() {\n    println!(\"{}\", echapper(\"<b>R&D</b>\"));\n}\n",
            expectedStdout = "&lt;b&gt;R&amp;D&lt;/b&gt;",
            hint = "Enchaîne trois appels à `replace`, en commençant par `&`.",
            solution = """
                fn echapper(texte: &str) -> String {
                    texte
                        .replace('&', "&amp;")
                        .replace('<', "&lt;")
                        .replace('>', "&gt;")
                }

                fn main() {
                    println!("{}", echapper("<b>R&D</b>"));
                }
            """.trimIndent(),
        ),
        Exercise.FillBlanks(
            id = "p3-e3",
            title = "Boucler dans un modèle",
            prompt = "Complète la boucle askama qui affiche chaque tâche.",
            explanation = "Les instructions s'écrivent entre `{%` et `%}`, et une boucle se ferme avec `endfor`.",
            template = "{% ___ tache in taches %}\n  <li>{{ tache.titre }}</li>\n{% ___ %}",
            answers = listOf(listOf("for"), listOf("endfor")),
        ),
        Exercise.Choice(
            id = "p3-e4",
            title = "Le cookie de session",
            prompt = "Que change `http_only(true)` sur le cookie de session ?",
            explanation = "Même si un script malveillant s'exécutait dans la page, il ne pourrait pas voler la session. C'est `Secure` qui impose HTTPS.",
            options = listOf(
                "JavaScript ne peut plus lire le cookie",
                "Le cookie n'est envoyé qu'en HTTPS",
                "Le cookie n'expire jamais",
                "Le cookie est chiffré",
            ),
            correct = 0,
        ),
        Exercise.Predict(
            id = "p3-e5",
            title = "Lire un cookie",
            prompt = "Qu'affiche ce programme ? Écris la sortie exacte.",
            explanation = "`split_once` coupe au premier `=`. Sans `=`, il renvoie None.",
            code = """
                fn main() {
                    println!("{:?}", "session=a1=b2".split_once('='));
                    println!("{:?}", "session".split_once('='));
                }
            """.trimIndent(),
            expected = "Some((\"session\", \"a1=b2\"))\nNone",
        ),
    ),
)
