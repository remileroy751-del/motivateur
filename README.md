# Motivateur 🌅

Application Android (Kotlin) qui affiche une citation de motivation le matin, à midi et le soir — même écran verrouillé, la citation apparaît dès que l'utilisateur déverrouille son téléphone.

## Fonctionnalités
- Choix de la langue au premier lancement (Français / English), indépendant de la langue du système.
- 5 catégories : Développement personnel, Estime de soi, Stoïcisme, Morale et leçons de vie, Sagesse biblique.
- 250 citations incluses (125 par langue, 25 par catégorie), avec des citations spécifiques "matin" (énergisantes) et "soir" (apaisantes, sommeil).
- Écran de paramètres : sélection de la catégorie + activation/désactivation Matin / Midi / Soir + réglage de l'heure de chaque créneau.
- **La citation s'affiche seulement après le vrai déverrouillage du téléphone** : à l'heure programmée, une notification discrète apparaît (visible même écran verrouillé), puis dès que le propriétaire déverrouille réellement son téléphone, la carte de citation plein écran apparaît automatiquement.
- 15 photos de fond (les tiennes) réparties sur les 250 citations, au format carte 4:5.
- Écran d'affichage de la citation avec boutons **J'aime** ❤️, **Favori** ⭐ et **Fermer** ✕.
- Les citations aimées/favorites sont sauvegardées en base locale (Room).
- Reprogrammation automatique des alarmes après redémarrage du téléphone.

## Comment fonctionne "l'attente du déverrouillage"
1. À l'heure programmée (matin/midi/soir), l'app choisit une citation et affiche une notification classique (visible dans le volet de notifications et, selon les réglages du téléphone, sur l'écran verrouillé) — mais n'ouvre **pas** automatiquement la carte plein écran à ce moment-là.
2. Dès que l'utilisateur déverrouille réellement son téléphone (empreinte, code, glissement...), l'app détecte cet événement système et ouvre immédiatement la carte de citation en plein écran.
3. Un appui manuel sur la notification (avant même le déverrouillage complet) ouvre aussi la citation directement, au cas où l'utilisateur préfère la voir tout de suite.

⚠️ Limite technique Android : cette détection du déverrouillage repose sur un écouteur actif tant que le processus de l'application est en mémoire. Dans l'usage normal (l'app vient d'être réveillée par l'alarme), cela fonctionne de façon fiable. Si le système a complètement tué le processus de l'app entre-temps (téléphone resté verrouillé très longtemps, gestion agressive de la batterie sur certains téléphones Xiaomi/Huawei/Samsung), la citation s'affichera au prochain déverrouillage suivant l'ouverture de l'app plutôt qu'immédiatement. Pense à désactiver l'optimisation de batterie pour Motivateur dans les réglages du téléphone si tu veux la fiabilité maximale.

## Comment ouvrir le projet
1. Installe [Android Studio](https://developer.android.com/studio) (version récente, ex. Hedgehog ou plus).
2. `File > Open`, puis sélectionne le dossier `Motivateur` (celui qui contient `settings.gradle`).
3. Le wrapper Gradle (`gradlew`, `gradle-wrapper.jar`) est déjà inclus, donc Android Studio peut synchroniser directement sans rien télécharger de plus que les dépendances.
4. Laisse le Gradle Sync se terminer (ça télécharge les dépendances : Room, AppCompat, Material, etc.)
5. Branche un téléphone Android (ou lance un émulateur) et clique sur ▶️ Run.

## Compilation automatique sur GitHub
Le projet inclut un workflow GitHub Actions (`.github/workflows/android-build.yml`) qui compile automatiquement un APK de debug à chaque `push` sur `main`, à chaque pull request, ou manuellement depuis l'onglet **Actions** de ton dépôt GitHub (bouton "Run workflow").

Pour l'utiliser :
1. Crée un nouveau dépôt sur GitHub et pousse le contenu de ce dossier (`git init`, `git add .`, `git commit -m "Initial commit"`, `git remote add origin <ton-repo>`, `git push`).
2. Va dans l'onglet **Actions** de ton dépôt GitHub : le build se lance automatiquement.
3. Une fois le build terminé (vert ✅), ouvre le run et télécharge l'artefact **motivateur-debug-apk** dans la section "Artifacts" en bas de page : c'est ton APK installable, généré sans avoir besoin d'Android Studio.

## Ajouter tes propres images de fond (format 4:5)
Les images sont déjà en place ! Tes 15 photos ont été recadrées et redimensionnées en 1080×1350 (format 4:5) et placées dans `app/src/main/res/drawable-nodpi/` (`quote_bg_0.jpg` à `quote_bg_14.jpg`). Les 250 citations y sont réparties automatiquement (le champ `"bg"` dans les JSON).

Pour changer ou ajouter des images plus tard :
1. Prépare tes images au format portrait 4:5 (ex. 1080×1350 px), format `.jpg` ou `.png`.
2. Remplace ou ajoute-les dans `app/src/main/res/drawable-nodpi/`, nommées `quote_bg_0.jpg`, `quote_bg_1.jpg`, etc. (numérotation continue, sans trou).
3. Si tu ajoutes plus de 15 images, mets à jour la liste `backgroundDrawables` dans `QuoteDisplayActivity.kt` et éventuellement le champ `"bg"` dans les fichiers JSON de citations pour couvrir tes nouveaux index (une image peut être réutilisée pour plusieurs citations sans souci).

Le texte de la citation est automatiquement centré par-dessus l'image avec un léger voile sombre pour rester bien lisible.

## Ajouter ou modifier des citations
Les citations sont dans :
- `app/src/main/assets/quotes_fr.json`
- `app/src/main/assets/quotes_en.json`

Chaque citation a ce format :
```json
{"text": "Ta citation ici.", "author": "Optionnel", "category": "development", "moment": "any", "bg": 0}
```
- `category` : `development`, `self_esteem`, `stoicism`, `life_lessons`, ou `biblical_wisdom`.
- `moment` : `morning` (énergisante), `evening` (apaisante/sommeil), ou `any` (utilisable à midi ou n'importe quand).
- `bg` : index de l'image de fond à utiliser (0 à 5, ou plus si tu en ajoutes).

⚠️ La base de données ne se recharge qu'une seule fois (au tout premier lancement). Si tu modifies les JSON après avoir déjà testé l'app, désinstalle puis réinstalle l'app pour forcer le rechargement, ou augmente la version de la base dans `AppDatabase.kt` avec une migration.

## Permissions demandées
- `SCHEDULE_EXACT_ALARM` / `USE_EXACT_ALARM` : nécessaires pour déclencher les citations pile à l'heure choisie (Android 12+ demande une autorisation explicite, gérée automatiquement dans `SettingsActivity`).
- `POST_NOTIFICATIONS` : requise sur Android 13+ pour envoyer la notification.
- `RECEIVE_BOOT_COMPLETED` : reprogramme les alarmes après redémarrage.

## Structure du code
```
app/src/main/java/com/motivateur/app/
├── MainActivity.kt              -> Choix de la langue (1er lancement)
├── SettingsActivity.kt          -> Paramètres (catégorie, créneaux, heures)
├── QuoteDisplayActivity.kt      -> Écran plein écran affichant la citation
├── MotivateurApp.kt             -> Crée le canal de notification
├── data/                        -> Room (Quote, DAO, Database, Seeder JSON)
├── model/                       -> Category, TimeSlot, QuoteMoment
├── prefs/                       -> PreferencesManager (SharedPreferences, dont "citation en attente")
├── scheduler/                   -> AlarmScheduler, QuoteAlarmReceiver, UnlockReceiver, BootReceiver
└── util/                        -> LocaleHelper (langue interne à l'app)
```

## Prochaines améliorations possibles
- Ajouter un écran "Mes favoris" listant les citations likées/favorites.
- Ajouter un widget d'écran d'accueil.
- Ajouter davantage de citations ou une catégorie personnalisée.
- Ajouter un partage de citation (image) vers les réseaux sociaux.
