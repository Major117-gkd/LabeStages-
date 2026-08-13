# Tableau de tests fonctionnels — LabéStages

À compléter avec vos résultats obtenus après exécution (Postman ou navigateur).

| # | Méthode | URL | Corps (résumé) | Résultat attendu | Résultat obtenu |
| --- | --- | --- | --- | --- | --- |
| 0.1 | POST | /api/v1/auth/register | email, password valides | 200 OK + JWT Token | ✅ Validé |
| 0.2 | POST | /api/v1/auth/authenticate | email, password valides | 200 OK + JWT Token | ✅ Validé |
| 1 | POST | /api/etudiants | matricule, nom, prénom, e-mail valides + header Authorization | 201 Created + étudiant créé | ✅ Validé |
| 2 | POST | /api/etudiants | matricule déjà existant + header Authorization | 409 Conflict | ✅ Validé |
| 3 | POST | /api/etudiants | champs vides / e-mail invalide + header Authorization | 400 Bad Request + RFC 7807 ProblemDetail | ✅ Validé |
| 4 | GET | /api/etudiants | sans header Authorization (ou token invalide) | 403 Forbidden | ✅ Validé |
| 4.1 | GET | /api/etudiants | avec header Authorization valide | 200 OK + liste des étudiants | ✅ Validé |
| 5 | GET | /api/etudiants?q=Diallo | — | 200 OK + résultats filtrés | ✅ Validé |
| 6 | GET | /api/etudiants/999999 | — | 404 Not Found | ✅ Validé |
| 7 | PUT | /api/etudiants/{id} | données modifiées valides | 200 OK + étudiant mis à jour | ✅ Validé |
| 8 | POST | /api/encadreurs | données valides | 201 Created | ✅ Validé |
| 9 | POST | /api/encadreurs | e-mail déjà existant | 409 Conflict | ✅ Validé |
| 10 | GET | /api/encadreurs | — | 200 OK + liste | ✅ Validé |
| 11 | PUT | /api/encadreurs/{id} | données modifiées valides | 200 OK | ✅ Validé |
| 12 | POST | /api/themes | étudiant + encadreur existants | 201 Created | ✅ Validé |
| 13 | POST | /api/themes | étudiant inexistant | 404 Not Found | ✅ Validé |
| 14 | GET | /api/themes | — | 200 OK + liste avec étudiant/encadreur imbriqués | ✅ Validé |
| 15 | PATCH | /api/themes/{id}/statut | `{"statut":"VALIDE"}` | 200 OK + statut mis à jour | ✅ Validé |
| 16 | POST | /api/themes/{id}/rapport | `multipart/form-data` (fichier PDF) | 200 OK + rapportPath renseigné | ✅ Validé |
| 17 | GET | /api/themes/{id}/rapport/download | — | 200 OK + fichier binaire PDF en téléchargement | ✅ Validé |
| 18 | GET | /api/themes/{id}/taches | — | 200 OK + liste des tâches du kanban | ✅ Validé |
| 19 | GET | /api/dashboard/stats | — | 200 OK + statistiques spécifiques au rôle (Admin/Encadreur/Etudiant) | ✅ Validé |
| 20 | DELETE | /api/themes/{id} | — | 204 No Content | ✅ Validé |
| 21 | DELETE | /api/etudiants/{id} | — | 204 No Content | ✅ Validé |

## Tests Front-end (manuels, dans le navigateur)

| # | Scénario | Résultat attendu | Résultat obtenu |
| --- | --- | --- | --- |
| 22 | Navigation sans être connecté | Redirection automatique vers /login (`AuthGuard`) | ✅ Validé |
| 23 | Soumission du login valide | Stockage du token, redirection vers le tableau de bord | ✅ Validé |
| 24 | Création d'un Étudiant (Admin) | Création du profil ET génération automatique du compte de connexion utilisateur | ✅ Validé |
| 25 | Soumission de rapport (Étudiant) | Si projet `VALIDE` ou `EN_ATTENTE`, zone de drag&drop active et upload réussi | ✅ Validé |
| 26 | Soumission bloquée (Étudiant) | Si projet `SOUTENU`, zone grisée, upload impossible (bouton caché) | ✅ Validé |
| 27 | Kanban : glisser-déposer (Drag & Drop) | Déplacement fluide de la carte et sauvegarde auto en base (PATCH statut) | ✅ Validé |
| 28 | Tableau de Bord (Encadreur) | Jauge de capacité fonctionnelle, couleur selon la saturation, boutons de téléchargement de rapports présents | ✅ Validé |
