# Phi web

Version web de `Phi` avec:

- écran d'authentification au lancement (`signup` / `login`)
- menu + entrées enregistrées
- formulaire complet par onglets
- détail lisible en français (pas JSON)

## Lancer (frontend + API)

Le front dépend du backend pour les comptes et la sauvegarde des entrées.

```bash
cd /home/alpahos/1to/crea_app
python3 backend/server.py
```

Puis ouvrir:

- `http://localhost:7778`

## Notes

- Les données sont sauvegardées par compte dans SQLite côté backend.
- Le bouton `Sauvegarder`:
  - enregistre l'entrée dans le compte utilisateur
  - tente ensuite l'envoi DPE vers `http://88.165.24.84:<port><path>`
  - pour l'accès web public au backend compte, utiliser désormais `http://88.165.24.84:32777`
- Édition d'une entrée:
  - appui long sur une carte dans la liste
  - bouton `Modifier` dans la carte
  - bouton `Modifier cette entrée` dans l'écran détail
