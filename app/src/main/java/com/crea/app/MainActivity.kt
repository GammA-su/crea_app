package com.crea.app

import android.content.Intent
import android.content.Context
import android.app.DatePickerDialog
import android.net.Uri
import android.os.Bundle
import android.os.Environment
import android.widget.Toast
import android.app.DownloadManager
import android.provider.OpenableColumns
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.doubleOrNull

private val CreaColorScheme = lightColorScheme(
    primary = Color(0xFF0F4D7D),
    onPrimary = Color.White,
    secondary = Color(0xFFD27D2C),
    background = Color(0xFFEFF4FF),
    surface = Color.White,
    onSurface = Color(0xFF132436)
)

private val wallFacingOptions = listOf(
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
)

private val wallTypeOptions = listOf(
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
)

private val wallThicknessOptions = listOf(
    "≤ 40 cm",
    "45 cm",
    "50 cm",
    "55 cm",
    "60 cm",
    "65 cm",
    "70 cm",
    "75 cm",
    "≥ 80 cm"
)

private val doublageOptions = listOf("15mm ou matériau inconnu", ">15mm")
private val isolationStatusOptions = listOf("aucune", "inconnue", "renseignée")
private val insulationYearOptions = listOf(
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
)
private val inertiaOptions = listOf(
    "Légère",
    "Lourde",
    "Légère forcée manuellement",
    "Lourde forcée manuellement"
)

private val plafondDonneSurOptions = listOf(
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
)

private val plafondTypeOptions = listOf(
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
)

private val plancherDonneSurOptions = listOf(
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
)

private val plancherTypeOptions = listOf(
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
)

private val porteImplantationOptions = listOf("au nu intérieur", "en tunnel", "au nu extérieur")

private val porteNatureOptions = listOf(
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
)

private val fenetreTypeMenuiserieOptions = listOf(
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
)

private val fenetreTypePoseOptions = listOf("au nu intérieur", "au nu extérieur")

private val fenetreMateriauxOptions = listOf(
    "Métal avec rupteur de ponts thermiques",
    "Métal sans rupteur de ponts thermiques",
    "PVC",
    "Bois",
    "Bois/métal"
)

private val fenetreFermetureOptions = listOf(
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
)

private val inclinaisonOptions = listOf("horizontale", "< 25°", "< 75°", "supérieur ou égale à 75°")
private val orientationSimpleOptions = listOf("Nord", "Sud", "Est", "Ouest")

private val chauffageNatureInstallationOptions = listOf(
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
)

private val chauffageFilters = listOf("Tous", "Electricité", "Gaz", "GPL", "Fioul", "Bois", "Autres")

private val generateurOptions = """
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
""".trimIndent().lines().map { it.trim() }.filter { it.isNotBlank() }

private fun generateurOptionsForFilter(filter: String): List<String> {
    val filtered = when (filter) {
        "Tous" -> generateurOptions
        "Electricité" -> generateurOptions.filter { it.startsWith("Electrique -") }
        "Gaz" -> generateurOptions.filter { it.startsWith("Gaz Naturel -") }
        "GPL" -> generateurOptions.filter { it.startsWith("GPL -") }
        "Fioul" -> generateurOptions.filter { it.startsWith("Fioul -") }
        "Bois" -> generateurOptions.filter { it.startsWith("Bois -") }
        "Autres" -> generateurOptions.filter {
            it.startsWith("Charbon -") || it.startsWith("Réseau de chaleur")
        }
        else -> emptyList()
    }
    return filtered
}

private val chauffageEmetteurOptions = """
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
Fioul - Chaudière fioul classique installée avant 1970
Fioul - Chaudière fioul classique installée entre 1970 et 1975
Fioul - Chaudière fioul classique installée entre 1976 et 1980
Fioul - Chaudière fioul classique installée entre 1981 et 1990
Fioul - Chaudière fioul standard installée entre 1991 et 2015
Fioul - Chaudière fioul standard installée à partir de 2016
Fioul - Chaudière fioul basse température installée entre 1991 et 2015
Fioul - Chaudière fioul basse température installée après 2015
Fioul - Chaudière fioul à condensation installée entre 1996 et 2015
Fioul - Chaudière fioul à condensation installée à partir de 2016
Fioul - Système collectif par défaut en absence d'information : chaudière fioul pénalisante
Fioul - Autre système à combustion fioul
Charbon - Chaudière charbon installée avant 1978
Charbon - Chaudière charbon installée entre 1978 et 1994
Charbon - Chaudière charbon installée entre 1995 et 2003
Charbon - Chaudière charbon installée entre 2004 et 2012
Charbon - Chaudière charbon installée entre 2013 et 2017
Charbon - Chaudière charbon installée entre 2018 et 2019
Charbon - Chaudière charbon installée à partir de 2020
Charbon - Autre système à combustion autres energies fossiles (charbon, pétrole etc...)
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
Bois - Poêle à bois (bouilleur bûche) installé avant 2012
Bois - Poêle à bois (bouilleur bûche) installé à partir de 2012
Bois - Poêle à bois (bouilleur granulés) installé avant 2012
Bois - Poêle à bois (bouilleur granulés) installé à partir de 2012
Bois - Autre système à combustion bois
""".trimIndent().lines().map { it.trim() }.filter { it.isNotBlank() }.distinct()

private val ecsGenerateurOptions = """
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
""".trimIndent().lines().map { line ->
    line
        .trim()
        .removePrefix("- ")
        .replace("**", "")
        .replace(Regex("""\s*\*\(.*\)\*\s*$"""), "")
        .trim()
}.filter { it.isNotBlank() }

private fun ecsGenerateurOptionsForFilter(filter: String): List<String> {
    val filtered = when (filter) {
        "Tous" -> ecsGenerateurOptions
        "Electricité" -> ecsGenerateurOptions.filter { it.startsWith("Electrique -") }
        "Gaz" -> ecsGenerateurOptions.filter { it.startsWith("Gaz Naturel -") }
        "GPL" -> ecsGenerateurOptions.filter { it.startsWith("GPL -") }
        "Fioul" -> ecsGenerateurOptions.filter { it.startsWith("Fioul -") }
        "Bois" -> ecsGenerateurOptions.filter { it.startsWith("Bois -") }
        "Autres" -> ecsGenerateurOptions.filter { it.startsWith("Charbon -") }
        else -> emptyList()
    }
    return filtered
}

private val anneeInstallationOptions = listOf(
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
)

private const val BILLING_URL =
    "mailto:contact@phi-app.fr?subject=Activation%20abonnement%20Phi&body=Bonjour%2C%20je%20souhaite%20passer%20a%20une%20offre%20payante%20Phi."

private enum class HomeScreen {
    MENU,
    FORM,
    DETAIL
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CreaAppTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    AuditAppScreen()
                }
            }
        }
    }
}

@Composable
private fun CreaAppTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = CreaColorScheme, content = content)
}

@Composable
private fun AuditAppScreen(viewModel: AuditViewModel = viewModel()) {
    val uiState = viewModel.uiState
    val billingContext = LocalContext.current

    if (uiState.isAuthBusy) {
        AuthLoadingScreen()
        return
    }

    if (!uiState.isAuthenticated) {
        AuthScreen(
            mode = uiState.authMode,
            name = uiState.authName,
            email = uiState.authEmail,
            password = uiState.authPassword,
            message = uiState.authMessage,
            onModeChange = viewModel::updateAuthMode,
            onNameChange = viewModel::updateAuthName,
            onEmailChange = viewModel::updateAuthEmail,
            onPasswordChange = viewModel::updateAuthPassword,
            onSubmit = viewModel::submitAuth,
            onDismissMessage = viewModel::dismissAuthMessage
        )
        return
    }

    if (uiState.isTrialExpired) {
        TrialExpiredScreen(
            userName = uiState.currentUserName,
            trial = uiState.trial,
            onOpenBilling = {
                runCatching {
                    billingContext.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(BILLING_URL)))
                }.onFailure {
                    Toast.makeText(billingContext, "Impossible d'ouvrir la page de paiement.", Toast.LENGTH_SHORT).show()
                }
            },
            onCheckAccess = viewModel::refreshSessionStatus,
            onLogout = viewModel::logout
        )
        return
    }

    var currentScreenName by rememberSaveable { mutableStateOf(HomeScreen.MENU.name) }
    var selectedEntryId by rememberSaveable { mutableStateOf<String?>(null) }
    var editingEntryId by rememberSaveable { mutableStateOf<String?>(null) }
    var editingEntryCreatedAt by rememberSaveable { mutableStateOf<Long?>(null) }

    var visitDate by rememberSaveable { mutableStateOf("") }
    var rendezVousDate by rememberSaveable { mutableStateOf("") }
    var contractDate by rememberSaveable { mutableStateOf("") }
    var contractFileName by rememberSaveable { mutableStateOf("") }
    var contractFileUri by rememberSaveable { mutableStateOf("") }
    var contractDataUrl by rememberSaveable { mutableStateOf("") }
    var contractMimeType by rememberSaveable { mutableStateOf("") }
    var fullName by rememberSaveable { mutableStateOf("") }
    var phone by rememberSaveable { mutableStateOf("") }
    var address by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var associatedClientName by rememberSaveable { mutableStateOf("") }
    var invoiceAmount by rememberSaveable { mutableStateOf("") }
    var invoiceFileName by rememberSaveable { mutableStateOf("") }
    var invoiceFileUri by rememberSaveable { mutableStateOf("") }
    var invoiceDataUrl by rememberSaveable { mutableStateOf("") }
    var invoiceMimeType by rememberSaveable { mutableStateOf("") }
    var householdFiscalResources by rememberSaveable { mutableStateOf("") }
    var householdPeopleCount by rememberSaveable { mutableStateOf("") }
    var constructionYear by rememberSaveable { mutableStateOf("") }
    var propertyStatus by rememberSaveable { mutableStateOf("occupant") }
    var habitableSurface by rememberSaveable { mutableStateOf("") }
    var heatedSurface by rememberSaveable { mutableStateOf("") }
    var levelsCount by rememberSaveable { mutableStateOf("") }
    var selectedImageUris by rememberSaveable { mutableStateOf<List<String>>(emptyList()) }
    var murImageUris by rememberSaveable { mutableStateOf<List<String>>(emptyList()) }
    var plafondImageUris by rememberSaveable { mutableStateOf<List<String>>(emptyList()) }
    var plancherImageUris by rememberSaveable { mutableStateOf<List<String>>(emptyList()) }
    var porteImageUris by rememberSaveable { mutableStateOf<List<String>>(emptyList()) }
    var fenetreImageUris by rememberSaveable { mutableStateOf<List<String>>(emptyList()) }
    var chauffageImageUris by rememberSaveable { mutableStateOf<List<String>>(emptyList()) }
    var ecsImageUris by rememberSaveable { mutableStateOf<List<String>>(emptyList()) }

    var tabIndex by rememberSaveable { mutableIntStateOf(0) }
    val tabs = listOf("Bâtiment", "Mur", "Plafond", "Plancher", "Porte", "Fenêtres", "Chauffage", "ECS")

    var murSurface by rememberSaveable { mutableStateOf("") }
    var murDonneSur by rememberSaveable { mutableStateOf("") }
    var murSext by rememberSaveable { mutableStateOf("") }
    var murSextIsolee by rememberSaveable { mutableStateOf(false) }
    var murSch by rememberSaveable { mutableStateOf("") }
    var murSchIsolee by rememberSaveable { mutableStateOf(false) }
    var murIsoParoiDefautInconnu by rememberSaveable { mutableStateOf(false) }
    var murNord by rememberSaveable { mutableStateOf(false) }
    var murSud by rememberSaveable { mutableStateOf(false) }
    var murOuest by rememberSaveable { mutableStateOf(false) }
    var murEst by rememberSaveable { mutableStateOf(false) }
    var murType by rememberSaveable { mutableStateOf("") }
    var murEpaisseur by rememberSaveable { mutableStateOf("") }
    var murAncienEnduitIsolant by rememberSaveable { mutableStateOf(false) }
    var murDoublageActive by rememberSaveable { mutableStateOf(false) }
    var murDoublageType by rememberSaveable { mutableStateOf("") }
    var murIsolationStatus by rememberSaveable { mutableStateOf("aucune") }
    var murIsoInterieur by rememberSaveable { mutableStateOf(false) }
    var murIsoExterieur by rememberSaveable { mutableStateOf(false) }
    var murIsoRepartie by rememberSaveable { mutableStateOf(false) }
    var murIsoRupture by rememberSaveable { mutableStateOf(false) }
    var murRIsolant by rememberSaveable { mutableStateOf("") }
    var murEpaisseurIsolant by rememberSaveable { mutableStateOf("") }
    var murAnneeIsolation by rememberSaveable { mutableStateOf("Inconnue") }
    var murInertie by rememberSaveable { mutableStateOf("") }
    var murUConnu by rememberSaveable { mutableStateOf(false) }
    var murUValue by rememberSaveable { mutableStateOf("") }
    val murs = remember { mutableStateListOf<MurComponent>() }

    var plafondDonneSur by rememberSaveable { mutableStateOf("") }
    var plafondType by rememberSaveable { mutableStateOf("") }
    var plafondSext by rememberSaveable { mutableStateOf("") }
    var plafondIsolationStatus by rememberSaveable { mutableStateOf("aucune") }
    var plafondIsoInterieur by rememberSaveable { mutableStateOf(false) }
    var plafondIsoExterieur by rememberSaveable { mutableStateOf(false) }
    var plafondIsoRepartie by rememberSaveable { mutableStateOf(false) }
    var plafondIsoRupture by rememberSaveable { mutableStateOf(false) }
    var plafondRIsolant by rememberSaveable { mutableStateOf("") }
    var plafondEpaisseurIsolant by rememberSaveable { mutableStateOf("") }
    var plafondAnneeIsolation by rememberSaveable { mutableStateOf("Inconnue") }
    var plafondInertie by rememberSaveable { mutableStateOf("") }
    var plafondUConnu by rememberSaveable { mutableStateOf(false) }
    var plafondUValue by rememberSaveable { mutableStateOf("") }
    val plafonds = remember { mutableStateListOf<PlafondComponent>() }

    var plancherDonneSur by rememberSaveable { mutableStateOf("") }
    var plancherType by rememberSaveable { mutableStateOf("") }
    var plancherPerimetreExt by rememberSaveable { mutableStateOf("") }
    var plancherIsolationStatus by rememberSaveable { mutableStateOf("aucune") }
    var plancherIsoInterieur by rememberSaveable { mutableStateOf(false) }
    var plancherIsoExterieur by rememberSaveable { mutableStateOf(false) }
    var plancherIsoRepartie by rememberSaveable { mutableStateOf(false) }
    var plancherIsoRupture by rememberSaveable { mutableStateOf(false) }
    var plancherRIsolant by rememberSaveable { mutableStateOf("") }
    var plancherEpaisseurIsolant by rememberSaveable { mutableStateOf("") }
    var plancherAnneeIsolation by rememberSaveable { mutableStateOf("Inconnue") }
    var plancherInertie by rememberSaveable { mutableStateOf("") }
    var plancherUConnu by rememberSaveable { mutableStateOf(false) }
    var plancherUValue by rememberSaveable { mutableStateOf("") }
    val planchers = remember { mutableStateListOf<PlancherComponent>() }

    var porteImplantation by rememberSaveable { mutableStateOf("") }
    var porteRetourIsolant by rememberSaveable { mutableStateOf(false) }
    var porteNature by rememberSaveable { mutableStateOf("") }
    var porteParoiSelectionnee by rememberSaveable { mutableStateOf("") }
    var porteSoustraireSurface by rememberSaveable { mutableStateOf(false) }
    var portePasContactParoiOpaque by rememberSaveable { mutableStateOf(false) }
    val portesList = remember { mutableStateListOf<PorteComponent>() }

    var fenetreTypeMenuiserie by rememberSaveable { mutableStateOf("") }
    var fenetreTypePose by rememberSaveable { mutableStateOf("") }
    var fenetreMateriau by rememberSaveable { mutableStateOf("") }
    var fenetreFermeture by rememberSaveable { mutableStateOf("") }
    var fenetreParoiSelectionnee by rememberSaveable { mutableStateOf("") }
    var fenetreSoustraireSurface by rememberSaveable { mutableStateOf(false) }
    var fenetreVerandaNoOpaque by rememberSaveable { mutableStateOf(false) }
    var fenetreInclinaison by rememberSaveable { mutableStateOf("") }
    var fenetreOrientation by rememberSaveable { mutableStateOf("") }
    val fenetresList = remember { mutableStateListOf<FenetreComponent>() }

    var chauffageSubTab by rememberSaveable { mutableIntStateOf(0) }
    val chauffageTabs = listOf(
        "Installation",
        "Générateur",
        "Generateur 2",
        "Rendements",
        "Commentaires",
        "Recommandations",
        "Justificatifs"
    )
    var chauffageNatureInstallation by rememberSaveable { mutableStateOf("") }
    var chauffageFiltre by rememberSaveable { mutableStateOf("Tous") }
    var chauffageGenerateur by rememberSaveable { mutableStateOf("") }
    var chauffageAutreGenerateur by rememberSaveable { mutableStateOf("") }
    var chauffageAnneeInstallation by rememberSaveable { mutableStateOf("Inconnue") }
    var chauffageAnneeEstimee by rememberSaveable { mutableStateOf(false) }
    var chauffageEmetteurs by rememberSaveable { mutableStateOf("") }
    var chauffageRendements by rememberSaveable { mutableStateOf("") }
    var chauffageCommentaires by rememberSaveable { mutableStateOf("") }
    var chauffageRecommandations by rememberSaveable { mutableStateOf("") }
    var chauffageJustificatifs by rememberSaveable { mutableStateOf("") }

    var ecsDescription by rememberSaveable { mutableStateOf("") }
    var ecsSysteme by rememberSaveable { mutableStateOf("") }
    var ecsFiltre by rememberSaveable { mutableStateOf("Tous") }
    var ecsGenerateur by rememberSaveable { mutableStateOf("") }
    var ecsAutreGenerateur by rememberSaveable { mutableStateOf("") }
    var ecsGenerateurPlaceHorsVolumeChauffe by rememberSaveable { mutableStateOf(false) }
    var ecsChaudiereMurale by rememberSaveable { mutableStateOf(false) }
    var ecsNiveauxDesservis by rememberSaveable { mutableStateOf("") }
    var ecsCoupleAvecSystemeSolaire by rememberSaveable { mutableStateOf(false) }
    var ecsAnneeInstallation by rememberSaveable { mutableStateOf("Inconnue") }
    var ecsContenanceBallon by rememberSaveable { mutableStateOf("") }

    val isEditing = editingEntryId != null
    val canSave = fullName.isNotBlank() && address.isNotBlank() && phone.isNotBlank()
    val murDraft = MurComponent(
        surface = parseNumber(murSurface),
        donneSur = murDonneSur,
        sext = parseNumber(murSext),
        sextIsolee = murSextIsolee,
        sch = parseNumber(murSch),
        schIsolee = murSchIsolee,
        isolationParoiDefautInconnu = murIsoParoiDefautInconnu,
        orientationPrincipale = OrientationPrincipale(
            nord = murNord,
            sud = murSud,
            ouest = murOuest,
            est = murEst
        ),
        typeMur = murType,
        epaisseur = murEpaisseur,
        ancienAvecEnduitIsolant = murAncienEnduitIsolant,
        doublageActive = murDoublageActive,
        doublageType = murDoublageType,
        isolationAjoutee = IsolationDetails(
            status = murIsolationStatus,
            interieur = murIsoInterieur,
            exterieur = murIsoExterieur,
            repartie = murIsoRepartie,
            rupturePontsThermiques = murIsoRupture,
            rIsolantValue = parseNumber(murRIsolant),
            epaisseurIsolantCm = parseNumber(murEpaisseurIsolant),
            anneeIsolation = murAnneeIsolation
        ),
        inertie = murInertie,
        uConnu = murUConnu,
        uValue = parseNumber(murUValue),
        imageUris = murImageUris
    )
    val murDraftHasValues = murType.isNotBlank() ||
        murDonneSur.isNotBlank() ||
        murSurface.isNotBlank() ||
        murEpaisseur.isNotBlank() ||
        murImageUris.isNotEmpty()
    val plafondDraft = PlafondComponent(
        donneSur = plafondDonneSur,
        typePlafond = plafondType,
        sext = parseNumber(plafondSext),
        isolationAjoutee = IsolationDetails(
            status = plafondIsolationStatus,
            interieur = plafondIsoInterieur,
            exterieur = plafondIsoExterieur,
            repartie = plafondIsoRepartie,
            rupturePontsThermiques = plafondIsoRupture,
            rIsolantValue = parseNumber(plafondRIsolant),
            epaisseurIsolantCm = parseNumber(plafondEpaisseurIsolant),
            anneeIsolation = plafondAnneeIsolation
        ),
        inertie = plafondInertie,
        uConnu = plafondUConnu,
        uValue = parseNumber(plafondUValue),
        imageUris = plafondImageUris
    )
    val plafondDraftHasValues = plafondType.isNotBlank() ||
        plafondDonneSur.isNotBlank() ||
        plafondSext.isNotBlank() ||
        plafondImageUris.isNotEmpty()
    val plancherDraft = PlancherComponent(
        donneSur = plancherDonneSur,
        typePlancher = plancherType,
        perimetrePlancherExt = parseNumber(plancherPerimetreExt),
        isolationAjoutee = IsolationDetails(
            status = plancherIsolationStatus,
            interieur = plancherIsoInterieur,
            exterieur = plancherIsoExterieur,
            repartie = plancherIsoRepartie,
            rupturePontsThermiques = plancherIsoRupture,
            rIsolantValue = parseNumber(plancherRIsolant),
            epaisseurIsolantCm = parseNumber(plancherEpaisseurIsolant),
            anneeIsolation = plancherAnneeIsolation
        ),
        inertie = plancherInertie,
        uConnu = plancherUConnu,
        uValue = parseNumber(plancherUValue),
        imageUris = plancherImageUris
    )
    val plancherDraftHasValues = plancherType.isNotBlank() ||
        plancherDonneSur.isNotBlank() ||
        plancherPerimetreExt.isNotBlank() ||
        plancherImageUris.isNotEmpty()
    val porteDraft = PorteComponent(
        implantation = porteImplantation,
        retourIsolant = porteRetourIsolant,
        nature = porteNature,
        paroiSelectionnee = porteParoiSelectionnee,
        soustraireSurfaceParoi = porteSoustraireSurface,
        pasEnContactParoiOpaque = portePasContactParoiOpaque,
        imageUris = porteImageUris
    )
    val porteDraftHasValues = porteNature.isNotBlank() ||
        porteImplantation.isNotBlank() ||
        porteParoiSelectionnee.isNotBlank() ||
        porteImageUris.isNotEmpty()
    val fenetreDraft = FenetreComponent(
        typeMenuiserie = fenetreTypeMenuiserie,
        typePose = fenetreTypePose,
        materiau = fenetreMateriau,
        fermetures = fenetreFermeture,
        paroiSelectionnee = fenetreParoiSelectionnee,
        soustraireSurfaceParoi = fenetreSoustraireSurface,
        verandaOuPasContactOpaque = fenetreVerandaNoOpaque,
        inclinaison = fenetreInclinaison,
        orientation = fenetreOrientation,
        imageUris = fenetreImageUris
    )
    val fenetreDraftHasValues = fenetreTypeMenuiserie.isNotBlank() ||
        fenetreParoiSelectionnee.isNotBlank() ||
        fenetreOrientation.isNotBlank() ||
        fenetreImageUris.isNotEmpty()

    val paroiOptions = buildList {
        add("Sélectionner le mur ou le plafond sur lequel est positionné la porte/fenêtre")
        murs.forEachIndexed { index, mur ->
            add(
                "Mur ${index + 1} (${orientationLabel(
                    mur.orientationPrincipale.nord,
                    mur.orientationPrincipale.sud,
                    mur.orientationPrincipale.est,
                    mur.orientationPrincipale.ouest
                )}): ${mur.typeMur.ifBlank { "(inconnu)" }} donnant sur ${mur.donneSur.ifBlank { "(inconnu)" }}"
            )
        }
        if (murs.isEmpty() && murDraftHasValues) {
            add("Mur en cours: ${murType.ifBlank { "(inconnu)" }} donnant sur ${murDonneSur.ifBlank { "(inconnu)" }}")
        }
        if (plafonds.isNotEmpty()) {
            plafonds.forEachIndexed { index, plafond ->
                add("Plafond ${index + 1}: ${plafond.typePlafond.ifBlank { "(inconnu)" }} donnant sur ${plafond.donneSur.ifBlank { "(inconnu)" }}")
            }
        } else if (plafondDraftHasValues) {
            add("Plafond: $plafondType donnant sur ${plafondDonneSur.ifBlank { "(inconnu)" }}")
        }
        if (planchers.isNotEmpty()) {
            planchers.forEachIndexed { index, plancher ->
                add("Plancher ${index + 1}: ${plancher.typePlancher.ifBlank { "(inconnu)" }} donnant sur ${plancher.donneSur.ifBlank { "(inconnu)" }}")
            }
        } else if (plancherDraftHasValues) {
            add("Plancher: $plancherType donnant sur ${plancherDonneSur.ifBlank { "(inconnu)" }}")
        }
    }

    val generateurOptions = generateurOptionsForFilter(chauffageFiltre)
    val chauffageEmetteurSelectOptions = if (chauffageEmetteurs.isNotBlank() && chauffageEmetteurs !in chauffageEmetteurOptions) {
        chauffageEmetteurOptions + chauffageEmetteurs
    } else {
        chauffageEmetteurOptions
    }
    val ecsGenerateurFilteredOptions = ecsGenerateurOptionsForFilter(ecsFiltre)

    val context = LocalContext.current
    val updateUris: (List<String>, List<Uri>) -> List<String> = { current, uris ->
        val resolver = context.contentResolver
        uris.forEach { uri ->
            runCatching {
                resolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
        }
        (current + uris.map { it.toString() }).distinct()
    }
    val resolveDisplayName: (Uri) -> String = { uri ->
        val resolver = context.contentResolver
        val fallback = uri.lastPathSegment?.substringAfterLast('/') ?: "document"
        runCatching {
            resolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
                val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (idx >= 0 && cursor.moveToFirst()) {
                    cursor.getString(idx).orEmpty().ifBlank { fallback }
                } else {
                    fallback
                }
            } ?: fallback
        }.getOrDefault(fallback)
    }
    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenMultipleDocuments()
    ) { uris: List<Uri> ->
        selectedImageUris = updateUris(selectedImageUris, uris)
    }
    val murImagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenMultipleDocuments()
    ) { uris: List<Uri> ->
        murImageUris = updateUris(murImageUris, uris)
    }
    val plafondImagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenMultipleDocuments()
    ) { uris: List<Uri> ->
        plafondImageUris = updateUris(plafondImageUris, uris)
    }
    val plancherImagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenMultipleDocuments()
    ) { uris: List<Uri> ->
        plancherImageUris = updateUris(plancherImageUris, uris)
    }
    val porteImagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenMultipleDocuments()
    ) { uris: List<Uri> ->
        porteImageUris = updateUris(porteImageUris, uris)
    }
    val fenetreImagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenMultipleDocuments()
    ) { uris: List<Uri> ->
        fenetreImageUris = updateUris(fenetreImageUris, uris)
    }
    val chauffageImagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenMultipleDocuments()
    ) { uris: List<Uri> ->
        chauffageImageUris = updateUris(chauffageImageUris, uris)
    }
    val ecsImagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenMultipleDocuments()
    ) { uris: List<Uri> ->
        ecsImageUris = updateUris(ecsImageUris, uris)
    }
    val invoicePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            invoiceFileUri = uri.toString()
            invoiceFileName = resolveDisplayName(uri)
            invoiceMimeType = context.contentResolver.getType(uri).orEmpty()
            invoiceDataUrl = ""
        }
    }
    val contractPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            contractFileUri = uri.toString()
            contractFileName = resolveDisplayName(uri)
            contractMimeType = context.contentResolver.getType(uri).orEmpty()
            contractDataUrl = ""
        }
    }

    val selectedEntry = selectedEntryId?.let { id ->
        uiState.entries.firstOrNull { it.id == id }
    }

    val resetForm: () -> Unit = {
        editingEntryId = null
        editingEntryCreatedAt = null
        visitDate = ""
        rendezVousDate = ""
        contractDate = ""
        contractFileName = ""
        contractFileUri = ""
        contractDataUrl = ""
        contractMimeType = ""
        fullName = ""
        phone = ""
        address = ""
        email = ""
        associatedClientName = ""
        invoiceAmount = ""
        invoiceFileName = ""
        invoiceFileUri = ""
        invoiceDataUrl = ""
        invoiceMimeType = ""
        householdFiscalResources = ""
        householdPeopleCount = ""
        constructionYear = ""
        propertyStatus = "occupant"
        habitableSurface = ""
        heatedSurface = ""
        levelsCount = ""
        selectedImageUris = emptyList()
        murImageUris = emptyList()
        plafondImageUris = emptyList()
        plancherImageUris = emptyList()
        porteImageUris = emptyList()
        fenetreImageUris = emptyList()
        chauffageImageUris = emptyList()
        ecsImageUris = emptyList()

        tabIndex = 0

        murSurface = ""
        murDonneSur = ""
        murSext = ""
        murSextIsolee = false
        murSch = ""
        murSchIsolee = false
        murIsoParoiDefautInconnu = false
        murNord = false
        murSud = false
        murOuest = false
        murEst = false
        murType = ""
        murEpaisseur = ""
        murAncienEnduitIsolant = false
        murDoublageActive = false
        murDoublageType = ""
        murIsolationStatus = "aucune"
        murIsoInterieur = false
        murIsoExterieur = false
        murIsoRepartie = false
        murIsoRupture = false
        murRIsolant = ""
        murEpaisseurIsolant = ""
        murAnneeIsolation = "Inconnue"
        murInertie = ""
        murUConnu = false
        murUValue = ""
        murs.clear()

        plafondDonneSur = ""
        plafondType = ""
        plafondSext = ""
        plafondIsolationStatus = "aucune"
        plafondIsoInterieur = false
        plafondIsoExterieur = false
        plafondIsoRepartie = false
        plafondIsoRupture = false
        plafondRIsolant = ""
        plafondEpaisseurIsolant = ""
        plafondAnneeIsolation = "Inconnue"
        plafondInertie = ""
        plafondUConnu = false
        plafondUValue = ""
        plafonds.clear()

        plancherDonneSur = ""
        plancherType = ""
        plancherPerimetreExt = ""
        plancherIsolationStatus = "aucune"
        plancherIsoInterieur = false
        plancherIsoExterieur = false
        plancherIsoRepartie = false
        plancherIsoRupture = false
        plancherRIsolant = ""
        plancherEpaisseurIsolant = ""
        plancherAnneeIsolation = "Inconnue"
        plancherInertie = ""
        plancherUConnu = false
        plancherUValue = ""
        planchers.clear()

        porteImplantation = ""
        porteRetourIsolant = false
        porteNature = ""
        porteParoiSelectionnee = ""
        porteSoustraireSurface = false
        portePasContactParoiOpaque = false
        portesList.clear()

        fenetreTypeMenuiserie = ""
        fenetreTypePose = ""
        fenetreMateriau = ""
        fenetreFermeture = ""
        fenetreParoiSelectionnee = ""
        fenetreSoustraireSurface = false
        fenetreVerandaNoOpaque = false
        fenetreInclinaison = ""
        fenetreOrientation = ""
        fenetresList.clear()

        chauffageSubTab = 0
        chauffageNatureInstallation = ""
        chauffageFiltre = "Tous"
        chauffageGenerateur = ""
        chauffageAutreGenerateur = ""
        chauffageAnneeInstallation = "Inconnue"
        chauffageAnneeEstimee = false
        chauffageEmetteurs = ""
        chauffageRendements = ""
        chauffageCommentaires = ""
        chauffageRecommandations = ""
        chauffageJustificatifs = ""

        ecsDescription = ""
        ecsSysteme = ""
        ecsFiltre = "Tous"
        ecsGenerateur = ""
        ecsAutreGenerateur = ""
        ecsGenerateurPlaceHorsVolumeChauffe = false
        ecsChaudiereMurale = false
        ecsNiveauxDesservis = ""
        ecsCoupleAvecSystemeSolaire = false
        ecsAnneeInstallation = "Inconnue"
        ecsContenanceBallon = ""
    }

    val loadEntryIntoForm: (AuditEntry) -> Unit = { entry ->
        resetForm()
        editingEntryId = entry.id
        editingEntryCreatedAt = entry.createdAt
        selectedEntryId = entry.id

        visitDate = entry.visitDate
        rendezVousDate = entry.rendezVousDate
        contractDate = entry.contractDate
        contractFileName = entry.contractFileName
        contractFileUri = entry.contractFileUri
        contractDataUrl = entry.contractDataUrl
        contractMimeType = entry.contractMimeType
        fullName = entry.fullName
        phone = entry.phone
        address = entry.address
        email = entry.email
        associatedClientName = entry.associatedClientName
        invoiceAmount = formatInputNumber(entry.invoiceAmount)
        invoiceFileName = entry.invoiceFileName
        invoiceFileUri = entry.invoiceFileUri
        invoiceDataUrl = entry.invoiceDataUrl
        invoiceMimeType = entry.invoiceMimeType
        householdFiscalResources = entry.householdFiscalResources
        householdPeopleCount = entry.householdPeopleCount
        constructionYear = entry.constructionYear
        propertyStatus = entry.propertyStatus.ifBlank { "occupant" }
        habitableSurface = formatInputNumber(entry.habitableSurface)
        heatedSurface = formatInputNumber(entry.heatedSurface)
        levelsCount = formatInputNumber(entry.levelsCount)
        selectedImageUris = entry.imageUris

        val loadedWalls = when {
            entry.buildingComponents.murs.isNotEmpty() -> entry.buildingComponents.murs
            entry.buildingComponents.mur != MurComponent() -> listOf(entry.buildingComponents.mur)
            else -> emptyList()
        }
        if (loadedWalls.size == 1) {
            val wall = loadedWalls.first()
            murSurface = formatInputNumber(wall.surface)
            murDonneSur = wall.donneSur
            murSext = formatInputNumber(wall.sext)
            murSextIsolee = wall.sextIsolee
            murSch = formatInputNumber(wall.sch)
            murSchIsolee = wall.schIsolee
            murIsoParoiDefautInconnu = wall.isolationParoiDefautInconnu
            murNord = wall.orientationPrincipale.nord
            murSud = wall.orientationPrincipale.sud
            murOuest = wall.orientationPrincipale.ouest
            murEst = wall.orientationPrincipale.est
            murType = wall.typeMur
            murEpaisseur = wall.epaisseur
            murAncienEnduitIsolant = wall.ancienAvecEnduitIsolant
            murDoublageActive = wall.doublageActive
            murDoublageType = wall.doublageType
            murIsolationStatus = wall.isolationAjoutee.status
            murIsoInterieur = wall.isolationAjoutee.interieur
            murIsoExterieur = wall.isolationAjoutee.exterieur
            murIsoRepartie = wall.isolationAjoutee.repartie
            murIsoRupture = wall.isolationAjoutee.rupturePontsThermiques
            murRIsolant = formatInputNumber(wall.isolationAjoutee.rIsolantValue)
            murEpaisseurIsolant = formatInputNumber(wall.isolationAjoutee.epaisseurIsolantCm)
            murAnneeIsolation = wall.isolationAjoutee.anneeIsolation
            murInertie = wall.inertie
            murUConnu = wall.uConnu
            murUValue = formatInputNumber(wall.uValue)
            murImageUris = wall.imageUris
        } else {
            murs.clear()
            murs.addAll(loadedWalls)
        }

        val loadedPlafonds = when {
            entry.buildingComponents.plafonds.isNotEmpty() -> entry.buildingComponents.plafonds
            entry.buildingComponents.plafond != PlafondComponent() -> listOf(entry.buildingComponents.plafond)
            else -> emptyList()
        }
        if (loadedPlafonds.size == 1) {
            val plafond = loadedPlafonds.first()
            plafondDonneSur = plafond.donneSur
            plafondType = plafond.typePlafond
            plafondSext = formatInputNumber(plafond.sext)
            plafondIsolationStatus = plafond.isolationAjoutee.status
            plafondIsoInterieur = plafond.isolationAjoutee.interieur
            plafondIsoExterieur = plafond.isolationAjoutee.exterieur
            plafondIsoRepartie = plafond.isolationAjoutee.repartie
            plafondIsoRupture = plafond.isolationAjoutee.rupturePontsThermiques
            plafondRIsolant = formatInputNumber(plafond.isolationAjoutee.rIsolantValue)
            plafondEpaisseurIsolant = formatInputNumber(plafond.isolationAjoutee.epaisseurIsolantCm)
            plafondAnneeIsolation = plafond.isolationAjoutee.anneeIsolation
            plafondInertie = plafond.inertie
            plafondUConnu = plafond.uConnu
            plafondUValue = formatInputNumber(plafond.uValue)
            plafondImageUris = plafond.imageUris
        } else {
            plafonds.clear()
            plafonds.addAll(loadedPlafonds)
        }

        val loadedPlanchers = when {
            entry.buildingComponents.planchers.isNotEmpty() -> entry.buildingComponents.planchers
            entry.buildingComponents.plancher != PlancherComponent() -> listOf(entry.buildingComponents.plancher)
            else -> emptyList()
        }
        if (loadedPlanchers.size == 1) {
            val plancher = loadedPlanchers.first()
            plancherDonneSur = plancher.donneSur
            plancherType = plancher.typePlancher
            plancherPerimetreExt = formatInputNumber(plancher.perimetrePlancherExt)
            plancherIsolationStatus = plancher.isolationAjoutee.status
            plancherIsoInterieur = plancher.isolationAjoutee.interieur
            plancherIsoExterieur = plancher.isolationAjoutee.exterieur
            plancherIsoRepartie = plancher.isolationAjoutee.repartie
            plancherIsoRupture = plancher.isolationAjoutee.rupturePontsThermiques
            plancherRIsolant = formatInputNumber(plancher.isolationAjoutee.rIsolantValue)
            plancherEpaisseurIsolant = formatInputNumber(plancher.isolationAjoutee.epaisseurIsolantCm)
            plancherAnneeIsolation = plancher.isolationAjoutee.anneeIsolation
            plancherInertie = plancher.inertie
            plancherUConnu = plancher.uConnu
            plancherUValue = formatInputNumber(plancher.uValue)
            plancherImageUris = plancher.imageUris
        } else {
            planchers.clear()
            planchers.addAll(loadedPlanchers)
        }

        val loadedDoors = when {
            entry.buildingComponents.portes.isNotEmpty() -> entry.buildingComponents.portes
            entry.buildingComponents.porte != PorteComponent() -> listOf(entry.buildingComponents.porte)
            else -> emptyList()
        }
        if (loadedDoors.size == 1) {
            val door = loadedDoors.first()
            porteImplantation = door.implantation
            porteRetourIsolant = door.retourIsolant
            porteNature = door.nature
            porteParoiSelectionnee = door.paroiSelectionnee
            porteSoustraireSurface = door.soustraireSurfaceParoi
            portePasContactParoiOpaque = door.pasEnContactParoiOpaque
            porteImageUris = door.imageUris
        } else {
            portesList.clear()
            portesList.addAll(loadedDoors)
        }

        val loadedWindows = when {
            entry.buildingComponents.fenetresList.isNotEmpty() -> entry.buildingComponents.fenetresList
            entry.buildingComponents.fenetres != FenetreComponent() -> listOf(entry.buildingComponents.fenetres)
            else -> emptyList()
        }
        if (loadedWindows.size == 1) {
            val window = loadedWindows.first()
            fenetreTypeMenuiserie = window.typeMenuiserie
            fenetreTypePose = window.typePose
            fenetreMateriau = window.materiau
            fenetreFermeture = window.fermetures
            fenetreParoiSelectionnee = window.paroiSelectionnee
            fenetreSoustraireSurface = window.soustraireSurfaceParoi
            fenetreVerandaNoOpaque = window.verandaOuPasContactOpaque
            fenetreInclinaison = window.inclinaison
            fenetreOrientation = window.orientation
            fenetreImageUris = window.imageUris
        } else {
            fenetresList.clear()
            fenetresList.addAll(loadedWindows)
        }

        val chauffage = entry.buildingComponents.chauffage
        chauffageNatureInstallation = chauffage.natureInstallation
        chauffageFiltre = chauffage.filtreGenerateur
        chauffageGenerateur = chauffage.generateur
        chauffageAutreGenerateur = chauffage.autreGenerateur
        chauffageAnneeInstallation = chauffage.anneeInstallation
        chauffageAnneeEstimee = chauffage.anneeEstimee
        chauffageEmetteurs = chauffage.emetteurs
        chauffageRendements = chauffage.rendements
        chauffageCommentaires = chauffage.commentaires
        chauffageRecommandations = chauffage.recommandations
        chauffageJustificatifs = chauffage.justificatifs
        chauffageImageUris = chauffage.imageUris

        val ecs = entry.buildingComponents.ecs
        val ecsSystemeLoaded = ecs.systeme.ifBlank { ecs.type.ifBlank { entry.ecsType } }
        val hasEcsComponentValues = ecs.description.isNotBlank() ||
            ecsSystemeLoaded.isNotBlank() ||
            ecs.filtreGenerateur.isNotBlank() ||
            ecs.generateur.isNotBlank() ||
            ecs.autreGenerateur.isNotBlank() ||
            ecs.generateurPlaceHorsVolumeChauffe ||
            ecs.chaudiereMurale ||
            ecs.niveauxDesservis != null ||
            ecs.coupleAvecSystemeSolaire ||
            ecs.anneeInstallation.isNotBlank() && ecs.anneeInstallation != "Inconnue" ||
            ecs.contenanceBallon.isNotBlank() ||
            ecs.imageUris.isNotEmpty()
        if (hasEcsComponentValues) {
            ecsDescription = ecs.description
            ecsSysteme = ecsSystemeLoaded
            ecsFiltre = ecs.filtreGenerateur.ifBlank { "Tous" }
            val ecsFilterOptions = ecsGenerateurOptionsForFilter(ecsFiltre)
            if (ecs.generateur.isNotBlank() && ecs.generateur !in ecsFilterOptions) {
                ecsGenerateur = "Autre (saisie manuelle)"
                ecsAutreGenerateur = ecs.autreGenerateur.ifBlank { ecs.generateur }
            } else {
                ecsGenerateur = ecs.generateur
                ecsAutreGenerateur = ecs.autreGenerateur
            }
            ecsGenerateurPlaceHorsVolumeChauffe = ecs.generateurPlaceHorsVolumeChauffe
            ecsChaudiereMurale = ecs.chaudiereMurale
            ecsNiveauxDesservis = formatInputNumber(ecs.niveauxDesservis)
            ecsCoupleAvecSystemeSolaire = ecs.coupleAvecSystemeSolaire
            ecsAnneeInstallation = ecs.anneeInstallation.ifBlank { "Inconnue" }
            ecsContenanceBallon = ecs.contenanceBallon
            ecsImageUris = ecs.imageUris
        } else {
            ecsDescription = ""
            ecsSysteme = entry.ecsType
            ecsFiltre = "Tous"
            ecsGenerateur = ""
            ecsAutreGenerateur = ""
            ecsGenerateurPlaceHorsVolumeChauffe = false
            ecsChaudiereMurale = false
            ecsNiveauxDesservis = ""
            ecsCoupleAvecSystemeSolaire = false
            ecsAnneeInstallation = entry.ecsYear.ifBlank { "Inconnue" }
            ecsContenanceBallon = entry.ecsVolume
            ecsImageUris = emptyList()
        }
    }

    val currentScreen = runCatching { HomeScreen.valueOf(currentScreenName) }.getOrElse { HomeScreen.MENU }
    BackHandler(enabled = currentScreen != HomeScreen.MENU) {
        if (currentScreen == HomeScreen.FORM) {
            resetForm()
        } else {
            selectedEntryId = null
        }
        currentScreenName = HomeScreen.MENU.name
    }
    when (currentScreen) {
        HomeScreen.MENU -> {
            EntryMenuScreen(
                uiState = uiState,
                onNewHouse = {
                    resetForm()
                    currentScreenName = HomeScreen.FORM.name
                },
                onOpenEntry = { entry ->
                    selectedEntryId = entry.id
                    currentScreenName = HomeScreen.DETAIL.name
                },
                onEditEntry = { entry ->
                    loadEntryIntoForm(entry)
                    currentScreenName = HomeScreen.FORM.name
                },
                onDismissMessage = viewModel::dismissMessage,
                currentUserName = uiState.currentUserName,
                currentUserEmail = uiState.currentUserEmail,
                onLogout = {
                    resetForm()
                    selectedEntryId = null
                    currentScreenName = HomeScreen.MENU.name
                    viewModel.logout()
                }
            )
            return
        }

        HomeScreen.DETAIL -> {
            if (selectedEntry != null) {
                EntryDetailScreen(
                    entry = selectedEntry,
                    auditState = uiState.auditByEntryId[selectedEntry.id],
                    onRefreshAudit = { forceRefresh ->
                        viewModel.loadAuditReport(selectedEntry.id, forceRefresh = forceRefresh)
                    },
                    onBack = { currentScreenName = HomeScreen.MENU.name },
                    onEdit = {
                        loadEntryIntoForm(selectedEntry)
                        currentScreenName = HomeScreen.FORM.name
                    }
                )
            } else {
                EntryMenuScreen(
                    uiState = uiState,
                    onNewHouse = {
                        resetForm()
                        currentScreenName = HomeScreen.FORM.name
                    },
                    onOpenEntry = { entry ->
                        selectedEntryId = entry.id
                        currentScreenName = HomeScreen.DETAIL.name
                    },
                    onEditEntry = { entry ->
                        loadEntryIntoForm(entry)
                        currentScreenName = HomeScreen.FORM.name
                    },
                    onDismissMessage = viewModel::dismissMessage,
                    currentUserName = uiState.currentUserName,
                    currentUserEmail = uiState.currentUserEmail,
                    onLogout = {
                        resetForm()
                        selectedEntryId = null
                        currentScreenName = HomeScreen.MENU.name
                        viewModel.logout()
                    }
                )
            }
            return
        }

        HomeScreen.FORM -> Unit
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFFEEF4FF), Color(0xFFF5FBF8), Color(0xFFFFF8F0))
                )
            )
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 20.dp, bottom = 36.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                HeaderCard(
                    eyebrow = "Sous-menu saisie",
                    title = if (isEditing) "Edition du logement" else "Nouveau logement",
                    subtitle = "Parcours guidé des sections bâtiment pour produire un dossier complet.",
                    stats = listOf(
                        "Mode" to if (isEditing) "Edition" else "Nouveau",
                        "Section active" to tabs[tabIndex],
                        "Prêt à sauver" to if (canSave) "Oui" else "Non"
                    )
                )
            }

            item {
                SectionCard("Actions rapides") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        MenuTileButton(
                            title = "Retour au menu",
                            subtitle = "Fermer la saisie et revenir au tableau de bord.",
                            kicker = "Navigation",
                            onClick = {
                                resetForm()
                                currentScreenName = HomeScreen.MENU.name
                            },
                            modifier = Modifier.weight(1f)
                        )
                        MenuTileButton(
                            title = if (isEditing) "Mettre à jour" else "Sauvegarder",
                            subtitle = if (uiState.isSaving) "Enregistrement en cours..." else "Valider l'entrée en base.",
                            kicker = "Enregistrement",
                            onClick = {
                                val mursToSave = if (murs.isNotEmpty()) {
                                    murs.toList()
                                } else if (murDraftHasValues) {
                                    listOf(murDraft)
                                } else {
                                    emptyList()
                                }
                                val portesToSave = if (portesList.isNotEmpty()) {
                                    portesList.toList()
                                } else if (porteDraftHasValues) {
                                    listOf(porteDraft)
                                } else {
                                    emptyList()
                                }
                                val fenetresToSave = if (fenetresList.isNotEmpty()) {
                                    fenetresList.toList()
                                } else if (fenetreDraftHasValues) {
                                    listOf(fenetreDraft)
                                } else {
                                    emptyList()
                                }
                                val plafondsToSave = if (plafonds.isNotEmpty()) {
                                    plafonds.toList()
                                } else if (plafondDraftHasValues) {
                                    listOf(plafondDraft)
                                } else {
                                    emptyList()
                                }
                                val planchersToSave = if (planchers.isNotEmpty()) {
                                    planchers.toList()
                                } else if (plancherDraftHasValues) {
                                    listOf(plancherDraft)
                                } else {
                                    emptyList()
                                }
                                val ecsGenerateurFinal = if (ecsGenerateur == "Autre (saisie manuelle)") {
                                    ecsAutreGenerateur.trim()
                                } else {
                                    ecsGenerateur.trim()
                                }

                                val draftEntry = AuditEntry(
                                    visitDate = visitDate.trim(),
                                    rendezVousDate = "",
                                    contractDate = contractDate.trim(),
                                    contractFileName = contractFileName.trim(),
                                    contractFileUri = contractFileUri.trim(),
                                    contractDataUrl = contractDataUrl,
                                    contractMimeType = contractMimeType,
                                    fullName = fullName.trim(),
                                    phone = phone.trim(),
                                    address = address.trim(),
                                    email = email.trim(),
                                    associatedClientName = associatedClientName.trim(),
                                    invoiceAmount = parseNumber(invoiceAmount),
                                    invoiceFileName = invoiceFileName.trim(),
                                    invoiceFileUri = invoiceFileUri.trim(),
                                    invoiceDataUrl = invoiceDataUrl,
                                    invoiceMimeType = invoiceMimeType,
                                    ecsType = ecsSysteme.trim(),
                                    ecsYear = ecsAnneeInstallation,
                                    ecsVolume = ecsContenanceBallon.trim(),
                                    householdFiscalResources = householdFiscalResources.trim(),
                                    householdPeopleCount = householdPeopleCount.trim(),
                                    constructionYear = constructionYear.trim(),
                                    propertyStatus = propertyStatus,
                                    habitableSurface = parseNumber(habitableSurface),
                                    heatedSurface = parseNumber(heatedSurface),
                                    levelsCount = parseNumber(levelsCount),
                                    imageUris = selectedImageUris,
                                    buildingComponents = BuildingComponents(
                                        mur = mursToSave.firstOrNull() ?: MurComponent(),
                                        murs = mursToSave,
                                        plafond = plafondsToSave.firstOrNull() ?: PlafondComponent(),
                                        plafonds = plafondsToSave,
                                        plancher = planchersToSave.firstOrNull() ?: PlancherComponent(),
                                        planchers = planchersToSave,
                                        porte = portesToSave.firstOrNull() ?: PorteComponent(),
                                        portes = portesToSave,
                                        fenetres = fenetresToSave.firstOrNull() ?: FenetreComponent(),
                                        fenetresList = fenetresToSave,
                                        chauffage = ChauffageComponent(
                                            natureInstallation = chauffageNatureInstallation,
                                            filtreGenerateur = chauffageFiltre,
                                            generateur = chauffageGenerateur,
                                            autreGenerateur = chauffageAutreGenerateur.trim(),
                                            anneeInstallation = chauffageAnneeInstallation,
                                            anneeEstimee = chauffageAnneeEstimee,
                                            emetteurs = chauffageEmetteurs.trim(),
                                            rendements = chauffageRendements.trim(),
                                            commentaires = chauffageCommentaires.trim(),
                                            recommandations = chauffageRecommandations.trim(),
                                            justificatifs = chauffageJustificatifs.trim(),
                                            imageUris = chauffageImageUris
                                        ),
                                        ecs = EcsComponent(
                                            description = ecsDescription.trim(),
                                            systeme = ecsSysteme.trim(),
                                            type = ecsSysteme.trim(),
                                            filtreGenerateur = ecsFiltre,
                                            generateur = ecsGenerateurFinal,
                                            autreGenerateur = ecsAutreGenerateur.trim(),
                                            energie = "",
                                            generateurPlaceHorsVolumeChauffe = ecsGenerateurPlaceHorsVolumeChauffe,
                                            chaudiereMurale = ecsChaudiereMurale,
                                            niveauxDesservis = parseNumber(ecsNiveauxDesservis),
                                            coupleAvecSystemeSolaire = ecsCoupleAvecSystemeSolaire,
                                            anneeInstallation = ecsAnneeInstallation,
                                            contenanceBallon = ecsContenanceBallon.trim(),
                                            imageUris = ecsImageUris
                                        )
                                    )
                                )
                                val entry = if (editingEntryId != null) {
                                    draftEntry.copy(
                                        id = editingEntryId!!,
                                        createdAt = editingEntryCreatedAt ?: draftEntry.createdAt
                                    )
                                } else {
                                    draftEntry
                                }
                                viewModel.saveEntry(entry, isEdit = isEditing)
                                currentScreenName = HomeScreen.MENU.name
                                resetForm()
                            },
                            enabled = canSave && !uiState.isSaving,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            item {
                SectionCard("Connexion serveur") {
                    AuditTextField(
                        label = "IP serveur",
                        value = uiState.serverHost,
                        onValueChange = viewModel::updateServerHost
                    )
                    AuditTextField(
                        label = "Port serveur",
                        value = uiState.serverPort,
                        onValueChange = viewModel::updateServerPort,
                        keyboardType = KeyboardType.Number
                    )
                    AuditTextField(
                        label = "Path API (ex: /audit)",
                        value = uiState.serverPath,
                        onValueChange = viewModel::updateServerPath
                    )
                }
            }

            item {
                SectionCard("Sous-menu du formulaire") {
                    ScrollableTabRow(selectedTabIndex = tabIndex) {
                        tabs.forEachIndexed { index, title ->
                            Tab(selected = tabIndex == index, onClick = { tabIndex = index }, text = { Text(title) })
                        }
                    }
                }
            }

            when (tabIndex) {
                0 -> item {
                    SectionCard("Informations bâtiment") {
                        DatePickerField("Date de la visite", visitDate) { visitDate = it }
                        DatePickerField("Date du contrat", contractDate) { contractDate = it }
                        AuditTextField("Nom et Prénom", fullName, { fullName = it })
                        AuditTextField("Téléphone", phone, { phone = it }, KeyboardType.Phone)
                        AuditTextField("Adresse", address, { address = it })
                        AuditTextField("E-mail", email, { email = it }, KeyboardType.Email)
                        AuditTextField("Apporteur d'affaire", associatedClientName, { associatedClientName = it })
                        AuditTextField("Montant de la facture", invoiceAmount, { invoiceAmount = it }, KeyboardType.Decimal)
                        AuditTextField("Ressources fiscales du foyer", householdFiscalResources, { householdFiscalResources = it })
                        AuditTextField("Nombre de personne dans le foyer", householdPeopleCount, { householdPeopleCount = it }, KeyboardType.Number)
                        AuditTextField("Année de construction", constructionYear, { constructionYear = it }, KeyboardType.Number)
                        ChoiceChips("Propriété", listOf("occupant", "bailleur"), propertyStatus) { propertyStatus = it }
                        AuditTextField("Surface habitable", habitableSurface, { habitableSurface = it }, KeyboardType.Number)
                        AuditTextField("Surface chauffée", heatedSurface, { heatedSurface = it }, KeyboardType.Number)
                        AuditTextField("Nombre des niveaux", levelsCount, { levelsCount = it }, KeyboardType.Number)

                        Text("Sous-menu administratif - Facture", fontWeight = FontWeight.SemiBold)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = { invoicePickerLauncher.launch(arrayOf("application/pdf", "image/*")) },
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text("Ajouter la facture")
                            }
                            if (invoiceFileUri.isNotBlank() || invoiceDataUrl.isNotBlank()) {
                                Button(
                                    onClick = {
                                        openDocument(
                                            context,
                                            invoiceFileUri.ifBlank { invoiceDataUrl },
                                            invoiceMimeType,
                                            "Impossible d'ouvrir la facture."
                                        )
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = Color(0xFFEFF5FB),
                                        contentColor = Color(0xFF1D4F70)
                                    ),
                                    border = BorderStroke(1.dp, Color(0xFFCAD8E5))
                                ) {
                                    Text("Ouvrir la facture")
                                }
                            }
                            if (invoiceFileUri.isNotBlank() || invoiceDataUrl.isNotBlank()) {
                                Button(
                                    onClick = {
                                        invoiceFileName = ""
                                        invoiceFileUri = ""
                                        invoiceDataUrl = ""
                                        invoiceMimeType = ""
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFCE7E7), contentColor = Color(0xFF7E2F2F)),
                                    border = BorderStroke(1.dp, Color(0xFFE8B9B9))
                                ) {
                                    Text("Retirer")
                                }
                            }
                        }
                        Text(
                            if (invoiceFileName.isNotBlank()) "Facture sélectionnée: $invoiceFileName" else "Aucune facture sélectionnée.",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF4E6670)
                        )

                        Text("Sous-menu administratif - Contrat", fontWeight = FontWeight.SemiBold)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = { contractPickerLauncher.launch(arrayOf("application/pdf", "image/*")) },
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text("Ajouter le contrat")
                            }
                            if (contractFileUri.isNotBlank() || contractDataUrl.isNotBlank()) {
                                Button(
                                    onClick = {
                                        openDocument(
                                            context,
                                            contractFileUri.ifBlank { contractDataUrl },
                                            contractMimeType,
                                            "Impossible d'ouvrir le contrat."
                                        )
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = Color(0xFFEFF5FB),
                                        contentColor = Color(0xFF1D4F70)
                                    ),
                                    border = BorderStroke(1.dp, Color(0xFFCAD8E5))
                                ) {
                                    Text("Ouvrir le contrat")
                                }
                            }
                            if (contractFileUri.isNotBlank() || contractDataUrl.isNotBlank()) {
                                Button(
                                    onClick = {
                                        contractFileName = ""
                                        contractFileUri = ""
                                        contractDataUrl = ""
                                        contractMimeType = ""
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFCE7E7), contentColor = Color(0xFF7E2F2F)),
                                    border = BorderStroke(1.dp, Color(0xFFE8B9B9))
                                ) {
                                    Text("Retirer")
                                }
                            }
                        }
                        Text(
                            if (contractFileName.isNotBlank()) "Contrat sélectionné: $contractFileName" else "Aucun contrat sélectionné.",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF4E6670)
                        )

                        Text("Photos de la maison", fontWeight = FontWeight.Medium)
                        Button(
                            onClick = { imagePickerLauncher.launch(arrayOf("image/*")) },
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Ajouter des photos")
                        }
                        Text("Photos sélectionnées: ${selectedImageUris.size}")
                        selectedImageUris.forEachIndexed { index, uriString ->
                            ElevatedCard(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.elevatedCardColors(containerColor = Color(0xFFF8FBFF))
                            ) {
                                Column(
                                    modifier = Modifier.padding(10.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    AsyncImage(
                                        model = Uri.parse(uriString),
                                        contentDescription = "Photo maison ${index + 1}",
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(180.dp)
                                            .clip(RoundedCornerShape(10.dp)),
                                        contentScale = ContentScale.Crop
                                    )
                                    Button(onClick = {
                                        selectedImageUris = selectedImageUris.toMutableList().also { it.removeAt(index) }
                                    }) {
                                        Text("Retirer")
                                    }
                                }
                            }
                        }
                    }
                }

                1 -> item {
                    SectionCard("Mur") {
                        AuditTextField("Surface", murSurface, { murSurface = it }, KeyboardType.Decimal)
                        ListSelector("Le mur donne sur", wallFacingOptions, murDonneSur) { murDonneSur = it }
                        AuditTextField("Sext", murSext, { murSext = it }, KeyboardType.Decimal)
                        CheckmarkField("Sext isolée", murSextIsolee) { murSextIsolee = it }
                        AuditTextField("Sch", murSch, { murSch = it }, KeyboardType.Decimal)
                        CheckmarkField("Sch isolée", murSchIsolee) { murSchIsolee = it }
                        CheckmarkField("Etat d'isolation des parois prises par défaut car inconnu", murIsoParoiDefautInconnu) { murIsoParoiDefautInconnu = it }

                        Text("Orientation principale", fontWeight = FontWeight.Medium)
                        CheckmarkField("Nord", murNord) { murNord = it }
                        CheckmarkField("Sud", murSud) { murSud = it }
                        CheckmarkField("Ouest", murOuest) { murOuest = it }
                        CheckmarkField("Est", murEst) { murEst = it }

                        ListSelector("Type de mur", wallTypeOptions, murType) { murType = it }
                        ListSelector("Épaisseur", wallThicknessOptions, murEpaisseur) { murEpaisseur = it }
                        CheckmarkField("Ancien avec enduit isolant", murAncienEnduitIsolant) { murAncienEnduitIsolant = it }

                        CheckmarkField("Doublage", murDoublageActive) {
                            murDoublageActive = it
                            if (!it) murDoublageType = ""
                        }
                        if (murDoublageActive) {
                            RadioGroupField("Type de doublage", doublageOptions, murDoublageType) { murDoublageType = it }
                        }

                        RadioGroupField("Isolation ajoutée", isolationStatusOptions, murIsolationStatus) {
                            murIsolationStatus = it
                            if (it == "aucune") {
                                murIsoInterieur = false
                                murIsoExterieur = false
                                murIsoRepartie = false
                                murIsoRupture = false
                                murRIsolant = ""
                                murEpaisseurIsolant = ""
                                murAnneeIsolation = "Inconnue"
                            }
                        }

                        val murIsoEnabled = murIsolationStatus != "aucune"
                        CheckmarkField("intérieur", murIsoInterieur, enabled = murIsoEnabled) { murIsoInterieur = it }
                        CheckmarkField("extérieur", murIsoExterieur, enabled = murIsoEnabled) { murIsoExterieur = it }
                        CheckmarkField("répartie", murIsoRepartie, enabled = murIsoEnabled) { murIsoRepartie = it }
                        CheckmarkField("avec rupture ponts thermiques", murIsoRupture, enabled = murIsoEnabled) { murIsoRupture = it }
                        AuditTextField("R isolant connus", murRIsolant, { murRIsolant = it }, KeyboardType.Decimal, enabled = murIsoEnabled)
                        AuditTextField("épaisseur isolant (cm)", murEpaisseurIsolant, { murEpaisseurIsolant = it }, KeyboardType.Decimal, enabled = murIsoEnabled)
                        ListSelector("année d'isolation", insulationYearOptions, murAnneeIsolation, enabled = murIsoEnabled) { murAnneeIsolation = it }

                        ListSelector("Inertie", inertiaOptions, murInertie) { murInertie = it }

                        CheckmarkField("U connus", murUConnu) {
                            murUConnu = it
                            if (!it) murUValue = ""
                        }
                        AuditTextField("U", murUValue, { murUValue = it }, KeyboardType.Decimal, enabled = murUConnu)
                        Text(if (murUConnu) "U = ${murUValue.ifBlank { "(non saisi)" }}" else "U = (auto/defaut)")
                        PhotoPickerField(
                            title = "Photos du mur",
                            imageUris = murImageUris,
                            onAddClick = { murImagePickerLauncher.launch(arrayOf("image/*")) },
                            onRemove = { index ->
                                murImageUris = murImageUris.toMutableList().also { it.removeAt(index) }
                            }
                        )

                        Button(
                            onClick = {
                                murs.add(murDraft)

                                murSurface = ""
                                murDonneSur = ""
                                murSext = ""
                                murSextIsolee = false
                                murSch = ""
                                murSchIsolee = false
                                murIsoParoiDefautInconnu = false
                                murNord = false
                                murSud = false
                                murOuest = false
                                murEst = false
                                murType = ""
                                murEpaisseur = ""
                                murAncienEnduitIsolant = false
                                murDoublageActive = false
                                murDoublageType = ""
                                murIsolationStatus = "aucune"
                                murIsoInterieur = false
                                murIsoExterieur = false
                                murIsoRepartie = false
                                murIsoRupture = false
                                murRIsolant = ""
                                murEpaisseurIsolant = ""
                                murAnneeIsolation = "Inconnue"
                                murInertie = ""
                                murUConnu = false
                                murUValue = ""
                                murImageUris = emptyList()
                            },
                            enabled = murDraftHasValues
                        ) {
                            Text("Ajouter ce mur")
                        }

                        Text("Murs ajoutés: ${murs.size}", fontWeight = FontWeight.SemiBold)
                        murs.forEachIndexed { index, wall ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Mur ${index + 1}: ${wall.typeMur.ifBlank { "(inconnu)" }} (${wall.imageUris.size} photo(s))",
                                    modifier = Modifier.weight(1f)
                                )
                                Button(onClick = { murs.removeAt(index) }) {
                                    Text("Retirer")
                                }
                            }
                        }
                    }
                }

                2 -> item {
                    SectionCard("Plafond") {
                        ListSelector("Le plafond donne sur", plafondDonneSurOptions, plafondDonneSur) { plafondDonneSur = it }
                        ListSelector("Type de plafond", plafondTypeOptions, plafondType) { plafondType = it }
                        AuditTextField("Sext", plafondSext, { plafondSext = it }, KeyboardType.Decimal)

                        RadioGroupField("Isolation ajoutée", isolationStatusOptions, plafondIsolationStatus) {
                            plafondIsolationStatus = it
                            if (it == "aucune") {
                                plafondIsoInterieur = false
                                plafondIsoExterieur = false
                                plafondIsoRepartie = false
                                plafondIsoRupture = false
                                plafondRIsolant = ""
                                plafondEpaisseurIsolant = ""
                                plafondAnneeIsolation = "Inconnue"
                            }
                        }

                        val plafondIsoEnabled = plafondIsolationStatus != "aucune"
                        CheckmarkField("intérieur", plafondIsoInterieur, enabled = plafondIsoEnabled) { plafondIsoInterieur = it }
                        CheckmarkField("extérieur", plafondIsoExterieur, enabled = plafondIsoEnabled) { plafondIsoExterieur = it }
                        CheckmarkField("répartie", plafondIsoRepartie, enabled = plafondIsoEnabled) { plafondIsoRepartie = it }
                        CheckmarkField("avec rupture ponts thermiques", plafondIsoRupture, enabled = plafondIsoEnabled) { plafondIsoRupture = it }
                        AuditTextField("R isolant connus", plafondRIsolant, { plafondRIsolant = it }, KeyboardType.Decimal, enabled = plafondIsoEnabled)
                        AuditTextField("épaisseur isolant (cm)", plafondEpaisseurIsolant, { plafondEpaisseurIsolant = it }, KeyboardType.Decimal, enabled = plafondIsoEnabled)
                        ListSelector("année d'isolation", insulationYearOptions, plafondAnneeIsolation, enabled = plafondIsoEnabled) { plafondAnneeIsolation = it }

                        ListSelector("Inertie", inertiaOptions, plafondInertie) { plafondInertie = it }
                        CheckmarkField("U connus", plafondUConnu) {
                            plafondUConnu = it
                            if (!it) plafondUValue = ""
                        }
                        AuditTextField("U", plafondUValue, { plafondUValue = it }, KeyboardType.Decimal, enabled = plafondUConnu)
                        Text(if (plafondUConnu) "U = ${plafondUValue.ifBlank { "(non saisi)" }}" else "U = (auto/defaut)")
                        PhotoPickerField(
                            title = "Photos du plafond",
                            imageUris = plafondImageUris,
                            onAddClick = { plafondImagePickerLauncher.launch(arrayOf("image/*")) },
                            onRemove = { index ->
                                plafondImageUris = plafondImageUris.toMutableList().also { it.removeAt(index) }
                            }
                        )
                        Button(
                            onClick = {
                                plafonds.add(plafondDraft)

                                plafondDonneSur = ""
                                plafondType = ""
                                plafondSext = ""
                                plafondIsolationStatus = "aucune"
                                plafondIsoInterieur = false
                                plafondIsoExterieur = false
                                plafondIsoRepartie = false
                                plafondIsoRupture = false
                                plafondRIsolant = ""
                                plafondEpaisseurIsolant = ""
                                plafondAnneeIsolation = "Inconnue"
                                plafondInertie = ""
                                plafondUConnu = false
                                plafondUValue = ""
                                plafondImageUris = emptyList()
                            },
                            enabled = plafondDraftHasValues
                        ) {
                            Text("Ajouter ce plafond")
                        }

                        Text("Plafonds ajoutés: ${plafonds.size}", fontWeight = FontWeight.SemiBold)
                        plafonds.forEachIndexed { index, plafond ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Plafond ${index + 1}: ${plafond.typePlafond.ifBlank { "(inconnu)" }} (${plafond.imageUris.size} photo(s))",
                                    modifier = Modifier.weight(1f)
                                )
                                Button(onClick = { plafonds.removeAt(index) }) {
                                    Text("Retirer")
                                }
                            }
                        }
                    }
                }

                3 -> item {
                    SectionCard("Plancher") {
                        ListSelector("Le plancher donne sur", plancherDonneSurOptions, plancherDonneSur) { plancherDonneSur = it }
                        ListSelector("Type de plancher", plancherTypeOptions, plancherType) { plancherType = it }
                        AuditTextField("Périmètre du plancher sur l'ext", plancherPerimetreExt, { plancherPerimetreExt = it }, KeyboardType.Decimal)

                        RadioGroupField("Isolation ajoutée", isolationStatusOptions, plancherIsolationStatus) {
                            plancherIsolationStatus = it
                            if (it == "aucune") {
                                plancherIsoInterieur = false
                                plancherIsoExterieur = false
                                plancherIsoRepartie = false
                                plancherIsoRupture = false
                                plancherRIsolant = ""
                                plancherEpaisseurIsolant = ""
                                plancherAnneeIsolation = "Inconnue"
                            }
                        }

                        val plancherIsoEnabled = plancherIsolationStatus != "aucune"
                        CheckmarkField("intérieur", plancherIsoInterieur, enabled = plancherIsoEnabled) { plancherIsoInterieur = it }
                        CheckmarkField("extérieur", plancherIsoExterieur, enabled = plancherIsoEnabled) { plancherIsoExterieur = it }
                        CheckmarkField("répartie", plancherIsoRepartie, enabled = plancherIsoEnabled) { plancherIsoRepartie = it }
                        CheckmarkField("avec rupture ponts thermiques", plancherIsoRupture, enabled = plancherIsoEnabled) { plancherIsoRupture = it }
                        AuditTextField("R isolant connus", plancherRIsolant, { plancherRIsolant = it }, KeyboardType.Decimal, enabled = plancherIsoEnabled)
                        AuditTextField("épaisseur isolant (cm)", plancherEpaisseurIsolant, { plancherEpaisseurIsolant = it }, KeyboardType.Decimal, enabled = plancherIsoEnabled)
                        ListSelector("année d'isolation", insulationYearOptions, plancherAnneeIsolation, enabled = plancherIsoEnabled) { plancherAnneeIsolation = it }

                        ListSelector("Inertie", inertiaOptions, plancherInertie) { plancherInertie = it }
                        CheckmarkField("U connus", plancherUConnu) {
                            plancherUConnu = it
                            if (!it) plancherUValue = ""
                        }
                        AuditTextField("U", plancherUValue, { plancherUValue = it }, KeyboardType.Decimal, enabled = plancherUConnu)
                        Text(if (plancherUConnu) "U = ${plancherUValue.ifBlank { "(non saisi)" }}" else "U = (auto/defaut)")
                        PhotoPickerField(
                            title = "Photos du plancher",
                            imageUris = plancherImageUris,
                            onAddClick = { plancherImagePickerLauncher.launch(arrayOf("image/*")) },
                            onRemove = { index ->
                                plancherImageUris = plancherImageUris.toMutableList().also { it.removeAt(index) }
                            }
                        )
                        Button(
                            onClick = {
                                planchers.add(plancherDraft)

                                plancherDonneSur = ""
                                plancherType = ""
                                plancherPerimetreExt = ""
                                plancherIsolationStatus = "aucune"
                                plancherIsoInterieur = false
                                plancherIsoExterieur = false
                                plancherIsoRepartie = false
                                plancherIsoRupture = false
                                plancherRIsolant = ""
                                plancherEpaisseurIsolant = ""
                                plancherAnneeIsolation = "Inconnue"
                                plancherInertie = ""
                                plancherUConnu = false
                                plancherUValue = ""
                                plancherImageUris = emptyList()
                            },
                            enabled = plancherDraftHasValues
                        ) {
                            Text("Ajouter ce plancher")
                        }

                        Text("Planchers ajoutés: ${planchers.size}", fontWeight = FontWeight.SemiBold)
                        planchers.forEachIndexed { index, plancher ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Plancher ${index + 1}: ${plancher.typePlancher.ifBlank { "(inconnu)" }} (${plancher.imageUris.size} photo(s))",
                                    modifier = Modifier.weight(1f)
                                )
                                Button(onClick = { planchers.removeAt(index) }) {
                                    Text("Retirer")
                                }
                            }
                        }
                    }
                }

                4 -> item {
                    SectionCard("Porte") {
                        ListSelector("Implantation", porteImplantationOptions, porteImplantation) { porteImplantation = it }
                        CheckmarkField("Avec retour d’isolant", porteRetourIsolant) { porteRetourIsolant = it }
                        ListSelector("Nature", porteNatureOptions, porteNature) { porteNature = it }
                        ListSelector("Positionnement porte/fenêtre", paroiOptions, porteParoiSelectionnee) { porteParoiSelectionnee = it }
                        CheckmarkField("Soustraire la surface à celle de la paroi sélectionnée", porteSoustraireSurface) { porteSoustraireSurface = it }
                        CheckmarkField("Cette porte n'est pas directement en contact avec une paroi opaque", portePasContactParoiOpaque) { portePasContactParoiOpaque = it }
                        PhotoPickerField(
                            title = "Photos de la porte",
                            imageUris = porteImageUris,
                            onAddClick = { porteImagePickerLauncher.launch(arrayOf("image/*")) },
                            onRemove = { index ->
                                porteImageUris = porteImageUris.toMutableList().also { it.removeAt(index) }
                            }
                        )

                        Button(
                            onClick = {
                                portesList.add(porteDraft)

                                porteImplantation = ""
                                porteRetourIsolant = false
                                porteNature = ""
                                porteParoiSelectionnee = ""
                                porteSoustraireSurface = false
                                portePasContactParoiOpaque = false
                                porteImageUris = emptyList()
                            },
                            enabled = porteDraftHasValues
                        ) {
                            Text("Ajouter cette porte")
                        }

                        Text("Portes ajoutées: ${portesList.size}", fontWeight = FontWeight.SemiBold)
                        portesList.forEachIndexed { index, porte ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Porte ${index + 1}: ${porte.nature.ifBlank { "(inconnue)" }} (${porte.imageUris.size} photo(s))",
                                    modifier = Modifier.weight(1f)
                                )
                                Button(onClick = { portesList.removeAt(index) }) {
                                    Text("Retirer")
                                }
                            }
                        }
                    }
                }

                5 -> item {
                    SectionCard("Fenêtres et baies vitrées") {
                        ListSelector("Type de menuiserie", fenetreTypeMenuiserieOptions, fenetreTypeMenuiserie) { fenetreTypeMenuiserie = it }
                        ListSelector("Type de pose", fenetreTypePoseOptions, fenetreTypePose) { fenetreTypePose = it }
                        ListSelector("Matériaux", fenetreMateriauxOptions, fenetreMateriau) { fenetreMateriau = it }
                        ListSelector("Fermetures", fenetreFermetureOptions, fenetreFermeture) { fenetreFermeture = it }
                        ListSelector("Positionnement", paroiOptions, fenetreParoiSelectionnee) { fenetreParoiSelectionnee = it }
                        CheckmarkField("Soustraire la surface à celle de la paroi sélectionnée", fenetreSoustraireSurface) { fenetreSoustraireSurface = it }
                        CheckmarkField("Fenêtre / Porte Fenêtre de veranda chauffée ou pas directement en contact avec une paroi opaque", fenetreVerandaNoOpaque) { fenetreVerandaNoOpaque = it }
                        RadioGroupField("Inclinaison", inclinaisonOptions, fenetreInclinaison) { fenetreInclinaison = it }
                        RadioGroupField("Orientation de la baie", orientationSimpleOptions, fenetreOrientation) { fenetreOrientation = it }
                        PhotoPickerField(
                            title = "Photos de la fenêtre / baie",
                            imageUris = fenetreImageUris,
                            onAddClick = { fenetreImagePickerLauncher.launch(arrayOf("image/*")) },
                            onRemove = { index ->
                                fenetreImageUris = fenetreImageUris.toMutableList().also { it.removeAt(index) }
                            }
                        )

                        Button(
                            onClick = {
                                fenetresList.add(fenetreDraft)

                                fenetreTypeMenuiserie = ""
                                fenetreTypePose = ""
                                fenetreMateriau = ""
                                fenetreFermeture = ""
                                fenetreParoiSelectionnee = ""
                                fenetreSoustraireSurface = false
                                fenetreVerandaNoOpaque = false
                                fenetreInclinaison = ""
                                fenetreOrientation = ""
                                fenetreImageUris = emptyList()
                            },
                            enabled = fenetreDraftHasValues
                        ) {
                            Text("Ajouter cette fenêtre")
                        }

                        Text("Fenêtres ajoutées: ${fenetresList.size}", fontWeight = FontWeight.SemiBold)
                        fenetresList.forEachIndexed { index, fenetre ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Fenêtre ${index + 1}: ${fenetre.typeMenuiserie.ifBlank { "(inconnue)" }} (${fenetre.imageUris.size} photo(s))",
                                    modifier = Modifier.weight(1f)
                                )
                                Button(onClick = { fenetresList.removeAt(index) }) {
                                    Text("Retirer")
                                }
                            }
                        }
                    }
                }

                6 -> item {
                    SectionCard("Chauffage") {
                        ScrollableTabRow(selectedTabIndex = chauffageSubTab) {
                            chauffageTabs.forEachIndexed { index, label ->
                                Tab(selected = chauffageSubTab == index, onClick = { chauffageSubTab = index }, text = { Text(label) })
                            }
                        }

                        when (chauffageSubTab) {
                            0 -> {
                                ListSelector("Nature de l’installation", chauffageNatureInstallationOptions, chauffageNatureInstallation) {
                                    chauffageNatureInstallation = it
                                }
                            }
                            1 -> {
                                ChoiceChips("Filtres", chauffageFilters, chauffageFiltre) { chauffageFiltre = it }
                                ListSelector("Générateur", generateurOptions, chauffageGenerateur) { chauffageGenerateur = it }
                                if (chauffageGenerateur == "Autre (saisie manuelle)") {
                                    AuditTextField("Type de générateur (autre)", chauffageAutreGenerateur, { chauffageAutreGenerateur = it })
                                }
                                ListSelector("Année installation", anneeInstallationOptions, chauffageAnneeInstallation) {
                                    chauffageAnneeInstallation = it
                                }
                                CheckmarkField("Estimée", chauffageAnneeEstimee) { chauffageAnneeEstimee = it }
                            }
                            2 -> ListSelector("Generateur", chauffageEmetteurSelectOptions, chauffageEmetteurs) { chauffageEmetteurs = it }
                            3 -> AuditTextField("Rendements", chauffageRendements, { chauffageRendements = it })
                            4 -> AuditTextField("Commentaires", chauffageCommentaires, { chauffageCommentaires = it })
                            5 -> AuditTextField("Recommandations", chauffageRecommandations, { chauffageRecommandations = it })
                            6 -> AuditTextField("Justificatifs", chauffageJustificatifs, { chauffageJustificatifs = it })
                        }

                        PhotoPickerField(
                            title = "Photos du chauffage",
                            imageUris = chauffageImageUris,
                            onAddClick = { chauffageImagePickerLauncher.launch(arrayOf("image/*")) },
                            onRemove = { index ->
                                chauffageImageUris = chauffageImageUris.toMutableList().also { it.removeAt(index) }
                            }
                        )
                    }
                }

                7 -> item {
                    SectionCard("ECS") {
                        AuditTextField("Description ECS", ecsDescription, { ecsDescription = it })
                        AuditTextField("Système", ecsSysteme, { ecsSysteme = it })
                        ListSelector("Filtre générateur", chauffageFilters, ecsFiltre) {
                            ecsFiltre = it
                            ecsGenerateur = ""
                            ecsAutreGenerateur = ""
                        }
                        ListSelector("Générateur", ecsGenerateurFilteredOptions, ecsGenerateur) {
                            ecsGenerateur = it
                            if (it != "Autre (saisie manuelle)") {
                                ecsAutreGenerateur = ""
                            }
                        }
                        if (ecsGenerateur == "Autre (saisie manuelle)") {
                            AuditTextField("Autre générateur", ecsAutreGenerateur, { ecsAutreGenerateur = it })
                        }
                        CheckmarkField(
                            "Générateur placé hors du volume chauffé",
                            ecsGenerateurPlaceHorsVolumeChauffe
                        ) {
                            ecsGenerateurPlaceHorsVolumeChauffe = it
                        }
                        CheckmarkField("Chaudière murale", ecsChaudiereMurale) { ecsChaudiereMurale = it }
                        AuditTextField(
                            "Nombre de niveaux desservis",
                            ecsNiveauxDesservis,
                            { ecsNiveauxDesservis = it },
                            keyboardType = KeyboardType.Number
                        )
                        CheckmarkField("Couplé avec un système solaire", ecsCoupleAvecSystemeSolaire) {
                            ecsCoupleAvecSystemeSolaire = it
                        }
                        ListSelector("Année installation", anneeInstallationOptions, ecsAnneeInstallation) {
                            ecsAnneeInstallation = it
                        }
                        AuditTextField("Contenance ballon", ecsContenanceBallon, { ecsContenanceBallon = it })
                        PhotoPickerField(
                            title = "Photos ECS",
                            imageUris = ecsImageUris,
                            onAddClick = { ecsImagePickerLauncher.launch(arrayOf("image/*")) },
                            onRemove = { index ->
                                ecsImageUris = ecsImageUris.toMutableList().also { it.removeAt(index) }
                            }
                        )
                    }
                }
            }

            uiState.message?.let { message ->
                item {
                    ElevatedCard(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.elevatedCardColors(containerColor = Color(0xFFF3FBF5))
                    ) {
                        Text(text = message, modifier = Modifier.padding(14.dp))
                    }
                }
            }

        }
    }
}

private fun parseNumber(raw: String): Float? {
    val normalized = raw.trim().replace(',', '.')
    if (normalized.isEmpty()) return null
    return normalized.toFloatOrNull()
}

private fun openDocument(context: Context, uriString: String, mimeType: String, errorMessage: String) {
    if (uriString.isBlank()) {
        Toast.makeText(context, errorMessage, Toast.LENGTH_LONG).show()
        return
    }

    val uri = Uri.parse(uriString)
    val primaryIntent = Intent(Intent.ACTION_VIEW).apply {
        setDataAndType(uri, mimeType.ifBlank { "*/*" })
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }

    val opened = runCatching { context.startActivity(primaryIntent) }.isSuccess ||
        runCatching {
            context.startActivity(
                Intent(Intent.ACTION_VIEW, uri).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
            )
        }.isSuccess

    if (!opened) {
        Toast.makeText(context, errorMessage, Toast.LENGTH_LONG).show()
    }
}

private fun formatInputNumber(value: Float?): String {
    if (value == null) return ""
    val intValue = value.toInt()
    return if (value == intValue.toFloat()) intValue.toString() else value.toString()
}

private fun orientationLabel(nord: Boolean, sud: Boolean, est: Boolean, ouest: Boolean): String {
    val labels = buildList {
        if (nord) add("Nord")
        if (sud) add("Sud")
        if (est) add("Est")
        if (ouest) add("Ouest")
    }
    return if (labels.isEmpty()) "Orientation non renseignée" else labels.joinToString("/")
}

@Composable
private fun HeaderBadge(text: String, soft: Boolean = false) {
    Surface(
        shape = RoundedCornerShape(999.dp),
        color = if (soft) Color(0x33FFD8AF) else Color(0x2BFFFFFF),
        border = BorderStroke(1.dp, Color(0x63FFFFFF))
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 11.dp, vertical = 5.dp),
            color = Color(0xFFF2FAFF),
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
private fun HeaderMetricCard(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = Color(0x3D041C31),
        border = BorderStroke(1.dp, Color(0x52FFFFFF))
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = label,
                color = Color(0xFFCDE5F7),
                style = MaterialTheme.typography.labelSmall
            )
            Text(
                text = value,
                color = Color.White,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
private fun HeaderCard(
    eyebrow: String = "Plateforme audit",
    title: String = "Phi",
    subtitle: String = "Pilotage des dossiers, collecte terrain et audits énergétiques.",
    stats: List<Pair<String, String>> = emptyList()
) {
    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.elevatedCardColors(containerColor = Color(0xFF0E3555)),
        shape = RoundedCornerShape(22.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                HeaderBadge(eyebrow)
                HeaderBadge("DPE 3CL", soft = true)
            }
            Text(
                text = title,
                color = Color.White,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = subtitle,
                color = Color(0xFFD2EEF2),
                style = MaterialTheme.typography.bodyMedium
            )
            if (stats.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    stats.chunked(2).forEach { row ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            row.forEach { (label, value) ->
                                HeaderMetricCard(
                                    label = label,
                                    value = value,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            if (row.size == 1) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AuthLoadingScreen() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFFEEF4FF), Color(0xFFF5FBF8), Color(0xFFFFF8F0))
                )
            )
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 20.dp, bottom = 36.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                HeaderCard(
                    eyebrow = "Accès sécurisé",
                    title = "Connexion à Phi",
                    subtitle = "Chargement de votre session client."
                )
            }
            item {
                SectionCard("Connexion au compte") {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        CircularProgressIndicator()
                        Text("Chargement de la session...")
                    }
                }
            }
        }
    }
}

@Composable
private fun AuthScreen(
    mode: AuthMode,
    name: String,
    email: String,
    password: String,
    message: String?,
    onModeChange: (AuthMode) -> Unit,
    onNameChange: (String) -> Unit,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onSubmit: () -> Unit,
    onDismissMessage: () -> Unit
) {
    val isSignup = mode == AuthMode.SIGNUP

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFFEEF4FF), Color(0xFFF5FBF8), Color(0xFFFFF8F0))
                )
            )
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 20.dp, bottom = 36.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                HeaderCard(
                    eyebrow = "Accès sécurisé",
                    title = "Bienvenue sur Phi",
                    subtitle = "Connectez-vous pour retrouver vos dossiers, audits et documents."
                )
            }

            item {
                SectionCard(if (isSignup) "Créer un compte" else "Connexion") {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = { onModeChange(AuthMode.SIGNUP) },
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("S'inscrire")
                        }
                        Button(
                            onClick = { onModeChange(AuthMode.LOGIN) },
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Se connecter")
                        }
                    }

                    if (isSignup) {
                        AuditTextField(
                            label = "Nom",
                            value = name,
                            onValueChange = onNameChange
                        )
                    }

                    AuditTextField(
                        label = "Email",
                        value = email,
                        onValueChange = onEmailChange,
                        keyboardType = KeyboardType.Email,
                        imeAction = ImeAction.Next
                    )
                    AuditTextField(
                        label = "Mot de passe",
                        value = password,
                        onValueChange = onPasswordChange,
                        keyboardType = KeyboardType.Password,
                        visualTransformation = PasswordVisualTransformation(),
                        imeAction = ImeAction.Done,
                        onImeAction = onSubmit
                    )

                    Button(
                        onClick = onSubmit,
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(if (isSignup) "Créer le compte" else "Se connecter")
                    }
                }
            }

            message?.let { authMessage ->
                item {
                    ElevatedCard(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.elevatedCardColors(containerColor = Color(0xFFF3FBF5))
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(text = authMessage)
                            Button(onClick = onDismissMessage) {
                                Text("Fermer")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TrialExpiredScreen(
    userName: String,
    trial: TrialStatus?,
    onOpenBilling: () -> Unit,
    onCheckAccess: () -> Unit,
    onLogout: () -> Unit
) {
    val trialDays = trial?.trialDays ?: 15
    val startedAt = formatTrialUnixSeconds(trial?.startedAt)
    val expiresAt = formatTrialUnixSeconds(trial?.expiresAt)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFFEEF4FF), Color(0xFFF5FBF8), Color(0xFFFFF8F0))
                )
            )
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 20.dp, bottom = 36.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                HeaderCard(
                    eyebrow = "Abonnement requis",
                    title = "Essai terminé",
                    subtitle = "Bonjour ${userName.ifBlank { "utilisateur" }}, votre essai de $trialDays jours est expiré."
                )
            }

            item {
                SectionCard("Accès restreint") {
                    Text(
                        text = "Les actions de création, édition, synchronisation et génération de rapports sont bloquées jusqu'à activation d'une offre payante.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text(
                        text = "Début de l'essai : $startedAt",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFF5D7185)
                    )
                    Text(
                        text = "Expiration : $expiresAt",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFF5D7185)
                    )

                    Button(
                        onClick = onOpenBilling,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFC06D45),
                            contentColor = Color.White
                        )
                    ) {
                        Text("Passer à une offre payante")
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = onCheckAccess,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFFEAF2FB),
                                contentColor = Color(0xFF1A4D70)
                            )
                        ) {
                            Text("Vérifier mon accès")
                        }
                        Button(
                            onClick = onLogout,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFFF7FBFF),
                                contentColor = Color(0xFF1A4D70)
                            ),
                            border = BorderStroke(1.dp, Color(0xFFCAD8E5))
                        ) {
                            Text("Se déconnecter")
                        }
                    }

                    Text(
                        text = "Besoin d'aide ? contact@phi-app.fr",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFF5D7185)
                    )
                }
            }
        }
    }
}

@Composable
private fun SectionCard(title: String, content: @Composable ColumnScope.() -> Unit) {
    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.elevatedCardColors(containerColor = Color(0xFFFCFEFF)),
        shape = RoundedCornerShape(18.dp),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary
            )
            content()
        }
    }
}

@Composable
private fun MenuTileButton(
    title: String,
    subtitle: String,
    kicker: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    danger: Boolean = false
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.height(112.dp),
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = if (danger) Color(0xFFFFE8E8) else Color(0xFFF0F6FD),
            contentColor = if (danger) Color(0xFF7E2F2F) else Color(0xFF183F5B),
            disabledContainerColor = Color(0xFFE8EDF2),
            disabledContentColor = Color(0xFF7A8EA0)
        ),
        border = BorderStroke(
            1.dp,
            if (danger) Color(0xFFE8B9B9) else Color(0xFFCADDED)
        )
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Text(
                text = kicker,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold
            )
            Text(text = title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
            Text(text = subtitle, style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
private fun SummaryPill(text: String) {
    Surface(
        shape = RoundedCornerShape(999.dp),
        color = Color(0xFFEBF3FB),
        border = BorderStroke(1.dp, Color(0xFFCBDCED))
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            color = Color(0xFF17496A),
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
private fun CheckmarkField(label: String, checked: Boolean, enabled: Boolean = true, onCheckedChange: (Boolean) -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Checkbox(checked = checked, onCheckedChange = onCheckedChange, enabled = enabled)
        Text(text = label, color = if (enabled) MaterialTheme.colorScheme.onSurface else Color(0xFF9A9A9A))
    }
}

@Composable
private fun RadioGroupField(label: String, options: List<String>, selected: String, onSelect: (String) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(text = label, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
        options.forEach { option ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                RadioButton(selected = selected == option, onClick = { onSelect(option) })
                Text(option)
            }
        }
    }
}

@Composable
private fun AuditTextField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    keyboardType: KeyboardType = KeyboardType.Text,
    enabled: Boolean = true,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    imeAction: ImeAction = ImeAction.Default,
    onImeAction: (() -> Unit)? = null
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        modifier = Modifier.fillMaxWidth(),
        keyboardOptions = KeyboardOptions(
            keyboardType = keyboardType,
            imeAction = imeAction
        ),
        keyboardActions = KeyboardActions(
            onDone = { onImeAction?.invoke() },
            onGo = { onImeAction?.invoke() },
            onSearch = { onImeAction?.invoke() },
            onSend = { onImeAction?.invoke() }
        ),
        singleLine = true,
        shape = RoundedCornerShape(12.dp),
        enabled = enabled,
        visualTransformation = visualTransformation
    )
}

@Composable
private fun DatePickerField(
    label: String,
    value: String,
    onDateSelected: (String) -> Unit
) {
    val context = LocalContext.current

    val openPicker = {
        val calendar = Calendar.getInstance()
        if (value.isNotBlank()) {
            runCatching {
                SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(value)
            }.getOrNull()?.let { parsed ->
                calendar.time = parsed
            }
        }

        DatePickerDialog(
            context,
            { _, year, month, dayOfMonth ->
                onDateSelected(String.format(Locale.US, "%04d-%02d-%02d", year, month + 1, dayOfMonth))
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        OutlinedTextField(
            value = value,
            onValueChange = {},
            readOnly = true,
            label = { Text(label) },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
        )
        Button(
            onClick = openPicker,
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFFEFF5FB),
                contentColor = Color(0xFF1D4F70)
            ),
            border = BorderStroke(1.dp, Color(0xFFCAD8E5))
        ) {
            Text("Choisir la date")
        }
    }
}

@Composable
private fun ChoiceChips(label: String, options: List<String>, selected: String, onSelect: (String) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(text = label, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            options.forEach { option ->
                FilterChip(selected = selected == option, onClick = { onSelect(option) }, label = { Text(option) })
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ListSelector(
    label: String,
    options: List<String>,
    selected: String,
    enabled: Boolean = true,
    onSelect: (String) -> Unit
) {
    var expanded by rememberSaveable { mutableStateOf(false) }

    ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { if (enabled) expanded = !expanded }) {
        OutlinedTextField(
            value = selected,
            onValueChange = {},
            readOnly = true,
            label = { Text(label) },
            placeholder = { Text("Sélectionner") },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            modifier = Modifier.menuAnchor().fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            enabled = enabled
        )

        ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(option) },
                    onClick = {
                        onSelect(option)
                        expanded = false
                    }
                )
            }
        }
    }
}

@Composable
private fun PhotoPickerField(
    title: String,
    imageUris: List<String>,
    onAddClick: () -> Unit,
    onRemove: (Int) -> Unit
) {
    Text(title, fontWeight = FontWeight.Medium)
    Button(
        onClick = onAddClick,
        shape = RoundedCornerShape(12.dp)
    ) {
        Text("Ajouter des photos")
    }
    Text("Photos sélectionnées: ${imageUris.size}")
    imageUris.forEachIndexed { index, uriString ->
        ElevatedCard(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.elevatedCardColors(containerColor = Color(0xFFF8FBFF))
        ) {
            Column(
                modifier = Modifier.padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AsyncImage(
                    model = Uri.parse(uriString),
                    contentDescription = "$title ${index + 1}",
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                        .clip(RoundedCornerShape(10.dp)),
                    contentScale = ContentScale.Crop
                )
                Button(onClick = { onRemove(index) }) {
                    Text("Retirer")
                }
            }
        }
    }
}

@Composable
private fun EntryMenuScreen(
    uiState: AppUiState,
    onNewHouse: () -> Unit,
    onOpenEntry: (AuditEntry) -> Unit,
    onEditEntry: (AuditEntry) -> Unit,
    onDismissMessage: () -> Unit,
    currentUserName: String,
    currentUserEmail: String,
    onLogout: () -> Unit
) {
    val latestEntry = uiState.entries.firstOrNull()
    val readyAudits = uiState.entries.count { entry ->
        uiState.auditByEntryId[entry.id]?.status?.equals("ready", ignoreCase = true) == true
    }
    val withPhotos = uiState.entries.count { it.imageUris.isNotEmpty() }
    val trialStatus = trialStatusLabel(uiState.trial)
    val trialStartedAt = formatTrialUnixSeconds(uiState.trial?.startedAt)
    val trialExpiresAt = trialExpirationLabel(uiState.trial)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFFEEF4FF), Color(0xFFF5FBF8), Color(0xFFFFF8F0))
                )
            )
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 20.dp, bottom = 36.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                HeaderCard(
                    eyebrow = "Menu principal",
                    title = "Tableau de bord des Dossiers",
                    subtitle = "Accès rapide aux dossiers maisons, à la création de nouveaux relevés et au suivi des rapports.",
                    stats = listOf(
                        "Entrées" to uiState.entries.size.toString(),
                        "Audits prêts" to readyAudits.toString(),
                        "Dossiers avec photos" to withPhotos.toString(),
                        "Temps restant" to trialStatus
                    )
                )
            }

            item {
                SectionCard("Sous-menu de navigation") {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            MenuTileButton(
                                title = "Créer une maison",
                                subtitle = "Lancer un nouveau dossier complet.",
                                kicker = "Nouveau dossier",
                                onClick = onNewHouse,
                                modifier = Modifier.weight(1f)
                            )
                            MenuTileButton(
                                title = latestEntry?.fullName?.ifBlank { "Sans nom" } ?: "Aucun dossier",
                                subtitle = latestEntry?.visitDate?.ifBlank { "Date non renseignée" } ?: "Aucune entrée enregistrée.",
                                kicker = "Dernier dossier",
                                onClick = { latestEntry?.let(onOpenEntry) },
                                enabled = latestEntry != null,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            MenuTileButton(
                                title = "Voir les entrées",
                                subtitle = "Consulter puis modifier les dossiers.",
                                kicker = "Bibliothèque",
                                onClick = {
                                    val first = uiState.entries.firstOrNull()
                                    if (first != null) {
                                        onOpenEntry(first)
                                    }
                                },
                                enabled = uiState.entries.isNotEmpty(),
                                modifier = Modifier.weight(1f)
                            )
                            MenuTileButton(
                                title = "Se déconnecter",
                                subtitle = "Fermer la session active.",
                                kicker = "Compte",
                                onClick = onLogout,
                                danger = true,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            item {
                SectionCard("Compte utilisateur") {
                    DetailRows(
                        rows = listOf(
                            "Nom" to detailText(currentUserName),
                            "Email" to detailText(currentUserEmail),
                            "Temps restant" to trialStatus,
                            "Début de l'essai" to trialStartedAt,
                            "Expiration" to trialExpiresAt
                        )
                    )
                }
            }

            uiState.message?.let { message ->
                item {
                    ElevatedCard(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.elevatedCardColors(containerColor = Color(0xFFF3FBF5))
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(text = message)
                            Button(onClick = onDismissMessage) {
                                Text("Fermer")
                            }
                        }
                    }
                }
            }

            item {
                SectionCard("Entrées enregistrées (${uiState.entries.size})") {
                    Text(
                        text = "Appui court: détails. Appui long: modifier.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFF4E6670)
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        SummaryPill("${readyAudits} audit(s) prêt(s)")
                        SummaryPill("${(uiState.entries.size - readyAudits).coerceAtLeast(0)} audit(s) en attente")
                        SummaryPill("${withPhotos} avec photo(s)")
                    }
                }
            }

            if (uiState.entries.isEmpty()) {
                item {
                    SectionCard("Aucune entrée") {
                        Text("Aucune maison enregistrée pour le moment.")
                    }
                }
            } else {
                items(uiState.entries, key = { it.id }) { entry ->
                    EntryCard(
                        entry = entry,
                        onClick = { onOpenEntry(entry) },
                        onLongClick = { onEditEntry(entry) }
                    )
                }
            }
        }
    }
}

@Composable
private fun EntryDetailScreen(
    entry: AuditEntry,
    auditState: AuditDetailUiState?,
    onRefreshAudit: (Boolean) -> Unit,
    onBack: () -> Unit,
    onEdit: () -> Unit
) {
    val walls = remember(entry) {
        when {
            entry.buildingComponents.murs.isNotEmpty() -> entry.buildingComponents.murs
            entry.buildingComponents.mur != MurComponent() -> listOf(entry.buildingComponents.mur)
            else -> emptyList()
        }
    }
    val doors = remember(entry) {
        when {
            entry.buildingComponents.portes.isNotEmpty() -> entry.buildingComponents.portes
            entry.buildingComponents.porte != PorteComponent() -> listOf(entry.buildingComponents.porte)
            else -> emptyList()
        }
    }
    val windows = remember(entry) {
        when {
            entry.buildingComponents.fenetresList.isNotEmpty() -> entry.buildingComponents.fenetresList
            entry.buildingComponents.fenetres != FenetreComponent() -> listOf(entry.buildingComponents.fenetres)
            else -> emptyList()
        }
    }
    val ceilings = remember(entry) {
        when {
            entry.buildingComponents.plafonds.isNotEmpty() -> entry.buildingComponents.plafonds
            entry.buildingComponents.plafond != PlafondComponent() -> listOf(entry.buildingComponents.plafond)
            else -> emptyList()
        }
    }
    val floors = remember(entry) {
        when {
            entry.buildingComponents.planchers.isNotEmpty() -> entry.buildingComponents.planchers
            entry.buildingComponents.plancher != PlancherComponent() -> listOf(entry.buildingComponents.plancher)
            else -> emptyList()
        }
    }

    val sectionImages = remember(entry) {
        buildList<Pair<String, String>> {
            walls.forEachIndexed { index, mur ->
                mur.imageUris.forEach { uri -> add("Mur ${index + 1}" to uri) }
            }

            ceilings.forEachIndexed { index, plafond ->
                plafond.imageUris.forEach { uri -> add("Plafond ${index + 1}" to uri) }
            }
            floors.forEachIndexed { index, plancher ->
                plancher.imageUris.forEach { uri -> add("Plancher ${index + 1}" to uri) }
            }

            doors.forEachIndexed { index, porte ->
                porte.imageUris.forEach { uri -> add("Porte ${index + 1}" to uri) }
            }

            windows.forEachIndexed { index, fenetre ->
                fenetre.imageUris.forEach { uri -> add("Fenêtre ${index + 1}" to uri) }
            }

            entry.buildingComponents.chauffage.imageUris.forEach { uri -> add("Chauffage" to uri) }
            entry.buildingComponents.ecs.imageUris.forEach { uri -> add("ECS" to uri) }
        }
    }
    val context = LocalContext.current
    val auditStatus = auditState?.status?.trim()?.lowercase(Locale.ROOT) ?: "idle"

    LaunchedEffect(entry.id) {
        onRefreshAudit(false)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFFEEF4FF), Color(0xFFF5FBF8), Color(0xFFFFF8F0))
                )
            )
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 20.dp, bottom = 36.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                HeaderCard(
                    eyebrow = "Sous-menu détail",
                    title = entry.fullName.ifBlank { "Entrée enregistrée" },
                    subtitle = "Vue complète du dossier, audit énergétique, PDF/XML et détails techniques.",
                    stats = listOf(
                        "Identifiant" to entry.id.take(8),
                        "Audit" to when (auditStatus) {
                            "ready" -> "Prêt"
                            "error" -> "Erreur"
                            else -> "En cours"
                        },
                        "Sections photo" to sectionImages.size.toString()
                    )
                )
            }

            item {
                SectionCard("Sous-menu de l'entrée") {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            MenuTileButton(
                                title = "Retour au menu",
                                subtitle = "Revenir à la liste des dossiers.",
                                kicker = "Navigation",
                                onClick = onBack,
                                modifier = Modifier.weight(1f)
                            )
                            MenuTileButton(
                                title = "Modifier l'entrée",
                                subtitle = "Rouvrir le formulaire prérempli.",
                                kicker = "Edition",
                                onClick = onEdit,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            MenuTileButton(
                                title = if (auditState?.isLoading == true) "Actualisation..." else "Actualiser l'audit",
                                subtitle = "Recharge les données de rapport.",
                                kicker = "Audit",
                                onClick = { onRefreshAudit(true) },
                                enabled = auditState?.isLoading != true,
                                modifier = Modifier.weight(1f)
                            )
                            MenuTileButton(
                                title = "Ouvrir le PDF",
                                subtitle = if (auditState?.pdfUrl.isNullOrBlank()) "PDF indisponible" else "Consulter le rapport.",
                                kicker = "Document",
                                onClick = {
                                    val url = auditState?.pdfUrl.orEmpty()
                                    if (url.isNotBlank()) {
                                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                                        runCatching { context.startActivity(intent) }
                                    }
                                },
                                enabled = !auditState?.pdfUrl.isNullOrBlank(),
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                    DetailRows(
                        rows = listOf(
                            "Identifiant" to detailText(entry.id),
                            "Date d'enregistrement" to formatDate(entry.createdAt)
                        )
                    )
                }
            }

            item {
                EntryCard(entry = entry)
            }

            item {
                SectionCard("Informations générales") {
                    DetailRows(
                        rows = listOf(
                            "Date de visite" to detailText(entry.visitDate),
                            "Date du contrat" to detailText(entry.contractDate),
                            "Nom complet" to detailText(entry.fullName),
                            "Téléphone" to detailText(entry.phone),
                            "Adresse" to detailText(entry.address),
                            "Email" to detailText(entry.email),
                            "Apporteur d'affaire" to detailText(entry.associatedClientName),
                            "Montant de la facture" to detailNumber(entry.invoiceAmount, "EUR"),
                            "Facture" to detailText(entry.invoiceFileName.ifBlank {
                                if (entry.invoiceFileUri.isNotBlank() || entry.invoiceDataUrl.isNotBlank()) "Document joint" else ""
                            }),
                            "Contrat" to detailText(entry.contractFileName.ifBlank {
                                if (entry.contractFileUri.isNotBlank() || entry.contractDataUrl.isNotBlank()) "Document joint" else ""
                            }),
                            "Ressources fiscales du foyer" to detailText(entry.householdFiscalResources),
                            "Nombre de personnes du foyer" to detailText(entry.householdPeopleCount),
                            "Année de construction" to detailText(entry.constructionYear),
                            "Statut du bien" to detailPropertyStatus(entry.propertyStatus),
                            "Surface habitable" to detailNumber(entry.habitableSurface, "m2"),
                            "Surface chauffée" to detailNumber(entry.heatedSurface, "m2"),
                            "Nombre de niveaux" to detailNumber(entry.levelsCount)
                        )
                    )
                }
            }

            item {
                SectionCard("Résumé des composants") {
                    DetailRows(
                        rows = listOf(
                            "Nombre de murs" to walls.size.toString(),
                            "Nombre de plafonds" to ceilings.size.toString(),
                            "Nombre de planchers" to floors.size.toString(),
                            "Nombre de portes" to doors.size.toString(),
                            "Nombre de fenêtres" to windows.size.toString(),
                            "Photos générales de la maison" to entry.imageUris.size.toString(),
                            "Photos des sections" to sectionImages.size.toString()
                        )
                    )
                }
            }

            item {
                SectionCard("Document XML") {
                    if (!auditState?.xmlUrl.isNullOrBlank() || !auditState?.dossierUrl.isNullOrBlank()) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            if (!auditState?.xmlUrl.isNullOrBlank()) {
                                Button(
                                    onClick = {
                                        val url = auditState?.xmlUrl.orEmpty()
                                        val manager = context.getSystemService(DownloadManager::class.java)
                                        val requested = runCatching {
                                            val request = DownloadManager.Request(Uri.parse(url))
                                                .setMimeType("application/xml")
                                                .setTitle("Audit XML")
                                                .setDescription("Téléchargement du fichier XML")
                                                .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                                                .setDestinationInExternalPublicDir(
                                                    Environment.DIRECTORY_DOWNLOADS,
                                                    "audit_${entry.id}.xml"
                                                )
                                            manager.enqueue(request)
                                        }.isSuccess
                                        if (requested) {
                                            Toast.makeText(
                                                context,
                                                "Téléchargement XML démarré.",
                                                Toast.LENGTH_SHORT
                                            ).show()
                                        } else {
                                            Toast.makeText(
                                                context,
                                                "Impossible de télécharger le XML.",
                                                Toast.LENGTH_LONG
                                            ).show()
                                        }
                                    },
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Text("Télécharger le XML")
                                }
                            }

                            if (!auditState?.dossierUrl.isNullOrBlank()) {
                                Button(
                                    onClick = {
                                        val url = auditState?.dossierUrl.orEmpty()
                                        val manager = context.getSystemService(DownloadManager::class.java)
                                        val requested = runCatching {
                                            val request = DownloadManager.Request(Uri.parse(url))
                                                .setMimeType("application/zip")
                                                .setTitle("Dossier administratif")
                                                .setDescription("Téléchargement du dossier pour import administratif")
                                                .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                                                .setDestinationInExternalPublicDir(
                                                    Environment.DIRECTORY_DOWNLOADS,
                                                    "dossier_${entry.id}.zip"
                                                )
                                            manager.enqueue(request)
                                        }.isSuccess
                                        if (requested) {
                                            Toast.makeText(
                                                context,
                                                "Téléchargement du dossier démarré.",
                                                Toast.LENGTH_SHORT
                                            ).show()
                                        } else {
                                            Toast.makeText(
                                                context,
                                                "Impossible de télécharger le dossier.",
                                                Toast.LENGTH_LONG
                                            ).show()
                                        }
                                    },
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Text("Télécharger le Dossier (pour import de l'administratif)")
                                }
                            }
                        }
                    } else {
                        Text("XML et dossier non encore disponibles.")
                    }
                }
            }

            item {
                SectionCard("Facture") {
                    val invoiceLink = entry.invoiceFileUri.ifBlank { entry.invoiceDataUrl }
                    if (invoiceLink.isNotBlank()) {
                        Button(
                            onClick = {
                                openDocument(
                                    context,
                                    invoiceLink,
                                    entry.invoiceMimeType,
                                    "Impossible d'ouvrir la facture."
                                )
                            },
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Ouvrir la facture")
                        }
                        if (entry.invoiceFileName.isNotBlank()) {
                            Text("Nom du fichier: ${entry.invoiceFileName}")
                        }
                    } else {
                        Text("Aucune facture jointe.")
                    }
                }
            }

            item {
                SectionCard("Contrat") {
                    val contractLink = entry.contractFileUri.ifBlank { entry.contractDataUrl }
                    if (contractLink.isNotBlank()) {
                        Button(
                            onClick = {
                                openDocument(
                                    context,
                                    contractLink,
                                    entry.contractMimeType,
                                    "Impossible d'ouvrir le contrat."
                                )
                            },
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Ouvrir le contrat")
                        }
                        if (entry.contractFileName.isNotBlank()) {
                            Text("Nom du fichier: ${entry.contractFileName}")
                        }
                    } else {
                        Text("Aucun contrat joint.")
                    }
                }
            }

            item {
                SectionCard("Audit énergétique") {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = { onRefreshAudit(true) },
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Actualiser l'audit")
                        }

                        if (!auditState?.pdfUrl.isNullOrBlank()) {
                            Button(
                                onClick = {
                                    val url = auditState?.pdfUrl.orEmpty()
                                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                                    val launched = runCatching { context.startActivity(intent) }.isSuccess
                                    if (!launched) {
                                        Toast.makeText(
                                            context,
                                            "Impossible d'ouvrir le PDF.",
                                            Toast.LENGTH_LONG
                                        ).show()
                                    }
                                },
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text("Ouvrir le PDF")
                            }
                        }
                    }

                    if (auditState?.isLoading == true) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            CircularProgressIndicator()
                            Text("Chargement de l'audit...")
                        }
                    }

                    when (auditStatus) {
                        "processing" -> {
                            Text(auditState?.message ?: "Creation de l'audit en cours...")
                        }

                        "error" -> {
                            Text(auditState?.message ?: "Erreur pendant la création de l'audit.")
                        }

                        "ready" -> {
                            if (!auditState?.generatedAt.isNullOrBlank()) {
                                DetailRows(
                                    rows = listOf(
                                        "Généré le" to detailText(auditState?.generatedAt.orEmpty())
                                    )
                                )
                            }
                            if (!auditState?.report.isNullOrBlankJson()) {
                                AuditSummaryBlock(report = auditState?.report)
                            } else {
                                Text("Rapport disponible mais contenu vide.")
                            }
                        }

                        else -> {
                            Text(auditState?.message ?: "Creation de l'audit en cours...")
                        }
                    }
                }
            }

            if (walls.isEmpty()) {
                item {
                    SectionCard("Murs") {
                        Text("Aucun mur enregistré.")
                    }
                }
            } else {
                items(walls.size) { index ->
                    val mur = walls[index]
                    SectionCard("Mur ${index + 1}") {
                        DetailRows(
                            rows = listOf(
                                "Surface" to detailNumber(mur.surface, "m2"),
                                "Donne sur" to detailText(mur.donneSur),
                                "Sext" to detailNumber(mur.sext),
                                "Sext isolée" to detailYesNo(mur.sextIsolee),
                                "Sch" to detailNumber(mur.sch),
                                "Sch isolée" to detailYesNo(mur.schIsolee),
                                "Isolation par défaut inconnue" to detailYesNo(mur.isolationParoiDefautInconnu),
                                "Orientation principale" to orientationLabel(
                                    mur.orientationPrincipale.nord,
                                    mur.orientationPrincipale.sud,
                                    mur.orientationPrincipale.est,
                                    mur.orientationPrincipale.ouest
                                ),
                                "Type de mur" to detailText(mur.typeMur),
                                "Épaisseur" to detailText(mur.epaisseur),
                                "Mur ancien avec enduit isolant" to detailYesNo(mur.ancienAvecEnduitIsolant),
                                "Doublage actif" to detailYesNo(mur.doublageActive),
                                "Type de doublage" to detailText(mur.doublageType),
                                "État isolation ajoutée" to detailIsolationStatus(mur.isolationAjoutee.status),
                                "Isolation intérieure" to detailYesNo(mur.isolationAjoutee.interieur),
                                "Isolation extérieure" to detailYesNo(mur.isolationAjoutee.exterieur),
                                "Isolation répartie" to detailYesNo(mur.isolationAjoutee.repartie),
                                "Rupture ponts thermiques" to detailYesNo(mur.isolationAjoutee.rupturePontsThermiques),
                                "R isolant" to detailNumber(mur.isolationAjoutee.rIsolantValue),
                                "Épaisseur isolant" to detailNumber(mur.isolationAjoutee.epaisseurIsolantCm, "cm"),
                                "Année isolation" to detailText(mur.isolationAjoutee.anneeIsolation),
                                "Inertie" to detailText(mur.inertie),
                                "U connu" to detailYesNo(mur.uConnu),
                                "Valeur U" to detailNumber(mur.uValue),
                                "Photos du mur" to mur.imageUris.size.toString()
                            )
                        )
                    }
                }
            }

            if (ceilings.isEmpty()) {
                item {
                    SectionCard("Plafonds") {
                        Text("Aucun plafond enregistré.")
                    }
                }
            } else {
                items(ceilings.size) { index ->
                    val plafond = ceilings[index]
                    SectionCard("Plafond ${index + 1}") {
                        DetailRows(
                            rows = listOf(
                                "Donne sur" to detailText(plafond.donneSur),
                                "Type de plafond" to detailText(plafond.typePlafond),
                                "Sext" to detailNumber(plafond.sext),
                                "État isolation ajoutée" to detailIsolationStatus(plafond.isolationAjoutee.status),
                                "Isolation intérieure" to detailYesNo(plafond.isolationAjoutee.interieur),
                                "Isolation extérieure" to detailYesNo(plafond.isolationAjoutee.exterieur),
                                "Isolation répartie" to detailYesNo(plafond.isolationAjoutee.repartie),
                                "Rupture ponts thermiques" to detailYesNo(plafond.isolationAjoutee.rupturePontsThermiques),
                                "R isolant" to detailNumber(plafond.isolationAjoutee.rIsolantValue),
                                "Épaisseur isolant" to detailNumber(plafond.isolationAjoutee.epaisseurIsolantCm, "cm"),
                                "Année isolation" to detailText(plafond.isolationAjoutee.anneeIsolation),
                                "Inertie" to detailText(plafond.inertie),
                                "U connu" to detailYesNo(plafond.uConnu),
                                "Valeur U" to detailNumber(plafond.uValue),
                                "Photos du plafond" to plafond.imageUris.size.toString()
                            )
                        )
                    }
                }
            }

            if (floors.isEmpty()) {
                item {
                    SectionCard("Planchers") {
                        Text("Aucun plancher enregistré.")
                    }
                }
            } else {
                items(floors.size) { index ->
                    val plancher = floors[index]
                    SectionCard("Plancher ${index + 1}") {
                        DetailRows(
                            rows = listOf(
                                "Donne sur" to detailText(plancher.donneSur),
                                "Type de plancher" to detailText(plancher.typePlancher),
                                "Périmètre du plancher sur l'ext" to detailNumber(plancher.perimetrePlancherExt),
                                "État isolation ajoutée" to detailIsolationStatus(plancher.isolationAjoutee.status),
                                "Isolation intérieure" to detailYesNo(plancher.isolationAjoutee.interieur),
                                "Isolation extérieure" to detailYesNo(plancher.isolationAjoutee.exterieur),
                                "Isolation répartie" to detailYesNo(plancher.isolationAjoutee.repartie),
                                "Rupture ponts thermiques" to detailYesNo(plancher.isolationAjoutee.rupturePontsThermiques),
                                "R isolant" to detailNumber(plancher.isolationAjoutee.rIsolantValue),
                                "Épaisseur isolant" to detailNumber(plancher.isolationAjoutee.epaisseurIsolantCm, "cm"),
                                "Année isolation" to detailText(plancher.isolationAjoutee.anneeIsolation),
                                "Inertie" to detailText(plancher.inertie),
                                "U connu" to detailYesNo(plancher.uConnu),
                                "Valeur U" to detailNumber(plancher.uValue),
                                "Photos du plancher" to plancher.imageUris.size.toString()
                            )
                        )
                    }
                }
            }

            if (doors.isEmpty()) {
                item {
                    SectionCard("Portes") {
                        Text("Aucune porte enregistrée.")
                    }
                }
            } else {
                items(doors.size) { index ->
                    val porte = doors[index]
                    SectionCard("Porte ${index + 1}") {
                        DetailRows(
                            rows = listOf(
                                "Implantation" to detailText(porte.implantation),
                                "Retour isolant" to detailYesNo(porte.retourIsolant),
                                "Nature" to detailText(porte.nature),
                                "Paroi sélectionnée" to detailText(porte.paroiSelectionnee),
                                "Soustraire surface de la paroi" to detailYesNo(porte.soustraireSurfaceParoi),
                                "Pas en contact avec paroi opaque" to detailYesNo(porte.pasEnContactParoiOpaque),
                                "Photos de la porte" to porte.imageUris.size.toString()
                            )
                        )
                    }
                }
            }

            if (windows.isEmpty()) {
                item {
                    SectionCard("Fenêtres") {
                        Text("Aucune fenêtre enregistrée.")
                    }
                }
            } else {
                items(windows.size) { index ->
                    val fenetre = windows[index]
                    SectionCard("Fenêtre ${index + 1}") {
                        DetailRows(
                            rows = listOf(
                                "Type de menuiserie" to detailText(fenetre.typeMenuiserie),
                                "Type de pose" to detailText(fenetre.typePose),
                                "Matériau" to detailText(fenetre.materiau),
                                "Fermetures" to detailText(fenetre.fermetures),
                                "Paroi sélectionnée" to detailText(fenetre.paroiSelectionnee),
                                "Soustraire surface de la paroi" to detailYesNo(fenetre.soustraireSurfaceParoi),
                                "Véranda ou pas de contact opaque" to detailYesNo(fenetre.verandaOuPasContactOpaque),
                                "Inclinaison" to detailText(fenetre.inclinaison),
                                "Orientation" to detailText(fenetre.orientation),
                                "Photos de la fenêtre" to fenetre.imageUris.size.toString()
                            )
                        )
                    }
                }
            }

            item {
                SectionCard("Chauffage") {
                    DetailRows(
                        rows = listOf(
                            "Nature de l'installation" to detailText(entry.buildingComponents.chauffage.natureInstallation),
                            "Filtre générateur" to detailText(entry.buildingComponents.chauffage.filtreGenerateur),
                            "Générateur" to detailText(entry.buildingComponents.chauffage.generateur),
                            "Autre générateur" to detailText(entry.buildingComponents.chauffage.autreGenerateur),
                            "Année d'installation" to detailText(entry.buildingComponents.chauffage.anneeInstallation),
                            "Année estimée" to detailYesNo(entry.buildingComponents.chauffage.anneeEstimee),
                            "Émetteurs" to detailText(entry.buildingComponents.chauffage.emetteurs),
                            "Rendements" to detailText(entry.buildingComponents.chauffage.rendements),
                            "Commentaires" to detailText(entry.buildingComponents.chauffage.commentaires),
                            "Recommandations" to detailText(entry.buildingComponents.chauffage.recommandations),
                            "Justificatifs" to detailText(entry.buildingComponents.chauffage.justificatifs),
                            "Photos du chauffage" to entry.buildingComponents.chauffage.imageUris.size.toString()
                        )
                    )
                }
            }

            item {
                SectionCard("ECS") {
                    DetailRows(
                        rows = listOf(
                            "Description ECS" to detailText(entry.buildingComponents.ecs.description),
                            "Système" to detailText(entry.buildingComponents.ecs.systeme.ifBlank { entry.buildingComponents.ecs.type }),
                            "Filtre générateur" to detailText(entry.buildingComponents.ecs.filtreGenerateur),
                            "Générateur" to detailText(entry.buildingComponents.ecs.generateur),
                            "Autre générateur" to detailText(entry.buildingComponents.ecs.autreGenerateur),
                            "Générateur placé hors volume chauffé" to detailYesNo(entry.buildingComponents.ecs.generateurPlaceHorsVolumeChauffe),
                            "Chaudière murale" to detailYesNo(entry.buildingComponents.ecs.chaudiereMurale),
                            "Niveaux desservis" to detailNumber(entry.buildingComponents.ecs.niveauxDesservis),
                            "Couplé avec un système solaire" to detailYesNo(entry.buildingComponents.ecs.coupleAvecSystemeSolaire),
                            "Année d'installation" to detailText(entry.buildingComponents.ecs.anneeInstallation),
                            "Contenance ballon" to detailText(entry.buildingComponents.ecs.contenanceBallon),
                            "Photos ECS" to entry.buildingComponents.ecs.imageUris.size.toString()
                        )
                    )
                }
            }

            item {
                SectionCard("Images de la maison") {
                    if (entry.imageUris.isEmpty()) {
                        Text("Aucune image enregistrée.")
                    } else {
                        entry.imageUris.forEachIndexed { index, uriString ->
                            AsyncImage(
                                model = Uri.parse(uriString),
                                contentDescription = "Photo maison ${index + 1}",
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(220.dp)
                                    .clip(RoundedCornerShape(12.dp)),
                                contentScale = ContentScale.Crop
                            )
                        }
                    }
                }
            }

            item {
                SectionCard("Images par section") {
                    if (sectionImages.isEmpty()) {
                        Text("Aucune image de section enregistrée.")
                    } else {
                        sectionImages.forEachIndexed { index, pair ->
                            Text("${pair.first} - photo ${index + 1}", fontWeight = FontWeight.Medium)
                            AsyncImage(
                                model = Uri.parse(pair.second),
                                contentDescription = "${pair.first} photo ${index + 1}",
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(220.dp)
                                    .clip(RoundedCornerShape(12.dp)),
                                contentScale = ContentScale.Crop
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun JsonObject?.isNullOrBlankJson(): Boolean = this == null || this.isEmpty()

private fun auditLabelFromKey(key: String): String {
    val cleaned = key.trim().replace('_', ' ')
    if (cleaned.isEmpty()) return key
    return cleaned.replaceFirstChar { char ->
        if (char.isLowerCase()) {
            char.titlecase(Locale.getDefault())
        } else {
            char.toString()
        }
    }
}

private fun JsonObject.objectOrNull(key: String): JsonObject? = this[key] as? JsonObject

private fun JsonObject.arrayOrNull(key: String): JsonArray? = this[key] as? JsonArray

private fun JsonObject.stringOrNull(key: String): String? {
    val primitive = this[key] as? JsonPrimitive ?: return null
    val raw = primitive.contentOrNull ?: primitive.toString().trim('"')
    return raw.trim().takeIf { it.isNotEmpty() }
}

private fun JsonObject.numberOrNull(key: String): Double? {
    val primitive = this[key] as? JsonPrimitive ?: return null
    return primitive.doubleOrNull ?: primitive.contentOrNull?.replace(',', '.')?.toDoubleOrNull()
}

private fun formatAuditText(value: String?): String = value?.trim()?.takeIf { it.isNotEmpty() } ?: "Non renseigné"

private fun formatAuditNumber(value: Double?, unit: String = "", decimals: Int = 1): String {
    if (value == null || value.isNaN() || value.isInfinite()) return "Non renseigné"
    val text = String.format(Locale.FRANCE, "%.${decimals}f", value)
    return if (unit.isBlank()) text else "$text $unit"
}

private fun formatAuditMoney(value: Double?): String {
    val text = formatAuditNumber(value, decimals = 0)
    return if (text == "Non renseigné") text else "$text €"
}

private fun formatAuditPercent(value: Double?): String {
    val text = formatAuditNumber(value, decimals = 1)
    return if (text == "Non renseigné") text else "$text %"
}

private fun keepImportantRows(rows: List<Pair<String, String>>): List<Pair<String, String>> {
    return rows.filter { (_, value) ->
        value.isNotBlank() && value != "Non renseigné"
    }
}

private fun summarizeStepWork(step: JsonObject): String {
    val descriptions = (step.arrayOrNull("travaux") ?: JsonArray(emptyList()))
        .mapNotNull { it as? JsonObject }
        .mapNotNull { work ->
            work.stringOrNull("description") ?: work.stringOrNull("lot")
        }
        .take(2)
    return if (descriptions.isEmpty()) "Non renseigné" else descriptions.joinToString(" | ")
}

private fun topDeperditionRows(deperditions: JsonObject?): List<Pair<String, String>> {
    if (deperditions == null) return emptyList()
    val lossLabels = listOf(
        "dp_toiture" to "Toiture",
        "dp_murs" to "Murs",
        "dp_plancher" to "Plancher",
        "dp_vitrage" to "Vitrages",
        "dp_portes" to "Portes",
        "dp_ponts_thermiques" to "Ponts thermiques",
        "dp_renouvellement_air" to "Renouvellement d'air"
    )
    return lossLabels
        .mapNotNull { (key, label) ->
            deperditions.numberOrNull(key)?.let { value -> label to value }
        }
        .sortedByDescending { it.second }
        .take(3)
        .mapIndexed { index, (label, value) ->
            "Poste majeur ${index + 1}" to "$label: ${formatAuditNumber(value, decimals = 1)}"
        }
}

@Composable
private fun AuditSummarySection(
    title: String,
    rows: List<Pair<String, String>>,
    note: String? = null
) {
    val filteredRows = keepImportantRows(rows)
    val noteText = formatAuditText(note)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFFF8FCFF))
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(title, fontWeight = FontWeight.SemiBold, color = Color(0xFF1A4A56))
        if (filteredRows.isNotEmpty()) {
            DetailRows(rows = filteredRows)
        } else {
            Text("Aucune donnée importante.")
        }
        if (noteText != "Non renseigné") {
            Text(noteText, color = Color(0xFF4E6670))
        }
    }
}

@Composable
private fun AuditSummaryBlock(report: JsonObject?) {
    if (report == null || report.isEmpty()) {
        Text("Rapport disponible mais contenu vide.")
        return
    }

    val building = report.objectOrNull("building")
    val deperditions = report.objectOrNull("deperditions")
    val consommations = report.objectOrNull("consommations_initiales")
    val scenarios = report.arrayOrNull("scenarios") ?: JsonArray(emptyList())
    val comparison = report.arrayOrNull("comparison") ?: JsonArray(emptyList())
    val opiqibiDetail = report.objectOrNull("opiqibi_detail")

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        AuditSummarySection(
            title = "Synthèse globale",
            rows = listOf(
                "Version" to formatAuditText(report.stringOrNull("version")),
                "Date de génération" to formatAuditText(report.stringOrNull("generated_at")),
                "Score OPIQIBI" to formatAuditNumber(report.numberOrNull("opiqibi_score"), unit = "/20", decimals = 2)
            )
        )

        if (building != null) {
            AuditSummarySection(
                title = "Bâtiment",
                rows = listOf(
                    "Référence" to formatAuditText(building.stringOrNull("reference")),
                    "Adresse" to formatAuditText(building.stringOrNull("adresse")),
                    "Type de bien" to formatAuditText(building.stringOrNull("type_bien")),
                    "Année construction" to formatAuditNumber(building.numberOrNull("annee_construction"), decimals = 0),
                    "Surface habitable" to formatAuditNumber(building.numberOrNull("surface_habitable"), unit = "m2", decimals = 1),
                    "Nombre de niveaux" to formatAuditNumber(building.numberOrNull("nombre_niveaux"), decimals = 0),
                    "Zone climatique" to formatAuditText(building.stringOrNull("zone_climatique")),
                    "Classe DPE actuelle" to formatAuditText(building.stringOrNull("classe_dpe_actuel")),
                    "Classe GES actuelle" to formatAuditText(building.stringOrNull("classe_ges_actuel")),
                    "CEP actuel" to formatAuditNumber(building.numberOrNull("cep_m2_actuel"), unit = "kWhEP/m2.an", decimals = 1),
                    "GES actuel" to formatAuditNumber(building.numberOrNull("ges_m2_actuel"), unit = "kgCO2/m2.an", decimals = 2),
                    "Coût annuel actuel" to formatAuditMoney(building.numberOrNull("cout_annuel_actuel"))
                )
            )
        }

        if (consommations != null) {
            AuditSummarySection(
                title = "Consommations initiales",
                rows = listOf(
                    "EP totale" to formatAuditNumber(consommations.numberOrNull("ep_total"), unit = "kWh/an", decimals = 1),
                    "EP/m2" to formatAuditNumber(consommations.numberOrNull("ep_m2"), unit = "kWhEP/m2.an", decimals = 1),
                    "EF/m2" to formatAuditNumber(consommations.numberOrNull("ef_m2"), unit = "kWhEF/m2.an", decimals = 1),
                    "GES/m2" to formatAuditNumber(consommations.numberOrNull("ges_m2"), unit = "kgCO2/m2.an", decimals = 2),
                    "Coût annuel" to formatAuditMoney(consommations.numberOrNull("cout_total"))
                )
            )
        }

        if (deperditions != null) {
            AuditSummarySection(
                title = "Déperditions",
                rows = listOf(
                    "Déperditions totales" to formatAuditNumber(deperditions.numberOrNull("dp_total"), decimals = 1)
                ) + topDeperditionRows(deperditions)
            )
        }

        if (scenarios.isNotEmpty()) {
            AuditSummarySection(
                title = "Scénarios de travaux",
                rows = listOf("Nombre de scénarios" to scenarios.size.toString())
            )
            scenarios.forEachIndexed { scenarioIndex, scenarioElement ->
                val scenario = scenarioElement as? JsonObject ?: return@forEachIndexed
                val scenarioName = formatAuditText(scenario.stringOrNull("nom"))
                val steps = scenario.arrayOrNull("etapes") ?: JsonArray(emptyList())
                val scenarioTitle = "Scénario ${scenario.numberOrNull("numero")?.toInt() ?: (scenarioIndex + 1)} - ${if (scenarioName == "Non renseigné") "Sans nom" else scenarioName}"

                AuditSummarySection(
                    title = scenarioTitle,
                    rows = listOf(
                        "Étapes" to steps.size.toString(),
                        "Classe DPE finale" to formatAuditText(scenario.stringOrNull("classe_dpe_finale")),
                        "Classe GES finale" to formatAuditText(scenario.stringOrNull("classe_ges_finale")),
                        "CEP final" to formatAuditNumber(scenario.numberOrNull("cep_m2_final"), unit = "kWhEP/m2.an", decimals = 1),
                        "GES final" to formatAuditNumber(scenario.numberOrNull("ges_m2_final"), unit = "kgCO2/m2.an", decimals = 2),
                        "Coût total TTC" to formatAuditMoney(scenario.numberOrNull("cout_total_ttc")),
                        "Aides totales" to formatAuditMoney(scenario.numberOrNull("aide_totale")),
                        "Reste à charge" to formatAuditMoney(scenario.numberOrNull("reste_a_charge_total")),
                        "Gain facture annuel" to formatAuditMoney(scenario.numberOrNull("gain_facture_annuel")),
                        "Temps de retour (aides)" to formatAuditNumber(scenario.numberOrNull("temps_retour_aide"), unit = "ans", decimals = 1)
                    ),
                    note = scenario.stringOrNull("objectif")
                )

                steps.forEachIndexed stepLoop@{ stepIndex, stepElement ->
                    val step = stepElement as? JsonObject ?: return@stepLoop
                    val stepTitle = "Étape ${step.numberOrNull("ordre")?.toInt() ?: (stepIndex + 1)} - ${formatAuditText(step.stringOrNull("nom"))}"
                    AuditSummarySection(
                        title = stepTitle,
                        rows = listOf(
                            "Travaux principaux" to summarizeStepWork(step),
                            "Coût étape TTC" to formatAuditMoney(step.numberOrNull("cout_total_ttc")),
                            "Aides étape" to formatAuditMoney(step.numberOrNull("aide_totale")),
                            "Reste à charge" to formatAuditMoney(step.numberOrNull("reste_a_charge")),
                            "Classe DPE" to formatAuditText(step.stringOrNull("classe_dpe")),
                            "Classe GES" to formatAuditText(step.stringOrNull("classe_ges")),
                            "Gain EP" to formatAuditPercent(step.numberOrNull("gain_ep_pct")),
                            "Gain facture" to formatAuditMoney(step.numberOrNull("gain_facture"))
                        )
                    )
                }
            }
        }

        if (comparison.isNotEmpty()) {
            val comparisonRows = comparison.mapIndexedNotNull { index, element ->
                val item = element as? JsonObject ?: return@mapIndexedNotNull null
                val label = item.stringOrNull("scenario_nom")
                    ?: "Scénario ${item.numberOrNull("scenario_numero")?.toInt() ?: (index + 1)}"
                val summary = listOf(
                    "gain EP ${formatAuditPercent(item.numberOrNull("gain_ep_pct"))}",
                    "coût ${formatAuditMoney(item.numberOrNull("cout_total_ttc"))}",
                    "reste ${formatAuditMoney(item.numberOrNull("reste_a_charge"))}"
                ).joinToString(" | ")
                label to summary
            }
            if (comparisonRows.isNotEmpty()) {
                AuditSummarySection(title = "Comparaison rapide", rows = comparisonRows)
            }
        }

        if (opiqibiDetail != null) {
            val sectionScoreRows = opiqibiDetail.objectOrNull("section_scores")
                ?.entries
                ?.mapNotNull { (key, value) ->
                    val score = (value as? JsonPrimitive)?.doubleOrNull ?: return@mapNotNull null
                    auditLabelFromKey(key) to formatAuditNumber(score, unit = "/20", decimals = 1)
                }
                ?.sortedBy { it.first }
                ?: emptyList()
            AuditSummarySection(
                title = "Qualité OPIQIBI",
                rows = listOf(
                    "Résultat" to if ((opiqibiDetail["passing"] as? JsonPrimitive)?.contentOrNull == "true") "Validé" else "À corriger"
                ) + sectionScoreRows
            )
        }

        AuditSummarySection(
            title = "Recommandations",
            rows = listOf(
                "Synthèse" to formatAuditText(report.stringOrNull("recommandation_generale")),
                "Observations" to formatAuditText(report.stringOrNull("observations"))
            )
        )
    }
}

@Composable
private fun DetailRows(rows: List<Pair<String, String>>) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        rows.forEach { (label, value) ->
            DetailRow(label = label, value = value)
        }
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFFF2F7FA))
            .padding(horizontal = 10.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            modifier = Modifier.weight(0.45f),
            fontWeight = FontWeight.Medium,
            color = Color(0xFF1A4A56)
        )
        Text(
            text = value,
            modifier = Modifier.weight(0.55f),
            color = Color(0xFF1B1B1B)
        )
    }
}

private fun detailText(value: String): String = value.trim().ifBlank { "Non renseigné" }

private fun detailNumber(value: Float?, unit: String = ""): String {
    if (value == null) return "Non renseigné"
    val raw = value.toString().replace('.', ',')
    return if (unit.isBlank()) raw else "$raw $unit"
}

private fun detailYesNo(value: Boolean): String = if (value) "Oui" else "Non"

private fun detailPropertyStatus(value: String): String = when (value.trim().lowercase(Locale.ROOT)) {
    "occupant" -> "Occupant"
    "bailleur" -> "Bailleur"
    "locataire" -> "Locataire"
    else -> detailText(value)
}

private fun detailIsolationStatus(value: String): String = when (value.trim().lowercase(Locale.ROOT)) {
    "aucune" -> "Aucune"
    "inconnue" -> "Inconnue"
    "renseignee", "renseignée" -> "Renseignée"
    else -> detailText(value)
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun EntryCard(
    entry: AuditEntry,
    onClick: (() -> Unit)? = null,
    onLongClick: (() -> Unit)? = null
) {
    val wallCount = if (entry.buildingComponents.murs.isNotEmpty()) {
        entry.buildingComponents.murs.size
    } else if (entry.buildingComponents.mur.typeMur.isNotBlank()) {
        1
    } else {
        0
    }
    val firstWall = entry.buildingComponents.murs.firstOrNull()?.typeMur
        ?: entry.buildingComponents.mur.typeMur
    val firstPlafond = entry.buildingComponents.plafonds.firstOrNull()?.typePlafond
        ?: entry.buildingComponents.plafond.typePlafond
    val firstPlancher = entry.buildingComponents.planchers.firstOrNull()?.typePlancher
        ?: entry.buildingComponents.plancher.typePlancher
    val cardModifier = Modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(16.dp))
        .then(
            if (onClick != null || onLongClick != null) {
                Modifier.combinedClickable(
                    onClick = { onClick?.invoke() },
                    onLongClick = onLongClick
                )
            } else {
                Modifier
            }
        )

    ElevatedCard(
        modifier = cardModifier,
        colors = CardDefaults.elevatedCardColors(containerColor = Color(0xFFFAFDFF)),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = entry.fullName.ifBlank { "Sans nom" },
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = formatDate(entry.createdAt),
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFF5D7185)
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                SummaryPill("Visite ${entry.visitDate.ifBlank { "-" }}")
                SummaryPill("Murs $wallCount")
                SummaryPill("Photos ${entry.imageUris.size}")
            }
            Text(
                text = "Mur principal: ${firstWall.ifBlank { "-" }}",
                style = MaterialTheme.typography.bodySmall
            )
            Text(
                text = "Plafond: ${firstPlafond.ifBlank { "-" }}",
                style = MaterialTheme.typography.bodySmall
            )
            Text(
                text = "Plancher: ${firstPlancher.ifBlank { "-" }}",
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFF334D64)
            )
        }
    }
}

private fun formatDate(time: Long): String {
    val formatter = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
    return formatter.format(Date(time))
}

private fun formatTrialUnixSeconds(seconds: Long?): String {
    if (seconds == null || seconds <= 0L) return "-"
    return formatDate(seconds * 1000L)
}

private fun trialRemainingDays(trial: TrialStatus): Long {
    val remaining = trial.remainingSeconds.coerceAtLeast(0L)
    if (remaining <= 0L) return 0L
    return (remaining + 86_399L) / 86_400L
}

private fun trialStatusLabel(trial: TrialStatus?): String {
    if (trial == null) return "Inconnu"
    if (trial.bypass) return "∞ Illimité"
    if (!trial.active) return "Expiré"
    return "${trialRemainingDays(trial)} j restants"
}

private fun trialExpirationLabel(trial: TrialStatus?): String {
    if (trial == null) return "-"
    if (trial.bypass) return "∞ Illimité (code invité)"
    return formatTrialUnixSeconds(trial.expiresAt)
}
