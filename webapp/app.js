const SERVER_IP = "88.165.24.84";
const AUTH_TOKEN_STORAGE_KEY = "crea_web_auth_token_v1";
const SERVER_HOST_STORAGE_KEY = "crea_web_server_host_v1";
const AUDIT_PROCESSING_MESSAGE = "Creation de l'audit en cours...";

const HomeScreen = {
  AUTH: "AUTH",
  MENU: "MENU",
  FORM: "FORM",
  DETAIL: "DETAIL",
  TRIAL_EXPIRED: "TRIAL_EXPIRED"
};

const tabs = ["Bâtiment", "Mur", "Plafond", "Plancher", "Porte", "Fenêtres", "Chauffage", "ECS"];
const chauffageTabs = [
  "Installation",
  "Générateur",
  "Generateur 2",
  "Rendements",
  "Commentaires",
  "Recommandations",
  "Justificatifs"
];

const wallFacingOptions = [
  "un local chauffé",
  "Une paroi enterrée",
  "L'extérieur",
  "Un vide sanitaire",
  "Un garage privé locatif",
  "D'autres dépendances",
  "Un sous sol non chauffé",
  "Un local non chauffé non accessible",
  "Un espace tampon scolarisé (veranda, loggia fermée)",
  "Un comble fortement ventilé",
  "Un comble faiblement ventilé",
  "Un comble très faiblement ventilé",
  "Un bâtiment ou un local à usage autre que d'habitation",
  "Des circulations sans ouverture direct sur l'extérieur",
  "Des circulations avec ouverture directe sur l'extérieur",
  "Des circulations avec bouche ou gain de désenfumage, ouverte en permanence",
  "Un hall d'entrée avec dispositif de fermeture automatique",
  "Un hall d'entrée sans dispositif de fermeture automatique"
];

const wallTypeOptions = [
  "Mur en pan de bois sans remplissage tout venant",
  "Mur en pierre de taille et moellons constitué d'un seul matériau ou inconnu",
  "Mur en pisé ou béton de terre stabilisé (à partir d'argile crue)",
  "Mur bois (rondin)",
  "Mur en béton banché",
  "Mur en blocs de béton plein",
  "Mur en briques creuses",
  "Mur en pierre de taille et moellons avec remplissage tout venant",
  "Mur en briques pleines doubles avec lame d'air",
  "Mur en briques anciennes pleines doubles avec lame d'air",
  "Mur en pan de bois avec remplissage tout venant",
  "Mur en briques pleines simples",
  "Mur en briques anciennes pleines simples",
  "Brique terre cuite alvéolaire",
  "Béton cellulaire avant 2013",
  "Inconnu",
  "Inconnu (à structure lourde)",
  "Mur en blocs de béton creux",
  "Mur en béton de mächefer",
  "Cloison de plâtre",
  "Béton cellulaire à partir de 2013",
  "Murs en ossature bois avec isolant en remplissage avant 2001",
  "Murs en ossature bois avec isolant en remplissage entre 2001 et 2005",
  "Murs en ossature bois avec isolant en remplissage à partir de 2006",
  "Murs en ossature bois sans remplissage",
  "Murs en ossature bois avec remplissage tout venant",
  "Mur sandwich béton/isolant/béton (sans isolation rapportée)",
  "Autre matériau non répertorié"
];

const wallThicknessOptions = ["≤ 40 cm", "45 cm", "50 cm", "55 cm", "60 cm", "65 cm", "70 cm", "75 cm", "≥ 80 cm"];
const doublageOptions = ["15mm ou matériau inconnu", ">15mm"];
const isolationStatusOptions = ["aucune", "inconnue", "renseignée"];

const insulationYearOptions = [
  "Inconnue",
  "Avant 1948",
  "1948 - 1974",
  "1975-1977",
  "1978-1982",
  "1983-1988",
  "1989-2000",
  "2001-2005",
  "2006-2012",
  "2013-2021",
  "après 2021"
];

const inertiaOptions = ["Légère", "Lourde", "Légère forcée manuellement", "Lourde forcée manuellement"];

const plafondDonneSurOptions = [
  "un local chauffé",
  "un cellier",
  "l'extérieur (combles aménagés)",
  "l'extérieur (terrasse)",
  "d'autres dépendances",
  "un local non chauffé non accessible",
  "un espace tampon solarisé (véranda, loggia fermée)",
  "un comble fortement ventilé",
  "un comble faiblement ventilé",
  "un comble très faiblement ventilé",
  "un bâtiment ou local à usage autre que d'habitation",
  "des circulations sans ouverture directe sur l'extérieur",
  "des circulations avec ouverture directe sur l'extérieur",
  "des circulations avec bouche ou gaine de désenfumage, ouverte en permanence",
  "un hall d'entrée avec dispositif de fermeture automatique",
  "un hall d'entrée sans dispositif de fermeture automatique"
];

const plafondTypeOptions = [
  "Plafond en plaque de plâtre",
  "Plafond structuré inconnus ( sous terrasse)",
  "Plafond avec ou sans remplissage",
  "Dalle béton",
  "Plafond entre solives bois avec ou sans remplissage",
  "Plafond sous solives bois",
  "Plafond sur solives bois",
  "Plafond sur solives métalliques",
  "Plafond sous solives métalliques",
  "Plafond entre solives métalliques avec ou sans remplissage",
  "Combles aménagés sous rampants",
  "Plafond en plaque de plâtre",
  "Bardeaux et remplissage",
  "Plafond lourd type entrevous terre cuite, poutrelles béton",
  "Toit de chaume",
  "Plafond en bac acier"
];

const plancherDonneSurOptions = [
  "un local chauffé",
  "un terre-plein",
  "l'extérieur",
  "un vide-sanitaire",
  "un garage privé collectif",
  "d'autres dépendances",
  "un sous-sol non chauffé",
  "un local non chauffé non accessible",
  "un espace tampon solarisé (véranda, loggia fermée)",
  "un bâtiment ou local à usage autre que d'habitation",
  "des circulations sans ouverture directe sur l'extérieur",
  "des circulations avec ouverture directe sur l'extérieur",
  "des circulations avec bouche ou gaine de désenfumage, ouverte en permanence",
  "un hall d'entrée avec dispositif de fermeture automatique",
  "un hall d'entrée sans dispositif de fermeture automatique"
];

const plancherTypeOptions = [
  "Plancher inconnu",
  "Plancher avec ou sans remplissage",
  "Dalle béton",
  "Plancher lourd type entrevous terre-cuite, poutrelle béton",
  "Plancher a entrevous isolant",
  "Plancher entre solives bois avec ou sans remplissage",
  "Plancher bois sur solives bois",
  "Plancher bois sur solives métalliques",
  "Bordeaux et remplissage",
  "Plancher entre solives métalliques avec ou sans remplissage",
  "Voutains sur solives métalliques",
  "Voutains en briques ou moellons"
];

const porteImplantationOptions = ["au nu intérieur", "en tunnel", "au nu extérieur"];

const porteNatureOptions = [
  "PVC - Porte opaque pleine",
  "PVC - Porte avec moins de 30% de vitrage simple",
  "PVC - Porte avec 30-60% de vitrage simple",
  "PVC - Porte avec double vitrage",
  "Bois - Porte opaque pleine",
  "Bois - Porte avec moins de 30% de vitrage simple",
  "Bois - Porte avec 30-60% de vitrage simple",
  "Bois - Porte avec double vitrage",
  "Métal - Porte opaque pleine",
  "Métal - Porte avec vitrage simple",
  "Métal - Porte avec moins de 30% de double vitrage",
  "Métal - Porte avec 30-60% de double vitrage",
  "Autres - Porte opaque pleine isolée",
  "Autres - Porte précédée d'un SAS",
  "Autres - Porte isolée avec double vitrage"
];

const fenetreTypeMenuiserieOptions = [
  "Fenêtres battantes",
  "Fenêtres coulissantes",
  "Fenêtres oscillantes",
  "Fenêtres oscillo-battantes",
  "Fenêtres fixes",
  "Baies sans ouverture possible",
  "Portes-fenêtres battantes",
  "Portes-fenêtres battantes avec soubassement",
  "Portes-fenêtres oscillo-battantes",
  "Portes-fenêtres coulissantes",
  "Portes-fenêtres fixes",
  "Paroi en brique de verre pleine",
  "Paroi en brique de verre creuse",
  "Paroi en polycarbonate"
];

const fenetreTypePoseOptions = ["au nu intérieur", "au nu extérieur"];

const fenetreMateriauxOptions = [
  "Métal avec rupteur de ponts thermiques",
  "Métal sans rupteur de ponts thermiques",
  "PVC",
  "Bois",
  "Bois/métal"
];

const fenetreFermetureOptions = [
  "Pas de protection solaire",
  "Fermeture à lames orientables",
  "Fermeture sans ajours en position déployée",
  "Fermeture isolée sans ajours en position déployée",
  "Jalousie accordéon",
  "Persienne coulissante PVC (tablier < 22mm)",
  "Persienne coulissante PVC (tablier > 22mm)",
  "Persiennes avec ajours fixes",
  "Vénitiens extérieurs tout métal",
  "Volets battants PVC (tablier < 22mm)",
  "Volets battants avec ajours fixes",
  "Volets roulants aluminium",
  "Volets battants bois (tablier < 22mm)",
  "Volets battants bois (tablier > 22mm)",
  "Volets roulants PVC (tablier < 12mm)",
  "Volets roulants PVC (tablier > 12mm)",
  "Volets roulants bois (tablier < 12mm)",
  "Volets roulants bois (tablier > 12mm)",
  "Volets battants PVC (tablier > 22mm)"
];

const inclinaisonOptions = ["horizontale", "< 25°", "25° - 75°", "supérieur ou égale à 75°"];
const orientationSimpleOptions = ["Nord", "Sud", "Est", "Ouest"];

const chauffageNatureInstallationOptions = [
  "Installation de chauffage simple",
  "Installation de chauffage avec chauffage solaire",
  "Installation de chauffage avec appoint (insert/poêle bois/biomasse)",
  "Installation de chauffage avec appoint (insert/poêle bois/biomasse) et chauffage électrique dans la salle de bain",
  "Installation de chauffage avec chauffage solaire avec appoint (insert, poêle bois, biomasse)",
  "Installation de chauffage par (insert/poêle bois/biomasse) avec un chauffage électrique dans la salle de bain",
  "Installation de chauffage chaudière bois avec relève par chaudière ou une PAC",
  "Installation de chauffage PAC avec relève par chaudière",
  "Installation de chauffage PAC avec relève par chaudière condensation (Hybride)",
  "Installation de chauffage PAC avec relève par chaudière avec appoint (insert/poêle bois/biomasse)"
];

const chauffageFilters = ["Tous", "Electricité", "Gaz", "GPL", "Fioul", "Bois", "Autres"];

const generateurOptions = `
Electrique - Chaudière électrique
Electrique - Convecteur électrique NFC, NF** et NF***
Electrique - Radiateur électrique à accumulation
Electrique - Radiateur électrique à inertie (modélisé comme un radiateur à accumulation)
Electrique - Radiateur électrique à inertie (modélisé comme un radiateur NFC, NF** et NF***)
Electrique - Radiateur électrique à fluide caloporteur (modélisé comme un radiateur à accumulation)
Electrique - Radiateur électrique à fluide caloporteur (modélisé comme un radiateur NFC, NF** et NF***)
Electrique - Radiateur électrique NFC, NF** et NF***
Electrique - PAC air/air installée avant 2008
Electrique - PAC air/air installée entre 2008 et 2014
Electrique - PAC air/air installée à partir de 2015
Electrique - PAC air/air sans réseau de distribution installée avant 2008
Electrique - PAC air/air sans réseau de distribution installée entre 2008 et 2014
Electrique - PAC air/air sans réseau de distribution installée à partir de 2015
Electrique - PAC air/eau installée avant 2008
Electrique - PAC air/eau installée entre 2008 et 2014
Electrique - PAC air/eau installée entre 2015 et 2016
Electrique - PAC air/eau installée à partir de 2017
Electrique - PAC eau/eau installée avant 2008
Electrique - PAC eau/eau installée entre 2008 et 2014
Electrique - PAC eau/eau installée entre 2015 et 2016
Electrique - PAC eau/eau installée à partir de 2017
Electrique - PAC géothermique installée avant 2008
Electrique - PAC géothermique installée entre 2008 et 2014
Electrique - PAC géothermique installée entre 2015 et 2016
Electrique - PAC géothermique installée à partir de 2017
Electrique - PAC eau glycolée/eau installée avant 2008
Electrique - PAC eau glycolée/eau installée entre 2008 et 2014
Electrique - PAC eau glycolée/eau installée entre 2015 et 2016
Electrique - PAC eau glycolée/eau installée à partir de 2017
Electrique - Panneau rayonnant électrique NFC, NF** et NF***
Electrique - Plancher rayonnant électrique avec régulation terminale
Electrique - Plancher rayonnant électrique sans régulation terminale
Electrique - Plafond rayonnant électrique avec régulation terminale
Electrique - Plafond rayonnant électrique sans régulation terminale
Electrique - Autres émetteurs à effet joule
Gaz Naturel - Chaudière gaz classique installée avant 1981
Gaz Naturel - Chaudière gaz classique installée entre 1981 et 1985
Gaz Naturel - Chaudière gaz classique installée entre 1986 et 1990
Gaz Naturel - Chaudière gaz standard installée entre 1991 et 2000
Gaz Naturel - Chaudière gaz standard installée entre 2001 et 2015
Gaz Naturel - Chaudière gaz standard installée à partir de 2016
Gaz Naturel - Chaudière gaz basse température installée entre 1991 et 2000
Gaz Naturel - Chaudière gaz basse température installée entre 2001 et 2015
Gaz Naturel - Chaudière gaz basse température installée à partir de 2016
Gaz Naturel - Chaudière gaz à condensation installée entre 1981 et 1985
Gaz Naturel - Chaudière gaz à condensation installée entre 1986 et 2000
Gaz Naturel - Chaudière gaz à condensation installée entre 2001 et 2015
Gaz Naturel - Chaudière gaz à condensation installée à partir de 2016
Gaz Naturel - Générateur à air chaud à combustion installé avant 2006
Gaz Naturel - Générateur à air chaud à combustion standard installé à partir de 2006
Gaz Naturel - Générateur à air chaud à combustion à condensation installé à partir de 2006
Gaz Naturel - Radiateur à gaz indépendant ou autonome installé avant 2006
Gaz Naturel - Radiateur à gaz indépendant ou autonome installé à partir de 2006
Gaz Naturel - Autre système à combustion gaz
GPL - Chaudière GPL/propane/butane classique installée avant 1981
GPL - Chaudière GPL/propane/butane classique installée entre 1981 et 1985
GPL - Chaudière GPL/propane/butane classique installée entre 1986 et 1990
GPL - Chaudière GPL/propane/butane standard installée entre 1991 et 2000
GPL - Chaudière GPL/propane/butane standard installée entre 2001 et 2015
GPL - Chaudière GPL/propane/butane standard installée à partir de 2016
GPL - Chaudière GPL/propane/butane basse température installée entre 1991 et 2000
GPL - Chaudière GPL/propane/butane basse température installée entre 2001 et 2015
GPL - Chaudière GPL/propane/butane basse température installée à partir de 2016
GPL - Chaudière GPL/propane/butane à condensation installée entre 1981 et 1985
GPL - Chaudière GPL/propane/butane à condensation installée entre 1986 et 2000
GPL - Chaudière GPL/propane/butane à condensation installée entre 2001 et 2015
GPL - Chaudière GPL/propane/butane à condensation installée à partir de 2016
GPL - Poêle GPL
GPL - Radiateur à gaz indépendant ou autonome installé avant 2006
GPL - Radiateur à gaz indépendant ou autonome installé à partir de 2006
Charbon - Chaudière charbon installée avant 1978
Charbon - Chaudière charbon installée entre 1978 et 1994
Charbon - Chaudière charbon installée entre 1995 et 2003
Charbon - Chaudière charbon installée entre 2004 et 2012
Charbon - Chaudière charbon installée entre 2013 et 2017
Charbon - Chaudière charbon installée entre 2018 et 2019
Charbon - Chaudière charbon installée à partir de 2020
Charbon - Poêle charbon
Charbon - Autre système à combustion autres énergies fossiles (charbon, pétrole etc.)
Fioul - Chaudière fioul basse température installée après 2015
Fioul - Chaudière fioul à condensation installée entre 1996 et 2015
Fioul - Chaudière fioul à condensation installée à partir de 2016
Fioul - Poêle fioul
Fioul - Système collectif par défaut en absence d'information : chaudière fioul pénalisante
Fioul - Autre système à combustion fioul
Fioul - Chaudière fioul classique installée avant 1970
Fioul - Chaudière fioul classique installée entre 1970 et 1975
Fioul - Chaudière fioul classique installée entre 1976 et 1980
Fioul - Chaudière fioul classique installée entre 1981 et 1990
Fioul - Chaudière fioul standard installée entre 1991 et 2015
Fioul - Chaudière fioul standard installée à partir de 2016
Bois - Chaudière bois (bûche) installée avant 1978
Bois - Chaudière bois (bûche) installée entre 1978 et 1994
Bois - Chaudière bois (bûche) installée entre 1995 et 2003
Bois - Chaudière bois (bûche) installée entre 2004 et 2012
Bois - Chaudière bois (bûche) installée entre 2013 et 2017
Bois - Chaudière bois (bûche) installée entre 2018 et 2019
Bois - Chaudière bois (bûche) installée à partir de 2020
Bois - Chaudière bois (granulés) installée avant 1978
Bois - Chaudière bois (granulés) installée entre 1978 et 1994
Bois - Chaudière bois (granulés) installée entre 1995 et 2003
Bois - Chaudière bois (granulés) installée entre 2004 et 2012
Bois - Chaudière bois (granulés) installée entre 2013 et 2019
Bois - Chaudière bois (granulés) installée à partir de 2020
Bois - Chaudière bois (plaquette) installée avant 1978
Bois - Chaudière bois (plaquette) installée entre 1978 et 1994
Bois - Chaudière bois (plaquette) installée entre 1995 et 2003
Bois - Chaudière bois (plaquette) installée entre 2004 et 2012
Bois - Chaudière bois (plaquette) installée entre 2013 et 2017
Bois - Chaudière bois (plaquette) installée entre 2018 et 2019
Bois - Chaudière bois (plaquette) installée à partir de 2020
Bois - Cuisinière installée avant 1990
Bois - Cuisinière installée entre 1990 et 2004
Bois - Cuisinière installée à partir de 2005 sans label flamme verte
Bois - Cuisinière installée de 2005 à 2006 avec label flamme verte
Bois - Cuisinière installée de 2007 à 2017 avec label flamme verte
Bois - Cuisinière installée à partir de 2018 avec label flamme verte
Bois - Foyer fermé installé avant 1990
Bois - Foyer fermé installé entre 1990 et 2004
Bois - Foyer fermé installé à partir de 2005 sans label flamme verte
Bois - Foyer fermé installé de 2005 à 2006 avec label flamme verte
Bois - Foyer fermé installé de 2007 à 2017 avec label flamme verte
Bois - Foyer fermé installé à partir de 2018 avec label flamme verte
Bois - Insert installé avant 1990
Bois - Insert installé entre 1990 et 2004
Bois - Insert installé à partir de 2005 sans label flamme verte
Bois - Insert installé de 2005 à 2006 avec label flamme verte
Bois - Insert installé de 2007 à 2017 avec label flamme verte
Bois - Insert installé à partir de 2018 avec label flamme verte
Bois - Poêle à bois (bouilleur bûche) installé avant 2012
Bois - Poêle à bois (bouilleur bûche) installé à partir de 2012
Bois - Poêle à bois (bouilleur granulés) installé avant 2012
Bois - Poêle à bois (bouilleur granulés) installé à partir de 2012
Bois - Poêle à granulés installée avant 2012 ou sans label flamme verte
Bois - Poêle à granulés flamme verte installé entre 2012 et 2019
Bois - Poêle à granulés flamme verte installé à partir de 2020
Bois - Poêle à bois (bûche) installé avant 1990
Bois - Poêle à bois (bûche) installé entre 1990 et 2004
Bois - Poêle à bois (bûche) installé à partir de 2005 sans label flamme verte
Bois - Poêle à bois (bûche) installé de 2005 à 2006 avec label flamme verte
Bois - Poêle à bois (bûche) installé de 2007 à 2017 avec label flamme verte
Bois - Poêle à bois (bûche) installé à partir de 2018 avec label flamme verte
Bois - Autre système à combustion bois
Réseau de chaleur non isolé
Réseau de chaleur isolé
Réseau de chaleur non répertorié ou inconnu
Réseau de chaleur - Chaudière(s) charbon multi bâtiment modélisée comme un réseau de chaleur
Réseau de chaleur - Chaudière(s) bois multi bâtiment modélisée comme un réseau de chaleur
Réseau de chaleur - Pompe(s) à chaleur multi bâtiment modélisée comme un réseau de chaleur
Réseau de chaleur - Chaudière(s) gaz multi bâtiment modélisée comme un réseau de chaleur
Réseau de chaleur - Chaudière(s) GPL multi bâtiment modélisée comme un réseau de chaleur
Réseau de chaleur - Chaudière(s) fioul multi bâtiment modélisée comme un réseau de chaleur
`
  .trim()
  .split("\n")
  .map((line) => line.trim())
  .filter(Boolean);

const ecsFilters = [...chauffageFilters];

const chauffageEmetteurOptions = `
Convecteur électrique NFC, NF** et NF***
Panneau rayonnant NFC, NF** et NF***
Radiateur électrique NFC, NF** et NF***
Autres émetteurs à effet joule
Soufflage d'air chaud (air soufflé) avec distribution par réseau aéraulique
Plafond rayonnant électrique avec régulation terminale
Plafond rayonnant électrique sans régulation
Plancher rayonnant électrique avec régulation terminale
Plancher rayonnant électrique sans régulation
Radiateur électrique à accumulation
Plancher chauffant sur réseau collectif eau chaude haute température (>= 65°C)
Plancher chauffant sur réseau collectif eau chaude basse ou moyenne température (< 65°C)
Plancher chauffant sur réseau individuel eau chaude haute température (>= 65°C)
Plancher chauffant sur réseau individuel eau chaude basse ou moyenne température (< 65°C)
Plafond chauffant sur réseau collectif eau chaude haute température (>= 65°C)
Plafond chauffant sur réseau collectif eau chaude basse ou moyenne température (< 65°C)
Plafond chauffant sur réseau individuel eau chaude haute température (>= 65°C)
Plafond chauffant sur réseau individuel eau chaude basse ou moyenne température (< 65°C)
Radiateur gaz à ventouse ou sur conduit de fumée
Poêle charbon
Poêle bois
Poêle fioul
Poêle GPL
Radiateur monotube sans robinet thermostatique sur réseau collectif eau chaude haute température (>= 65°C)
Radiateur monotube sans robinet thermostatique sur réseau collectif eau chaude basse ou moyenne température (< 65°C)
Radiateur monotube sans robinet thermostatique sur réseau individuel eau chaude haute température (>= 65°C)
Radiateur monotube sans robinet thermostatique sur réseau individuel eau chaude basse ou moyenne température (< 65°C)
Radiateur monotube avec robinet thermostatique sur réseau collectif eau chaude haute température (>= 65°C)
Radiateur monotube avec robinet thermostatique sur réseau collectif eau chaude basse ou moyenne température (< 65°C)
Radiateur monotube avec robinet thermostatique sur réseau individuel eau chaude haute température (>= 65°C)
Radiateur monotube avec robinet thermostatique sur réseau individuel eau chaude basse ou moyenne température (< 65°C)
Radiateur bitube sans robinet thermostatique sur réseau collectif eau chaude haute température (>= 65°C)
Radiateur bitube sans robinet thermostatique sur réseau collectif eau chaude basse ou moyenne température (< 65°C)
Radiateur bitube sans robinet thermostatique sur réseau individuel eau chaude haute température (>= 65°C)
Radiateur bitube sans robinet thermostatique sur réseau individuel eau chaude basse ou moyenne température (< 65°C)
Radiateur bitube avec robinet thermostatique sur réseau collectif eau chaude haute température (>= 65°C)
Radiateur bitube avec robinet thermostatique sur réseau collectif eau chaude basse ou moyenne température (< 65°C)
Radiateur bitube avec robinet thermostatique sur réseau individuel eau chaude haute température (>= 65°C)
Radiateur bitube avec robinet thermostatique sur réseau individuel eau chaude basse ou moyenne température (< 65°C)
Convecteur bi-jonction
Autres équipements
Soufflage d'air chaud (air soufflé) avec distribution par fluide frigorigène
Plancher chauffant avec distribution par fluide frigorigène (détente directe)
Plafond chauffant avec distribution par fluide frigorigène (détente directe)
Radiateur avec distribution par fluide frigorigène (détente directe)
Soufflage d'air chaud (ventiloconvecteur) sur réseau collectif eau chaude haute température (>= 65°C)
Soufflage d'air chaud (ventiloconvecteur) sur réseau collectif eau chaude basse ou moyenne température (< 65°C)
Soufflage d'air chaud (ventiloconvecteur) sur réseau individuel eau chaude haute température (>= 65°C)
Soufflage d'air chaud (ventiloconvecteur) sur réseau individuel eau chaude basse ou moyenne température (< 65°C)
Soufflage d'air chaud sans réseau de distribution (ventiloconvecteur électrique)
`
  .trim()
  .split("\n")
  .map((line) => line.trim())
  .filter(Boolean);

const ecsGenerateurOptions = `
- Electrique - Chauffe eau électrique instantané
- Electrique - Ballon électrique à accumulation vertical (**autres catégorie ou inconnue**) *(wording slightly blurry in screenshot; may be “autre catégorie…”)*
- Electrique - Ballon électrique à accumulation vertical (catégorie B ou 2 étoiles)
- Electrique - Ballon électrique à accumulation vertical (catégorie C ou 3 étoiles)
- Electrique - Ballon électrique à accumulation horizontal
- Electrique - Chauffe-eau thermodynamique sur air ambiant (sur local non chauffé) installé avant 2010
- Electrique - Chauffe-eau thermodynamique sur air ambiant (sur local non chauffé) installé entre 2010 et 2014
- Electrique - Chauffe-eau thermodynamique sur air ambiant (sur local non chauffé) installé à partir de 2015
- Electrique - Chauffe-eau thermodynamique sur air extérieur installé avant 2010
- Electrique - Chauffe-eau thermodynamique sur air extérieur installé entre 2010 et 2014
- Electrique - Chauffe-eau thermodynamique sur air extérieur installé à partir de 2015
- Electrique - Chauffe-eau thermodynamique sur air extrait installé avant 2010
- Electrique - Chauffe-eau thermodynamique sur air extrait installé entre 2010 et 2014
- Electrique - Chauffe-eau thermodynamique sur air extrait installé à partir de 2015
- Electrique - Chaudière électrique
- Electrique - PAC air/eau installée avant 2008
- Electrique - PAC air/eau installée entre 2008 et 2014
- Electrique - PAC air/eau installée entre 2015 et 2016
- Electrique - PAC air/eau installée à partir de 2017
- Electrique - PAC eau glycolée/eau installée avant 2008
- Electrique - PAC eau glycolée/eau installée entre 2008 et 2014
- Electrique - PAC eau glycolée/eau installée entre 2015 et 2016
- Electrique - PAC eau glycolée/eau installée à partir de 2017
- Electrique - PAC eau/eau installée avant 2008
- Electrique - PAC eau/eau installée entre 2008 et 2014
- Electrique - PAC eau/eau installée entre 2015 et 2016
- Electrique - PAC eau/eau installée à partir de 2017
- Electrique - PAC géothermique installée avant 2008
- Electrique - PAC géothermique installée entre 2008 et 2014
- Electrique - PAC géothermique installée entre 2015 et 2016
- Electrique - PAC géothermique installée à partir de 2017
- Gaz Naturel - Accumulateur gaz classique installé avant 1990
- Gaz Naturel - Accumulateur gaz classique installé entre 1990 et 2000
- Gaz Naturel - Accumulateur gaz classique installé à partir de 2001
- Gaz Naturel - Accumulateur gaz à condensation installé entre 1996 et 2000
- Gaz Naturel - Accumulateur gaz à condensation installé à partir de 2001
- Gaz Naturel - Chauffe-eau gaz à production instantanée installé avant 1980
- Gaz Naturel - Chauffe-eau gaz à production instantanée installé entre 1981 et 1989
- Gaz Naturel - Chauffe-eau gaz à production instantanée installé entre 1990 et 2000
- Gaz Naturel - Chauffe-eau gaz à production instantanée installé entre 2001 et 2015
- Gaz Naturel - Chauffe-eau gaz à production instantanée installé à partir de 2016
- Gaz Naturel - Chaudière gaz classique installée avant 1981
- Gaz Naturel - Chaudière gaz classique installée entre 1981 et 1985
- Gaz Naturel - Chaudière gaz classique installée entre 1986 et 1990
- Gaz Naturel - Chaudière gaz standard installée entre 1991 et 2000
- Gaz Naturel - Chaudière gaz standard installée entre 2001 et 2015
- Gaz Naturel - Chaudière gaz standard installée à partir de 2016
- Gaz Naturel - Chaudière gaz basse température installée entre 1991 et 2000
- Gaz Naturel - Chaudière gaz basse température installée entre 2001 et 2015
- Gaz Naturel - Chaudière gaz basse température installée à partir de 2016
- Gaz Naturel - Chaudière gaz à condensation installée entre 1981 et 1985
- Gaz Naturel - Chaudière gaz à condensation installée entre 1986 et 2000
- Gaz Naturel - Chaudière gaz à condensation installée entre 2001 et 2015
- Gaz Naturel - Chaudière gaz à condensation installée à partir de 2016
- Gaz Naturel - Autre système à combustion gaz
- GPL - Accumulateur GPL/propane/butane classique installé avant 1990
- GPL - Accumulateur GPL/propane/butane classique installé entre 1990 et 2000
- GPL - Accumulateur GPL/propane/butane classique installé à partir de 2001
- GPL - Accumulateur GPL/propane/butane à condensation installé entre 1996 et 2000
- GPL - Accumulateur GPL/propane/butane à condensation installé à partir de 2001
- GPL - Chauffe-eau GPL/propane/butane à production instantanée installé avant 1981
- GPL - Chauffe-eau GPL/propane/butane à production instantanée installé entre 1981 et 1989
- GPL - Chauffe-eau GPL/propane/butane à production instantanée installé entre 1990 et 2000
- GPL - Chauffe-eau GPL/propane/butane à production instantanée installé entre 2001 et 2015
- GPL - Chauffe-eau GPL/propane/butane à production instantanée installé à partir de 2016
- GPL - Chaudière GPL/propane/butane classique installée avant 1981
- GPL - Chaudière GPL/propane/butane classique installée entre 1981 et 1985
- GPL - Chaudière GPL/propane/butane classique installée entre 1986 et 1990
- GPL - Chaudière GPL/propane/butane standard installée entre 1991 et 2000
- GPL - Chaudière GPL/propane/butane standard installée entre 2001 et 2015
- GPL - Chaudière GPL/propane/butane standard installée à partir de 2016
- GPL - Chaudière GPL/propane/butane basse température installée entre 1991 et 2000
- GPL - Chaudière GPL/propane/butane basse température installée entre 2001 et 2015
- GPL - Chaudière GPL/propane/butane basse température installée à partir de 2016
- GPL - Chaudière GPL/propane/butane à condensation installée entre 1981 et 1985
- GPL - Chaudière GPL/propane/butane à condensation installée entre 1986 et 2000
- GPL - Chaudière GPL/propane/butane à condensation installée entre 2001 et 2015
- GPL - Chaudière GPL/propane/butane à condensation installée à partir de 2016
- Réseau de chaleur isolé
- Réseau de chaleur non isolé
- Réseau de chaleur - Chaudière(s) bois multi bâtiment modélisée comme un réseau de chaleur
- Réseau de chaleur - Pompe(s) à chaleur multi bâtiment modélisée comme un réseau de chaleur
- Réseau de chaleur - Chaudière(s) gaz multi bâtiment modélisée comme un réseau de chaleur
- Réseau de chaleur - Chaudière(s) GPL multi bâtiment modélisée comme un réseau de chaleur
- Réseau de chaleur - Chaudière(s) fioul multi bâtiment modélisée comme un réseau de chaleur
- Réseau de chaleur - Chaudière(s) charbon multi bâtiment modélisée comme un réseau de chaleur
- Réseau de chaleur non répertorié ou inconnu
- Fioul - Chaudière fioul classique installée avant 1970
- Fioul - Chaudière fioul classique installée entre 1970 et 1975
- Fioul - Chaudière fioul classique installée entre 1976 et 1980
- Fioul - Chaudière fioul classique installée entre 1981 et 1990
- Fioul - Chaudière fioul standard installée entre 1991 et 2015
- Fioul - Chaudière fioul standard installée à partir de 2016
- Fioul - Chaudière fioul basse température installée entre 1991 et 2015
- Fioul - Chaudière fioul basse température installée après 2015
- Fioul - Chaudière fioul à condensation installée entre 1996 et 2015
- Fioul - Chaudière fioul à condensation installée à partir de 2016
- Fioul - Système collectif par défaut en absence d'information : chaudière fioul pénalisante
- Fioul - Autre système à combustion fioul
- Charbon - Chaudière charbon installée avant 1978
- Charbon - Chaudière charbon installée entre 1978 et 1994
- Charbon - Chaudière charbon installée entre 1995 et 2003
- Charbon - Chaudière charbon installée entre 2004 et 2012
- Charbon - Chaudière charbon installée entre 2013 et 2017
- Charbon - Chaudière charbon installée entre 2018 et 2019
- Charbon - Chaudière charbon installée à partir de 2020
- Charbon - Autre système à combustion autres énergies fossiles (charbon, pétrole, etc.) *(wording/punctuation slightly blurry)*
- Bois - Chaudière bois (bûche) installée avant 1978
- Bois - Chaudière bois (bûche) installée entre 1978 et 1994
- Bois - Chaudière bois (bûche) installée entre 1995 et 2003
- Bois - Chaudière bois (bûche) installée entre 2004 et 2012
- Bois - Chaudière bois (bûche) installée entre 2013 et 2017
- Bois - Chaudière bois (bûche) installée entre 2018 et 2019
- Bois - Chaudière bois (bûche) installée à partir de 2020
- Bois - Chaudière bois (granulés) installée avant 1978
- Bois - Chaudière bois (granulés) installée entre 1978 et 1994
- Bois - Chaudière bois (granulés) installée entre 1995 et 2003
- Bois - Chaudière bois (granulés) installée entre 2004 et 2012
- Bois - Chaudière bois (granulés) installée entre 2013 et 2019
- Bois - Chaudière bois (granulés) installée à partir de 2020
- Bois - Chaudière bois (plaquette) installée avant 1978
- Bois - Chaudière bois (plaquette) installée entre 1978 et 1994
- Bois - Chaudière bois (plaquette) installée entre 1995 et 2003
- Bois - Chaudière bois (plaquette) installée entre 2004 et 2012
- Bois - Chaudière bois (plaquette) installée entre 2013 et 2017
- Bois - Chaudière bois (plaquette) installée entre 2018 et 2019
- Bois - Chaudière bois (plaquette) installée à partir de 2020
- Bois - Poêle à bois (bouilleur bûche) installé avant 2012
- Bois - Poêle à bois (bouilleur bûche) installé à partir de 2012
- Bois - Poêle à bois (bouilleur granulés) installé avant 2012
- Bois - Poêle à bois (bouilleur granulés) installé à partir de 2012
- Bois - Autre système à combustion bois
- Electrique - PAC Hybride air/eau installée à partir de 2017
- Electrique - PAC Hybride eau/eau installée entre 2008 et 2014
- Electrique - PAC Hybride eau/eau installée entre 2015 et 2016
- Electrique - PAC Hybride eau/eau installée à partir de 2017
- Electrique - PAC Hybride eau glycolée/eau installée entre 2008 et 2014
- Electrique - PAC Hybride eau glycolée/eau installée entre 2015 et 2016
- Electrique - PAC Hybride eau glycolée/eau installée à partir de 2017
- Electrique - PAC Hybride géothermique installée entre 2008 et 2014
- Electrique - PAC Hybride géothermique installée entre 2015 et 2016
- Electrique - PAC Hybride géothermique installée à partir de 2017
- Gaz Naturel - Chaudière gaz à condensation 2001-2015
- Gaz Naturel - Chaudière gaz à condensation à partir de 2016
- Fioul - Chaudière fioul à condensation 1996-2015
- Bois - Chaudière bois granulés 2013-2019
- Bois - Chaudière bois granulés à partir de 2020
- Bois - Chaudière bois bûche 2013-2017
- Bois - Chaudière bois bûche 2018-2019
- Bois - Chaudière bois bûche à partir de 2020
- Bois - Chaudière bois plaquette 2013-2017
- Bois - Chaudière bois plaquette 2018-2019
`
  .trim()
  .split("\n")
  .map((line) =>
    line
      .trim()
      .replace(/^-\s*/, "")
      .replace(/\*\*(.*?)\*\*/g, "$1")
      .replace(/\s*\*\(.*\)\*\s*$/i, "")
      .trim()
  )
  .filter(Boolean);

const appRoot = document.getElementById("app");

const state = {
  screen: HomeScreen.AUTH,
  selectedEntryId: null,
  editingEntryId: null,
  editingEntryCreatedAt: null,
  entries: [],
  isSaving: false,
  message: null,
  serverHost: SERVER_IP,
  serverPort: "8080",
  serverPath: "/audit",
  authToken: "",
  currentUser: null,
  authMode: "signup",
  authName: "",
  authEmail: "",
  authPassword: "",
  authLoading: false,
  authMessage: null,
  trial: null,
  auditReports: {},
  detailAuditEntryLoaded: null,
  tabIndex: 0,
  chauffageSubTab: 0,
  form: createEmptyForm()
};

init();

async function init() {
  history.replaceState({ screen: HomeScreen.AUTH }, "");
  window.addEventListener("popstate", handlePopState);
  state.serverHost = loadSavedServerHost();
  render();
  consumeIncomingAuthToken();
  await bootstrapSession();
}

function consumeIncomingAuthToken() {
  const currentUrl = new URL(window.location.href);
  const incomingToken = currentUrl.searchParams.get("authToken");
  if (!incomingToken) return;

  localStorage.setItem(AUTH_TOKEN_STORAGE_KEY, incomingToken);
  currentUrl.searchParams.delete("authToken");
  const cleanUrl = `${currentUrl.pathname}${currentUrl.search}${currentUrl.hash}`;
  history.replaceState({ screen: HomeScreen.AUTH }, "", cleanUrl);
}

function loadSavedServerHost() {
  const saved = localStorage.getItem(SERVER_HOST_STORAGE_KEY) || "";
  return saved.trim() || SERVER_IP;
}

function saveServerHost(value) {
  const normalized = String(value || "").trim() || SERVER_IP;
  localStorage.setItem(SERVER_HOST_STORAGE_KEY, normalized);
  state.serverHost = normalized;
}

function normalizeTrial(trial) {
  if (!trial || typeof trial !== "object") return null;
  const remaining = Number(trial.remaining_seconds);
  const normalizedRemaining = Number.isFinite(remaining) ? Math.max(0, Math.floor(remaining)) : 0;
  return {
    trial_days: Number(trial.trial_days) > 0 ? Number(trial.trial_days) : 15,
    started_at: Number(trial.started_at) || null,
    expires_at: Number(trial.expires_at) || null,
    remaining_seconds: normalizedRemaining,
    active: typeof trial.active === "boolean" ? trial.active : normalizedRemaining > 0,
    bypass: trial.bypass === true,
    bypass_reason: typeof trial.bypass_reason === "string" ? trial.bypass_reason : "",
    subscription: trial.subscription && typeof trial.subscription === "object" ? trial.subscription : null
  };
}

function isTrialExpired() {
  return Boolean(state.trial && state.trial.bypass !== true && state.trial.active === false);
}

function setTrialAndMaybeLock(trialPayload, mode = "replace") {
  state.trial = normalizeTrial(trialPayload);
  if (!isTrialExpired()) return false;
  state.screen = HomeScreen.TRIAL_EXPIRED;
  if (mode === "push") {
    history.pushState({ screen: HomeScreen.TRIAL_EXPIRED }, "");
  } else if (!history.state || history.state.screen !== HomeScreen.TRIAL_EXPIRED) {
    history.replaceState({ screen: HomeScreen.TRIAL_EXPIRED }, "");
  }
  return true;
}

function handlePopState() {
  if (!state.currentUser) {
    state.screen = HomeScreen.AUTH;
    render();
    if (!history.state || history.state.screen !== HomeScreen.AUTH) {
      history.replaceState({ screen: HomeScreen.AUTH }, "");
    }
    return;
  }

  if (isTrialExpired()) {
    state.screen = HomeScreen.TRIAL_EXPIRED;
    render();
    if (!history.state || history.state.screen !== HomeScreen.TRIAL_EXPIRED) {
      history.replaceState({ screen: HomeScreen.TRIAL_EXPIRED }, "");
    }
    return;
  }

  if (state.screen === HomeScreen.FORM) {
    resetForm();
  }
  state.selectedEntryId = null;
  state.screen = HomeScreen.MENU;
  render();
  if (!history.state || history.state.screen !== HomeScreen.MENU) {
    history.replaceState({ screen: HomeScreen.MENU }, "");
  }
}

function setAuthToken(token) {
  state.authToken = token || "";
  if (state.authToken) {
    localStorage.setItem(AUTH_TOKEN_STORAGE_KEY, state.authToken);
  } else {
    localStorage.removeItem(AUTH_TOKEN_STORAGE_KEY);
  }
}

function authHeaders(extra = {}) {
  const headers = { ...extra };
  if (state.authToken) {
    headers.Authorization = `Bearer ${state.authToken}`;
  }
  return headers;
}

async function apiRequest(path, options = {}) {
  const method = options.method || "GET";
  const headers = authHeaders(options.headers || {});
  const fetchOptions = { method, headers };

  if (options.body !== undefined) {
    fetchOptions.body = JSON.stringify(options.body);
    fetchOptions.headers["Content-Type"] = "application/json";
  }

  const response = await fetch(path, fetchOptions);
  const payload = await response.json().catch(() => ({}));

  if (!response.ok) {
    const errorMessage = payload && payload.error ? payload.error : `HTTP ${response.status}`;

    if (response.status === 401 && state.currentUser) {
      forceLogout("Session expirée. Veuillez vous reconnecter.");
    }
    if (response.status === 402 && payload && payload.code === "TRIAL_EXPIRED") {
      if (state.currentUser) {
        setTrialAndMaybeLock(payload.trial, "replace");
        render();
      }
    }

    throw new Error(errorMessage);
  }

  return payload;
}

async function loadAccountData() {
  const [entriesResponse, configResponse] = await Promise.all([
    apiRequest("/api/entries"),
    apiRequest("/api/server-config")
  ]);

  state.entries = Array.isArray(entriesResponse.entries) ? entriesResponse.entries : [];
  state.serverHost = loadSavedServerHost();
  state.serverPort = typeof configResponse.port === "string" && configResponse.port ? configResponse.port : "8080";
  state.serverPath = typeof configResponse.path === "string" && configResponse.path ? configResponse.path : "/audit";
  state.auditReports = {};
}

async function bootstrapSession() {
  const token = localStorage.getItem(AUTH_TOKEN_STORAGE_KEY) || "";
  if (!token) {
    state.screen = HomeScreen.AUTH;
    state.authMode = "signup";
    render();
    return;
  }

  setAuthToken(token);

  try {
    const meResponse = await apiRequest("/api/me");
    state.currentUser = meResponse.user || null;
    if (setTrialAndMaybeLock(meResponse.trial, "replace")) {
      render();
      return;
    }
    await loadAccountData();
    state.screen = HomeScreen.MENU;
    history.replaceState({ screen: HomeScreen.MENU }, "");
  } catch {
    if (isTrialExpired()) {
      render();
      return;
    }
    setAuthToken("");
    state.currentUser = null;
    state.trial = null;
    state.screen = HomeScreen.AUTH;
    state.authMode = "login";
    history.replaceState({ screen: HomeScreen.AUTH }, "");
  }

  render();
}

function forceLogout(message = null) {
  setAuthToken("");
  state.currentUser = null;
  state.entries = [];
  state.selectedEntryId = null;
  resetForm();
  state.screen = HomeScreen.AUTH;
  state.authMode = "login";
  state.authPassword = "";
  state.authMessage = message;
  state.trial = null;
  state.auditReports = {};
  history.pushState({ screen: HomeScreen.AUTH }, "");
  render();
}

async function handleAuthSubmit() {
  if (state.authLoading) {
    return;
  }

  const email = state.authEmail.trim();
  const password = state.authPassword;
  const name = state.authName.trim();

  if (!email || !password || (state.authMode === "signup" && !name)) {
    state.authMessage = "Merci de renseigner tous les champs obligatoires.";
    render();
    return;
  }

  state.authLoading = true;
  state.authMessage = null;
  render();

  try {
    const path = state.authMode === "signup" ? "/api/signup" : "/api/login";
    const body =
      state.authMode === "signup"
        ? { name, email, password }
        : { email, password };

    const response = await apiRequest(path, { method: "POST", body });
    setAuthToken(response.token || "");
    state.currentUser = response.user || null;
    if (setTrialAndMaybeLock(response.trial, "push")) {
      state.authPassword = "";
      return;
    }
    state.authPassword = "";
    await loadAccountData();
    state.screen = HomeScreen.MENU;
    history.pushState({ screen: HomeScreen.MENU }, "");
  } catch (error) {
    state.authMessage = error instanceof Error ? error.message : "Erreur d'authentification.";
  } finally {
    state.authLoading = false;
    render();
  }
}

async function handleLogout() {
  try {
    await apiRequest("/api/logout", { method: "POST" });
  } catch {
    // no-op
  }
  if (state.currentUser) {
    forceLogout();
  }
}

async function startBillingCheckout(tier = "normal", quantity = 1) {
  try {
    const response = await apiRequest("/api/billing/create-checkout-session", {
      method: "POST",
      body: { tier, quantity }
    });
    const checkoutUrl = String(response?.url || "").trim();
    if (!checkoutUrl) {
      throw new Error("URL de checkout indisponible.");
    }
    window.location.assign(checkoutUrl);
  } catch (error) {
    state.message = {
      type: "error",
      text: error instanceof Error ? error.message : "Impossible d'ouvrir le checkout."
    };
    render();
  }
}

function clone(value) {
  if (typeof structuredClone === "function") {
    return structuredClone(value);
  }
  return JSON.parse(JSON.stringify(value));
}

function generateId() {
  if (typeof crypto !== "undefined" && typeof crypto.randomUUID === "function") {
    return crypto.randomUUID();
  }
  return `${Date.now()}-${Math.random().toString(16).slice(2)}`;
}

function defaultOrientation() {
  return { nord: false, sud: false, ouest: false, est: false };
}

function defaultIsolation() {
  return {
    status: "aucune",
    interieur: false,
    exterieur: false,
    repartie: false,
    rupturePontsThermiques: false,
    rIsolantValue: null,
    epaisseurIsolantCm: null,
    anneeIsolation: "Inconnue"
  };
}

function defaultMurComponent() {
  return {
    surface: null,
    donneSur: "",
    sext: null,
    sextIsolee: false,
    sch: null,
    schIsolee: false,
    isolationParoiDefautInconnu: false,
    orientationPrincipale: defaultOrientation(),
    typeMur: "",
    epaisseur: "",
    ancienAvecEnduitIsolant: false,
    doublageActive: false,
    doublageType: "",
    isolationAjoutee: defaultIsolation(),
    inertie: "",
    uConnu: false,
    uValue: null,
    imageUris: []
  };
}

function defaultPlafondComponent() {
  return {
    donneSur: "",
    typePlafond: "",
    sext: null,
    isolationAjoutee: defaultIsolation(),
    inertie: "",
    uConnu: false,
    uValue: null,
    imageUris: []
  };
}

function defaultPlancherComponent() {
  return {
    donneSur: "",
    typePlancher: "",
    spb: null,
    spbIsolee: false,
    perimetrePlancherExt: null,
    isolationAjoutee: defaultIsolation(),
    inertie: "",
    uConnu: false,
    uValue: null,
    imageUris: []
  };
}

function defaultPorteComponent() {
  return {
    implantation: "",
    retourIsolant: false,
    nature: "",
    paroiSelectionnee: "",
    soustraireSurfaceParoi: false,
    pasEnContactParoiOpaque: false,
    imageUris: []
  };
}

function defaultFenetreComponent() {
  return {
    typeMenuiserie: "",
    typePose: "",
    materiau: "",
    fermetures: "",
    paroiSelectionnee: "",
    soustraireSurfaceParoi: false,
    verandaOuPasContactOpaque: false,
    inclinaison: "",
    orientation: "",
    imageUris: []
  };
}

function defaultChauffageComponent() {
  return {
    natureInstallation: "",
    filtreGenerateur: "Tous",
    generateur: "",
    autreGenerateur: "",
    anneeInstallation: "Inconnue",
    anneeEstimee: false,
    emetteurs: "",
    rendements: "",
    commentaires: "",
    recommandations: "",
    justificatifs: "",
    imageUris: []
  };
}

function defaultEcsComponent() {
  return {
    description: "",
    systeme: "",
    type: "",
    filtreGenerateur: "Tous",
    generateur: "",
    autreGenerateur: "",
    energie: "",
    generateurPlaceHorsVolumeChauffe: false,
    chaudiereMurale: false,
    niveauxDesservis: null,
    coupleAvecSystemeSolaire: false,
    anneeInstallation: "Inconnue",
    contenanceBallon: "",
    imageUris: []
  };
}

function createEmptyForm() {
  return {
    visitDate: "",
    rendezVousDate: "",
    contractDate: "",
    contractFileName: "",
    contractFileUri: "",
    contractDataUrl: "",
    contractMimeType: "",
    fullName: "",
    phone: "",
    address: "",
    email: "",
    associatedClientName: "",
    invoiceAmount: "",
    invoiceFileName: "",
    invoiceFileUri: "",
    invoiceDataUrl: "",
    invoiceMimeType: "",
    householdFiscalResources: "",
    householdPeopleCount: "",
    constructionYear: "",
    propertyStatus: "occupant",
    habitableSurface: "",
    heatedSurface: "",
    levelsCount: "",
    imageUris: [],
    mur: {
      surface: "",
      donneSur: "",
      sext: "",
      sextIsolee: false,
      sch: "",
      schIsolee: false,
      isolationParoiDefautInconnu: false,
      nord: false,
      sud: false,
      ouest: false,
      est: false,
      typeMur: "",
      epaisseur: "",
      ancienAvecEnduitIsolant: false,
      doublageActive: false,
      doublageType: "",
      isolationStatus: "aucune",
      isoInterieur: false,
      isoExterieur: false,
      isoRepartie: false,
      isoRupture: false,
      rIsolant: "",
      epaisseurIsolant: "",
      anneeIsolation: "Inconnue",
      inertie: "",
      uConnu: false,
      uValue: "",
      imageUris: []
    },
    murs: [],
    plafond: {
      donneSur: "",
      typePlafond: "",
      sext: "",
      isolationStatus: "aucune",
      isoInterieur: false,
      isoExterieur: false,
      isoRepartie: false,
      isoRupture: false,
      rIsolant: "",
      epaisseurIsolant: "",
      anneeIsolation: "Inconnue",
      inertie: "",
      uConnu: false,
      uValue: "",
      imageUris: []
    },
    plafonds: [],
    plancher: {
      donneSur: "",
      typePlancher: "",
      perimetrePlancherExt: "",
      isolationStatus: "aucune",
      isoInterieur: false,
      isoExterieur: false,
      isoRepartie: false,
      isoRupture: false,
      rIsolant: "",
      epaisseurIsolant: "",
      anneeIsolation: "Inconnue",
      inertie: "",
      uConnu: false,
      uValue: "",
      imageUris: []
    },
    planchers: [],
    porte: {
      implantation: "",
      retourIsolant: false,
      nature: "",
      paroiSelectionnee: "",
      soustraireSurfaceParoi: false,
      pasEnContactParoiOpaque: false,
      imageUris: []
    },
    portes: [],
    fenetre: {
      typeMenuiserie: "",
      typePose: "",
      materiau: "",
      fermetures: "",
      paroiSelectionnee: "",
      soustraireSurfaceParoi: false,
      verandaOuPasContactOpaque: false,
      inclinaison: "",
      orientation: "",
      imageUris: []
    },
    fenetres: [],
    chauffage: {
      natureInstallation: "",
      filtreGenerateur: "Tous",
      generateur: "",
      autreGenerateur: "",
      anneeInstallation: "Inconnue",
      anneeEstimee: false,
      emetteurs: "",
      rendements: "",
      commentaires: "",
      recommandations: "",
      justificatifs: "",
      imageUris: []
    },
    ecs: {
      description: "",
      systeme: "",
      type: "",
      filtreGenerateur: "Tous",
      generateur: "",
      autreGenerateur: "",
      energie: "",
      generateurPlaceHorsVolumeChauffe: false,
      chaudiereMurale: false,
      niveauxDesservis: "",
      coupleAvecSystemeSolaire: false,
      anneeInstallation: "Inconnue",
      contenanceBallon: "",
      imageUris: []
    }
  };
}

function navigateTo(screen) {
  if (!state.currentUser && screen !== HomeScreen.AUTH) {
    return;
  }
  if (isTrialExpired() && ![HomeScreen.AUTH, HomeScreen.TRIAL_EXPIRED].includes(screen)) {
    return;
  }
  state.screen = screen;
  history.pushState({ screen }, "");
  render();
}

function resetForm() {
  state.form = createEmptyForm();
  state.tabIndex = 0;
  state.chauffageSubTab = 0;
  state.editingEntryId = null;
  state.editingEntryCreatedAt = null;
}

function getSelectedEntry() {
  return state.entries.find((entry) => entry.id === state.selectedEntryId) || null;
}

function parseNumber(raw) {
  const normalized = String(raw || "").trim().replace(/,/g, ".");
  if (!normalized) return null;
  const number = Number(normalized);
  return Number.isFinite(number) ? number : null;
}

function formatInputNumber(value) {
  if (value === null || value === undefined) return "";
  const number = Number(value);
  if (!Number.isFinite(number)) return "";
  if (Number.isInteger(number)) return String(number);
  return String(number);
}

function orientationLabel(nord, sud, est, ouest) {
  const labels = [];
  if (nord) labels.push("Nord");
  if (sud) labels.push("Sud");
  if (est) labels.push("Est");
  if (ouest) labels.push("Ouest");
  return labels.length ? labels.join("/") : "Orientation non renseignée";
}

function formatDate(time) {
  if (!time) return "-";
  const date = new Date(time);
  if (Number.isNaN(date.getTime())) return "-";
  const day = String(date.getDate()).padStart(2, "0");
  const month = String(date.getMonth() + 1).padStart(2, "0");
  const year = date.getFullYear();
  const hour = String(date.getHours()).padStart(2, "0");
  const minute = String(date.getMinutes()).padStart(2, "0");
  return `${day}/${month}/${year} ${hour}:${minute}`;
}

function formatUnixSeconds(seconds) {
  const value = Number(seconds);
  if (!Number.isFinite(value) || value <= 0) return "-";
  return formatDate(value * 1000);
}

function trialRemainingDays(trial) {
  const remaining = Number(trial?.remaining_seconds);
  if (!Number.isFinite(remaining) || remaining <= 0) return 0;
  return Math.max(0, Math.ceil(remaining / 86400));
}

function trialStatusLabel(trial) {
  if (!trial) return "Inconnu";
  if (trial.bypass === true) {
    if (trial.bypass_reason === "subscription") return "∞ Illimité (abonnement)";
    return "∞ Illimité";
  }
  if (trial.active === false) return "Expiré";
  return `${trialRemainingDays(trial)} j restants`;
}

function trialExpirationLabel(trial) {
  if (!trial) return "-";
  if (trial.bypass === true) {
    if (trial.bypass_reason === "subscription") return "∞ Illimité (abonnement actif)";
    if (trial.bypass_reason === "legacy") return "∞ Illimité (compte historique)";
    return "∞ Illimité (code invité)";
  }
  return formatUnixSeconds(trial.expires_at);
}

function detailText(value) {
  const text = String(value ?? "").trim();
  return text || "Non renseigné";
}

function detailNumber(value, unit = "") {
  if (value === null || value === undefined) return "Non renseigné";
  const number = Number(value);
  if (!Number.isFinite(number)) return "Non renseigné";
  const raw = String(number).replace(".", ",");
  return unit ? `${raw} ${unit}` : raw;
}

function detailYesNo(value) {
  return value ? "Oui" : "Non";
}

function detailPropertyStatus(value) {
  const normalized = String(value || "").trim().toLowerCase();
  if (normalized === "occupant") return "Occupant";
  if (normalized === "bailleur") return "Bailleur";
  if (normalized === "locataire") return "Locataire";
  return detailText(value);
}

function detailIsolationStatus(value) {
  const normalized = String(value || "").trim().toLowerCase();
  if (normalized === "aucune") return "Aucune";
  if (normalized === "inconnue") return "Inconnue";
  if (normalized === "renseignee" || normalized === "renseignée") return "Renseignée";
  return detailText(value);
}

function auditLabelFromKey(key) {
  const cleaned = String(key || "").trim().replace(/_/g, " ");
  if (!cleaned) return "Champ";
  return cleaned.charAt(0).toUpperCase() + cleaned.slice(1);
}

function auditText(value) {
  if (value === null || value === undefined) return "Non renseigné";
  const text = String(value).trim();
  return text || "Non renseigné";
}

function auditNumber(value) {
  const number = Number(value);
  return Number.isFinite(number) ? number : null;
}

function formatAuditDate(value) {
  const raw = auditText(value);
  if (raw === "Non renseigné") return raw;
  const date = new Date(raw);
  if (Number.isNaN(date.getTime())) return raw;
  return date.toLocaleString("fr-FR");
}

function formatAuditNumber(value, { decimals = 1, unit = "" } = {}) {
  const number = auditNumber(value);
  if (number === null) return "Non renseigné";
  const formatted = number.toLocaleString("fr-FR", {
    minimumFractionDigits: 0,
    maximumFractionDigits: decimals
  });
  return unit ? `${formatted} ${unit}` : formatted;
}

function formatAuditMoney(value) {
  const formatted = formatAuditNumber(value, { decimals: 0 });
  return formatted === "Non renseigné" ? formatted : `${formatted} €`;
}

function formatAuditPercent(value) {
  const formatted = formatAuditNumber(value, { decimals: 1 });
  return formatted === "Non renseigné" ? formatted : `${formatted} %`;
}

function auditObject(value) {
  if (!value || typeof value !== "object" || Array.isArray(value)) return null;
  return value;
}

function auditArray(value) {
  return Array.isArray(value) ? value : [];
}

function keepImportantRows(rows) {
  return rows.filter(([, value]) => {
    const normalized = String(value ?? "").trim();
    return normalized && normalized !== "Non renseigné";
  });
}

function renderAuditSummaryBlock(title, rows = [], note = null, depth = 0) {
  const contentRows = keepImportantRows(rows);
  const block = el("div", { className: `audit-node depth-${Math.min(depth, 3)}` });
  block.appendChild(el("h3", { className: "audit-node-title", text: title }));

  if (contentRows.length) {
    block.appendChild(makeDetailRows(contentRows));
  } else {
    block.appendChild(el("p", { className: "subtle", text: "Aucune donnée importante." }));
  }

  const noteText = auditText(note);
  if (noteText !== "Non renseigné") {
    block.appendChild(el("p", { className: "subtle", text: noteText }));
  }

  return block;
}

function summarizeStepWork(step) {
  const travaux = auditArray(step?.travaux);
  const labels = travaux
    .map((travail) => {
      const description = auditText(travail?.description);
      if (description !== "Non renseigné") return description;
      const lot = auditText(travail?.lot);
      return lot !== "Non renseigné" ? lot : null;
    })
    .filter(Boolean)
    .slice(0, 2);
  return labels.length ? labels.join(" | ") : "Non renseigné";
}

function renderAuditSummary(reportRaw) {
  const report = auditObject(reportRaw);
  if (!report) {
    return el("p", { text: "Rapport disponible mais contenu inexploitable." });
  }

  const container = el("div", { className: "audit-summary-list" });

  container.appendChild(
    renderAuditSummaryBlock(
      "Synthèse globale",
      [
        ["Version", auditText(report.version)],
        ["Date de génération", formatAuditDate(report.generated_at)],
        ["Score OPIQIBI", formatAuditNumber(report.opiqibi_score, { decimals: 2, unit: "/20" })]
      ],
      null,
      0
    )
  );

  const building = auditObject(report.building);
  if (building) {
    container.appendChild(
      renderAuditSummaryBlock(
        "Bâtiment",
        [
          ["Référence", auditText(building.reference)],
          ["Adresse", auditText(building.adresse)],
          ["Type de bien", auditText(building.type_bien)],
          ["Année construction", formatAuditNumber(building.annee_construction, { decimals: 0 })],
          ["Surface habitable", formatAuditNumber(building.surface_habitable, { decimals: 1, unit: "m2" })],
          ["Nombre de niveaux", formatAuditNumber(building.nombre_niveaux, { decimals: 0 })],
          ["Zone climatique", auditText(building.zone_climatique)],
          ["Classe DPE actuelle", auditText(building.classe_dpe_actuel)],
          ["Classe GES actuelle", auditText(building.classe_ges_actuel)],
          ["CEP actuel", formatAuditNumber(building.cep_m2_actuel, { decimals: 1, unit: "kWhEP/m2.an" })],
          ["GES actuel", formatAuditNumber(building.ges_m2_actuel, { decimals: 2, unit: "kgCO2/m2.an" })],
          ["Coût annuel actuel", formatAuditMoney(building.cout_annuel_actuel)]
        ],
        null,
        0
      )
    );
  }

  const consommations = auditObject(report.consommations_initiales);
  if (consommations) {
    container.appendChild(
      renderAuditSummaryBlock(
        "Consommations initiales",
        [
          ["EP totale", formatAuditNumber(consommations.ep_total, { decimals: 1, unit: "kWh/an" })],
          ["EP/m2", formatAuditNumber(consommations.ep_m2, { decimals: 1, unit: "kWhEP/m2.an" })],
          ["EF/m2", formatAuditNumber(consommations.ef_m2, { decimals: 1, unit: "kWhEF/m2.an" })],
          ["GES/m2", formatAuditNumber(consommations.ges_m2, { decimals: 2, unit: "kgCO2/m2.an" })],
          ["Coût annuel", formatAuditMoney(consommations.cout_total)]
        ],
        null,
        0
      )
    );
  }

  const deperditions = auditObject(report.deperditions);
  if (deperditions) {
    const lossLabels = [
      ["dp_toiture", "Toiture"],
      ["dp_murs", "Murs"],
      ["dp_plancher", "Plancher"],
      ["dp_vitrage", "Vitrages"],
      ["dp_portes", "Portes"],
      ["dp_ponts_thermiques", "Ponts thermiques"],
      ["dp_renouvellement_air", "Renouvellement d'air"]
    ];
    const topLosses = lossLabels
      .map(([key, label]) => ({ label, value: auditNumber(deperditions[key]) }))
      .filter((item) => item.value !== null)
      .sort((a, b) => b.value - a.value)
      .slice(0, 3);

    container.appendChild(
      renderAuditSummaryBlock(
        "Déperditions",
        [
          ["Déperditions totales", formatAuditNumber(deperditions.dp_total, { decimals: 1 })],
          ...topLosses.map((item, index) => [
            `Poste majeur ${index + 1}`,
            `${item.label}: ${formatAuditNumber(item.value, { decimals: 1 })}`
          ])
        ],
        null,
        0
      )
    );
  }

  const scenarios = auditArray(report.scenarios);
  if (scenarios.length) {
    const scenariosNode = renderAuditSummaryBlock(
      "Scénarios de travaux",
      [["Nombre de scénarios", String(scenarios.length)]],
      null,
      0
    );

    scenarios.forEach((scenario, scenarioIndex) => {
      const scenarioObject = auditObject(scenario);
      if (!scenarioObject) return;
      const steps = auditArray(scenarioObject.etapes);
      const scenarioName = auditText(scenarioObject.nom);

      scenariosNode.appendChild(
        renderAuditSummaryBlock(
          `Scénario ${scenarioObject.numero || scenarioIndex + 1} - ${scenarioName === "Non renseigné" ? "Sans nom" : scenarioName}`,
          [
            ["Étapes", String(steps.length)],
            ["Classe DPE finale", auditText(scenarioObject.classe_dpe_finale)],
            ["Classe GES finale", auditText(scenarioObject.classe_ges_finale)],
            ["CEP final", formatAuditNumber(scenarioObject.cep_m2_final, { decimals: 1, unit: "kWhEP/m2.an" })],
            ["GES final", formatAuditNumber(scenarioObject.ges_m2_final, { decimals: 2, unit: "kgCO2/m2.an" })],
            ["Coût total TTC", formatAuditMoney(scenarioObject.cout_total_ttc)],
            ["Aides totales", formatAuditMoney(scenarioObject.aide_totale)],
            ["Reste à charge", formatAuditMoney(scenarioObject.reste_a_charge_total)],
            ["Gain facture annuel", formatAuditMoney(scenarioObject.gain_facture_annuel)],
            ["Temps de retour (aides)", formatAuditNumber(scenarioObject.temps_retour_aide, { decimals: 1, unit: "ans" })]
          ],
          auditText(scenarioObject.objectif),
          1
        )
      );

      steps.forEach((step, stepIndex) => {
        const stepObject = auditObject(step);
        if (!stepObject) return;
        scenariosNode.appendChild(
          renderAuditSummaryBlock(
            `Étape ${stepObject.ordre || stepIndex + 1} - ${auditText(stepObject.nom)}`,
            [
              ["Travaux principaux", summarizeStepWork(stepObject)],
              ["Coût étape TTC", formatAuditMoney(stepObject.cout_total_ttc)],
              ["Aides étape", formatAuditMoney(stepObject.aide_totale)],
              ["Reste à charge", formatAuditMoney(stepObject.reste_a_charge)],
              ["Classe DPE", auditText(stepObject.classe_dpe)],
              ["Classe GES", auditText(stepObject.classe_ges)],
              ["Gain EP", formatAuditPercent(stepObject.gain_ep_pct)],
              ["Gain facture", formatAuditMoney(stepObject.gain_facture)]
            ],
            null,
            2
          )
        );
      });
    });

    container.appendChild(scenariosNode);
  }

  const comparison = auditArray(report.comparison);
  if (comparison.length) {
    const rows = comparison.slice(0, 3).map((item, index) => {
      const comparisonItem = auditObject(item) || {};
      const label = auditText(comparisonItem.scenario_nom) !== "Non renseigné"
        ? auditText(comparisonItem.scenario_nom)
        : `Scénario ${comparisonItem.scenario_numero || index + 1}`;
      const summary = [
        `gain EP ${formatAuditPercent(comparisonItem.gain_ep_pct)}`,
        `coût ${formatAuditMoney(comparisonItem.cout_total_ttc)}`,
        `reste ${formatAuditMoney(comparisonItem.reste_a_charge)}`
      ].join(" | ");
      return [label, summary];
    });

    container.appendChild(renderAuditSummaryBlock("Comparaison rapide", rows, null, 0));
  }

  const opiqibiDetail = auditObject(report.opiqibi_detail);
  if (opiqibiDetail) {
    const sectionScores = auditObject(opiqibiDetail.section_scores) || {};
    const sectionRows = Object.entries(sectionScores)
      .filter(([, value]) => auditNumber(value) !== null)
      .sort(([a], [b]) => a.localeCompare(b))
      .map(([key, value]) => [auditLabelFromKey(key), formatAuditNumber(value, { decimals: 1, unit: "/20" })]);

    container.appendChild(
      renderAuditSummaryBlock(
        "Qualité OPIQIBI",
        [
          ["Résultat", opiqibiDetail.passing ? "Validé" : "À corriger"],
          ...sectionRows
        ],
        null,
        0
      )
    );
  }

  container.appendChild(
    renderAuditSummaryBlock(
      "Recommandations",
      [
        ["Synthèse", auditText(report.recommandation_generale)],
        ["Observations", auditText(report.observations)]
      ],
      null,
      0
    )
  );

  return container;
}

async function fetchAuditReportForEntry(entryId, { force = false } = {}) {
  const key = String(entryId || "").trim();
  if (!key || !state.currentUser) return;

  const current = state.auditReports[key];
  if (current?.isLoading) return;
  if (!force && String(current?.status || "").toLowerCase() === "ready") return;

  state.auditReports[key] = {
    ...(current || {}),
    isLoading: true,
    status: current?.status || "processing",
    message: current?.status === "processing" ? AUDIT_PROCESSING_MESSAGE : current?.message || null
  };
  render();

  try {
    const response = await apiRequest(`/api/audit-report?entry_id=${encodeURIComponent(key)}`);
    const normalizedStatus = String(response.status || "processing").toLowerCase();
    let message = response.message || null;
    if (!message && normalizedStatus === "processing") {
      message = AUDIT_PROCESSING_MESSAGE;
    }

    state.auditReports[key] = {
      isLoading: false,
      fetchedOnce: true,
      status: normalizedStatus,
      message,
      report: response.report && typeof response.report === "object" ? response.report : null,
      generatedAt: response.generated_at || null,
      pdfUrl: response.pdf_url || null,
      pdfAvailable: Boolean(response.pdf_available),
      xmlUrl: response.xml_url || null,
      xmlAvailable: Boolean(response.xml_available),
      dossierUrl: response.dossier_url || null,
      dossierAvailable: Boolean(response.dossier_available),
      updatedAt: Date.now()
    };
  } catch (error) {
    state.auditReports[key] = {
      ...(current || {}),
      isLoading: false,
      fetchedOnce: true,
      status: "error",
      message: error instanceof Error ? error.message : "Erreur pendant la récupération de l'audit."
    };
  }

  render();
}

function isMurMeaningful(mur) {
  return Boolean(
    mur &&
      (mur.typeMur ||
        mur.donneSur ||
        mur.epaisseur ||
        mur.inertie ||
        mur.uConnu ||
        mur.surface !== null ||
        mur.uValue !== null ||
        (mur.imageUris && mur.imageUris.length > 0))
  );
}

function isDoorMeaningful(porte) {
  return Boolean(
    porte &&
      (porte.implantation ||
        porte.nature ||
        porte.paroiSelectionnee ||
        porte.retourIsolant ||
        porte.soustraireSurfaceParoi ||
        porte.pasEnContactParoiOpaque ||
        (porte.imageUris && porte.imageUris.length > 0))
  );
}

function isWindowMeaningful(fenetre) {
  return Boolean(
    fenetre &&
      (fenetre.typeMenuiserie ||
        fenetre.typePose ||
        fenetre.materiau ||
        fenetre.fermetures ||
        fenetre.paroiSelectionnee ||
        fenetre.inclinaison ||
        fenetre.orientation ||
        fenetre.soustraireSurfaceParoi ||
        fenetre.verandaOuPasContactOpaque ||
        (fenetre.imageUris && fenetre.imageUris.length > 0))
  );
}

function isPlafondMeaningful(plafond) {
  return Boolean(
    plafond &&
      (plafond.donneSur ||
        plafond.typePlafond ||
        plafond.sext != null ||
        plafond.inertie ||
        plafond.uConnu ||
        plafond.uValue != null ||
        plafond.isolationAjoutee?.status === "renseignée" ||
        plafond.isolationAjoutee?.status === "renseignee" ||
        (plafond.imageUris && plafond.imageUris.length > 0))
  );
}

function isPlancherMeaningful(plancher) {
  return Boolean(
    plancher &&
      (plancher.donneSur ||
        plancher.typePlancher ||
        plancher.perimetrePlancherExt != null ||
        plancher.inertie ||
        plancher.uConnu ||
        plancher.uValue != null ||
        plancher.isolationAjoutee?.status === "renseignée" ||
        plancher.isolationAjoutee?.status === "renseignee" ||
        (plancher.imageUris && plancher.imageUris.length > 0))
  );
}

function extractWalls(entry) {
  if (entry?.buildingComponents?.murs?.length) {
    return clone(entry.buildingComponents.murs);
  }
  if (isMurMeaningful(entry?.buildingComponents?.mur)) {
    return [clone(entry.buildingComponents.mur)];
  }
  return [];
}

function extractDoors(entry) {
  if (entry?.buildingComponents?.portes?.length) {
    return clone(entry.buildingComponents.portes);
  }
  if (isDoorMeaningful(entry?.buildingComponents?.porte)) {
    return [clone(entry.buildingComponents.porte)];
  }
  return [];
}

function extractWindows(entry) {
  if (entry?.buildingComponents?.fenetresList?.length) {
    return clone(entry.buildingComponents.fenetresList);
  }
  if (isWindowMeaningful(entry?.buildingComponents?.fenetres)) {
    return [clone(entry.buildingComponents.fenetres)];
  }
  return [];
}

function extractPlafonds(entry) {
  if (entry?.buildingComponents?.plafonds?.length) {
    return clone(entry.buildingComponents.plafonds);
  }
  if (isPlafondMeaningful(entry?.buildingComponents?.plafond)) {
    return [clone(entry.buildingComponents.plafond)];
  }
  return [];
}

function extractPlanchers(entry) {
  if (entry?.buildingComponents?.planchers?.length) {
    return clone(entry.buildingComponents.planchers);
  }
  if (isPlancherMeaningful(entry?.buildingComponents?.plancher)) {
    return [clone(entry.buildingComponents.plancher)];
  }
  return [];
}

function wallDraftHasValues() {
  const mur = state.form.mur;
  return Boolean(mur.typeMur || mur.donneSur || mur.surface || mur.epaisseur || mur.imageUris.length);
}

function plafondDraftHasValues() {
  const plafond = state.form.plafond;
  return Boolean(plafond.typePlafond || plafond.donneSur || plafond.sext || plafond.imageUris.length);
}

function plancherDraftHasValues() {
  const plancher = state.form.plancher;
  return Boolean(plancher.typePlancher || plancher.donneSur || plancher.perimetrePlancherExt || plancher.imageUris.length);
}

function porteDraftHasValues() {
  const porte = state.form.porte;
  return Boolean(porte.nature || porte.implantation || porte.paroiSelectionnee || porte.imageUris.length);
}

function fenetreDraftHasValues() {
  const fenetre = state.form.fenetre;
  return Boolean(fenetre.typeMenuiserie || fenetre.paroiSelectionnee || fenetre.orientation || fenetre.imageUris.length);
}

function buildMurFromDraft(draft) {
  return {
    surface: parseNumber(draft.surface),
    donneSur: draft.donneSur,
    sext: parseNumber(draft.sext),
    sextIsolee: draft.sextIsolee,
    sch: parseNumber(draft.sch),
    schIsolee: draft.schIsolee,
    isolationParoiDefautInconnu: draft.isolationParoiDefautInconnu,
    orientationPrincipale: {
      nord: draft.nord,
      sud: draft.sud,
      ouest: draft.ouest,
      est: draft.est
    },
    typeMur: draft.typeMur,
    epaisseur: draft.epaisseur,
    ancienAvecEnduitIsolant: draft.ancienAvecEnduitIsolant,
    doublageActive: draft.doublageActive,
    doublageType: draft.doublageType,
    isolationAjoutee: {
      status: draft.isolationStatus,
      interieur: draft.isoInterieur,
      exterieur: draft.isoExterieur,
      repartie: draft.isoRepartie,
      rupturePontsThermiques: draft.isoRupture,
      rIsolantValue: parseNumber(draft.rIsolant),
      epaisseurIsolantCm: parseNumber(draft.epaisseurIsolant),
      anneeIsolation: draft.anneeIsolation
    },
    inertie: draft.inertie,
    uConnu: draft.uConnu,
    uValue: parseNumber(draft.uValue),
    imageUris: clone(draft.imageUris)
  };
}

function murToDraft(mur) {
  return {
    surface: formatInputNumber(mur.surface),
    donneSur: mur.donneSur || "",
    sext: formatInputNumber(mur.sext),
    sextIsolee: Boolean(mur.sextIsolee),
    sch: formatInputNumber(mur.sch),
    schIsolee: Boolean(mur.schIsolee),
    isolationParoiDefautInconnu: Boolean(mur.isolationParoiDefautInconnu),
    nord: Boolean(mur.orientationPrincipale?.nord),
    sud: Boolean(mur.orientationPrincipale?.sud),
    ouest: Boolean(mur.orientationPrincipale?.ouest),
    est: Boolean(mur.orientationPrincipale?.est),
    typeMur: mur.typeMur || "",
    epaisseur: mur.epaisseur || "",
    ancienAvecEnduitIsolant: Boolean(mur.ancienAvecEnduitIsolant),
    doublageActive: Boolean(mur.doublageActive),
    doublageType: mur.doublageType || "",
    isolationStatus: mur.isolationAjoutee?.status || "aucune",
    isoInterieur: Boolean(mur.isolationAjoutee?.interieur),
    isoExterieur: Boolean(mur.isolationAjoutee?.exterieur),
    isoRepartie: Boolean(mur.isolationAjoutee?.repartie),
    isoRupture: Boolean(mur.isolationAjoutee?.rupturePontsThermiques),
    rIsolant: formatInputNumber(mur.isolationAjoutee?.rIsolantValue),
    epaisseurIsolant: formatInputNumber(mur.isolationAjoutee?.epaisseurIsolantCm),
    anneeIsolation: mur.isolationAjoutee?.anneeIsolation || "Inconnue",
    inertie: mur.inertie || "",
    uConnu: Boolean(mur.uConnu),
    uValue: formatInputNumber(mur.uValue),
    imageUris: clone(mur.imageUris || [])
  };
}

function buildPorteFromDraft(draft) {
  return {
    implantation: draft.implantation,
    retourIsolant: draft.retourIsolant,
    nature: draft.nature,
    paroiSelectionnee: draft.paroiSelectionnee,
    soustraireSurfaceParoi: draft.soustraireSurfaceParoi,
    pasEnContactParoiOpaque: draft.pasEnContactParoiOpaque,
    imageUris: clone(draft.imageUris)
  };
}

function porteToDraft(porte) {
  return {
    implantation: porte.implantation || "",
    retourIsolant: Boolean(porte.retourIsolant),
    nature: porte.nature || "",
    paroiSelectionnee: porte.paroiSelectionnee || "",
    soustraireSurfaceParoi: Boolean(porte.soustraireSurfaceParoi),
    pasEnContactParoiOpaque: Boolean(porte.pasEnContactParoiOpaque),
    imageUris: clone(porte.imageUris || [])
  };
}

function buildFenetreFromDraft(draft) {
  return {
    typeMenuiserie: draft.typeMenuiserie,
    typePose: draft.typePose,
    materiau: draft.materiau,
    fermetures: draft.fermetures,
    paroiSelectionnee: draft.paroiSelectionnee,
    soustraireSurfaceParoi: draft.soustraireSurfaceParoi,
    verandaOuPasContactOpaque: draft.verandaOuPasContactOpaque,
    inclinaison: draft.inclinaison,
    orientation: draft.orientation,
    imageUris: clone(draft.imageUris)
  };
}

function fenetreToDraft(fenetre) {
  return {
    typeMenuiserie: fenetre.typeMenuiserie || "",
    typePose: fenetre.typePose || "",
    materiau: fenetre.materiau || "",
    fermetures: fenetre.fermetures || "",
    paroiSelectionnee: fenetre.paroiSelectionnee || "",
    soustraireSurfaceParoi: Boolean(fenetre.soustraireSurfaceParoi),
    verandaOuPasContactOpaque: Boolean(fenetre.verandaOuPasContactOpaque),
    inclinaison: fenetre.inclinaison || "",
    orientation: fenetre.orientation || "",
    imageUris: clone(fenetre.imageUris || [])
  };
}

function buildPlafondFromDraft(draft) {
  return {
    donneSur: draft.donneSur,
    typePlafond: draft.typePlafond,
    sext: parseNumber(draft.sext),
    isolationAjoutee: {
      status: draft.isolationStatus,
      interieur: draft.isoInterieur,
      exterieur: draft.isoExterieur,
      repartie: draft.isoRepartie,
      rupturePontsThermiques: draft.isoRupture,
      rIsolantValue: parseNumber(draft.rIsolant),
      epaisseurIsolantCm: parseNumber(draft.epaisseurIsolant),
      anneeIsolation: draft.anneeIsolation
    },
    inertie: draft.inertie,
    uConnu: draft.uConnu,
    uValue: parseNumber(draft.uValue),
    imageUris: clone(draft.imageUris)
  };
}

function plafondToDraft(plafond) {
  return {
    donneSur: plafond.donneSur || "",
    typePlafond: plafond.typePlafond || "",
    sext: formatInputNumber(plafond.sext),
    isolationStatus: plafond.isolationAjoutee?.status || "aucune",
    isoInterieur: Boolean(plafond.isolationAjoutee?.interieur),
    isoExterieur: Boolean(plafond.isolationAjoutee?.exterieur),
    isoRepartie: Boolean(plafond.isolationAjoutee?.repartie),
    isoRupture: Boolean(plafond.isolationAjoutee?.rupturePontsThermiques),
    rIsolant: formatInputNumber(plafond.isolationAjoutee?.rIsolantValue),
    epaisseurIsolant: formatInputNumber(plafond.isolationAjoutee?.epaisseurIsolantCm),
    anneeIsolation: plafond.isolationAjoutee?.anneeIsolation || "Inconnue",
    inertie: plafond.inertie || "",
    uConnu: Boolean(plafond.uConnu),
    uValue: formatInputNumber(plafond.uValue),
    imageUris: clone(plafond.imageUris || [])
  };
}

function buildPlancherFromDraft(draft) {
  return {
    donneSur: draft.donneSur,
    typePlancher: draft.typePlancher,
    perimetrePlancherExt: parseNumber(draft.perimetrePlancherExt),
    isolationAjoutee: {
      status: draft.isolationStatus,
      interieur: draft.isoInterieur,
      exterieur: draft.isoExterieur,
      repartie: draft.isoRepartie,
      rupturePontsThermiques: draft.isoRupture,
      rIsolantValue: parseNumber(draft.rIsolant),
      epaisseurIsolantCm: parseNumber(draft.epaisseurIsolant),
      anneeIsolation: draft.anneeIsolation
    },
    inertie: draft.inertie,
    uConnu: draft.uConnu,
    uValue: parseNumber(draft.uValue),
    imageUris: clone(draft.imageUris)
  };
}

function plancherToDraft(plancher) {
  return {
    donneSur: plancher.donneSur || "",
    typePlancher: plancher.typePlancher || "",
    perimetrePlancherExt: formatInputNumber(plancher.perimetrePlancherExt),
    isolationStatus: plancher.isolationAjoutee?.status || "aucune",
    isoInterieur: Boolean(plancher.isolationAjoutee?.interieur),
    isoExterieur: Boolean(plancher.isolationAjoutee?.exterieur),
    isoRepartie: Boolean(plancher.isolationAjoutee?.repartie),
    isoRupture: Boolean(plancher.isolationAjoutee?.rupturePontsThermiques),
    rIsolant: formatInputNumber(plancher.isolationAjoutee?.rIsolantValue),
    epaisseurIsolant: formatInputNumber(plancher.isolationAjoutee?.epaisseurIsolantCm),
    anneeIsolation: plancher.isolationAjoutee?.anneeIsolation || "Inconnue",
    inertie: plancher.inertie || "",
    uConnu: Boolean(plancher.uConnu),
    uValue: formatInputNumber(plancher.uValue),
    imageUris: clone(plancher.imageUris || [])
  };
}

function buildEcsFromDraft(draft) {
  const generateur = draft.generateur === "Autre (saisie manuelle)" ? (draft.autreGenerateur || "").trim() : (draft.generateur || "").trim();
  return {
    description: (draft.description || "").trim(),
    systeme: (draft.systeme || draft.type || "").trim(),
    type: (draft.systeme || draft.type || "").trim(),
    filtreGenerateur: draft.filtreGenerateur || "Tous",
    generateur,
    autreGenerateur: (draft.autreGenerateur || "").trim(),
    energie: "",
    generateurPlaceHorsVolumeChauffe: Boolean(draft.generateurPlaceHorsVolumeChauffe),
    chaudiereMurale: Boolean(draft.chaudiereMurale),
    niveauxDesservis: parseNumber(draft.niveauxDesservis),
    coupleAvecSystemeSolaire: Boolean(draft.coupleAvecSystemeSolaire),
    anneeInstallation: draft.anneeInstallation || "Inconnue",
    contenanceBallon: (draft.contenanceBallon || "").trim(),
    imageUris: clone(draft.imageUris || [])
  };
}

function formCanSave() {
  return Boolean(state.form.fullName.trim() && state.form.address.trim() && state.form.phone.trim());
}

function refreshSaveButtonState() {
  const button = document.getElementById("save-entry-btn");
  if (button) {
    button.disabled = !formCanSave() || state.isSaving;
  }
}

async function uploadEntry(entry) {
  const host = String(state.serverHost || "").trim() || SERVER_IP;
  const portInt = Number.parseInt(state.serverPort, 10);
  if (!Number.isInteger(portInt)) {
    throw new Error("Port invalide");
  }
  if (portInt < 1 || portInt > 65535) {
    throw new Error("Port hors plage (1..65535)");
  }

  let normalizedPath = state.serverPath.trim();
  if (!normalizedPath) {
    normalizedPath = "/audit";
  } else if (!normalizedPath.startsWith("/")) {
    normalizedPath = `/${normalizedPath}`;
  }

  const response = await fetch(`http://${host}:${portInt}${normalizedPath}`, {
    method: "POST",
    headers: {
      "Content-Type": "application/json"
    },
    body: JSON.stringify(entry)
  });

  if (!response.ok) {
    throw new Error(`HTTP ${response.status}`);
  }

  return response.text();
}

async function saveServerConfigRemote() {
  saveServerHost(state.serverHost);
  await apiRequest("/api/server-config", {
    method: "PUT",
    body: {
      port: state.serverPort,
      path: state.serverPath
    }
  });
}

async function upsertEntryRemote(entry) {
  await apiRequest("/api/entries", {
    method: "POST",
    body: { entry }
  });
}

async function handleSaveEntry() {
  if (state.isSaving || !formCanSave() || !state.currentUser) {
    return;
  }

  state.isSaving = true;
  state.message = null;
  render();

  const wallsToSave = state.form.murs.length
    ? clone(state.form.murs)
    : wallDraftHasValues()
    ? [buildMurFromDraft(state.form.mur)]
    : [];

  const portesToSave = state.form.portes.length
    ? clone(state.form.portes)
    : porteDraftHasValues()
    ? [buildPorteFromDraft(state.form.porte)]
    : [];

  const fenetresToSave = state.form.fenetres.length
    ? clone(state.form.fenetres)
    : fenetreDraftHasValues()
    ? [buildFenetreFromDraft(state.form.fenetre)]
    : [];
  const plafondsToSave = state.form.plafonds.length
    ? clone(state.form.plafonds)
    : plafondDraftHasValues()
    ? [buildPlafondFromDraft(state.form.plafond)]
    : [];
  const planchersToSave = state.form.planchers.length
    ? clone(state.form.planchers)
    : plancherDraftHasValues()
    ? [buildPlancherFromDraft(state.form.plancher)]
    : [];

  const draftEntry = {
    id: generateId(),
    createdAt: Date.now(),
    visitDate: state.form.visitDate.trim(),
    rendezVousDate: "",
    contractDate: state.form.contractDate.trim(),
    contractFileName: state.form.contractFileName.trim(),
    contractFileUri: state.form.contractFileUri.trim(),
    contractDataUrl: state.form.contractDataUrl,
    contractMimeType: state.form.contractMimeType,
    fullName: state.form.fullName.trim(),
    phone: state.form.phone.trim(),
    address: state.form.address.trim(),
    email: state.form.email.trim(),
    associatedClientName: state.form.associatedClientName.trim(),
    invoiceAmount: parseNumber(state.form.invoiceAmount),
    invoiceFileName: state.form.invoiceFileName.trim(),
    invoiceFileUri: state.form.invoiceFileUri.trim(),
    invoiceDataUrl: state.form.invoiceDataUrl,
    invoiceMimeType: state.form.invoiceMimeType,
    ecsType: (state.form.ecs.systeme || state.form.ecs.type || "").trim(),
    ecsYear: state.form.ecs.anneeInstallation,
    ecsVolume: state.form.ecs.contenanceBallon.trim(),
    householdFiscalResources: state.form.householdFiscalResources.trim(),
    householdPeopleCount: state.form.householdPeopleCount.trim(),
    constructionYear: state.form.constructionYear.trim(),
    propertyStatus: state.form.propertyStatus,
    habitableSurface: parseNumber(state.form.habitableSurface),
    heatedSurface: parseNumber(state.form.heatedSurface),
    levelsCount: parseNumber(state.form.levelsCount),
    imageUris: clone(state.form.imageUris),
    buildingComponents: {
      mur: wallsToSave[0] || defaultMurComponent(),
      murs: wallsToSave,
      plafond: plafondsToSave[0] || defaultPlafondComponent(),
      plafonds: plafondsToSave,
      plancher: planchersToSave[0] || defaultPlancherComponent(),
      planchers: planchersToSave,
      porte: portesToSave[0] || defaultPorteComponent(),
      portes: portesToSave,
      fenetres: fenetresToSave[0] || defaultFenetreComponent(),
      fenetresList: fenetresToSave,
      chauffage: {
        natureInstallation: state.form.chauffage.natureInstallation,
        filtreGenerateur: state.form.chauffage.filtreGenerateur,
        generateur: state.form.chauffage.generateur,
        autreGenerateur: state.form.chauffage.autreGenerateur.trim(),
        anneeInstallation: state.form.chauffage.anneeInstallation,
        anneeEstimee: state.form.chauffage.anneeEstimee,
        emetteurs: state.form.chauffage.emetteurs.trim(),
        rendements: state.form.chauffage.rendements.trim(),
        commentaires: state.form.chauffage.commentaires.trim(),
        recommandations: state.form.chauffage.recommandations.trim(),
        justificatifs: state.form.chauffage.justificatifs.trim(),
        imageUris: clone(state.form.chauffage.imageUris)
      },
      ecs: buildEcsFromDraft(state.form.ecs)
    }
  };

  const isEditing = Boolean(state.editingEntryId);
  const finalEntry = isEditing
    ? {
        ...draftEntry,
        id: state.editingEntryId,
        createdAt: state.editingEntryCreatedAt || draftEntry.createdAt
      }
    : draftEntry;

  try {
    await saveServerConfigRemote();
    await upsertEntryRemote(finalEntry);
    state.entries = [finalEntry, ...state.entries.filter((entry) => entry.id !== finalEntry.id)];
    delete state.auditReports[finalEntry.id];
    try {
      await uploadEntry(finalEntry);
      state.message = isEditing ? "Entrée mise à jour et envoyée au serveur." : "Entrée sauvegardée et envoyée au serveur.";
    } catch (uploadError) {
      const uploadMessage = uploadError instanceof Error ? uploadError.message : "Erreur inconnue";
      state.message = isEditing
        ? `Entrée mise à jour sur le compte. Envoi DPE échoué: ${uploadMessage}`
        : `Entrée sauvegardée sur le compte. Envoi DPE échoué: ${uploadMessage}`;
    }
  } catch (error) {
    const errorMessage = error instanceof Error && error.message ? error.message : "Erreur inconnue";
    state.message = isEditing ? `Échec de mise à jour: ${errorMessage}` : `Échec de sauvegarde: ${errorMessage}`;
    state.isSaving = false;
    render();
    return;
  }

  state.isSaving = false;
  resetForm();
  state.selectedEntryId = null;
  state.screen = HomeScreen.MENU;
  history.pushState({ screen: HomeScreen.MENU }, "");
  render();
}

function loadEntryIntoForm(entry) {
  resetForm();

  state.editingEntryId = entry.id;
  state.editingEntryCreatedAt = entry.createdAt;

  state.form.visitDate = entry.visitDate || "";
  state.form.rendezVousDate = entry.rendezVousDate || "";
  state.form.contractDate = entry.contractDate || "";
  state.form.contractFileName = entry.contractFileName || "";
  state.form.contractFileUri = entry.contractFileUri || "";
  state.form.contractDataUrl = entry.contractDataUrl || "";
  state.form.contractMimeType = entry.contractMimeType || "";
  state.form.fullName = entry.fullName || "";
  state.form.phone = entry.phone || "";
  state.form.address = entry.address || "";
  state.form.email = entry.email || "";
  state.form.associatedClientName = entry.associatedClientName || "";
  state.form.invoiceAmount = formatInputNumber(entry.invoiceAmount);
  state.form.invoiceFileName = entry.invoiceFileName || "";
  state.form.invoiceFileUri = entry.invoiceFileUri || "";
  state.form.invoiceDataUrl = entry.invoiceDataUrl || "";
  state.form.invoiceMimeType = entry.invoiceMimeType || "";
  state.form.householdFiscalResources = entry.householdFiscalResources || "";
  state.form.householdPeopleCount = entry.householdPeopleCount || "";
  state.form.constructionYear = entry.constructionYear || "";
  state.form.propertyStatus = entry.propertyStatus || "occupant";
  state.form.habitableSurface = formatInputNumber(entry.habitableSurface);
  state.form.heatedSurface = formatInputNumber(entry.heatedSurface);
  state.form.levelsCount = formatInputNumber(entry.levelsCount);
  state.form.imageUris = clone(entry.imageUris || []);

  const walls = extractWalls(entry);
  if (walls.length === 1) {
    state.form.mur = murToDraft(walls[0]);
  } else {
    state.form.murs = walls;
  }

  const plafonds = extractPlafonds(entry);
  if (plafonds.length === 1) {
    state.form.plafond = plafondToDraft(plafonds[0]);
  } else {
    state.form.plafonds = plafonds;
  }

  const planchers = extractPlanchers(entry);
  if (planchers.length === 1) {
    state.form.plancher = plancherToDraft(planchers[0]);
  } else {
    state.form.planchers = planchers;
  }

  const doors = extractDoors(entry);
  if (doors.length === 1) {
    state.form.porte = porteToDraft(doors[0]);
  } else {
    state.form.portes = doors;
  }

  const windows = extractWindows(entry);
  if (windows.length === 1) {
    state.form.fenetre = fenetreToDraft(windows[0]);
  } else {
    state.form.fenetres = windows;
  }

  const chauffage = entry.buildingComponents?.chauffage || defaultChauffageComponent();
  state.form.chauffage = {
    natureInstallation: chauffage.natureInstallation || "",
    filtreGenerateur: chauffage.filtreGenerateur || "Tous",
    generateur: chauffage.generateur || "",
    autreGenerateur: chauffage.autreGenerateur || "",
    anneeInstallation: chauffage.anneeInstallation || "Inconnue",
    anneeEstimee: Boolean(chauffage.anneeEstimee),
    emetteurs: chauffage.emetteurs || "",
    rendements: chauffage.rendements || "",
    commentaires: chauffage.commentaires || "",
    recommandations: chauffage.recommandations || "",
    justificatifs: chauffage.justificatifs || "",
    imageUris: clone(chauffage.imageUris || [])
  };

  const ecs = entry.buildingComponents?.ecs || defaultEcsComponent();
  const ecsSystemeLoaded = ecs.systeme || ecs.type || entry.ecsType || "";
  const hasEcsComponentValues = Boolean(
    ecs.description ||
      ecsSystemeLoaded ||
      ecs.filtreGenerateur ||
      ecs.generateur ||
      ecs.autreGenerateur ||
      ecs.generateurPlaceHorsVolumeChauffe ||
      ecs.chaudiereMurale ||
      ecs.niveauxDesservis !== null && ecs.niveauxDesservis !== undefined && String(ecs.niveauxDesservis) !== "" ||
      ecs.coupleAvecSystemeSolaire ||
      (ecs.anneeInstallation && ecs.anneeInstallation !== "Inconnue") ||
      ecs.contenanceBallon ||
      (ecs.imageUris || []).length
  );
  const ecsFiltreLoaded = ecs.filtreGenerateur || "Tous";
  const ecsOptions = ecsGeneratorOptionsForFilter(ecsFiltreLoaded);
  const useCustomGenerateur = Boolean(ecs.generateur && !ecsOptions.includes(ecs.generateur));
  state.form.ecs = hasEcsComponentValues
    ? {
        description: ecs.description || "",
        systeme: ecsSystemeLoaded,
        type: ecsSystemeLoaded,
        filtreGenerateur: ecsFiltreLoaded,
        generateur: useCustomGenerateur ? "Autre (saisie manuelle)" : (ecs.generateur || ""),
        autreGenerateur: useCustomGenerateur ? (ecs.autreGenerateur || ecs.generateur || "") : (ecs.autreGenerateur || ""),
        energie: ecs.energie || "",
        generateurPlaceHorsVolumeChauffe: Boolean(ecs.generateurPlaceHorsVolumeChauffe),
        chaudiereMurale: Boolean(ecs.chaudiereMurale),
        niveauxDesservis: formatInputNumber(ecs.niveauxDesservis),
        coupleAvecSystemeSolaire: Boolean(ecs.coupleAvecSystemeSolaire),
        anneeInstallation: ecs.anneeInstallation || "Inconnue",
        contenanceBallon: ecs.contenanceBallon || "",
        imageUris: clone(ecs.imageUris || [])
      }
    : {
        description: "",
        systeme: entry.ecsType || "",
        type: entry.ecsType || "",
        filtreGenerateur: "Tous",
        generateur: "",
        autreGenerateur: "",
        energie: "",
        generateurPlaceHorsVolumeChauffe: false,
        chaudiereMurale: false,
        niveauxDesservis: "",
        coupleAvecSystemeSolaire: false,
        anneeInstallation: entry.ecsYear || "Inconnue",
        contenanceBallon: entry.ecsVolume || "",
        imageUris: []
      };

  state.tabIndex = 0;
  state.chauffageSubTab = 0;
}

function buildParoiOptions() {
  const options = ["Sélectionner le mur ou le plafond sur lequel est positionné la porte/fenêtre"];

  state.form.murs.forEach((mur, index) => {
    options.push(
      `Mur ${index + 1} (${orientationLabel(
        mur.orientationPrincipale?.nord,
        mur.orientationPrincipale?.sud,
        mur.orientationPrincipale?.est,
        mur.orientationPrincipale?.ouest
      )}): ${mur.typeMur || "(inconnu)"} donnant sur ${mur.donneSur || "(inconnu)"}`
    );
  });

  if (state.form.murs.length === 0 && wallDraftHasValues()) {
    options.push(
      `Mur en cours: ${state.form.mur.typeMur || "(inconnu)"} donnant sur ${state.form.mur.donneSur || "(inconnu)"}`
    );
  }

  if (state.form.plafonds.length) {
    state.form.plafonds.forEach((plafond, index) => {
      options.push(`Plafond ${index + 1}: ${plafond.typePlafond || "(inconnu)"} donnant sur ${plafond.donneSur || "(inconnu)"}`);
    });
  } else if (state.form.plafond.typePlafond) {
    options.push(`Plafond: ${state.form.plafond.typePlafond} donnant sur ${state.form.plafond.donneSur || "(inconnu)"}`);
  }

  if (state.form.planchers.length) {
    state.form.planchers.forEach((plancher, index) => {
      options.push(`Plancher ${index + 1}: ${plancher.typePlancher || "(inconnu)"} donnant sur ${plancher.donneSur || "(inconnu)"}`);
    });
  } else if (state.form.plancher.typePlancher) {
    options.push(`Plancher: ${state.form.plancher.typePlancher} donnant sur ${state.form.plancher.donneSur || "(inconnu)"}`);
  }

  return options;
}

function generatorOptionsForFilter(filter) {
  let options;

  switch (filter) {
    case "Tous":
      options = generateurOptions;
      break;
    case "Electricité":
      options = generateurOptions.filter((option) => option.startsWith("Electrique -"));
      break;
    case "Gaz":
      options = generateurOptions.filter((option) => option.startsWith("Gaz Naturel -"));
      break;
    case "GPL":
      options = generateurOptions.filter((option) => option.startsWith("GPL -"));
      break;
    case "Fioul":
      options = generateurOptions.filter((option) => option.startsWith("Fioul -"));
      break;
    case "Bois":
      options = generateurOptions.filter((option) => option.startsWith("Bois -"));
      break;
    case "Autres":
      options = generateurOptions.filter(
        (option) => option.startsWith("Charbon -") || option.startsWith("Réseau de chaleur")
      );
      break;
    default:
      options = generateurOptions;
  }

  return options;
}

function ecsGeneratorOptionsForFilter(filter) {
  let options;

  switch (filter) {
    case "Tous":
      options = ecsGenerateurOptions;
      break;
    case "Electricité":
      options = ecsGenerateurOptions.filter((option) => option.startsWith("Electrique -"));
      break;
    case "Gaz":
      options = ecsGenerateurOptions.filter((option) => option.startsWith("Gaz Naturel -"));
      break;
    case "GPL":
      options = ecsGenerateurOptions.filter((option) => option.startsWith("GPL -"));
      break;
    case "Fioul":
      options = ecsGenerateurOptions.filter((option) => option.startsWith("Fioul -"));
      break;
    case "Bois":
      options = ecsGenerateurOptions.filter((option) => option.startsWith("Bois -"));
      break;
    case "Autres":
      options = ecsGenerateurOptions.filter((option) => option.startsWith("Charbon -"));
      break;
    default:
      options = ecsGenerateurOptions;
  }

  return options;
}

function el(tag, props = {}, ...children) {
  const node = document.createElement(tag);

  Object.entries(props).forEach(([key, value]) => {
    if (value === null || value === undefined) return;

    if (key === "className") {
      node.className = value;
      return;
    }
    if (key === "text") {
      node.textContent = value;
      return;
    }
    if (key === "html") {
      node.innerHTML = value;
      return;
    }
    if (key === "checked") {
      node.checked = Boolean(value);
      return;
    }
    if (key === "value") {
      node.value = value;
      return;
    }
    if (key === "disabled") {
      node.disabled = Boolean(value);
      return;
    }
    if (key.startsWith("on") && typeof value === "function") {
      node.addEventListener(key.slice(2).toLowerCase(), value);
      return;
    }
    if (key === "dataset") {
      Object.entries(value).forEach(([dataKey, dataValue]) => {
        node.dataset[dataKey] = dataValue;
      });
      return;
    }

    node.setAttribute(key, value);
  });

  children.flat().forEach((child) => {
    if (child === null || child === undefined || child === false) return;
    if (child instanceof Node) {
      node.appendChild(child);
      return;
    }
    node.appendChild(document.createTextNode(String(child)));
  });

  return node;
}

function dashboardStat(label, value) {
  return el(
    "div",
    { className: "header-stat" },
    el("span", { className: "header-stat-label", text: label }),
    el("strong", { className: "header-stat-value", text: value })
  );
}

function headerCard({
  eyebrow = "Plateforme audit",
  title = "Phi",
  subtitle = "Pilotage des dossiers, collecte terrain, audit énergétique et suivi des scénarios.",
  stats = []
} = {}) {
  return el(
    "header",
    { className: "header-card" },
    el(
      "div",
      { className: "header-topline" },
      el("span", { className: "brand-chip", text: eyebrow }),
      el("span", { className: "brand-chip soft", text: "DPE 3CL" })
    ),
    el("h1", { text: title }),
    el("p", { text: subtitle }),
    stats.length ? el("div", { className: "header-stats" }, stats.map(([label, value]) => dashboardStat(label, value))) : null
  );
}

function sectionCard(title, ...content) {
  return el(
    "section",
    { className: "card" },
    el("div", { className: "card-inner" }, el("h2", { className: "section-title", text: title }), ...content)
  );
}

function textField({
  label,
  value,
  onInput,
  type = "text",
  inputMode = "text",
  disabled = false,
  multiline = false,
  onEnter = null
}) {
  const inputId = `fld-${Math.random().toString(16).slice(2)}`;
  const input = multiline
    ? el("textarea", {
        id: inputId,
        disabled,
        onInput: (event) => {
          onInput(event.target.value);
        }
      })
    : el("input", {
        id: inputId,
        type,
        inputmode: inputMode,
        value,
        disabled,
        onInput: (event) => {
          onInput(event.target.value);
          refreshSaveButtonState();
        },
        onKeyDown: (event) => {
          if (event.key === "Enter" && !event.shiftKey && typeof onEnter === "function") {
            event.preventDefault();
            onEnter();
          }
        }
      });

  if (multiline) {
    input.value = value;
  }

  return el("div", { className: "field" }, el("label", { for: inputId, text: label }), input);
}

function selectField({ label, options, selected, onChange, disabled = false }) {
  const selectId = `sel-${Math.random().toString(16).slice(2)}`;
  const select = el(
    "select",
    {
      id: selectId,
      disabled,
      onChange: (event) => {
        onChange(event.target.value);
        render();
      }
    },
    el("option", { value: "", text: "Sélectionner" }),
    options.map((option) =>
      el(
        "option",
        {
          value: option,
          selected: option === selected ? "selected" : undefined,
          text: option
        }
      )
    )
  );

  select.value = selected || "";

  return el("div", { className: "field" }, el("label", { for: selectId, text: label }), select);
}

function checkboxField({ label, checked, onChange, disabled = false, rerender = true }) {
  const inputId = `chk-${Math.random().toString(16).slice(2)}`;
  const input = el("input", {
    id: inputId,
    type: "checkbox",
    checked,
    disabled,
    onChange: (event) => {
      onChange(event.target.checked);
      if (rerender) render();
    }
  });

  return el(
    "label",
    { className: "inline-check", for: inputId },
    input,
    el("span", { text: label, className: disabled ? "subtle" : undefined })
  );
}

function radioGroupField({ label, options, selected, onSelect, disabled = false }) {
  const items = options.map((option) => {
    const id = `rad-${Math.random().toString(16).slice(2)}`;
    const input = el("input", {
      id,
      type: "radio",
      checked: option === selected,
      disabled,
      onChange: () => {
        onSelect(option);
        render();
      }
    });
    input.name = `group-${label}`;
    return el("label", { className: "radio-item", for: id }, input, el("span", { text: option }));
  });

  return el("div", { className: "field" }, el("p", { className: "field-legend", text: label }), el("div", { className: "radio-list" }, items));
}

function chipsField({ label, options, selected, onSelect }) {
  return el(
    "div",
    { className: "field" },
    el("p", { className: "field-legend", text: label }),
    el(
      "div",
      { className: "chips" },
      options.map((option) =>
        el(
          "button",
          {
            type: "button",
            className: `chip ${option === selected ? "active" : ""}`,
            onClick: () => {
              onSelect(option);
              render();
            }
          },
          option
        )
      )
    )
  );
}

function tabStrip({ activeIndex, labels, onChange }) {
  return el(
    "div",
    { className: "tab-strip" },
    labels.map((label, index) =>
      el(
        "button",
        {
          type: "button",
          className: index === activeIndex ? "active" : "",
          onClick: () => {
            onChange(index);
            render();
          }
        },
        label
      )
    )
  );
}

async function readImageFile(file) {
  const sourceDataUrl = await new Promise((resolve, reject) => {
    const reader = new FileReader();
    reader.onerror = () => reject(new Error("Lecture image impossible"));
    reader.onload = () => resolve(reader.result);
    reader.readAsDataURL(file);
  });

  if (typeof sourceDataUrl !== "string" || !sourceDataUrl.startsWith("data:image")) {
    return sourceDataUrl;
  }

  return new Promise((resolve) => {
    const image = new Image();
    image.onload = () => {
      const maxSide = 1400;
      const ratio = Math.min(1, maxSide / Math.max(image.width, image.height));
      const width = Math.max(1, Math.round(image.width * ratio));
      const height = Math.max(1, Math.round(image.height * ratio));

      const canvas = document.createElement("canvas");
      canvas.width = width;
      canvas.height = height;
      const context = canvas.getContext("2d");

      if (!context) {
        resolve(sourceDataUrl);
        return;
      }

      context.drawImage(image, 0, 0, width, height);
      resolve(canvas.toDataURL("image/jpeg", 0.85));
    };

    image.onerror = () => resolve(sourceDataUrl);
    image.src = sourceDataUrl;
  });
}

async function readFileAsDataUrl(file) {
  return new Promise((resolve, reject) => {
    const reader = new FileReader();
    reader.onerror = () => reject(new Error("Lecture fichier impossible"));
    reader.onload = () => resolve(reader.result);
    reader.readAsDataURL(file);
  });
}

async function openDocumentLink(rawLink, preferredName = "document") {
  const link = String(rawLink || "").trim();
  if (!link) return;

  if (link.startsWith("data:")) {
    try {
      const response = await fetch(link);
      const blob = await response.blob();
      const blobUrl = URL.createObjectURL(blob);
      const opened = window.open(blobUrl, "_blank", "noopener,noreferrer");
      if (!opened) {
        const anchor = document.createElement("a");
        anchor.href = blobUrl;
        anchor.target = "_blank";
        anchor.rel = "noopener noreferrer";
        anchor.download = preferredName;
        anchor.style.display = "none";
        document.body.appendChild(anchor);
        anchor.click();
        anchor.remove();
      }
      window.setTimeout(() => URL.revokeObjectURL(blobUrl), 15000);
      return;
    } catch (error) {
      // Fall back to generic open path below.
    }
  }

  const opened = window.open(link, "_blank", "noopener,noreferrer");
  if (!opened) {
    const anchor = document.createElement("a");
    anchor.href = link;
    anchor.target = "_blank";
    anchor.rel = "noopener noreferrer";
    anchor.style.display = "none";
    document.body.appendChild(anchor);
    anchor.click();
    anchor.remove();
  }
}

function pickImageFiles() {
  return new Promise((resolve) => {
    const input = el("input", { type: "file", accept: "image/*", multiple: "multiple" });
    input.style.display = "none";
    input.addEventListener("change", () => {
      resolve(Array.from(input.files || []));
      input.remove();
    });
    document.body.appendChild(input);
    input.click();
  });
}

function pickSingleFile({ accept = "*/*" } = {}) {
  return new Promise((resolve) => {
    const input = el("input", { type: "file", accept });
    input.style.display = "none";
    input.addEventListener("change", () => {
      const file = (input.files && input.files[0]) || null;
      resolve(file);
      input.remove();
    });
    document.body.appendChild(input);
    input.click();
  });
}

function photoPickerField({ title, imageUris, onSet }) {
  const gallery = el(
    "div",
    { className: "gallery" },
    imageUris.map((uri, index) =>
      el(
        "div",
        { className: "image-card" },
        el("img", {
          src: uri,
          alt: `${title} ${index + 1}`
        }),
        el(
          "button",
          {
            type: "button",
            onClick: () => {
              onSet(imageUris.filter((_, i) => i !== index));
              render();
            }
          },
          "Retirer"
        )
      )
    )
  );

  return el(
    "div",
    { className: "field" },
    el("p", { className: "field-legend", text: title }),
    el(
      "button",
      {
        type: "button",
        onClick: async () => {
          const files = await pickImageFiles();
          if (!files.length) return;
          const uris = await Promise.all(files.map((file) => readImageFile(file)));
          onSet([...imageUris, ...uris]);
          render();
        }
      },
      "Ajouter des photos"
    ),
    el("p", { className: "subtle", text: `Photos sélectionnées: ${imageUris.length}` }),
    gallery
  );
}

function makeDetailRows(rows) {
  return el(
    "div",
    { className: "detail-grid" },
    rows.map(([label, value]) =>
      el(
        "div",
        { className: "detail-row" },
        el("strong", { text: label }),
        el("span", { text: value })
      )
    )
  );
}

function attachLongPress(card, onClick, onLongClick) {
  let timer = null;
  let longPressed = false;

  const clearPress = () => {
    if (timer) {
      window.clearTimeout(timer);
      timer = null;
    }
  };

  card.addEventListener("pointerdown", (event) => {
    if (event.pointerType === "mouse" && event.button !== 0) {
      return;
    }
    longPressed = false;
    clearPress();
    timer = window.setTimeout(() => {
      longPressed = true;
      onLongClick();
    }, 520);
  });

  ["pointerup", "pointercancel", "pointerleave"].forEach((eventName) => {
    card.addEventListener(eventName, clearPress);
  });

  card.addEventListener("click", (event) => {
    if (event.target.closest("button")) {
      return;
    }
    if (longPressed) {
      event.preventDefault();
      event.stopPropagation();
      longPressed = false;
      return;
    }
    onClick();
  });
}

function entryCard(entry, options = {}) {
  const walls = extractWalls(entry);
  const plafonds = extractPlafonds(entry);
  const planchers = extractPlanchers(entry);
  const wallCount = walls.length;
  const firstWall = wallCount ? walls[0].typeMur : "";
  const firstPlafond = plafonds.length ? plafonds[0].typePlafond : "";
  const firstPlancher = planchers.length ? planchers[0].typePlancher : "";
  const imageCount = (entry.imageUris || []).length;

  const card = el(
    "article",
    { className: "card entry-card" },
    el(
      "div",
      { className: "card-inner" },
      el(
        "div",
        { className: "entry-head" },
        el("strong", { text: entry.fullName || "Sans nom" }),
        el("span", { className: "entry-meta", text: `Enregistré: ${formatDate(entry.createdAt)}` })
      ),
      el(
        "div",
        { className: "entry-pills" },
        el("span", { className: "entry-pill", text: `Visite ${entry.visitDate || "-"}` }),
        el("span", { className: "entry-pill", text: `Murs ${wallCount}` }),
        el("span", { className: "entry-pill", text: `Photos ${imageCount}` })
      ),
      el("span", { text: `Mur principal: ${firstWall || "-"}` }),
      el("span", { text: `Plafond: ${firstPlafond || "-"}` }),
      el("span", { text: `Plancher: ${firstPlancher || "-"}` }),
      options.interactive
        ? el(
            "div",
            { className: "btn-row" },
            el(
              "button",
              {
                type: "button",
                className: "secondary",
                onClick: (event) => {
                  event.stopPropagation();
                  options.onOpen();
                }
              },
              "Voir"
            ),
            el(
              "button",
              {
                type: "button",
                className: "ghost",
                onClick: (event) => {
                  event.stopPropagation();
                  options.onEdit();
                }
              },
              "Modifier"
            )
          )
        : null
    )
  );

  if (options.interactive) {
    attachLongPress(card, options.onOpen, options.onEdit);
  }

  return card;
}

function renderAuthScreen() {
  const stack = el("main", { className: "app-shell stack" });
  stack.appendChild(
    headerCard({
      eyebrow: "Accès sécurisé",
      title: "Bienvenue sur Phi",
      subtitle: "Connexion au compte client pour retrouver vos maisons, audits, PDF et XML."
    })
  );

  const authTitle = state.authMode === "signup" ? "Créer un compte" : "Se connecter";
  const authButtonLabel = state.authMode === "signup" ? "Créer le compte" : "Se connecter";

  const content = [
    el(
      "div",
      { className: "btn-row" },
      el(
        "button",
        {
          type: "button",
          className: state.authMode === "signup" ? "" : "secondary",
          onClick: () => {
            state.authMode = "signup";
            state.authMessage = null;
            render();
          }
        },
        "S'inscrire"
      ),
      el(
        "button",
        {
          type: "button",
          className: state.authMode === "login" ? "" : "secondary",
          onClick: () => {
            state.authMode = "login";
            state.authMessage = null;
            render();
          }
        },
        "Connexion"
      )
    ),
    state.authMode === "signup"
      ? textField({
          label: "Nom",
          value: state.authName,
          onInput: (value) => {
            state.authName = value;
          }
        })
      : null,
    textField({
      label: "Email",
      value: state.authEmail,
      type: "email",
      onInput: (value) => {
        state.authEmail = value;
      },
      onEnter: handleAuthSubmit
    }),
    textField({
      label: "Mot de passe",
      value: state.authPassword,
      type: "password",
      onInput: (value) => {
        state.authPassword = value;
      },
      onEnter: handleAuthSubmit
    }),
    state.authMessage ? el("p", { text: state.authMessage, className: "subtle" }) : null,
    el(
      "button",
      {
        type: "button",
        disabled: state.authLoading,
        onClick: handleAuthSubmit
      },
      state.authLoading ? el("span", { html: '<span class="loading-dot"></span>Validation...' }) : authButtonLabel
    ),
    el(
      "button",
      {
        type: "button",
        className: "secondary",
        onClick: () => {
          state.authMode = state.authMode === "signup" ? "login" : "signup";
          state.authMessage = null;
          render();
        }
      },
      state.authMode === "signup" ? "J'ai déjà un compte" : "Créer un nouveau compte"
    )
  ];

  stack.appendChild(sectionCard(authTitle, ...content));
  return stack;
}

function renderTrialExpiredScreen() {
  const trial = state.trial || {};
  const trialDays = Number(trial.trial_days) > 0 ? Number(trial.trial_days) : 15;
  const startedAtText = formatUnixSeconds(trial.started_at);
  const expiresAtText = formatUnixSeconds(trial.expires_at);

  const stack = el("main", { className: "app-shell stack" });
  stack.appendChild(
    headerCard({
      eyebrow: "Abonnement requis",
      title: "Essai terminé",
      subtitle: `Votre période d'essai de ${trialDays} jours est expirée. Passez à une offre payante pour continuer à utiliser Phi.`
    })
  );

  stack.appendChild(
    sectionCard(
      "Accès restreint",
      el(
        "div",
        { className: "trial-lock" },
        el("strong", { text: "Votre compte est en mode lecture bloquée." }),
        el("p", { text: "Les actions de création, édition, synchronisation et génération de rapports sont désactivées tant que l'abonnement n'est pas activé." })
      ),
      el(
        "div",
        { className: "trial-meta" },
        el("span", { text: `Début de l'essai : ${startedAtText}` }),
        el("span", { text: `Expiration : ${expiresAtText}` })
      ),
      el(
        "div",
        { className: "btn-row" },
        el(
          "button",
          {
            type: "button",
            className: "warn",
            onClick: async () => {
              await startBillingCheckout("normal", 1);
            }
          },
          "Passer à une offre payante"
        ),
        el(
          "button",
          {
            type: "button",
            className: "secondary",
            onClick: async () => {
              await bootstrapSession();
            }
          },
          "Vérifier mon accès"
        ),
        el(
          "button",
          {
            type: "button",
            className: "ghost",
            onClick: () => {
              handleLogout();
            }
          },
          "Se déconnecter"
        )
      ),
      el("p", { className: "subtle", text: "Besoin d'aide ? contact@phi-app.fr" })
    )
  );

  return stack;
}

function renderMenuScreen() {
  const readyAudits = state.entries.filter((entry) => (state.auditReports[entry.id]?.status || "").toLowerCase() === "ready").length;
  const photoEntries = state.entries.filter((entry) => (entry.imageUris || []).length > 0).length;
  const latestEntry = state.entries[0] || null;
  const trialStatus = trialStatusLabel(state.trial);
  const trialStartedAt = formatUnixSeconds(state.trial?.started_at);
  const trialExpiresAt = trialExpirationLabel(state.trial);

  const stack = el("main", { className: "app-shell stack" });
  stack.appendChild(
    headerCard({
      eyebrow: "Menu principal",
      title: "Tableau de bord des Dossiers",
      subtitle: "Accès rapide aux dossiers, lancement d'un nouveau relevé et suivi des rapports techniques.",
      stats: [
        ["Entrées", String(state.entries.length)],
        ["Audits prêts", String(readyAudits)],
        ["Dossiers avec photos", String(photoEntries)],
        ["Temps restant", trialStatus]
      ]
    })
  );

  stack.appendChild(
    sectionCard(
      "Sous-menu de navigation",
      el(
        "div",
        { className: "submenu-grid" },
        el(
          "button",
          {
            type: "button",
            className: "menu-tile",
            onClick: () => {
              resetForm();
              navigateTo(HomeScreen.FORM);
            }
          },
          el("span", { className: "menu-tile-kicker", text: "Nouveau dossier" }),
          el("strong", { text: "Créer une maison" }),
          el("span", { text: "Ouvre le formulaire complet en mode création." })
        ),
        el(
          "button",
          {
            type: "button",
            className: "menu-tile",
            disabled: latestEntry ? undefined : "disabled",
            onClick: () => {
              if (!latestEntry) return;
              state.selectedEntryId = latestEntry.id;
              navigateTo(HomeScreen.DETAIL);
            }
          },
          el("span", { className: "menu-tile-kicker", text: "Dernier dossier" }),
          el("strong", { text: latestEntry ? detailText(latestEntry.fullName) : "Aucun dossier" }),
          el("span", { text: latestEntry ? `Visite ${latestEntry.visitDate || "-"}` : "Aucune entrée enregistrée." })
        ),
        el(
          "button",
          {
            type: "button",
            className: "menu-tile",
            onClick: async () => {
              try {
                await loadAccountData();
                state.message = "Liste des entrées synchronisée.";
              } catch (error) {
                state.message = error instanceof Error ? error.message : "Impossible d'actualiser la liste.";
              }
              render();
            }
          },
          el("span", { className: "menu-tile-kicker", text: "Synchronisation" }),
          el("strong", { text: "Actualiser les données" }),
          el("span", { text: "Recharge les dossiers et la configuration serveur." })
        ),
        el(
          "button",
          {
            type: "button",
            className: "menu-tile danger",
            onClick: handleLogout
          },
          el("span", { className: "menu-tile-kicker", text: "Compte" }),
          el("strong", { text: "Se déconnecter" }),
          el("span", { text: "Ferme la session active en sécurité." })
        )
      )
    )
  );

  stack.appendChild(
    sectionCard(
      "Compte utilisateur",
      makeDetailRows([
        ["Nom", detailText(state.currentUser?.name)],
        ["Email", detailText(state.currentUser?.email)],
        ["Temps restant", trialStatus],
        ["Début de l'essai", trialStartedAt],
        ["Expiration", trialExpiresAt]
      ])
    )
  );

  if (state.message) {
    stack.appendChild(
      sectionCard(
        "Information",
        el("p", { text: state.message }),
        el(
          "button",
          {
            type: "button",
            className: "secondary",
            onClick: () => {
              state.message = null;
              render();
            }
          },
          "Fermer"
        )
      )
    );
  }

  stack.appendChild(
    sectionCard(
      `Entrées enregistrées (${state.entries.length})`,
      el("p", { className: "subtle", text: "Appui court: détails. Appui long: modifier." }),
      el(
        "div",
        { className: "entry-pills" },
        el("span", { className: "entry-pill", text: `${readyAudits} audit(s) prêt(s)` }),
        el("span", { className: "entry-pill", text: `${Math.max(state.entries.length - readyAudits, 0)} audit(s) en attente` }),
        el("span", { className: "entry-pill", text: `${photoEntries} dossier(s) avec photos` })
      )
    )
  );

  if (!state.entries.length) {
    stack.appendChild(sectionCard("Aucune entrée", el("p", { text: "Aucune maison enregistrée pour le moment." })));
  } else {
    state.entries.forEach((entry) => {
      stack.appendChild(
        entryCard(entry, {
          interactive: true,
          onOpen: () => {
            state.selectedEntryId = entry.id;
            navigateTo(HomeScreen.DETAIL);
          },
          onEdit: () => {
            loadEntryIntoForm(entry);
            navigateTo(HomeScreen.FORM);
          }
        })
      );
    });
  }

  return stack;
}

function renderBatimentTab() {
  return sectionCard(
    "Informations bâtiment",
    textField({
      label: "Date de la visite",
      value: state.form.visitDate,
      type: "date",
      onInput: (value) => {
        state.form.visitDate = value;
      }
    }),
    textField({
      label: "Date du contrat",
      value: state.form.contractDate,
      type: "date",
      onInput: (value) => {
        state.form.contractDate = value;
      }
    }),
    textField({
      label: "Nom et Prénom",
      value: state.form.fullName,
      onInput: (value) => {
        state.form.fullName = value;
      }
    }),
    textField({
      label: "Téléphone",
      value: state.form.phone,
      inputMode: "tel",
      type: "tel",
      onInput: (value) => {
        state.form.phone = value;
      }
    }),
    textField({
      label: "Adresse",
      value: state.form.address,
      onInput: (value) => {
        state.form.address = value;
      }
    }),
    textField({
      label: "E-mail",
      value: state.form.email,
      type: "email",
      onInput: (value) => {
        state.form.email = value;
      }
    }),
    textField({
      label: "Apporteur d'affaire",
      value: state.form.associatedClientName,
      onInput: (value) => {
        state.form.associatedClientName = value;
      }
    }),
    textField({
      label: "Montant de la facture",
      value: state.form.invoiceAmount,
      inputMode: "decimal",
      onInput: (value) => {
        state.form.invoiceAmount = value;
      }
    }),
    textField({
      label: "Ressources fiscales du foyer",
      value: state.form.householdFiscalResources,
      onInput: (value) => {
        state.form.householdFiscalResources = value;
      }
    }),
    textField({
      label: "Nombre de personne dans le foyer",
      value: state.form.householdPeopleCount,
      inputMode: "numeric",
      onInput: (value) => {
        state.form.householdPeopleCount = value;
      }
    }),
    textField({
      label: "Année de construction",
      value: state.form.constructionYear,
      inputMode: "numeric",
      onInput: (value) => {
        state.form.constructionYear = value;
      }
    }),
    chipsField({
      label: "Propriété",
      options: ["occupant", "bailleur"],
      selected: state.form.propertyStatus,
      onSelect: (value) => {
        state.form.propertyStatus = value;
      }
    }),
    textField({
      label: "Surface habitable",
      value: state.form.habitableSurface,
      inputMode: "decimal",
      onInput: (value) => {
        state.form.habitableSurface = value;
      }
    }),
    textField({
      label: "Surface chauffée",
      value: state.form.heatedSurface,
      inputMode: "decimal",
      onInput: (value) => {
        state.form.heatedSurface = value;
      }
    }),
    textField({
      label: "Nombre des niveaux",
      value: state.form.levelsCount,
      inputMode: "decimal",
      onInput: (value) => {
        state.form.levelsCount = value;
      }
    }),
    el("p", { className: "field-legend", text: "Sous-menu administratif - Facture" }),
    el(
      "div",
      { className: "btn-row" },
      el(
        "button",
        {
          type: "button",
          className: "secondary",
          onClick: async () => {
            const file = await pickSingleFile({ accept: ".pdf,image/*,application/pdf" });
            if (!file) return;
            const dataUrl = await readFileAsDataUrl(file);
            state.form.invoiceFileName = file.name || "facture";
            state.form.invoiceMimeType = file.type || "";
            state.form.invoiceDataUrl = typeof dataUrl === "string" ? dataUrl : "";
            state.form.invoiceFileUri = "";
            render();
          }
        },
        "Ajouter la facture"
      ),
      state.form.invoiceDataUrl || state.form.invoiceFileUri
        ? el(
            "button",
            {
              type: "button",
              className: "ghost",
              onClick: async () => {
                await openDocumentLink(
                  state.form.invoiceDataUrl || state.form.invoiceFileUri,
                  state.form.invoiceFileName || "facture"
                );
              }
            },
            "Ouvrir la facture"
          )
        : null,
      state.form.invoiceDataUrl || state.form.invoiceFileUri
        ? el(
            "button",
            {
              type: "button",
              className: "warn",
              onClick: () => {
                state.form.invoiceFileName = "";
                state.form.invoiceMimeType = "";
                state.form.invoiceDataUrl = "";
                state.form.invoiceFileUri = "";
                render();
              }
            },
            "Retirer la facture"
          )
        : null
    ),
    state.form.invoiceFileName
      ? el("p", { className: "subtle", text: `Facture sélectionnée: ${state.form.invoiceFileName}` })
      : el("p", { className: "subtle", text: "Aucune facture sélectionnée." }),
    el("p", { className: "field-legend", text: "Sous-menu administratif - Contrat" }),
    el(
      "div",
      { className: "btn-row" },
      el(
        "button",
        {
          type: "button",
          className: "secondary",
          onClick: async () => {
            const file = await pickSingleFile({ accept: ".pdf,image/*,application/pdf" });
            if (!file) return;
            const dataUrl = await readFileAsDataUrl(file);
            state.form.contractFileName = file.name || "contrat";
            state.form.contractMimeType = file.type || "";
            state.form.contractDataUrl = typeof dataUrl === "string" ? dataUrl : "";
            state.form.contractFileUri = "";
            render();
          }
        },
        "Ajouter le contrat"
      ),
      state.form.contractDataUrl || state.form.contractFileUri
        ? el(
            "button",
            {
              type: "button",
              className: "ghost",
              onClick: async () => {
                await openDocumentLink(
                  state.form.contractDataUrl || state.form.contractFileUri,
                  state.form.contractFileName || "contrat"
                );
              }
            },
            "Ouvrir le contrat"
          )
        : null,
      state.form.contractDataUrl || state.form.contractFileUri
        ? el(
            "button",
            {
              type: "button",
              className: "warn",
              onClick: () => {
                state.form.contractFileName = "";
                state.form.contractMimeType = "";
                state.form.contractDataUrl = "";
                state.form.contractFileUri = "";
                render();
              }
            },
            "Retirer le contrat"
          )
        : null
    ),
    state.form.contractFileName
      ? el("p", { className: "subtle", text: `Contrat sélectionné: ${state.form.contractFileName}` })
      : el("p", { className: "subtle", text: "Aucun contrat sélectionné." }),
    photoPickerField({
      title: "Photos de la maison",
      imageUris: state.form.imageUris,
      onSet: (uris) => {
        state.form.imageUris = uris;
      }
    })
  );
}

function renderMurTab() {
  const mur = state.form.mur;
  const isoEnabled = mur.isolationStatus !== "aucune";

  return sectionCard(
    "Mur",
    textField({
      label: "Surface",
      value: mur.surface,
      inputMode: "decimal",
      onInput: (value) => {
        mur.surface = value;
      }
    }),
    selectField({
      label: "Le mur donne sur",
      options: wallFacingOptions,
      selected: mur.donneSur,
      onChange: (value) => {
        mur.donneSur = value;
      }
    }),
    textField({
      label: "Sext",
      value: mur.sext,
      inputMode: "decimal",
      onInput: (value) => {
        mur.sext = value;
      }
    }),
    checkboxField({
      label: "Sext isolée",
      checked: mur.sextIsolee,
      onChange: (checked) => {
        mur.sextIsolee = checked;
      }
    }),
    textField({
      label: "Sch",
      value: mur.sch,
      inputMode: "decimal",
      onInput: (value) => {
        mur.sch = value;
      }
    }),
    checkboxField({
      label: "Sch isolée",
      checked: mur.schIsolee,
      onChange: (checked) => {
        mur.schIsolee = checked;
      }
    }),
    checkboxField({
      label: "Etat d'isolation des parois prises par défaut car inconnu",
      checked: mur.isolationParoiDefautInconnu,
      onChange: (checked) => {
        mur.isolationParoiDefautInconnu = checked;
      }
    }),
    el("p", { className: "field-legend", text: "Orientation principale" }),
    checkboxField({
      label: "Nord",
      checked: mur.nord,
      onChange: (checked) => {
        mur.nord = checked;
      }
    }),
    checkboxField({
      label: "Sud",
      checked: mur.sud,
      onChange: (checked) => {
        mur.sud = checked;
      }
    }),
    checkboxField({
      label: "Ouest",
      checked: mur.ouest,
      onChange: (checked) => {
        mur.ouest = checked;
      }
    }),
    checkboxField({
      label: "Est",
      checked: mur.est,
      onChange: (checked) => {
        mur.est = checked;
      }
    }),
    selectField({
      label: "Type de mur",
      options: wallTypeOptions,
      selected: mur.typeMur,
      onChange: (value) => {
        mur.typeMur = value;
      }
    }),
    selectField({
      label: "Épaisseur",
      options: wallThicknessOptions,
      selected: mur.epaisseur,
      onChange: (value) => {
        mur.epaisseur = value;
      }
    }),
    checkboxField({
      label: "Ancien avec enduit isolant",
      checked: mur.ancienAvecEnduitIsolant,
      onChange: (checked) => {
        mur.ancienAvecEnduitIsolant = checked;
      }
    }),
    checkboxField({
      label: "Doublage",
      checked: mur.doublageActive,
      onChange: (checked) => {
        mur.doublageActive = checked;
        if (!checked) mur.doublageType = "";
      }
    }),
    mur.doublageActive
      ? radioGroupField({
          label: "Type de doublage",
          options: doublageOptions,
          selected: mur.doublageType,
          onSelect: (value) => {
            mur.doublageType = value;
          }
        })
      : null,
    radioGroupField({
      label: "Isolation ajoutée",
      options: isolationStatusOptions,
      selected: mur.isolationStatus,
      onSelect: (value) => {
        mur.isolationStatus = value;
        if (value === "aucune") {
          mur.isoInterieur = false;
          mur.isoExterieur = false;
          mur.isoRepartie = false;
          mur.isoRupture = false;
          mur.rIsolant = "";
          mur.epaisseurIsolant = "";
          mur.anneeIsolation = "Inconnue";
        }
      }
    }),
    checkboxField({
      label: "intérieur",
      checked: mur.isoInterieur,
      disabled: !isoEnabled,
      onChange: (checked) => {
        mur.isoInterieur = checked;
      }
    }),
    checkboxField({
      label: "extérieur",
      checked: mur.isoExterieur,
      disabled: !isoEnabled,
      onChange: (checked) => {
        mur.isoExterieur = checked;
      }
    }),
    checkboxField({
      label: "répartie",
      checked: mur.isoRepartie,
      disabled: !isoEnabled,
      onChange: (checked) => {
        mur.isoRepartie = checked;
      }
    }),
    checkboxField({
      label: "avec rupture ponts thermiques",
      checked: mur.isoRupture,
      disabled: !isoEnabled,
      onChange: (checked) => {
        mur.isoRupture = checked;
      }
    }),
    textField({
      label: "R isolant connus",
      value: mur.rIsolant,
      inputMode: "decimal",
      disabled: !isoEnabled,
      onInput: (value) => {
        mur.rIsolant = value;
      }
    }),
    textField({
      label: "épaisseur isolant (cm)",
      value: mur.epaisseurIsolant,
      inputMode: "decimal",
      disabled: !isoEnabled,
      onInput: (value) => {
        mur.epaisseurIsolant = value;
      }
    }),
    selectField({
      label: "année d'isolation",
      options: insulationYearOptions,
      selected: mur.anneeIsolation,
      disabled: !isoEnabled,
      onChange: (value) => {
        mur.anneeIsolation = value;
      }
    }),
    selectField({
      label: "Inertie",
      options: inertiaOptions,
      selected: mur.inertie,
      onChange: (value) => {
        mur.inertie = value;
      }
    }),
    checkboxField({
      label: "U connus",
      checked: mur.uConnu,
      onChange: (checked) => {
        mur.uConnu = checked;
        if (!checked) {
          mur.uValue = "";
        }
      }
    }),
    textField({
      label: "U",
      value: mur.uValue,
      inputMode: "decimal",
      disabled: !mur.uConnu,
      onInput: (value) => {
        mur.uValue = value;
      }
    }),
    el("p", { className: "subtle", text: mur.uConnu ? `U = ${mur.uValue || "(non saisi)"}` : "U = (auto/defaut)" }),
    photoPickerField({
      title: "Photos du mur",
      imageUris: mur.imageUris,
      onSet: (uris) => {
        mur.imageUris = uris;
      }
    }),
    el(
      "button",
      {
        type: "button",
        disabled: !wallDraftHasValues(),
        onClick: () => {
          state.form.murs.push(buildMurFromDraft(state.form.mur));
          state.form.mur = createEmptyForm().mur;
          render();
        }
      },
      "Ajouter ce mur"
    ),
    el("p", { className: "count-label", text: `Murs ajoutés: ${state.form.murs.length}` }),
    el(
      "div",
      { className: "mini-list" },
      state.form.murs.map((item, index) =>
        el(
          "div",
          { className: "mini-row" },
          el("p", {
            text: `Mur ${index + 1}: ${item.typeMur || "(inconnu)"} (${(item.imageUris || []).length} photo(s))`
          }),
          el(
            "button",
            {
              type: "button",
              className: "warn",
              onClick: () => {
                state.form.murs.splice(index, 1);
                render();
              }
            },
            "Retirer"
          )
        )
      )
    )
  );
}

function renderPlafondTab() {
  const plafond = state.form.plafond;
  const isoEnabled = plafond.isolationStatus !== "aucune";

  return sectionCard(
    "Plafond",
    selectField({
      label: "Le plafond donne sur",
      options: plafondDonneSurOptions,
      selected: plafond.donneSur,
      onChange: (value) => {
        plafond.donneSur = value;
      }
    }),
    selectField({
      label: "Type de plafond",
      options: plafondTypeOptions,
      selected: plafond.typePlafond,
      onChange: (value) => {
        plafond.typePlafond = value;
      }
    }),
    textField({
      label: "Sext",
      value: plafond.sext,
      inputMode: "decimal",
      onInput: (value) => {
        plafond.sext = value;
      }
    }),
    radioGroupField({
      label: "Isolation ajoutée",
      options: isolationStatusOptions,
      selected: plafond.isolationStatus,
      onSelect: (value) => {
        plafond.isolationStatus = value;
        if (value === "aucune") {
          plafond.isoInterieur = false;
          plafond.isoExterieur = false;
          plafond.isoRepartie = false;
          plafond.isoRupture = false;
          plafond.rIsolant = "";
          plafond.epaisseurIsolant = "";
          plafond.anneeIsolation = "Inconnue";
        }
      }
    }),
    checkboxField({
      label: "intérieur",
      checked: plafond.isoInterieur,
      disabled: !isoEnabled,
      onChange: (checked) => {
        plafond.isoInterieur = checked;
      }
    }),
    checkboxField({
      label: "extérieur",
      checked: plafond.isoExterieur,
      disabled: !isoEnabled,
      onChange: (checked) => {
        plafond.isoExterieur = checked;
      }
    }),
    checkboxField({
      label: "répartie",
      checked: plafond.isoRepartie,
      disabled: !isoEnabled,
      onChange: (checked) => {
        plafond.isoRepartie = checked;
      }
    }),
    checkboxField({
      label: "avec rupture ponts thermiques",
      checked: plafond.isoRupture,
      disabled: !isoEnabled,
      onChange: (checked) => {
        plafond.isoRupture = checked;
      }
    }),
    textField({
      label: "R isolant connus",
      value: plafond.rIsolant,
      inputMode: "decimal",
      disabled: !isoEnabled,
      onInput: (value) => {
        plafond.rIsolant = value;
      }
    }),
    textField({
      label: "épaisseur isolant (cm)",
      value: plafond.epaisseurIsolant,
      inputMode: "decimal",
      disabled: !isoEnabled,
      onInput: (value) => {
        plafond.epaisseurIsolant = value;
      }
    }),
    selectField({
      label: "année d'isolation",
      options: insulationYearOptions,
      selected: plafond.anneeIsolation,
      disabled: !isoEnabled,
      onChange: (value) => {
        plafond.anneeIsolation = value;
      }
    }),
    selectField({
      label: "Inertie",
      options: inertiaOptions,
      selected: plafond.inertie,
      onChange: (value) => {
        plafond.inertie = value;
      }
    }),
    checkboxField({
      label: "U connus",
      checked: plafond.uConnu,
      onChange: (checked) => {
        plafond.uConnu = checked;
        if (!checked) plafond.uValue = "";
      }
    }),
    textField({
      label: "U",
      value: plafond.uValue,
      inputMode: "decimal",
      disabled: !plafond.uConnu,
      onInput: (value) => {
        plafond.uValue = value;
      }
    }),
    el("p", { className: "subtle", text: plafond.uConnu ? `U = ${plafond.uValue || "(non saisi)"}` : "U = (auto/defaut)" }),
    photoPickerField({
      title: "Photos du plafond",
      imageUris: plafond.imageUris,
      onSet: (uris) => {
        plafond.imageUris = uris;
      }
    }),
    el(
      "button",
      {
        type: "button",
        onClick: () => {
          state.form.plafonds.push(buildPlafondFromDraft(plafond));
          state.form.plafond = createEmptyForm().plafond;
          render();
        },
        disabled: plafondDraftHasValues() ? undefined : "disabled"
      },
      "Ajouter ce plafond"
    ),
    el("p", { className: "subtle", text: `Plafonds ajoutés: ${state.form.plafonds.length}` }),
    state.form.plafonds.length
      ? el(
          "div",
          { className: "mini-list" },
          state.form.plafonds.map((item, index) =>
            el(
              "div",
              { className: "mini-row" },
              el("p", { text: `Plafond ${index + 1}: ${item.typePlafond || "(inconnu)"} (${(item.imageUris || []).length} photo(s))` }),
              el(
                "button",
                {
                  type: "button",
                  className: "warn",
                  onClick: () => {
                    state.form.plafonds.splice(index, 1);
                    render();
                  }
                },
                "Retirer"
              )
            )
          )
        )
      : null
  );
}

function renderPlancherTab() {
  const plancher = state.form.plancher;
  const isoEnabled = plancher.isolationStatus !== "aucune";

  return sectionCard(
    "Plancher",
    selectField({
      label: "Le plancher donne sur",
      options: plancherDonneSurOptions,
      selected: plancher.donneSur,
      onChange: (value) => {
        plancher.donneSur = value;
      }
    }),
    selectField({
      label: "Type de plancher",
      options: plancherTypeOptions,
      selected: plancher.typePlancher,
      onChange: (value) => {
        plancher.typePlancher = value;
      }
    }),
    textField({
      label: "Périmètre du plancher sur l'ext",
      value: plancher.perimetrePlancherExt,
      inputMode: "decimal",
      onInput: (value) => {
        plancher.perimetrePlancherExt = value;
      }
    }),
    radioGroupField({
      label: "Isolation ajoutée",
      options: isolationStatusOptions,
      selected: plancher.isolationStatus,
      onSelect: (value) => {
        plancher.isolationStatus = value;
        if (value === "aucune") {
          plancher.isoInterieur = false;
          plancher.isoExterieur = false;
          plancher.isoRepartie = false;
          plancher.isoRupture = false;
          plancher.rIsolant = "";
          plancher.epaisseurIsolant = "";
          plancher.anneeIsolation = "Inconnue";
        }
      }
    }),
    checkboxField({
      label: "intérieur",
      checked: plancher.isoInterieur,
      disabled: !isoEnabled,
      onChange: (checked) => {
        plancher.isoInterieur = checked;
      }
    }),
    checkboxField({
      label: "extérieur",
      checked: plancher.isoExterieur,
      disabled: !isoEnabled,
      onChange: (checked) => {
        plancher.isoExterieur = checked;
      }
    }),
    checkboxField({
      label: "répartie",
      checked: plancher.isoRepartie,
      disabled: !isoEnabled,
      onChange: (checked) => {
        plancher.isoRepartie = checked;
      }
    }),
    checkboxField({
      label: "avec rupture ponts thermiques",
      checked: plancher.isoRupture,
      disabled: !isoEnabled,
      onChange: (checked) => {
        plancher.isoRupture = checked;
      }
    }),
    textField({
      label: "R isolant connus",
      value: plancher.rIsolant,
      inputMode: "decimal",
      disabled: !isoEnabled,
      onInput: (value) => {
        plancher.rIsolant = value;
      }
    }),
    textField({
      label: "épaisseur isolant (cm)",
      value: plancher.epaisseurIsolant,
      inputMode: "decimal",
      disabled: !isoEnabled,
      onInput: (value) => {
        plancher.epaisseurIsolant = value;
      }
    }),
    selectField({
      label: "année d'isolation",
      options: insulationYearOptions,
      selected: plancher.anneeIsolation,
      disabled: !isoEnabled,
      onChange: (value) => {
        plancher.anneeIsolation = value;
      }
    }),
    selectField({
      label: "Inertie",
      options: inertiaOptions,
      selected: plancher.inertie,
      onChange: (value) => {
        plancher.inertie = value;
      }
    }),
    checkboxField({
      label: "U connus",
      checked: plancher.uConnu,
      onChange: (checked) => {
        plancher.uConnu = checked;
        if (!checked) plancher.uValue = "";
      }
    }),
    textField({
      label: "U",
      value: plancher.uValue,
      inputMode: "decimal",
      disabled: !plancher.uConnu,
      onInput: (value) => {
        plancher.uValue = value;
      }
    }),
    el("p", { className: "subtle", text: plancher.uConnu ? `U = ${plancher.uValue || "(non saisi)"}` : "U = (auto/defaut)" }),
    photoPickerField({
      title: "Photos du plancher",
      imageUris: plancher.imageUris,
      onSet: (uris) => {
        plancher.imageUris = uris;
      }
    }),
    el(
      "button",
      {
        type: "button",
        onClick: () => {
          state.form.planchers.push(buildPlancherFromDraft(plancher));
          state.form.plancher = createEmptyForm().plancher;
          render();
        },
        disabled: plancherDraftHasValues() ? undefined : "disabled"
      },
      "Ajouter ce plancher"
    ),
    el("p", { className: "subtle", text: `Planchers ajoutés: ${state.form.planchers.length}` }),
    state.form.planchers.length
      ? el(
          "div",
          { className: "mini-list" },
          state.form.planchers.map((item, index) =>
            el(
              "div",
              { className: "mini-row" },
              el("p", { text: `Plancher ${index + 1}: ${item.typePlancher || "(inconnu)"} (${(item.imageUris || []).length} photo(s))` }),
              el(
                "button",
                {
                  type: "button",
                  className: "warn",
                  onClick: () => {
                    state.form.planchers.splice(index, 1);
                    render();
                  }
                },
                "Retirer"
              )
            )
          )
        )
      : null
  );
}

function renderPorteTab() {
  const porte = state.form.porte;
  const paroiOptions = buildParoiOptions();

  return sectionCard(
    "Porte",
    selectField({
      label: "Implantation",
      options: porteImplantationOptions,
      selected: porte.implantation,
      onChange: (value) => {
        porte.implantation = value;
      }
    }),
    checkboxField({
      label: "Avec retour d’isolant",
      checked: porte.retourIsolant,
      onChange: (checked) => {
        porte.retourIsolant = checked;
      }
    }),
    selectField({
      label: "Nature",
      options: porteNatureOptions,
      selected: porte.nature,
      onChange: (value) => {
        porte.nature = value;
      }
    }),
    selectField({
      label: "Positionnement porte/fenêtre",
      options: paroiOptions,
      selected: porte.paroiSelectionnee,
      onChange: (value) => {
        porte.paroiSelectionnee = value;
      }
    }),
    checkboxField({
      label: "Soustraire la surface à celle de la paroi sélectionnée",
      checked: porte.soustraireSurfaceParoi,
      onChange: (checked) => {
        porte.soustraireSurfaceParoi = checked;
      }
    }),
    checkboxField({
      label: "Cette porte n'est pas directement en contact avec une paroi opaque",
      checked: porte.pasEnContactParoiOpaque,
      onChange: (checked) => {
        porte.pasEnContactParoiOpaque = checked;
      }
    }),
    photoPickerField({
      title: "Photos de la porte",
      imageUris: porte.imageUris,
      onSet: (uris) => {
        porte.imageUris = uris;
      }
    }),
    el(
      "button",
      {
        type: "button",
        disabled: !porteDraftHasValues(),
        onClick: () => {
          state.form.portes.push(buildPorteFromDraft(state.form.porte));
          state.form.porte = createEmptyForm().porte;
          render();
        }
      },
      "Ajouter cette porte"
    ),
    el("p", { className: "count-label", text: `Portes ajoutées: ${state.form.portes.length}` }),
    el(
      "div",
      { className: "mini-list" },
      state.form.portes.map((item, index) =>
        el(
          "div",
          { className: "mini-row" },
          el("p", { text: `Porte ${index + 1}: ${item.nature || "(inconnue)"} (${(item.imageUris || []).length} photo(s))` }),
          el(
            "button",
            {
              type: "button",
              className: "warn",
              onClick: () => {
                state.form.portes.splice(index, 1);
                render();
              }
            },
            "Retirer"
          )
        )
      )
    )
  );
}

function renderFenetreTab() {
  const fenetre = state.form.fenetre;
  const paroiOptions = buildParoiOptions();

  return sectionCard(
    "Fenêtres et baies vitrées",
    selectField({
      label: "Type de menuiserie",
      options: fenetreTypeMenuiserieOptions,
      selected: fenetre.typeMenuiserie,
      onChange: (value) => {
        fenetre.typeMenuiserie = value;
      }
    }),
    selectField({
      label: "Type de pose",
      options: fenetreTypePoseOptions,
      selected: fenetre.typePose,
      onChange: (value) => {
        fenetre.typePose = value;
      }
    }),
    selectField({
      label: "Matériaux",
      options: fenetreMateriauxOptions,
      selected: fenetre.materiau,
      onChange: (value) => {
        fenetre.materiau = value;
      }
    }),
    selectField({
      label: "Fermetures",
      options: fenetreFermetureOptions,
      selected: fenetre.fermetures,
      onChange: (value) => {
        fenetre.fermetures = value;
      }
    }),
    selectField({
      label: "Positionnement",
      options: paroiOptions,
      selected: fenetre.paroiSelectionnee,
      onChange: (value) => {
        fenetre.paroiSelectionnee = value;
      }
    }),
    checkboxField({
      label: "Soustraire la surface à celle de la paroi sélectionnée",
      checked: fenetre.soustraireSurfaceParoi,
      onChange: (checked) => {
        fenetre.soustraireSurfaceParoi = checked;
      }
    }),
    checkboxField({
      label: "Fenêtre / Porte Fenêtre de veranda chauffée ou pas directement en contact avec une paroi opaque",
      checked: fenetre.verandaOuPasContactOpaque,
      onChange: (checked) => {
        fenetre.verandaOuPasContactOpaque = checked;
      }
    }),
    radioGroupField({
      label: "Inclinaison",
      options: inclinaisonOptions,
      selected: fenetre.inclinaison,
      onSelect: (value) => {
        fenetre.inclinaison = value;
      }
    }),
    radioGroupField({
      label: "Orientation de la baie",
      options: orientationSimpleOptions,
      selected: fenetre.orientation,
      onSelect: (value) => {
        fenetre.orientation = value;
      }
    }),
    photoPickerField({
      title: "Photos de la fenêtre / baie",
      imageUris: fenetre.imageUris,
      onSet: (uris) => {
        fenetre.imageUris = uris;
      }
    }),
    el(
      "button",
      {
        type: "button",
        disabled: !fenetreDraftHasValues(),
        onClick: () => {
          state.form.fenetres.push(buildFenetreFromDraft(state.form.fenetre));
          state.form.fenetre = createEmptyForm().fenetre;
          render();
        }
      },
      "Ajouter cette fenêtre"
    ),
    el("p", { className: "count-label", text: `Fenêtres ajoutées: ${state.form.fenetres.length}` }),
    el(
      "div",
      { className: "mini-list" },
      state.form.fenetres.map((item, index) =>
        el(
          "div",
          { className: "mini-row" },
          el("p", {
            text: `Fenêtre ${index + 1}: ${item.typeMenuiserie || "(inconnue)"} (${(item.imageUris || []).length} photo(s))`
          }),
          el(
            "button",
            {
              type: "button",
              className: "warn",
              onClick: () => {
                state.form.fenetres.splice(index, 1);
                render();
              }
            },
            "Retirer"
          )
        )
      )
    )
  );
}

function renderChauffageTab() {
  const chauffage = state.form.chauffage;
  const generateurOptions = generatorOptionsForFilter(chauffage.filtreGenerateur);
  const chauffageEmetteurSelectOptions =
    chauffage.emetteurs && !chauffageEmetteurOptions.includes(chauffage.emetteurs)
      ? [...chauffageEmetteurOptions, chauffage.emetteurs]
      : chauffageEmetteurOptions;

  let body = null;
  switch (state.chauffageSubTab) {
    case 0:
      body = selectField({
        label: "Nature de l’installation",
        options: chauffageNatureInstallationOptions,
        selected: chauffage.natureInstallation,
        onChange: (value) => {
          chauffage.natureInstallation = value;
        }
      });
      break;
    case 1:
      body = el(
        "div",
        { className: "stack" },
        chipsField({
          label: "Filtres",
          options: chauffageFilters,
          selected: chauffage.filtreGenerateur,
          onSelect: (value) => {
            chauffage.filtreGenerateur = value;
            chauffage.generateur = "";
          }
        }),
        selectField({
          label: "Générateur",
          options: generateurOptions,
          selected: chauffage.generateur,
          onChange: (value) => {
            chauffage.generateur = value;
          }
        }),
        chauffage.generateur === "Autre (saisie manuelle)"
          ? textField({
              label: "Type de générateur (autre)",
              value: chauffage.autreGenerateur,
              onInput: (value) => {
                chauffage.autreGenerateur = value;
              }
            })
          : null,
        selectField({
          label: "Année installation",
          options: insulationYearOptions,
          selected: chauffage.anneeInstallation,
          onChange: (value) => {
            chauffage.anneeInstallation = value;
          }
        }),
        checkboxField({
          label: "Estimée",
          checked: chauffage.anneeEstimee,
          onChange: (checked) => {
            chauffage.anneeEstimee = checked;
          }
        })
      );
      break;
    case 2:
      body = selectField({
        label: "Generateur",
        options: chauffageEmetteurSelectOptions,
        selected: chauffage.emetteurs,
        onChange: (value) => {
          chauffage.emetteurs = value;
        }
      });
      break;
    case 3:
      body = textField({
        label: "Rendements",
        value: chauffage.rendements,
        onInput: (value) => {
          chauffage.rendements = value;
        },
        multiline: true
      });
      break;
    case 4:
      body = textField({
        label: "Commentaires",
        value: chauffage.commentaires,
        onInput: (value) => {
          chauffage.commentaires = value;
        },
        multiline: true
      });
      break;
    case 5:
      body = textField({
        label: "Recommandations",
        value: chauffage.recommandations,
        onInput: (value) => {
          chauffage.recommandations = value;
        },
        multiline: true
      });
      break;
    default:
      body = textField({
        label: "Justificatifs",
        value: chauffage.justificatifs,
        onInput: (value) => {
          chauffage.justificatifs = value;
        },
        multiline: true
      });
      break;
  }

  return sectionCard(
    "Chauffage",
    tabStrip({
      activeIndex: state.chauffageSubTab,
      labels: chauffageTabs,
      onChange: (index) => {
        state.chauffageSubTab = index;
      }
    }),
    body,
    photoPickerField({
      title: "Photos du chauffage",
      imageUris: chauffage.imageUris,
      onSet: (uris) => {
        chauffage.imageUris = uris;
      }
    })
  );
}

function renderEcsTab() {
  const ecs = state.form.ecs;
  const ecsGenerateurOptionsFiltered = ecsGeneratorOptionsForFilter(ecs.filtreGenerateur || "Tous");
  return sectionCard(
    "ECS",
    textField({
      label: "Description ECS",
      value: ecs.description,
      onInput: (value) => {
        ecs.description = value;
      },
      multiline: true
    }),
    textField({
      label: "Système",
      value: ecs.systeme,
      onInput: (value) => {
        ecs.systeme = value;
        ecs.type = value;
      }
    }),
    selectField({
      label: "Filtre générateur",
      options: ecsFilters,
      selected: ecs.filtreGenerateur,
      onChange: (value) => {
        ecs.filtreGenerateur = value;
        ecs.generateur = "";
        ecs.autreGenerateur = "";
      }
    }),
    selectField({
      label: "Générateur",
      options: ecsGenerateurOptionsFiltered,
      selected: ecs.generateur,
      onChange: (value) => {
        ecs.generateur = value;
        if (value !== "Autre (saisie manuelle)") {
          ecs.autreGenerateur = "";
        }
      }
    }),
    ecs.generateur === "Autre (saisie manuelle)"
      ? textField({
          label: "Autre générateur",
          value: ecs.autreGenerateur,
          onInput: (value) => {
            ecs.autreGenerateur = value;
          }
        })
      : null,
    checkboxField({
      label: "Générateur placé hors du volume chauffé",
      checked: Boolean(ecs.generateurPlaceHorsVolumeChauffe),
      onChange: (checked) => {
        ecs.generateurPlaceHorsVolumeChauffe = checked;
      }
    }),
    checkboxField({
      label: "Chaudière murale",
      checked: Boolean(ecs.chaudiereMurale),
      onChange: (checked) => {
        ecs.chaudiereMurale = checked;
      }
    }),
    textField({
      label: "Nombre de niveaux desservis",
      value: ecs.niveauxDesservis,
      onInput: (value) => {
        ecs.niveauxDesservis = value;
      },
      type: "number"
    }),
    checkboxField({
      label: "Couplé avec un système solaire",
      checked: Boolean(ecs.coupleAvecSystemeSolaire),
      onChange: (checked) => {
        ecs.coupleAvecSystemeSolaire = checked;
      }
    }),
    selectField({
      label: "Année installation",
      options: insulationYearOptions,
      selected: ecs.anneeInstallation,
      onChange: (value) => {
        ecs.anneeInstallation = value;
      }
    }),
    textField({
      label: "Contenance ballon",
      value: ecs.contenanceBallon,
      onInput: (value) => {
        ecs.contenanceBallon = value;
      }
    }),
    photoPickerField({
      title: "Photos ECS",
      imageUris: ecs.imageUris,
      onSet: (uris) => {
        ecs.imageUris = uris;
      }
    })
  );
}

function renderCurrentTab() {
  switch (state.tabIndex) {
    case 0:
      return renderBatimentTab();
    case 1:
      return renderMurTab();
    case 2:
      return renderPlafondTab();
    case 3:
      return renderPlancherTab();
    case 4:
      return renderPorteTab();
    case 5:
      return renderFenetreTab();
    case 6:
      return renderChauffageTab();
    default:
      return renderEcsTab();
  }
}

function renderFormScreen() {
  const stack = el("main", { className: "app-shell stack" });
  stack.appendChild(
    headerCard({
      eyebrow: "Sous-menu saisie",
      title: state.editingEntryId ? "Edition d'un logement" : "Création d'un logement",
      subtitle: "Parcours guidé par lots techniques avec onglets, contrôles et préparation de l'audit.",
      stats: [
        ["Mode", state.editingEntryId ? "Edition" : "Nouveau"],
        ["Section active", tabs[state.tabIndex] || "-"],
        ["Prêt à sauver", formCanSave() ? "Oui" : "Non"]
      ]
    })
  );

  stack.appendChild(
    sectionCard(
      "Actions rapides",
      el(
        "div",
        { className: "submenu-grid compact" },
        el(
          "button",
          {
            type: "button",
            className: "menu-tile",
            onClick: () => {
              resetForm();
              state.screen = HomeScreen.MENU;
              history.pushState({ screen: HomeScreen.MENU }, "");
              render();
            }
          },
          el("span", { className: "menu-tile-kicker", text: "Navigation" }),
          el("strong", { text: "Retour au menu" }),
          el("span", { text: "Ferme le formulaire et revient au tableau de bord." })
        ),
        el(
          "button",
          {
            type: "button",
            className: "menu-tile",
            disabled: !formCanSave() || state.isSaving ? "disabled" : undefined,
            onClick: handleSaveEntry
          },
          el("span", { className: "menu-tile-kicker", text: "Enregistrement" }),
          el("strong", { text: state.editingEntryId ? "Mettre à jour" : "Sauvegarder" }),
          el("span", { text: state.isSaving ? "Enregistrement en cours..." : "Valide les champs et enregistre le dossier." })
        )
      )
    )
  );

  stack.appendChild(
    sectionCard(
      "Connexion serveur",
      textField({
        label: "IP serveur",
        value: state.serverHost,
        onInput: (value) => {
          state.serverHost = value;
        }
      }),
      textField({
        label: "Port serveur",
        value: state.serverPort,
        inputMode: "numeric",
        onInput: (value) => {
          state.serverPort = value;
        }
      }),
      textField({
        label: "Path API (ex: /audit)",
        value: state.serverPath,
        onInput: (value) => {
          state.serverPath = value;
        }
      }),
      el(
        "button",
        {
          type: "button",
          className: "secondary",
          onClick: async () => {
            try {
              await saveServerConfigRemote();
              state.message = "Configuration serveur enregistrée pour votre compte.";
            } catch (error) {
              state.message = error instanceof Error ? error.message : "Erreur de sauvegarde de configuration.";
            }
            render();
          }
        },
        "Enregistrer la configuration serveur"
      )
    )
  );

  stack.appendChild(
    sectionCard(
      "Sous-menu du formulaire",
      tabStrip({
        activeIndex: state.tabIndex,
        labels: tabs,
        onChange: (index) => {
          state.tabIndex = index;
        }
      })
    )
  );

  stack.appendChild(renderCurrentTab());

  stack.appendChild(
    sectionCard(
      "Enregistrement",
      el(
        "button",
        {
          id: "save-entry-btn",
          type: "button",
          disabled: !formCanSave() || state.isSaving,
          onClick: handleSaveEntry
        },
        state.isSaving ? el("span", { html: '<span class="loading-dot"></span>Enregistrement...' }) : state.editingEntryId ? "Mettre à jour" : "Sauvegarder"
      )
    )
  );

  if (state.message) {
    stack.appendChild(
      sectionCard(
        "Information",
        el("p", { text: state.message }),
        el(
          "button",
          {
            type: "button",
            className: "secondary",
            onClick: () => {
              state.message = null;
              render();
            }
          },
          "Fermer"
        )
      )
    );
  }

  return stack;
}

function renderEntryDetailScreen(entry) {
  if (state.detailAuditEntryLoaded !== entry.id) {
    state.detailAuditEntryLoaded = entry.id;
    void fetchAuditReportForEntry(entry.id);
  }

  const walls = extractWalls(entry);
  const doors = extractDoors(entry);
  const windows = extractWindows(entry);
  const plafonds = extractPlafonds(entry);
  const planchers = extractPlanchers(entry);
  const auditState = state.auditReports[entry.id] || null;
  const auditStatus = (auditState?.status || "processing").toLowerCase();

  const sectionImages = [];
  walls.forEach((mur, index) => {
    (mur.imageUris || []).forEach((uri) => sectionImages.push([`Mur ${index + 1}`, uri]));
  });
  plafonds.forEach((plafond, index) => {
    (plafond.imageUris || []).forEach((uri) => sectionImages.push([`Plafond ${index + 1}`, uri]));
  });
  planchers.forEach((plancher, index) => {
    (plancher.imageUris || []).forEach((uri) => sectionImages.push([`Plancher ${index + 1}`, uri]));
  });
  doors.forEach((porte, index) => {
    (porte.imageUris || []).forEach((uri) => sectionImages.push([`Porte ${index + 1}`, uri]));
  });
  windows.forEach((fenetre, index) => {
    (fenetre.imageUris || []).forEach((uri) => sectionImages.push([`Fenêtre ${index + 1}`, uri]));
  });
  (entry.buildingComponents?.chauffage?.imageUris || []).forEach((uri) => sectionImages.push(["Chauffage", uri]));
  (entry.buildingComponents?.ecs?.imageUris || []).forEach((uri) => sectionImages.push(["ECS", uri]));

  const stack = el("main", { className: "app-shell stack" });
  stack.appendChild(
    headerCard({
      eyebrow: "Sous-menu détail",
      title: entry.fullName || "Entrée enregistrée",
      subtitle: "Vue complète du dossier avec audit énergétique, documents et composants détaillés.",
      stats: [
        ["Identifiant", detailText(entry.id).slice(0, 8)],
        ["Audit", auditStatus === "ready" ? "Prêt" : auditStatus === "error" ? "Erreur" : "En cours"],
        ["Sections photo", String(sectionImages.length)]
      ]
    })
  );

  stack.appendChild(
    sectionCard(
      "Sous-menu de l'entrée",
      el(
        "div",
        { className: "submenu-grid compact" },
        el(
          "button",
          {
            type: "button",
            className: "menu-tile",
            onClick: () => {
              state.selectedEntryId = null;
              state.screen = HomeScreen.MENU;
              history.pushState({ screen: HomeScreen.MENU }, "");
              render();
            }
          },
          el("span", { className: "menu-tile-kicker", text: "Navigation" }),
          el("strong", { text: "Retour au menu" }),
          el("span", { text: "Revient au tableau de bord des entrées." })
        ),
        el(
          "button",
          {
            type: "button",
            className: "menu-tile",
            onClick: () => {
              loadEntryIntoForm(entry);
              navigateTo(HomeScreen.FORM);
            }
          },
          el("span", { className: "menu-tile-kicker", text: "Edition" }),
          el("strong", { text: "Modifier l'entrée" }),
          el("span", { text: "Rouvre le formulaire avec les données pré-remplies." })
        ),
        el(
          "button",
          {
            type: "button",
            className: "menu-tile",
            disabled: auditState?.isLoading ? "disabled" : undefined,
            onClick: () => {
              void fetchAuditReportForEntry(entry.id, { force: true });
            }
          },
          el("span", { className: "menu-tile-kicker", text: "Audit" }),
          el("strong", { text: auditState?.isLoading ? "Actualisation..." : "Actualiser l'audit" }),
          el("span", { text: "Relance la récupération du JSON et du PDF." })
        ),
        el(
          "button",
          {
            type: "button",
            className: "menu-tile",
            disabled: auditState?.pdfUrl ? undefined : "disabled",
            onClick: () => {
              if (!auditState?.pdfUrl) return;
              const opened = window.open(auditState.pdfUrl, "_blank", "noopener,noreferrer");
              if (!opened) {
                window.location.assign(auditState.pdfUrl);
              }
            }
          },
          el("span", { className: "menu-tile-kicker", text: "Document" }),
          el("strong", { text: "Ouvrir le PDF" }),
          el("span", { text: auditState?.pdfUrl ? "Consulte le rapport dans un nouvel onglet." : "PDF indisponible pour le moment." })
        )
      ),
      makeDetailRows([
        ["Identifiant", detailText(entry.id)],
        ["Date d'enregistrement", formatDate(entry.createdAt)]
      ])
    )
  );

  stack.appendChild(entryCard(entry));

  stack.appendChild(
    sectionCard(
      "Informations générales",
      makeDetailRows([
        ["Date de visite", detailText(entry.visitDate)],
        ["Date du contrat", detailText(entry.contractDate)],
        ["Nom complet", detailText(entry.fullName)],
        ["Téléphone", detailText(entry.phone)],
        ["Adresse", detailText(entry.address)],
        ["Email", detailText(entry.email)],
        ["Apporteur d'affaire", detailText(entry.associatedClientName)],
        ["Montant de la facture", detailNumber(entry.invoiceAmount, "EUR")],
        ["Facture", detailText(entry.invoiceFileName || (entry.invoiceDataUrl || entry.invoiceFileUri ? "Document joint" : ""))],
        ["Contrat", detailText(entry.contractFileName || (entry.contractDataUrl || entry.contractFileUri ? "Document joint" : ""))],
        ["Ressources fiscales du foyer", detailText(entry.householdFiscalResources)],
        ["Nombre de personnes du foyer", detailText(entry.householdPeopleCount)],
        ["Année de construction", detailText(entry.constructionYear)],
        ["Statut du bien", detailPropertyStatus(entry.propertyStatus)],
        ["Surface habitable", detailNumber(entry.habitableSurface, "m2")],
        ["Surface chauffée", detailNumber(entry.heatedSurface, "m2")],
        ["Nombre de niveaux", detailNumber(entry.levelsCount)]
      ])
    )
  );

  stack.appendChild(
    sectionCard(
      "Résumé des composants",
      makeDetailRows([
        ["Nombre de murs", String(walls.length)],
        ["Nombre de plafonds", String(plafonds.length)],
        ["Nombre de planchers", String(planchers.length)],
        ["Nombre de portes", String(doors.length)],
        ["Nombre de fenêtres", String(windows.length)],
        ["Photos générales de la maison", String((entry.imageUris || []).length)],
        ["Photos des sections", String(sectionImages.length)]
      ])
    )
  );

  stack.appendChild(
    sectionCard(
      "Document XML",
      auditState?.xmlUrl || auditState?.dossierUrl
        ? el(
            "div",
            { className: "btn-row" },
            auditState?.xmlUrl
              ? el(
                  "button",
                  {
                    type: "button",
                    onClick: () => {
                      const link = document.createElement("a");
                      link.href = auditState.xmlUrl;
                      link.download = "";
                      link.rel = "noopener";
                      link.style.display = "none";
                      document.body.appendChild(link);
                      link.click();
                      link.remove();
                    }
                  },
                  "Télécharger le XML"
                )
              : null,
            auditState?.dossierUrl
              ? el(
                  "button",
                  {
                    type: "button",
                    onClick: () => {
                      const link = document.createElement("a");
                      link.href = auditState.dossierUrl;
                      link.download = "";
                      link.rel = "noopener";
                      link.style.display = "none";
                      document.body.appendChild(link);
                      link.click();
                      link.remove();
                    }
                  },
                  "Télécharger le Dossier (pour import de l'administratif)"
                )
              : null
          )
        : el("p", { className: "subtle", text: "XML et dossier non encore disponibles." })
    )
  );

  stack.appendChild(
    sectionCard(
      "Facture",
      entry.invoiceDataUrl || entry.invoiceFileUri
        ? el(
            "div",
            { className: "btn-row" },
            el(
              "button",
              {
                type: "button",
                onClick: async () => {
                  await openDocumentLink(
                    entry.invoiceDataUrl || entry.invoiceFileUri,
                    entry.invoiceFileName || "facture"
                  );
                }
              },
              "Ouvrir la facture"
            )
          )
        : el("p", { className: "subtle", text: "Aucune facture jointe." }),
      entry.invoiceFileName ? el("p", { className: "subtle", text: `Nom du fichier: ${entry.invoiceFileName}` }) : null
    )
  );

  stack.appendChild(
    sectionCard(
      "Contrat",
      entry.contractDataUrl || entry.contractFileUri
        ? el(
            "div",
            { className: "btn-row" },
            el(
              "button",
              {
                type: "button",
                onClick: async () => {
                  await openDocumentLink(
                    entry.contractDataUrl || entry.contractFileUri,
                    entry.contractFileName || "contrat"
                  );
                }
              },
              "Ouvrir le contrat"
            )
          )
        : el("p", { className: "subtle", text: "Aucun contrat joint." }),
      entry.contractFileName ? el("p", { className: "subtle", text: `Nom du fichier: ${entry.contractFileName}` }) : null
    )
  );

  const auditContent = [
    el(
      "div",
      { className: "btn-row" },
      el(
        "button",
        {
          type: "button",
          className: "secondary",
          disabled: auditState?.isLoading ? "disabled" : undefined,
          onClick: () => {
            void fetchAuditReportForEntry(entry.id, { force: true });
          }
        },
        auditState?.isLoading ? "Actualisation..." : "Actualiser l'audit"
      ),
      auditState?.pdfUrl
        ? el(
            "button",
            {
              type: "button",
              onClick: () => {
                const opened = window.open(auditState.pdfUrl, "_blank", "noopener,noreferrer");
                if (!opened) {
                  window.location.assign(auditState.pdfUrl);
                }
              }
            },
            "Ouvrir le PDF"
          )
        : null
    )
  ];

  if (auditState?.isLoading) {
    auditContent.push(el("p", { className: "subtle", text: "Chargement de l'audit..." }));
  }

  if (auditStatus === "processing" || !auditState) {
    auditContent.push(el("p", { text: auditState?.message || AUDIT_PROCESSING_MESSAGE }));
  } else if (auditStatus === "error") {
    auditContent.push(el("p", { text: auditState?.message || "Erreur pendant la création de l'audit." }));
  } else if (auditStatus === "ready") {
    if (auditState.generatedAt) {
      auditContent.push(makeDetailRows([["Généré le", detailText(auditState.generatedAt)]]));
    }
    if (auditState.report && typeof auditState.report === "object") {
      auditContent.push(renderAuditSummary(auditState.report));
    } else {
      auditContent.push(el("p", { text: "Rapport disponible mais contenu vide." }));
    }
  } else {
    auditContent.push(el("p", { text: detailText(auditState?.message || AUDIT_PROCESSING_MESSAGE) }));
  }

  stack.appendChild(sectionCard("Audit énergétique", ...auditContent));

  if (!walls.length) {
    stack.appendChild(sectionCard("Murs", el("p", { text: "Aucun mur enregistré." })));
  } else {
    walls.forEach((mur, index) => {
      stack.appendChild(
        sectionCard(
          `Mur ${index + 1}`,
          makeDetailRows([
            ["Surface", detailNumber(mur.surface, "m2")],
            ["Donne sur", detailText(mur.donneSur)],
            ["Sext", detailNumber(mur.sext)],
            ["Sext isolée", detailYesNo(mur.sextIsolee)],
            ["Sch", detailNumber(mur.sch)],
            ["Sch isolée", detailYesNo(mur.schIsolee)],
            ["Isolation par défaut inconnue", detailYesNo(mur.isolationParoiDefautInconnu)],
            [
              "Orientation principale",
              orientationLabel(
                mur.orientationPrincipale?.nord,
                mur.orientationPrincipale?.sud,
                mur.orientationPrincipale?.est,
                mur.orientationPrincipale?.ouest
              )
            ],
            ["Type de mur", detailText(mur.typeMur)],
            ["Épaisseur", detailText(mur.epaisseur)],
            ["Mur ancien avec enduit isolant", detailYesNo(mur.ancienAvecEnduitIsolant)],
            ["Doublage actif", detailYesNo(mur.doublageActive)],
            ["Type de doublage", detailText(mur.doublageType)],
            ["État isolation ajoutée", detailIsolationStatus(mur.isolationAjoutee?.status)],
            ["Isolation intérieure", detailYesNo(mur.isolationAjoutee?.interieur)],
            ["Isolation extérieure", detailYesNo(mur.isolationAjoutee?.exterieur)],
            ["Isolation répartie", detailYesNo(mur.isolationAjoutee?.repartie)],
            ["Rupture ponts thermiques", detailYesNo(mur.isolationAjoutee?.rupturePontsThermiques)],
            ["R isolant", detailNumber(mur.isolationAjoutee?.rIsolantValue)],
            ["Épaisseur isolant", detailNumber(mur.isolationAjoutee?.epaisseurIsolantCm, "cm")],
            ["Année isolation", detailText(mur.isolationAjoutee?.anneeIsolation)],
            ["Inertie", detailText(mur.inertie)],
            ["U connu", detailYesNo(mur.uConnu)],
            ["Valeur U", detailNumber(mur.uValue)],
            ["Photos du mur", String((mur.imageUris || []).length)]
          ])
        )
      );
    });
  }

  if (!plafonds.length) {
    stack.appendChild(sectionCard("Plafonds", el("p", { text: "Aucun plafond enregistré." })));
  } else {
    plafonds.forEach((plafond, index) => {
      stack.appendChild(
        sectionCard(
          `Plafond ${index + 1}`,
          makeDetailRows([
            ["Donne sur", detailText(plafond.donneSur)],
            ["Type de plafond", detailText(plafond.typePlafond)],
            ["Sext", detailNumber(plafond.sext)],
            ["État isolation ajoutée", detailIsolationStatus(plafond.isolationAjoutee?.status)],
            ["Isolation intérieure", detailYesNo(plafond.isolationAjoutee?.interieur)],
            ["Isolation extérieure", detailYesNo(plafond.isolationAjoutee?.exterieur)],
            ["Isolation répartie", detailYesNo(plafond.isolationAjoutee?.repartie)],
            ["Rupture ponts thermiques", detailYesNo(plafond.isolationAjoutee?.rupturePontsThermiques)],
            ["R isolant", detailNumber(plafond.isolationAjoutee?.rIsolantValue)],
            ["Épaisseur isolant", detailNumber(plafond.isolationAjoutee?.epaisseurIsolantCm, "cm")],
            ["Année isolation", detailText(plafond.isolationAjoutee?.anneeIsolation)],
            ["Inertie", detailText(plafond.inertie)],
            ["U connu", detailYesNo(plafond.uConnu)],
            ["Valeur U", detailNumber(plafond.uValue)],
            ["Photos du plafond", String((plafond.imageUris || []).length)]
          ])
        )
      );
    });
  }

  if (!planchers.length) {
    stack.appendChild(sectionCard("Planchers", el("p", { text: "Aucun plancher enregistré." })));
  } else {
    planchers.forEach((plancher, index) => {
      stack.appendChild(
        sectionCard(
          `Plancher ${index + 1}`,
          makeDetailRows([
            ["Donne sur", detailText(plancher.donneSur)],
            ["Type de plancher", detailText(plancher.typePlancher)],
            ["Périmètre du plancher sur l'ext", detailNumber(plancher.perimetrePlancherExt)],
            ["État isolation ajoutée", detailIsolationStatus(plancher.isolationAjoutee?.status)],
            ["Isolation intérieure", detailYesNo(plancher.isolationAjoutee?.interieur)],
            ["Isolation extérieure", detailYesNo(plancher.isolationAjoutee?.exterieur)],
            ["Isolation répartie", detailYesNo(plancher.isolationAjoutee?.repartie)],
            ["Rupture ponts thermiques", detailYesNo(plancher.isolationAjoutee?.rupturePontsThermiques)],
            ["R isolant", detailNumber(plancher.isolationAjoutee?.rIsolantValue)],
            ["Épaisseur isolant", detailNumber(plancher.isolationAjoutee?.epaisseurIsolantCm, "cm")],
            ["Année isolation", detailText(plancher.isolationAjoutee?.anneeIsolation)],
            ["Inertie", detailText(plancher.inertie)],
            ["U connu", detailYesNo(plancher.uConnu)],
            ["Valeur U", detailNumber(plancher.uValue)],
            ["Photos du plancher", String((plancher.imageUris || []).length)]
          ])
        )
      );
    });
  }

  if (!doors.length) {
    stack.appendChild(sectionCard("Portes", el("p", { text: "Aucune porte enregistrée." })));
  } else {
    doors.forEach((porte, index) => {
      stack.appendChild(
        sectionCard(
          `Porte ${index + 1}`,
          makeDetailRows([
            ["Implantation", detailText(porte.implantation)],
            ["Retour isolant", detailYesNo(porte.retourIsolant)],
            ["Nature", detailText(porte.nature)],
            ["Paroi sélectionnée", detailText(porte.paroiSelectionnee)],
            ["Soustraire surface de la paroi", detailYesNo(porte.soustraireSurfaceParoi)],
            ["Pas en contact avec paroi opaque", detailYesNo(porte.pasEnContactParoiOpaque)],
            ["Photos de la porte", String((porte.imageUris || []).length)]
          ])
        )
      );
    });
  }

  if (!windows.length) {
    stack.appendChild(sectionCard("Fenêtres", el("p", { text: "Aucune fenêtre enregistrée." })));
  } else {
    windows.forEach((fenetre, index) => {
      stack.appendChild(
        sectionCard(
          `Fenêtre ${index + 1}`,
          makeDetailRows([
            ["Type de menuiserie", detailText(fenetre.typeMenuiserie)],
            ["Type de pose", detailText(fenetre.typePose)],
            ["Matériau", detailText(fenetre.materiau)],
            ["Fermetures", detailText(fenetre.fermetures)],
            ["Paroi sélectionnée", detailText(fenetre.paroiSelectionnee)],
            ["Soustraire surface de la paroi", detailYesNo(fenetre.soustraireSurfaceParoi)],
            ["Véranda ou pas de contact opaque", detailYesNo(fenetre.verandaOuPasContactOpaque)],
            ["Inclinaison", detailText(fenetre.inclinaison)],
            ["Orientation", detailText(fenetre.orientation)],
            ["Photos de la fenêtre", String((fenetre.imageUris || []).length)]
          ])
        )
      );
    });
  }

  const chauffage = entry.buildingComponents?.chauffage || defaultChauffageComponent();
  stack.appendChild(
    sectionCard(
      "Chauffage",
      makeDetailRows([
        ["Nature de l'installation", detailText(chauffage.natureInstallation)],
        ["Filtre générateur", detailText(chauffage.filtreGenerateur)],
        ["Générateur", detailText(chauffage.generateur)],
        ["Autre générateur", detailText(chauffage.autreGenerateur)],
        ["Année d'installation", detailText(chauffage.anneeInstallation)],
        ["Année estimée", detailYesNo(chauffage.anneeEstimee)],
        ["Émetteurs", detailText(chauffage.emetteurs)],
        ["Rendements", detailText(chauffage.rendements)],
        ["Commentaires", detailText(chauffage.commentaires)],
        ["Recommandations", detailText(chauffage.recommandations)],
        ["Justificatifs", detailText(chauffage.justificatifs)],
        ["Photos du chauffage", String((chauffage.imageUris || []).length)]
      ])
    )
  );

  const ecs = entry.buildingComponents?.ecs || defaultEcsComponent();
  stack.appendChild(
    sectionCard(
      "ECS",
      makeDetailRows([
        ["Description ECS", detailText(ecs.description)],
        ["Système", detailText(ecs.systeme || ecs.type)],
        ["Filtre générateur", detailText(ecs.filtreGenerateur)],
        ["Générateur", detailText(ecs.generateur)],
        ["Autre générateur", detailText(ecs.autreGenerateur)],
        ["Générateur placé hors volume chauffé", detailYesNo(ecs.generateurPlaceHorsVolumeChauffe)],
        ["Chaudière murale", detailYesNo(ecs.chaudiereMurale)],
        ["Niveaux desservis", detailText(formatInputNumber(ecs.niveauxDesservis))],
        ["Couplé avec un système solaire", detailYesNo(ecs.coupleAvecSystemeSolaire)],
        ["Année d'installation", detailText(ecs.anneeInstallation)],
        ["Contenance ballon", detailText(ecs.contenanceBallon)],
        ["Photos ECS", String((ecs.imageUris || []).length)]
      ])
    )
  );

  stack.appendChild(
    sectionCard(
      "Images de la maison",
      (entry.imageUris || []).length
        ? el(
            "div",
            { className: "gallery" },
            (entry.imageUris || []).map((uri, index) =>
              el(
                "div",
                { className: "image-card" },
                el("img", { src: uri, alt: `Photo maison ${index + 1}` })
              )
            )
          )
        : el("p", { text: "Aucune image enregistrée." })
    )
  );

  stack.appendChild(
    sectionCard(
      "Images par section",
      sectionImages.length
        ? el(
            "div",
            { className: "gallery" },
            sectionImages.map(([label, uri], index) =>
              el(
                "div",
                { className: "image-card" },
                el("strong", { text: `${label} - photo ${index + 1}` }),
                el("img", { src: uri, alt: `${label} photo ${index + 1}` })
              )
            )
          )
        : el("p", { text: "Aucune image de section enregistrée." })
    )
  );

  return stack;
}

function render() {
  appRoot.innerHTML = "";

  if (state.currentUser && isTrialExpired() && state.screen !== HomeScreen.AUTH) {
    state.detailAuditEntryLoaded = null;
    state.screen = HomeScreen.TRIAL_EXPIRED;
    appRoot.appendChild(renderTrialExpiredScreen());
    return;
  }

  if (!state.currentUser || state.screen === HomeScreen.AUTH) {
    state.detailAuditEntryLoaded = null;
    state.screen = HomeScreen.AUTH;
    appRoot.appendChild(renderAuthScreen());
    return;
  }

  if (state.screen === HomeScreen.TRIAL_EXPIRED) {
    state.detailAuditEntryLoaded = null;
    appRoot.appendChild(renderTrialExpiredScreen());
    return;
  }

  if (state.screen === HomeScreen.MENU) {
    state.detailAuditEntryLoaded = null;
    appRoot.appendChild(renderMenuScreen());
    return;
  }

  if (state.screen === HomeScreen.DETAIL) {
    const entry = getSelectedEntry();
    if (!entry) {
      state.detailAuditEntryLoaded = null;
      state.screen = HomeScreen.MENU;
      appRoot.appendChild(renderMenuScreen());
      return;
    }
    appRoot.appendChild(renderEntryDetailScreen(entry));
    return;
  }

  state.detailAuditEntryLoaded = null;
  appRoot.appendChild(renderFormScreen());
  refreshSaveButtonState();
}
