# Génère res/values/strings.xml (anglais) et res/values-fr/strings.xml (français) de Sanctuary.
import sys, html
ROOT = sys.argv[1]

FIXED = {
    "app_name": "Sanctuary",
    "app_privacyPolicyUrl": "https://github.com/KonsomeJona/Sanctuary/blob/main/PRIVACY.md",
    "app_author": "Jonathan Odul",
}

S = {}
def s(key, en, fr): S[key] = (en, fr)

# --- Général
s("toast_locked_hidden", "Sanctuary locked: apps are hidden.", "Sanctuary verrouillé : les apps sont masquées.")
s("toast_locked_paused", "Sanctuary locked: apps are paused.", "Sanctuary verrouillé : les apps sont en pause.")
s("toast_unlocked", "Sanctuary is open: your apps are back.", "Sanctuary est ouvert : tes apps sont revenues.")
s("notif_channel", "Quick lock", "Verrouillage rapide")
s("notif_lock_title", "Lock Sanctuary", "Verrouiller Sanctuary")
s("notif_lock_text", "Tap to hide your Sanctuary apps and lock it.", "Touche pour masquer les apps de Sanctuary et le verrouiller.")
s("support_short", "Blocked by Sanctuary. Open Sanctuary > Protections to change it.",
  "Bloqué par Sanctuary. Ouvre Sanctuary > Protections pour changer ce réglage.")
s("support_long", "This setting is controlled by Sanctuary, the app that manages this private space. Open Sanctuary (icon with a briefcase), go to Protections and switch the matching option off.",
  "Ce réglage est contrôlé par Sanctuary, l'app qui gère cet espace privé. Ouvre Sanctuary (icône avec une mallette), va dans Protections et désactive l'option correspondante.")
s("tile_lock", "Lock Sanctuary", "Verrouiller Sanctuary")
s("tile_locked", "Sanctuary locked", "Sanctuary verrouillé")
s("reset_password_success", "The Sanctuary code has been removed.", "Le code de Sanctuary a été supprimé.")
s("reset_password_error", "Could not remove the code. On Android 7 this is not possible; otherwise try again after unlocking Sanctuary once.",
  "Impossible de supprimer le code. Sur Android 7 ce n'est pas possible ; sinon réessaie après avoir déverrouillé Sanctuary une fois.")
s("confirm", "Continue", "Continuer")
s("optional", "optional", "facultatif")
s("never", "Never", "Jamais")
s("off", "Off", "Désactivé")
s("minutes", "%1$d min", "%1$d min")
s("system_default", "System default", "Réglage du téléphone")
s("saved", "Saved", "Enregistré")
s("save", "Save", "Enregistrer")
s("a11y_expand", "Show details", "Afficher le détail")
s("a11y_collapse", "Hide details", "Masquer le détail")
s("a11y_done", "Done", "Fait")
s("a11y_todo", "To do", "À faire")
s("a11y_back", "Back", "Retour")

# --- Accueil côté personnel
s("w_p1_title", "A second phone inside your phone", "Un deuxième téléphone dans ton téléphone")
s("w_p1_body", "Sanctuary creates a separate, private space on this phone, built on Android's \"work profile\".\n\nApps you put in it have their own accounts, their own data and their own settings. They cannot see your personal apps, photos or files, and your personal apps cannot see them.",
  "Sanctuary crée un espace séparé et privé sur ce téléphone, grâce au « profil professionnel » d'Android.\n\nLes apps que tu y mets ont leurs propres comptes, leurs propres données et leurs propres réglages. Elles ne voient ni tes apps personnelles, ni tes photos, ni tes fichiers, et tes apps personnelles ne les voient pas non plus.")
s("w_p2_title", "Hide and lock in one tap", "Masquer et verrouiller en un geste")
s("w_p2_body", "• Give Sanctuary its own code, different from your phone's.\n• One tap hides (or pauses) every app inside, and locks the space.\n• Open Sanctuary again to bring them back.\n• Quick button in the notification shade and an automatic re-lock timer.",
  "• Donne à Sanctuary son propre code, différent de celui du téléphone.\n• Un seul geste masque (ou met en pause) toutes les apps du coffre et le verrouille.\n• Rouvre Sanctuary pour les faire revenir.\n• Bouton rapide dans le volet des notifications et re-verrouillage automatique.")
s("w_step", "Step %1$d of %2$d", "Étape %1$d sur %2$d")
s("w_back", "Back", "Retour")
s("w_next", "Next", "Suivant")
s("w_create", "Create my Sanctuary", "Créer mon Sanctuary")
s("w_uninstall", "Uninstall this copy", "Désinstaller cette copie")
s("w_already_title", "Sanctuary is ready", "Sanctuary est prêt")
s("w_failed_title", "The creation did not finish", "La création n'a pas abouti")
s("w_try_again", "Try again", "Réessayer")
s("w_started_title", "Almost done", "Presque fini")
s("w_close", "Close", "Fermer")

# --- Premier lancement dans le coffre
s("ob_title", "Your Sanctuary is ready", "Ton Sanctuary est prêt")
s("ob_body", "You are now inside your private space. Here is how to find your way around.", "Tu es maintenant dans ton espace privé. Voici comment t'y retrouver.")
s("ob_badge_title", "The briefcase badge", "Le badge en forme de mallette")
s("ob_next_title", "Three things to do now", "Trois choses à faire maintenant")
s("ob_start", "Let's go", "C'est parti")

# --- Onglets / accueil
s("tab_home", "Home", "Accueil")
s("tab_apps", "Apps", "Apps")
s("tab_protections", "Protections", "Protections")
s("tab_settings", "Settings", "Réglages")
s("help_title", "Help", "Aide")
s("home_open_title", "Sanctuary is open", "Sanctuary est ouvert")
s("home_open_body_hide", "Your private apps are visible. Locking hides them all and locks this space with its code.",
  "Tes apps privées sont visibles. Verrouiller les masque toutes et ferme cet espace avec son code.")
s("home_open_body_suspend", "Your private apps are usable. Locking pauses them (greyed out, no notifications) and locks this space with its code.",
  "Tes apps privées sont utilisables. Verrouiller les met en pause (grisées, sans notifications) et ferme cet espace avec son code.")
s("home_lock_now", "Lock now", "Verrouiller maintenant")
s("lock_dialog_title", "Lock Sanctuary?", "Verrouiller Sanctuary ?")
s("lock_dialog_body_hide", "Every app inside Sanctuary will disappear from your screen and stop running. To bring them back, open Sanctuary again.",
  "Toutes les apps de Sanctuary vont disparaître de l'écran et s'arrêter. Pour les faire revenir, rouvre Sanctuary.")
s("lock_dialog_body_suspend", "Every app inside Sanctuary will be paused: still visible but greyed out, they cannot open or send notifications. To resume them, open Sanctuary again.",
  "Toutes les apps de Sanctuary vont être mises en pause : toujours visibles mais grisées, elles ne s'ouvrent plus et n'envoient plus de notifications. Pour les reprendre, rouvre Sanctuary.")
s("lock_dialog_no_password", "Sanctuary has no code yet: anyone holding your phone could open it again. Set a code first for real protection.",
  "Sanctuary n'a pas encore de code : quiconque tient ton téléphone pourra le rouvrir. Définis d'abord un code pour une vraie protection.")
s("home_checklist", "Security checklist", "Liste de contrôle")
s("home_checklist_intro", "A few steps make your Sanctuary much safer.", "Quelques étapes rendent ton Sanctuary bien plus sûr.")
s("chk_password", "A code for Sanctuary", "Un code pour Sanctuary")
s("chk_password_d", "A code different from your phone's, asked each time you open this space.", "Un code différent de celui du téléphone, demandé à chaque ouverture de cet espace.")
s("chk_password_action", "Set the code", "Définir le code")
s("chk_recommended", "Recommended protections", "Protections conseillées")
s("chk_recommended_d", "No screenshots, no copy-paste to the personal side, hidden notification content, and other options that rarely get in the way.",
  "Pas de captures d'écran, pas de copier-coller vers le côté personnel, contenu des notifications masqué, et d'autres options qui gênent rarement.")
s("chk_recommended_count", "%1$d of %2$d active", "%1$d sur %2$d actives")
s("chk_recommended_action", "Apply the recommended protections", "Appliquer les protections conseillées")
s("chk_recommended_done", "%1$d protection(s) turned on.", "%1$d protection(s) activée(s).")
s("chk_notifications", "Notifications allowed", "Notifications autorisées")
s("chk_notifications_d", "Needed for the quick-lock notification.", "Nécessaire pour la notification de verrouillage rapide.")
s("chk_notifications_action", "Allow", "Autoriser")
s("chk_tile", "Quick-lock tile", "Tuile de verrouillage rapide")
s("chk_tile_d", "Add a \"Lock Sanctuary\" button to your quick settings.", "Ajoute un bouton « Verrouiller Sanctuary » à tes réglages rapides.")
s("chk_tile_d_old", "Pull down the quick settings, tap the pencil and drag \"Lock Sanctuary\" into place.",
  "Descends les réglages rapides, touche le crayon et fais glisser « Verrouiller Sanctuary » à sa place.")
s("chk_tile_action", "Add the tile", "Ajouter la tuile")
s("home_understand", "Understand", "Comprendre")
s("home_what_title", "What is Sanctuary, exactly?", "Sanctuary, c'est quoi exactement ?")
s("home_what_body", "Sanctuary is the manager of an Android work profile: a second space on your phone with its own apps, accounts and data. Android itself keeps the two spaces apart; Sanctuary lets you lock that space, choose what its apps may do, and explains each option.",
  "Sanctuary est le gestionnaire d'un profil professionnel Android : un deuxième espace sur ton téléphone, avec ses propres apps, comptes et données. C'est Android qui sépare les deux espaces ; Sanctuary te permet de verrouiller cet espace, de choisir ce que ses apps ont le droit de faire, et t'explique chaque option.")
s("home_lock_vs_pw_title", "Locking vs. the code: what is the difference?", "Verrouiller ou le code : quelle différence ?")
s("home_lock_vs_pw_body", "The code protects the entrance: Android asks for it to open Sanctuary and its apps. Locking goes further: it also hides or pauses the apps so nobody even sees them. Use both for the best protection.",
  "Le code protège l'entrée : Android le demande pour ouvrir Sanctuary et ses apps. Verrouiller va plus loin : les apps sont aussi masquées ou mises en pause, personne ne les voit. Utilise les deux pour la meilleure protection.")
s("home_more_help", "More answers in Help", "Plus de réponses dans l'Aide")
s("tuto_title", "Video tutorial", "Tutoriel vidéo")
s("tuto_open", "Watch the video tutorial (2 min)", "Regarder le tutoriel vidéo (2 min, en anglais)")
s("tuto_intro", "Everything you need in two minutes: create Sanctuary, add your apps, give it its own code, apply the protections and lock it in one tap. The video is stored in the app: it works without Internet.", "L'essentiel en deux minutes : créer Sanctuary, ajouter tes apps, lui donner son propre code, appliquer les protections et le verrouiller en un geste. La vidéo, en anglais, est rangée dans l'app : elle marche sans Internet.")
s("tuto_github", "Watch it online, on the GitHub page", "La voir en ligne, sur la page GitHub")
s("tuto_error", "This phone cannot play the video.", "Ce téléphone ne peut pas lire la vidéo.")
s("home_go_apps", "Manage apps", "Gérer les apps")
s("home_go_protections", "See protections", "Voir les protections")

# --- Protections
s("prot_intro", "Each protection only applies to the apps inside Sanctuary. Your personal space is never affected.",
  "Chaque protection ne s'applique qu'aux apps de Sanctuary. Ton espace personnel n'est jamais touché.")
s("prot_recommended", "Recommended", "Conseillé")
s("prot_needs_android", "Needs Android %1$s", "Nécessite Android %1$s")
s("prot_error", "Android refused this change: %1$s", "Android a refusé ce changement : %1$s")
s("cat_privacy", "Privacy", "Vie privée")
s("cat_privacy_intro", "What the apps inside Sanctuary can see and record.", "Ce que les apps de Sanctuary peuvent voir et enregistrer.")
s("cat_sharing", "Sharing between the two spaces", "Partage entre les deux espaces")
s("cat_sharing_intro", "What may cross between Sanctuary and your personal space.", "Ce qui peut passer de Sanctuary à ton espace personnel, et inversement.")
s("cat_lockscreen", "Lock screen", "Écran de verrouillage")
s("cat_lockscreen_intro", "What shows while the phone is locked and how Sanctuary unlocks.", "Ce qui s'affiche téléphone verrouillé et comment Sanctuary se déverrouille.")
s("cat_apps", "Apps and accounts", "Apps et comptes")
s("cat_apps_intro", "Who may add, remove or inspect apps inside Sanctuary.", "Qui peut ajouter, supprimer ou inspecter les apps de Sanctuary.")

s("p_camera", "Block the camera", "Bloquer la caméra")
s("p_camera_d", "Apps inside Sanctuary cannot take photos or videos.", "Les apps de Sanctuary ne peuvent ni prendre de photos ni filmer.")
s("p_camera_c", "Video calls and QR-code scanning inside Sanctuary stop working.", "Les appels vidéo et la lecture de QR codes dans Sanctuary ne marchent plus.")
s("p_microphone", "Block the microphone", "Bloquer le micro")
s("p_microphone_d", "Apps inside Sanctuary cannot record sound.", "Les apps de Sanctuary ne peuvent plus enregistrer de son.")
s("p_microphone_c", "Calls and voice messages from Sanctuary apps will be silent.", "Les appels et messages vocaux des apps de Sanctuary seront muets.")
s("p_location", "Hide my location", "Cacher ma position")
s("p_location_d", "Apps inside Sanctuary cannot know where you are.", "Les apps de Sanctuary ne peuvent pas savoir où tu es.")
s("p_location_c", "Maps, delivery and weather apps inside Sanctuary lose your position.", "Les apps de carte, de livraison ou de météo dans Sanctuary perdent ta position.")
s("p_screenshots", "Block screenshots", "Bloquer les captures d'écran")
s("p_screenshots_d", "No screenshot or screen recording of Sanctuary apps; their preview is also blank in the recent-apps list.",
  "Aucune capture ni enregistrement d'écran des apps de Sanctuary ; leur aperçu est aussi masqué dans les apps récentes.")
s("p_screenshots_c", "You will not be able to screenshot a Sanctuary app yourself either.", "Tu ne pourras plus faire de capture d'une app de Sanctuary toi non plus.")
s("p_contentCapture", "Block screen analysis", "Bloquer l'analyse de l'écran")
s("p_contentCapture_d", "The system assistant cannot read what Sanctuary apps display (for example \"what's on my screen\" features).",
  "L'assistant du système ne peut pas lire ce qu'affichent les apps de Sanctuary (par exemple les fonctions « ce qu'il y a à l'écran »).")
s("p_contentSuggestions", "Block smart suggestions", "Bloquer les suggestions intelligentes")
s("p_contentSuggestions_d", "The system does not build suggestions (text, actions) from what you do in Sanctuary.",
  "Le système ne fabrique pas de suggestions (texte, actions) à partir de ce que tu fais dans Sanctuary.")
s("p_autofill", "Block autofill", "Bloquer le remplissage automatique")
s("p_autofill_d", "Password managers and autofill services cannot read or fill fields in Sanctuary apps.",
  "Les gestionnaires de mots de passe et services de saisie automatique ne peuvent ni lire ni remplir les champs des apps de Sanctuary.")
s("p_autofill_c", "You will type your passwords by hand inside Sanctuary.", "Tu taperas tes mots de passe à la main dans Sanctuary.")
s("p_copyPaste", "Block copy-paste to the personal side", "Bloquer le copier-coller vers le côté personnel")
s("p_copyPaste_d", "Text copied inside Sanctuary cannot be pasted in your personal apps, and the other way round.",
  "Un texte copié dans Sanctuary ne peut pas être collé dans tes apps personnelles, et inversement.")
s("p_copyPaste_c", "Copying a code or address between the two spaces no longer works.", "Copier un code ou une adresse d'un espace à l'autre ne marche plus.")
s("p_shareInto", "Block sharing into Sanctuary", "Bloquer le partage vers Sanctuary")
s("p_shareInto_d", "Personal apps can no longer \"Share\" a photo, link or file into a Sanctuary app.",
  "Les apps personnelles ne peuvent plus « Partager » une photo, un lien ou un fichier vers une app de Sanctuary.")
s("p_callerId", "Hide Sanctuary contacts from calls", "Cacher les contacts de Sanctuary lors des appels")
s("p_callerId_d", "When someone calls, your personal phone app will not show a name taken from Sanctuary's contacts.",
  "Quand quelqu'un appelle, l'app Téléphone personnelle n'affiche pas de nom tiré des contacts de Sanctuary.")
s("p_contactsSearch", "Hide Sanctuary contacts from search", "Cacher les contacts de Sanctuary dans la recherche")
s("p_contactsSearch_d", "Your personal apps cannot find Sanctuary's contacts when you search.",
  "Tes apps personnelles ne trouvent pas les contacts de Sanctuary quand tu cherches.")
s("p_bluetoothContacts", "Do not share contacts with Bluetooth devices", "Ne pas partager les contacts en Bluetooth")
s("p_bluetoothContacts_d", "Your car or headset will not receive Sanctuary's contacts.", "Ta voiture ou ton casque ne reçoivent pas les contacts de Sanctuary.")
s("p_bluetoothSharing", "Block sending files over Bluetooth", "Bloquer l'envoi de fichiers en Bluetooth")
s("p_bluetoothSharing_d", "Sanctuary apps cannot send files to another device over Bluetooth.", "Les apps de Sanctuary ne peuvent pas envoyer de fichiers à un autre appareil en Bluetooth.")
s("p_printing", "Block printing", "Bloquer l'impression")
s("p_printing_d", "Documents from Sanctuary apps cannot be printed.", "Les documents des apps de Sanctuary ne peuvent pas être imprimés.")
s("p_lockNotifications", "Hide notification content on the lock screen", "Masquer le contenu des notifications sur l'écran verrouillé")
s("p_lockNotifications_d", "While the phone is locked, Sanctuary notifications only show that something arrived, never the text.",
  "Téléphone verrouillé, les notifications de Sanctuary indiquent seulement qu'un message est arrivé, jamais son texte.")
s("p_noFingerprint", "Code only: no fingerprint", "Code seulement : pas d'empreinte")
s("p_noFingerprint_d", "Sanctuary can only be opened with its code, not with a fingerprint.", "Sanctuary ne s'ouvre qu'avec son code, pas avec une empreinte.")
s("p_noFingerprint_c", "Useful if someone could force your finger or face; less convenient every day.",
  "Utile si quelqu'un pouvait forcer ton doigt ou ton visage ; moins pratique au quotidien.")
s("p_noFaceIris", "Code only: no face or iris", "Code seulement : ni visage ni iris")
s("p_noFaceIris_d", "Sanctuary can only be opened with its code, not with face or iris unlock.", "Sanctuary ne s'ouvre qu'avec son code, pas avec le visage ou l'iris.")
s("p_installApps", "Block installing apps", "Bloquer l'installation d'apps")
s("p_installApps_d", "No new app can be installed inside Sanctuary, even from the Play Store.", "Aucune nouvelle app ne peut être installée dans Sanctuary, même depuis le Play Store.")
s("p_installApps_c", "Turn it off again before adding an app.", "Désactive-la avant d'ajouter une app.")
s("p_unknownSources", "Block apps from unknown sources", "Bloquer les apps de sources inconnues")
s("p_unknownSources_d", "Only the Play Store can install apps inside Sanctuary: no downloaded APK files.",
  "Seul le Play Store peut installer des apps dans Sanctuary : pas de fichiers APK téléchargés.")
s("p_uninstallApps", "Block uninstalling apps", "Bloquer la désinstallation d'apps")
s("p_uninstallApps_d", "Apps inside Sanctuary cannot be removed by mistake.", "Les apps de Sanctuary ne peuvent pas être supprimées par erreur.")
s("p_modifyAccounts", "Lock the accounts", "Figer les comptes")
s("p_modifyAccounts_d", "No account can be added to or removed from Sanctuary.", "Aucun compte ne peut être ajouté à Sanctuary ni retiré.")
s("p_modifyAccounts_c", "Add your Google account first, or the Play Store inside Sanctuary will not work.",
  "Ajoute d'abord ton compte Google, sinon le Play Store de Sanctuary ne marchera pas.")
s("p_debugging", "Block developer access", "Bloquer l'accès développeur")
s("p_debugging_d", "USB debugging tools (ADB) cannot read Sanctuary apps and data.", "Les outils de débogage USB (ADB) ne peuvent pas lire les apps et données de Sanctuary.")
s("p_credentials", "Lock security certificates", "Figer les certificats de sécurité")
s("p_credentials_d", "Nobody can add a certificate that could let someone read Sanctuary's encrypted traffic.",
  "Personne ne peut ajouter un certificat qui permettrait de lire le trafic chiffré de Sanctuary.")

# --- Apps
s("apps_intro", "Apps in Sanctuary live apart from your personal apps, with their own accounts and data.",
  "Les apps de Sanctuary vivent à part de tes apps personnelles, avec leurs propres comptes et données.")
s("apps_play", "Install from the Play Store", "Installer depuis le Play Store")
s("apps_play_missing", "The Play Store is not available inside Sanctuary. Enable it below in \"System apps\" if it is listed.",
  "Le Play Store n'est pas disponible dans Sanctuary. Active-le plus bas dans « Apps système » s'il y figure.")
s("apps_in_vault", "In your Sanctuary (%1$d)", "Dans ton Sanctuary (%1$d)")
s("apps_in_vault_d", "Switch an app off to hide it permanently, even while Sanctuary is open.",
  "Désactive une app pour la masquer en permanence, même quand Sanctuary est ouvert.")
s("apps_none", "No app yet. Install one from the Play Store or copy one below.", "Pas encore d'app. Installes-en une depuis le Play Store ou copies-en une ci-dessous.")
s("apps_visible", "Visible when Sanctuary is open", "Visible quand Sanctuary est ouvert")
s("apps_hidden_always", "Always hidden", "Toujours masquée")
s("apps_copy_title", "Copy an app from your personal space", "Copier une app de ton espace personnel")
s("apps_copy_d", "Apps already on your phone can be added to Sanctuary without downloading them again. The copy starts empty: you sign in again inside Sanctuary.",
  "Les apps déjà présentes sur ton téléphone peuvent être ajoutées à Sanctuary sans les retélécharger. La copie démarre vide : tu te reconnectes dans Sanctuary.")
s("apps_copy_none", "No other app found on the personal side.", "Aucune autre app trouvée côté personnel.")
s("apps_copy_action", "Copy", "Copier")
s("apps_copy_confirm_t", "Copy %1$s into Sanctuary?", "Copier %1$s dans Sanctuary ?")
s("apps_copy_confirm_d", "A second, independent copy of this app will appear inside Sanctuary. Your personal copy and its data are not touched.",
  "Une deuxième copie, indépendante, de cette app va apparaître dans Sanctuary. Ta copie personnelle et ses données ne sont pas touchées.")
s("apps_copy_ok", "%1$s is now inside Sanctuary.", "%1$s est maintenant dans Sanctuary.")
s("apps_copy_fail", "Android refused to copy %1$s.", "Android a refusé de copier %1$s.")
s("apps_system_title", "System apps", "Apps système")
s("apps_system_d", "Apps built into your phone that Android left out of Sanctuary when it was created.",
  "Apps intégrées au téléphone qu'Android a laissées hors de Sanctuary lors de sa création.")
s("apps_system_none", "Nothing to add.", "Rien à ajouter.")
s("apps_system_action", "Enable", "Activer")
s("apps_system_confirm_t", "Enable %1$s in Sanctuary?", "Activer %1$s dans Sanctuary ?")
s("apps_system_confirm_d", "This built-in app will appear inside Sanctuary with its own settings. Android does not allow removing a system app from Sanctuary afterwards, but you can still hide it.",
  "Cette app intégrée va apparaître dans Sanctuary avec ses propres réglages. Android ne permet plus ensuite de retirer une app système de Sanctuary, mais tu pourras toujours la masquer.")
s("apps_help_title", "Why is the same app here twice?", "Pourquoi la même app apparaît deux fois ?")
s("apps_help_body", "One copy is personal, the other (with the briefcase) lives in Sanctuary. They do not share accounts, data or notifications. It is the easiest way to have two accounts of the same app.",
  "Une copie est personnelle, l'autre (avec la mallette) vit dans Sanctuary. Elles ne partagent ni comptes, ni données, ni notifications. C'est le moyen le plus simple d'avoir deux comptes d'une même app.")

# --- Réglages
s("set_lock", "Locking", "Verrouillage")
s("set_lock_mode", "When Sanctuary locks, its apps are…", "Quand Sanctuary se verrouille, ses apps sont…")
s("set_lock_mode_locked", "Open Sanctuary first to change this.", "Ouvre d'abord Sanctuary pour changer ce réglage.")
s("mode_hide", "Hidden", "Masquées")
s("mode_suspend", "Paused", "En pause")
s("mode_hide_d", "They disappear completely from your screens and stop running in the background. The most discreet option.",
  "Elles disparaissent complètement de tes écrans et ne tournent plus en arrière-plan. L'option la plus discrète.")
s("mode_suspend_d", "They stay on your screens, greyed out; they cannot open nor send notifications. Faster to come back, your layout is kept.",
  "Elles restent sur tes écrans, grisées ; elles ne s'ouvrent plus et n'envoient plus de notifications. Retour plus rapide, ta disposition est gardée.")
s("set_autorelock", "Lock again automatically", "Re-verrouiller automatiquement")
s("set_autorelock_d", "Sanctuary locks itself this long after you open it.", "Sanctuary se verrouille tout seul ce temps après son ouverture.")
s("set_confirm_lock", "Ask before locking", "Demander avant de verrouiller")
s("set_confirm_lock_d", "Show an explanation before each lock.", "Afficher une explication avant chaque verrouillage.")
s("set_notification", "Quick-lock notification", "Notification de verrouillage rapide")
s("set_notification_d", "A discreet permanent notification: one tap locks Sanctuary.", "Une notification discrète et permanente : un appui verrouille Sanctuary.")
s("set_password", "Sanctuary code", "Code de Sanctuary")
s("set_password_d", "Asked by Android to open Sanctuary and its apps. It can be different from your phone's code.",
  "Demandé par Android pour ouvrir Sanctuary et ses apps. Il peut être différent du code du téléphone.")
s("set_password_change", "Set or change the code", "Définir ou changer le code")
s("set_password_remove", "Remove the code", "Supprimer le code")
s("set_password_remove_d", "Sanctuary will open without any code. This only works while you can still open Sanctuary: if you forget the code, there is no way back in and the space must be deleted with everything inside. Choose a code you will remember.",
  "Sanctuary s'ouvrira sans code. Cela ne marche que tant que tu peux encore ouvrir Sanctuary : si tu oublies le code, il n'y a plus moyen d'y entrer et il faudra supprimer l'espace avec tout son contenu. Choisis un code dont tu te souviendras.")
s("set_timeout", "Lock the code after inactivity", "Redemander le code après inactivité")
s("set_timeout_d", "After this long without use, Android asks for the Sanctuary code again. Without a code of its own, Android applies it to the whole phone's screen lock instead.",
  "Après ce temps sans utilisation, Android redemande le code de Sanctuary. Si Sanctuary n'a pas son propre code, Android l'applique au verrouillage de tout le téléphone.")
s("set_wipe_attempts", "Erase after wrong codes", "Effacer après des codes faux")
s("set_wipe_attempts_d", "After this many wrong codes in a row, Sanctuary and everything inside are erased. Your personal space is not touched.",
  "Après ce nombre de codes faux d'affilée, Sanctuary et tout son contenu sont effacés. Ton espace personnel n'est pas touché.")
s("set_wipe_attempts_c", "Irreversible: a child playing with your phone could trigger it.", "Irréversible : un enfant qui joue avec ton téléphone pourrait le déclencher.")
s("set_vpn", "Always-on VPN", "VPN toujours actif")
s("set_vpn_d", "Force all Sanctuary traffic through a VPN app installed inside Sanctuary. Without the VPN connected, Sanctuary apps have no Internet.",
  "Fait passer tout le trafic de Sanctuary par une app VPN installée dans Sanctuary. Sans VPN connecté, les apps de Sanctuary n'ont pas Internet.")
s("set_vpn_none", "No VPN app inside Sanctuary yet: install one from the Play Store first.", "Pas encore d'app VPN dans Sanctuary : installes-en une depuis le Play Store.")
s("set_vpn_c", "If the VPN stops working, Sanctuary apps lose Internet until you switch this off.", "Si le VPN tombe, les apps de Sanctuary perdent Internet jusqu'à ce que tu désactives ce réglage.")
s("set_name", "Name of your space", "Nom de ton espace")
s("set_name_d", "Shown by Android in the work tab and system screens.", "Affiché par Android dans l'onglet professionnel et les écrans du système.")
s("set_danger", "Danger zone", "Zone dangereuse")
s("set_wipe", "Delete Sanctuary", "Supprimer Sanctuary")
s("set_wipe_d", "Erases the private space with all its apps, accounts and data. Your personal space stays as it is.",
  "Efface l'espace privé avec toutes ses apps, ses comptes et ses données. Ton espace personnel reste tel quel.")
s("set_wipe_confirm", "Everything inside Sanctuary will be deleted for good: apps, accounts, photos, files. This cannot be undone.\n\nDelete Sanctuary now?",
  "Tout le contenu de Sanctuary va être supprimé définitivement : apps, comptes, photos, fichiers. C'est irréversible.\n\nSupprimer Sanctuary maintenant ?")

# --- Aide
s("help_faq", "Frequent questions", "Questions fréquentes")
s("help_about", "About", "À propos")
s("faq_profile_q", "What is a work profile?", "C'est quoi, un profil professionnel ?")
s("faq_profile_a", "An Android feature, first made for companies, that gives a phone a second, sealed space. Sanctuary uses it for you, personally: no company is involved.",
  "Une fonction d'Android, pensée d'abord pour les entreprises, qui donne au téléphone un deuxième espace étanche. Sanctuary l'utilise pour toi, à titre personnel : aucune entreprise n'est impliquée.")
s("faq_see_q", "Can Sanctuary see my personal data?", "Sanctuary peut-il voir mes données personnelles ?")
s("faq_see_a", "No. Android only gives Sanctuary control over its own space. It cannot read your personal apps, messages or photos, and it has no Internet permission to send anything anywhere.",
  "Non. Android ne donne à Sanctuary le contrôle que de son propre espace. Il ne peut lire ni tes apps personnelles, ni tes messages, ni tes photos, et il n'a pas la permission Internet pour envoyer quoi que ce soit.")
s("faq_lock_q", "How do I unlock Sanctuary?", "Comment déverrouiller Sanctuary ?")
s("faq_lock_a", "Open the Sanctuary app (icon with a briefcase). Android asks for the Sanctuary code if you set one, then all your apps come back.",
  "Ouvre l'app Sanctuary (icône avec la mallette). Android demande le code de Sanctuary si tu en as défini un, puis toutes tes apps reviennent.")
s("faq_modes_q", "Hidden or paused: which one should I choose?", "Masquées ou en pause : laquelle choisir ?")
s("faq_modes_a", "Hidden is more discreet: the apps vanish. Paused keeps your home-screen layout and is faster to resume, but people can see the greyed icons.",
  "Masquées est plus discret : les apps disparaissent. En pause garde ta disposition d'écran d'accueil et reprend plus vite, mais on voit les icônes grisées.")
s("faq_add_q", "How do I add apps?", "Comment ajouter des apps ?")
s("faq_add_a", "Use the Play Store with the briefcase, or copy an app you already have from the Apps tab (Android 9 and later).",
  "Utilise le Play Store avec la mallette, ou copie une app que tu as déjà depuis l'onglet Apps (Android 9 et plus).")
s("faq_twice_q", "Can I use two accounts of the same app?", "Puis-je utiliser deux comptes d'une même app ?")
s("faq_twice_a", "Yes: keep your usual account on the personal side and sign in with the other one in the Sanctuary copy.",
  "Oui : garde ton compte habituel côté personnel et connecte l'autre dans la copie de Sanctuary.")
s("faq_pause_q", "Can I switch the whole space off?", "Puis-je éteindre tout l'espace ?")
s("faq_pause_a", "Yes, with Android's own switch: \"Work apps\" in the quick settings or the \"Work\" tab of the app drawer. Everything stops until you switch it back on.",
  "Oui, avec l'interrupteur d'Android lui-même : « Applis professionnelles » dans les réglages rapides ou l'onglet « Travail » de la liste des apps. Tout s'arrête jusqu'à ce que tu le rallumes.")
s("faq_grey_q", "Why are some options greyed out?", "Pourquoi certaines options sont grisées ?")
s("faq_grey_a", "They need a newer Android version than the one on this phone. The badge on each option says which one.",
  "Elles demandent une version d'Android plus récente que celle du téléphone. Le badge de chaque option indique laquelle.")
s("faq_forgot_q", "I forgot the Sanctuary code", "J'ai oublié le code de Sanctuary")
s("faq_forgot_a", "On Android 8 and later, Sanctuary keeps a reset key: from Settings, \"Remove the code\" works as long as you can still open Sanctuary. If you cannot open it at all, the only way out is to delete the work profile from Android settings (Accounts > Work profile), which erases its content.",
  "Sur Android 8 et plus, Sanctuary garde une clé de réinitialisation : dans Réglages, « Supprimer le code » marche tant que tu peux encore ouvrir Sanctuary. Si tu ne peux plus l'ouvrir du tout, la seule issue est de supprimer le profil professionnel depuis les paramètres d'Android (Comptes > Profil professionnel), ce qui efface son contenu.")
s("faq_remove_q", "How do I remove Sanctuary completely?", "Comment supprimer complètement Sanctuary ?")
s("faq_remove_a", "Settings > Delete Sanctuary. Or from Android: Settings > Accounts > Work profile > Remove. Then uninstall the copy left in your personal space.",
  "Réglages > Supprimer Sanctuary. Ou depuis Android : Paramètres > Comptes > Profil professionnel > Supprimer. Désinstalle ensuite la copie restée dans ton espace personnel.")
s("about_version_line", "Sanctuary %1$s (%2$d)", "Sanctuary %1$s (%2$d)")
s("about_body", "Made by Takohi (Jonathan Odul). No ads, no tracking, no Internet permission.\nSource code: github.com/KonsomeJona/Sanctuary\nOriginal icon by Freepik (Flaticon, CC 3.0 BY).",
  "Créé par Takohi (Jonathan Odul). Sans pub, sans pistage, sans permission Internet.\nCode source : github.com/KonsomeJona/Sanctuary\nIcône d'origine par Freepik (Flaticon, CC 3.0 BY).")
s("about_privacy", "Privacy policy", "Politique de confidentialité")

s("p_keyboards", "Built-in keyboard only", "Clavier intégré uniquement")
s("p_keyboards_d", "Inside Sanctuary, only the keyboards that came with the phone can be used: a downloaded keyboard cannot see what you type there.",
  "Dans Sanctuary, seuls les claviers fournis avec le téléphone sont utilisables : un clavier téléchargé ne peut pas voir ce que tu y tapes.")
s("p_keyboards_c", "Your favourite third-party keyboard will not appear in Sanctuary apps.", "Ton clavier tiers préféré n'apparaîtra pas dans les apps de Sanctuary.")
s("p_accessibility", "Block accessibility services", "Bloquer les services d'accessibilité")
s("p_accessibility_d", "Third-party accessibility services (which can read everything on screen) cannot work inside Sanctuary. Built-in ones stay available.",
  "Les services d'accessibilité tiers (qui peuvent lire tout l'écran) ne fonctionnent pas dans Sanctuary. Ceux intégrés au téléphone restent disponibles.")
s("p_accessibility_c", "If you rely on a third-party accessibility app, keep this off.", "Si tu utilises une app d'accessibilité tierce, laisse cette option désactivée.")
s("p_trustAgents", "No Smart Lock", "Pas de Smart Lock")
s("p_trustAgents_d", "Sanctuary does not stay unlocked because you are at home or near your watch: the code is always asked.",
  "Sanctuary ne reste pas déverrouillé parce que tu es chez toi ou près de ta montre : le code est toujours demandé.")
s("p_trustAgents_c", "On some phones this also applies to the phone's own lock screen.", "Sur certains téléphones, cela s'applique aussi au verrouillage du téléphone lui-même.")
s("chk_tile_refused", "Android did not add the tile. Pull down the quick settings, tap the pencil and look for \"Lock Sanctuary\"; on some phones tiles from the private space are not offered.",
  "Android n'a pas ajouté la tuile. Descends les réglages rapides, touche le crayon et cherche « Verrouiller Sanctuary » ; sur certains téléphones les tuiles de l'espace privé ne sont pas proposées.")
s("set_notification_denied", "Notifications are refused for Sanctuary: allow them in the phone settings to see the quick-lock notification.",
  "Les notifications sont refusées pour Sanctuary : autorise-les dans les paramètres du téléphone pour voir la notification de verrouillage rapide.")
s("set_wipe_attempts_confirm", "After %1$d wrong codes in a row, Sanctuary and everything inside will be erased for good. Turn this on?",
  "Après %1$d codes faux d'affilée, Sanctuary et tout son contenu seront effacés définitivement. Activer ?")

# --- Assistants (2026-12-20) : comment marche un profil pro, pourquoi, raccourcis, erreurs expliquées
s("w_skip", "Skip", "Passer")
s("w_art_personal", "You", "Toi")
s("w_art_android", "Android keeps the two apart", "Android sépare les deux")
s("w_work_tab", "Work", "Travail")
s("w_how_title", "How does it work?", "Comment ça marche ?")
s("w_how_body", "Android can run two \"profiles\" on the same phone: your personal one, and a work profile. Companies use it to keep work and private life apart; Sanctuary uses it for you.\n\n• Each profile has its own storage, encrypted with its own key.\n• Its own accounts (Google, WhatsApp…) and its own settings.\n• Its apps carry a small briefcase and sit in the \"Work\" tab of the app list.\n• Sanctuary is the manager of that profile: it locks it, hides its apps and applies its protections. It has no say over your personal side.",
  "Android sait faire tourner deux « profils » sur un même téléphone : ton profil personnel, et un profil professionnel. Les entreprises s'en servent pour séparer le travail de la vie privée ; Sanctuary s'en sert pour toi.\n\n• Chaque profil a son propre stockage, chiffré avec sa propre clé.\n• Ses propres comptes (Google, WhatsApp…) et ses propres réglages.\n• Ses apps portent une petite mallette et sont rangées dans l'onglet « Travail » de la liste des apps.\n• Sanctuary est le gestionnaire de ce profil : il le verrouille, masque ses apps et applique ses protections. Il n'a aucun pouvoir sur ton côté personnel.")
s("w_why_title", "Why a work profile?", "Pourquoi un profil professionnel ?")
s("w_why_body", "A classic \"vault\" app hides files inside itself. Here, Android itself keeps the two spaces apart:",
  "Une app « coffre-fort » classique cache des fichiers à l'intérieur d'elle-même. Ici, c'est Android lui-même qui sépare les deux espaces :")
s("w_adv1", "Real separation, done by Android: an app on one side cannot see the other side.", "Une vraie séparation, faite par Android : une app d'un côté ne voit pas l'autre côté.")
s("w_adv2", "Your apps stay real apps: notifications, Play updates, everything works.", "Tes apps restent de vraies apps : notifications, mises à jour Play, tout fonctionne.")
s("w_adv3", "Two accounts of the same app: one personal, one in Sanctuary.", "Deux comptes pour la même app : un perso, un dans Sanctuary.")
s("w_adv4", "A code of its own; when locked, the encryption key leaves memory (Android 9+).", "Un code à part ; une fois verrouillé, la clé de chiffrement quitte la mémoire (Android 9+).")
s("w_adv5", "26 protections explained: camera, microphone, copy-paste between spaces…", "26 protections expliquées : caméra, micro, copier-coller entre les espaces…")
s("w_adv6", "No root needed, and everything can be erased in one gesture.", "Pas besoin de root, et tout s'efface en un geste.")
s("w_sc_title", "Your shortcuts", "Tes raccourcis")
s("w_sc_body", "• Quick settings tile: pull down the shade and tap \"Lock Sanctuary\".\n• Long-press the Sanctuary icon: Lock, Apps, Protections.\n• Quick-lock notification (turn it on in Settings).\n• Automatic re-lock after a few minutes.",
  "• Tuile des réglages rapides : descends le volet et touche « Verrouiller Sanctuary ».\n• Appui long sur l'icône Sanctuary : Verrouiller, Apps, Protections.\n• Notification de verrouillage rapide (à activer dans Réglages).\n• Re-verrouillage automatique après quelques minutes.")
s("sc_art_tile", "Tile", "Tuile")
s("sc_art_longpress", "Long press", "Appui long")
s("sc_art_notif", "Notification", "Notification")
s("sc_art_timer", "Timer", "Minuteur")
s("w_before_title", "Before you start", "Avant de commencer")
s("w_before_body", "Nothing changes in your personal space. Sanctuary does not even have the Internet permission: nothing leaves your phone. You can delete everything at any time from Settings.",
  "Rien ne change dans ton espace personnel. Sanctuary n'a même pas la permission Internet : rien ne quitte ton téléphone. Tu peux tout supprimer à tout moment depuis les Réglages.")
s("w_step1", "Android shows its own setup screens (about a minute).", "Android affiche ses propres écrans de création (environ une minute).")
s("w_step2", "Sanctuary opens by itself inside the new space.", "Sanctuary s'ouvre tout seul dans le nouvel espace.")
s("w_step3", "You choose a code and your protections.", "Tu choisis un code et tes protections.")
s("w_why", "Why?", "Pourquoi ?")
s("w_todo", "What can I do?", "Que faire ?")
s("w_tip", "Good to know", "Bon à savoir")
s("w_tip_private_space", "Android 15 and later have a built-in \"Private space\" (Settings > Security & privacy > Private space). It cannot be managed by Sanctuary, but it can hide apps behind a code too.",
  "Android 15 et plus a un « Espace privé » intégré (Paramètres > Sécurité et confidentialité > Espace privé). Sanctuary ne peut pas le gérer, mais il cache lui aussi des apps derrière un code.")
s("w_check_again", "Check again", "Vérifier à nouveau")
s("w_open_accounts", "Open accounts settings", "Ouvrir les paramètres des comptes")
s("w_open_storage", "Open storage settings", "Ouvrir les paramètres de stockage")
s("w_open_vault", "Open my Sanctuary", "Ouvrir mon Sanctuary")
s("w_existing_title", "This phone already has a work profile", "Ce téléphone a déjà un profil professionnel")
s("w_existing_what", "Android allows only one work profile per phone, and it is already taken, often by your company's management app. Nothing has been changed on your phone.",
  "Android n'autorise qu'un seul profil professionnel par téléphone, et la place est déjà prise, souvent par l'app de gestion de ton entreprise. Rien n'a été modifié sur ton téléphone.")
s("w_existing_why", "This is an Android limit, not a Sanctuary one: one work profile, one manager. Sanctuary cannot share it or add a second one.",
  "C'est une limite d'Android, pas de Sanctuary : un profil professionnel, un seul gestionnaire. Sanctuary ne peut ni le partager, ni en ajouter un deuxième.")
s("w_existing_todo", "1. Open Settings > Accounts: the \"Work\" section shows who manages that profile.\n2. If you need it for your job, keep it: Sanctuary cannot live next to it.\n3. If it is no longer used, remove it from that section (its apps and data go with it).\n4. Come back here and tap \"Check again\".",
  "1. Ouvre Paramètres > Comptes : la section « Travail » montre qui gère ce profil.\n2. S'il te sert pour le travail, garde-le : Sanctuary ne peut pas cohabiter avec lui.\n3. S'il ne sert plus, supprime-le depuis cette section (ses apps et ses données partent avec).\n4. Reviens ici et touche « Vérifier à nouveau ».")
s("w_unsupported_title", "This phone does not support work profiles", "Ce téléphone ne gère pas les profils professionnels")
s("w_unsupported_what", "Android on this phone has no work profile feature, so Sanctuary cannot create its space. Nothing has been changed.",
  "Android, sur ce téléphone, n'a pas la fonction profil professionnel : Sanctuary ne peut donc pas créer son espace. Rien n'a été modifié.")
s("w_unsupported_why", "The manufacturer turned this Android feature off. It is common on entry-level models and \"Go edition\" phones.",
  "Le fabricant a désactivé cette fonction d'Android. C'est fréquent sur les modèles d'entrée de gamme et les téléphones « Android Go ».")
s("w_unsupported_todo", "There is no setting to turn it back on. You can uninstall this app; Sanctuary works on most other Android phones.",
  "Aucun réglage ne permet de la réactiver. Tu peux désinstaller cette app ; Sanctuary fonctionne sur la plupart des autres téléphones Android.")
s("w_restricted_title", "Blocked by the phone's administrator", "Bloqué par l'administrateur du téléphone")
s("w_restricted_what", "This phone is managed by an organisation (school, company…) that forbids adding a work profile. Nothing has been changed.",
  "Ce téléphone est géré par une organisation (école, entreprise…) qui interdit d'ajouter un profil professionnel. Rien n'a été modifié.")
s("w_restricted_why", "When a phone is managed, its administrator decides what can be added to it, and Android enforces it.",
  "Quand un téléphone est géré, c'est son administrateur qui décide de ce qu'on peut y ajouter, et Android l'applique.")
s("w_restricted_todo", "Ask the person or service that manages this phone, or use Sanctuary on a personal phone.",
  "Demande à la personne ou au service qui gère ce téléphone, ou utilise Sanctuary sur un téléphone personnel.")
s("w_refused_title", "Android refuses for now", "Android refuse pour l'instant")
s("w_refused_what", "Android does not allow a work profile to be created right now, without giving a precise reason. Nothing has been changed.",
  "Android n'autorise pas la création d'un profil professionnel pour le moment, sans donner de raison précise. Rien n'a été modifié.")
s("w_refused_why", "• The phone is still finishing its own setup or an update.\n• You are not in the phone's main user (guest or secondary user).\n• The maximum number of users or profiles is reached.",
  "• Le téléphone termine encore sa propre configuration ou une mise à jour.\n• Tu n'es pas sur l'utilisateur principal du téléphone (invité ou utilisateur secondaire).\n• Le nombre maximal d'utilisateurs ou de profils est atteint.")
s("w_refused_todo", "1. Switch to the phone's main user if needed.\n2. Restart the phone.\n3. Come back here and tap \"Check again\".",
  "1. Passe sur l'utilisateur principal du téléphone si besoin.\n2. Redémarre le téléphone.\n3. Reviens ici et touche « Vérifier à nouveau ».")
s("w_failed_what", "Android stopped before the end. Nothing has been changed on your phone.",
  "Android s'est arrêté avant la fin. Rien n'a été modifié sur ton téléphone.")
s("w_failed_why", "• You tapped Cancel or Back during the creation.\n• Not enough free storage: about 500 MB is needed (free now: %1$s).\n• The screen locked or the phone restarted during the creation.",
  "• Tu as touché Annuler ou Retour pendant la création.\n• Pas assez d'espace libre : il faut environ 500 Mo (libre actuellement : %1$s).\n• L'écran s'est verrouillé ou le téléphone a redémarré pendant la création.")
s("w_failed_todo", "1. Free some storage if needed.\n2. Keep the screen on for about a minute.\n3. Tap \"Try again\" and follow Android's screens to the end.",
  "1. Libère de l'espace si besoin.\n2. Garde l'écran allumé pendant environ une minute.\n3. Touche « Réessayer » et suis les écrans d'Android jusqu'au bout.")
s("w_started_what", "Android is finishing the creation. Sanctuary will open by itself inside the new space in a few seconds.",
  "Android termine la création. Sanctuary va s'ouvrir tout seul dans le nouvel espace dans quelques secondes.")
s("w_started_todo", "If nothing opens, look for the Sanctuary icon with a small briefcase, in the \"Work\" tab of your app list.",
  "Si rien ne s'ouvre, cherche l'icône Sanctuary avec une petite mallette, dans l'onglet « Travail » de ta liste d'apps.")
s("w_already_what", "Your Sanctuary already exists. This copy, in your personal space, was only needed to create it.",
  "Ton Sanctuary existe déjà. Cette copie, dans ton espace personnel, ne servait qu'à le créer.")
s("w_already_todo", "Open it with the button below, or from the icon with a small briefcase in the \"Work\" tab of your app list. You can uninstall this copy: the Sanctuary inside the private space stays.",
  "Ouvre-le avec le bouton ci-dessous, ou depuis l'icône avec une petite mallette dans l'onglet « Travail » de ta liste d'apps. Tu peux désinstaller cette copie : le Sanctuary de l'espace privé reste.")
s("ob_find_body", "Every app inside Sanctuary shows a small briefcase on its icon. On most phones they are grouped in the \"Work\" tab of the app list, with a switch to pause the whole space. Sanctuary itself is there too.",
  "Chaque app de Sanctuary porte une petite mallette sur son icône. Sur la plupart des téléphones, elles sont réunies dans l'onglet « Travail » de la liste des apps, avec un interrupteur pour mettre tout l'espace en pause. Sanctuary lui-même s'y trouve aussi.")
s("ob_sc_body", "To lock fast: long-press the Sanctuary icon and choose \"Lock\", or add the quick settings tile from the Home checklist. You can also turn on a notification and automatic re-lock in Settings.",
  "Pour verrouiller vite : appui long sur l'icône Sanctuary puis « Verrouiller », ou ajoute la tuile des réglages rapides depuis la liste de contrôle de l'Accueil. Tu peux aussi activer une notification et le re-verrouillage automatique dans Réglages.")
s("ob_next1", "Give Sanctuary its own code.", "Donne à Sanctuary son propre code.")
s("ob_next2", "Apply the recommended protections in one tap.", "Applique les protections conseillées en un geste.")
s("ob_next3", "Add your apps: Play Store or copy from your personal side.", "Ajoute tes apps : Play Store ou copie depuis ton côté personnel.")
s("sc_lock", "Lock", "Verrouiller")
s("sc_lock_long", "Lock Sanctuary now", "Verrouiller Sanctuary maintenant")
s("sc_apps", "Apps", "Apps")
s("sc_apps_long", "Sanctuary apps", "Apps de Sanctuary")
s("sc_protections", "Protections", "Protections")
s("sc_protections_long", "Sanctuary protections", "Protections de Sanctuary")
s("faq_why_q", "Why a work profile rather than a vault app?", "Pourquoi un profil professionnel plutôt qu'une app coffre-fort ?")
s("faq_why_a", "A vault app can only hide what is inside itself. A work profile is separated by Android: its apps are real apps with their own accounts and notifications, its storage has its own encryption key, and the whole space can be paused or erased at once.",
  "Une app coffre-fort ne peut cacher que ce qui est à l'intérieur d'elle-même. Un profil professionnel est séparé par Android : ses apps sont de vraies apps avec leurs propres comptes et notifications, son stockage a sa propre clé de chiffrement, et tout l'espace peut être mis en pause ou effacé d'un coup.")
s("faq_shortcuts_q", "What are the quickest ways to lock?", "Quels sont les moyens les plus rapides de verrouiller ?")
s("faq_shortcuts_a", "Long-press the Sanctuary icon > Lock; the \"Lock Sanctuary\" quick settings tile; the quick-lock notification; or let the automatic re-lock do it after a few minutes (Settings).",
  "Appui long sur l'icône Sanctuary > Verrouiller ; la tuile « Verrouiller Sanctuary » des réglages rapides ; la notification de verrouillage rapide ; ou laisser le re-verrouillage automatique le faire après quelques minutes (Réglages).")
s("faq_errors_q", "Sanctuary cannot be created: what does it mean?", "Sanctuary ne peut pas être créé : qu'est-ce que ça veut dire ?")
s("faq_errors_a", "The most common cause is a work profile already on the phone (from a company): Android allows only one. Some manufacturers also turn the feature off, and managed phones can forbid it. The first screen of Sanctuary on your personal side says which case applies and what to do.",
  "La cause la plus fréquente est un profil professionnel déjà présent (celui d'une entreprise) : Android n'en autorise qu'un. Certains fabricants désactivent aussi la fonction, et un téléphone géré peut l'interdire. Le premier écran de Sanctuary côté personnel dit quel cas s'applique et quoi faire.")

def esc(t):
    t = html.escape(t, quote=False).replace("'", "\\'").replace('"', '\\"')
    return t.replace("\n", "\\n")

def write(path, idx, fixed):
    lines = ['<?xml version="1.0" encoding="utf-8"?>', '<!-- Généré par tools/sanct-strings.py ; anglais par défaut, français dans values-fr. -->', '<resources>']
    if fixed:
        for k, v in FIXED.items():
            lines.append(f'    <string name="{k}" translatable="false">{esc(v)}</string>')
    for k, v in S.items():
        lines.append(f'    <string name="{k}">{esc(v[idx])}</string>')
    lines.append('</resources>\n')
    open(path, "w", encoding="utf-8").write("\n".join(lines))

import os
os.makedirs(f"{ROOT}/values-fr", exist_ok=True)
write(f"{ROOT}/values/strings.xml", 0, True)
write(f"{ROOT}/values-fr/strings.xml", 1, False)
print(len(S), "textes")
