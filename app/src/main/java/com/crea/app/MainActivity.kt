package com.crea.app

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val CreaColorScheme = lightColorScheme(
    primary = Color(0xFF146B7A),
    onPrimary = Color.White,
    secondary = Color(0xFFB46A2A),
    background = Color(0xFFF8F6F1),
    surface = Color.White,
    onSurface = Color(0xFF1B1B1B)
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
    "Installation de chauffage avec appoint (insert, poêle bois, biomasse)",
    "Installation de chauffage avec appoint (insert, poêle bois, biomasse) et chauffage électrique dans la salle de bain",
    "Installation de chauffage par (insert/poêle bois/biomasse) avec un chauffage électrique dans la salle de bain",
    "Installation de chauffage chaudière bois avec relève par chaudière ou une PAC",
    "Installation de chauffage PAC avec relève par chaudière",
    "Installation de chauffage PAC avec relève par chaudière condensation (Hybride)",
    "Installation de chauffage PAC avec relève par chaudière avec appoint (insert/poêle bois/biomasse)",
    "Installation de chauffage collectif avec base et appoint",
    "Convecteurs bi-jonction"
)

private val chauffageFilters = listOf("Tous", "Electricité", "Gaz", "GPL", "Fioul", "Bois", "Autres")

private val generateurElectriciteOptions = listOf(
    "Electrique - Chaudière électrique",
    "Electrique - Convecteur électrique NFC, NF** et NF***",
    "Electrique - Radiateur électrique à accumulation",
    "Electrique - Radiateur électrique à inertie (modélisé comme un radiateur à accumulation)",
    "Electrique - Radiateur électrique à inertie (modélisé comme un radiateur NFC, NF** et NF***)",
    "Electrique - Radiateur électrique à fluide caloporteur (modélisé comme un radiateur à accumulation)",
    "Electrique - Radiateur électrique à fluide caloporteur (modélisé comme un radiateur NFC, NF** et NF***)",
    "Electrique - PAC air/air sans réseau de distribution installée avant 2008",
    "Electrique - PAC air/air sans réseau de distribution installée entre 2008 et 2014",
    "Electrique - PAC air/air sans réseau de distribution installée à partir de 2015",
    "Electrique - PAC air/air installée avant 2008",
    "Electrique - PAC air/air installée entre 2008 et 2014",
    "Electrique - PAC air/air installée à partir de 2015",
    "Electrique - Plancher rayonnant électrique avec régulation terminale",
    "Electrique - Plancher rayonnant électrique sans régulation terminale",
    "Electrique - Plafond rayonnant électrique avec régulation terminale",
    "Electrique - Plafond rayonnant électrique sans régulation terminale",
    "Electrique - Autres émetteurs à effet joule",
    "Autre (saisie manuelle)"
)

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

    var currentScreenName by rememberSaveable { mutableStateOf(HomeScreen.MENU.name) }
    var selectedEntryId by rememberSaveable { mutableStateOf<String?>(null) }
    var editingEntryId by rememberSaveable { mutableStateOf<String?>(null) }
    var editingEntryCreatedAt by rememberSaveable { mutableStateOf<Long?>(null) }

    var visitDate by rememberSaveable { mutableStateOf("") }
    var fullName by rememberSaveable { mutableStateOf("") }
    var phone by rememberSaveable { mutableStateOf("") }
    var address by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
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

    var tabIndex by rememberSaveable { mutableIntStateOf(0) }
    val tabs = listOf("Bâtiment", "Mur", "Plafond", "Plancher", "Porte", "Fenêtres", "Chauffage")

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

    var plancherDonneSur by rememberSaveable { mutableStateOf("") }
    var plancherType by rememberSaveable { mutableStateOf("") }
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
        "Emetteurs",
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
        if (plafondType.isNotBlank()) {
            add("Plafond: $plafondType donnant sur ${plafondDonneSur.ifBlank { "(inconnu)" }}")
        }
        if (plancherType.isNotBlank()) {
            add("Plancher: $plancherType donnant sur ${plancherDonneSur.ifBlank { "(inconnu)" }}")
        }
    }

    val generateurOptions = when (chauffageFiltre) {
        "Electricité", "Tous" -> generateurElectriciteOptions
        else -> listOf("Autre (saisie manuelle)")
    }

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

    val selectedEntry = selectedEntryId?.let { id ->
        uiState.entries.firstOrNull { it.id == id }
    }

    val resetForm: () -> Unit = {
        editingEntryId = null
        editingEntryCreatedAt = null
        visitDate = ""
        fullName = ""
        phone = ""
        address = ""
        email = ""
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

        plancherDonneSur = ""
        plancherType = ""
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
    }

    val loadEntryIntoForm: (AuditEntry) -> Unit = { entry ->
        resetForm()
        editingEntryId = entry.id
        editingEntryCreatedAt = entry.createdAt
        selectedEntryId = entry.id

        visitDate = entry.visitDate
        fullName = entry.fullName
        phone = entry.phone
        address = entry.address
        email = entry.email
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

        val plafond = entry.buildingComponents.plafond
        plafondDonneSur = plafond.donneSur
        plafondType = plafond.typePlafond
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

        val plancher = entry.buildingComponents.plancher
        plancherDonneSur = plancher.donneSur
        plancherType = plancher.typePlancher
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
                onDismissMessage = viewModel::dismissMessage
            )
            return
        }

        HomeScreen.DETAIL -> {
            if (selectedEntry != null) {
                EntryDetailScreen(
                    entry = selectedEntry,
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
                    onDismissMessage = viewModel::dismissMessage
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
                    colors = listOf(Color(0xFFE7F6F7), Color(0xFFFDF8EF), Color(0xFFF9FBFC))
                )
            )
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 20.dp, bottom = 36.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item { HeaderCard() }

            item {
                SectionCard(if (isEditing) "Modifier le logement" else "Nouveau logement") {
                    Button(
                        onClick = {
                            resetForm()
                            currentScreenName = HomeScreen.MENU.name
                        },
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Retour au menu")
                    }
                }
            }

            item {
                SectionCard("Connexion serveur") {
                    AuditTextField(
                        label = "Port serveur (IP fixe: 88.165.24.84)",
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
                ScrollableTabRow(selectedTabIndex = tabIndex) {
                    tabs.forEachIndexed { index, title ->
                        Tab(selected = tabIndex == index, onClick = { tabIndex = index }, text = { Text(title) })
                    }
                }
            }

            when (tabIndex) {
                0 -> item {
                    SectionCard("Informations bâtiment") {
                        AuditTextField("Date de la visite", visitDate, { visitDate = it })
                        AuditTextField("Nom et Prénom", fullName, { fullName = it })
                        AuditTextField("Téléphone", phone, { phone = it }, KeyboardType.Phone)
                        AuditTextField("Adresse", address, { address = it })
                        AuditTextField("E-mail", email, { email = it }, KeyboardType.Email)
                        AuditTextField("Ressources fiscales du foyer", householdFiscalResources, { householdFiscalResources = it })
                        AuditTextField("Nombre de personne dans le foyer", householdPeopleCount, { householdPeopleCount = it }, KeyboardType.Number)
                        AuditTextField("Année de construction", constructionYear, { constructionYear = it }, KeyboardType.Number)
                        ChoiceChips("Propriété", listOf("occupant", "bailleur"), propertyStatus) { propertyStatus = it }
                        AuditTextField("Surface habitable", habitableSurface, { habitableSurface = it }, KeyboardType.Number)
                        AuditTextField("Surface chauffée", heatedSurface, { heatedSurface = it }, KeyboardType.Number)
                        AuditTextField("Nombre des niveaux", levelsCount, { levelsCount = it }, KeyboardType.Number)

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
                    }
                }

                3 -> item {
                    SectionCard("Plancher") {
                        ListSelector("Le plancher donne sur", plancherDonneSurOptions, plancherDonneSur) { plancherDonneSur = it }
                        ListSelector("Type de plancher", plancherTypeOptions, plancherType) { plancherType = it }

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
                            2 -> AuditTextField("Emetteurs", chauffageEmetteurs, { chauffageEmetteurs = it })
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
            }

            item {
                Button(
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

                        val draftEntry = AuditEntry(
                            visitDate = visitDate.trim(),
                            fullName = fullName.trim(),
                            phone = phone.trim(),
                            address = address.trim(),
                            email = email.trim(),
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
                                plafond = PlafondComponent(
                                    donneSur = plafondDonneSur,
                                    typePlafond = plafondType,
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
                                ),
                                plancher = PlancherComponent(
                                    donneSur = plancherDonneSur,
                                    typePlancher = plancherType,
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
                                ),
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
                    modifier = Modifier.fillMaxWidth(),
                    enabled = canSave && !uiState.isSaving,
                    shape = RoundedCornerShape(16.dp)
                ) {
                    if (uiState.isSaving) {
                        CircularProgressIndicator(color = MaterialTheme.colorScheme.onPrimary)
                    } else {
                        Text(if (isEditing) "Mettre à jour" else "Sauvegarder")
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
private fun HeaderCard() {
    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.elevatedCardColors(containerColor = Color(0xFF0E3A42))
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = "crea app",
                color = Color.White,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Spécification Liciel: listes, nombres, checkmarks, onglets, règles d'activation.",
                color = Color(0xFFD2EEF2),
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

@Composable
private fun SectionCard(title: String, content: @Composable ColumnScope.() -> Unit) {
    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.elevatedCardColors(containerColor = Color.White),
        shape = RoundedCornerShape(18.dp)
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
    enabled: Boolean = true
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        modifier = Modifier.fillMaxWidth(),
        keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = keyboardType),
        singleLine = true,
        shape = RoundedCornerShape(12.dp),
        enabled = enabled
    )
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
    onDismissMessage: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFFE7F6F7), Color(0xFFFDF8EF), Color(0xFFF9FBFC))
                )
            )
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 20.dp, bottom = 36.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item { HeaderCard() }

            item {
                SectionCard("Menu") {
                    Button(
                        onClick = onNewHouse,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("+ Nouvelle maison")
                    }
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
                Text(
                    text = "Entrées enregistrées (${uiState.entries.size})",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "Appui court: détails. Appui long: modifier.",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFF4E6670)
                )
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
private fun EntryDetailScreen(entry: AuditEntry, onBack: () -> Unit, onEdit: () -> Unit) {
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

    val sectionImages = remember(entry) {
        buildList<Pair<String, String>> {
            walls.forEachIndexed { index, mur ->
                mur.imageUris.forEach { uri -> add("Mur ${index + 1}" to uri) }
            }

            entry.buildingComponents.plafond.imageUris.forEach { uri -> add("Plafond" to uri) }
            entry.buildingComponents.plancher.imageUris.forEach { uri -> add("Plancher" to uri) }

            doors.forEachIndexed { index, porte ->
                porte.imageUris.forEach { uri -> add("Porte ${index + 1}" to uri) }
            }

            windows.forEachIndexed { index, fenetre ->
                fenetre.imageUris.forEach { uri -> add("Fenêtre ${index + 1}" to uri) }
            }

            entry.buildingComponents.chauffage.imageUris.forEach { uri -> add("Chauffage" to uri) }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFFE7F6F7), Color(0xFFFDF8EF), Color(0xFFF9FBFC))
                )
            )
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 20.dp, bottom = 36.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item { HeaderCard() }

            item {
                SectionCard("Entrée enregistrée") {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(onClick = onBack, shape = RoundedCornerShape(12.dp)) {
                            Text("Retour au menu")
                        }
                        Button(onClick = onEdit, shape = RoundedCornerShape(12.dp)) {
                            Text("Modifier cette entrée")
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
                            "Nom complet" to detailText(entry.fullName),
                            "Téléphone" to detailText(entry.phone),
                            "Adresse" to detailText(entry.address),
                            "Email" to detailText(entry.email),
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
                            "Nombre de portes" to doors.size.toString(),
                            "Nombre de fenêtres" to windows.size.toString(),
                            "Photos générales de la maison" to entry.imageUris.size.toString(),
                            "Photos des sections" to sectionImages.size.toString()
                        )
                    )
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

            item {
                SectionCard("Plafond") {
                    DetailRows(
                        rows = listOf(
                            "Donne sur" to detailText(entry.buildingComponents.plafond.donneSur),
                            "Type de plafond" to detailText(entry.buildingComponents.plafond.typePlafond),
                            "État isolation ajoutée" to detailIsolationStatus(entry.buildingComponents.plafond.isolationAjoutee.status),
                            "Isolation intérieure" to detailYesNo(entry.buildingComponents.plafond.isolationAjoutee.interieur),
                            "Isolation extérieure" to detailYesNo(entry.buildingComponents.plafond.isolationAjoutee.exterieur),
                            "Isolation répartie" to detailYesNo(entry.buildingComponents.plafond.isolationAjoutee.repartie),
                            "Rupture ponts thermiques" to detailYesNo(entry.buildingComponents.plafond.isolationAjoutee.rupturePontsThermiques),
                            "R isolant" to detailNumber(entry.buildingComponents.plafond.isolationAjoutee.rIsolantValue),
                            "Épaisseur isolant" to detailNumber(entry.buildingComponents.plafond.isolationAjoutee.epaisseurIsolantCm, "cm"),
                            "Année isolation" to detailText(entry.buildingComponents.plafond.isolationAjoutee.anneeIsolation),
                            "Inertie" to detailText(entry.buildingComponents.plafond.inertie),
                            "U connu" to detailYesNo(entry.buildingComponents.plafond.uConnu),
                            "Valeur U" to detailNumber(entry.buildingComponents.plafond.uValue),
                            "Photos du plafond" to entry.buildingComponents.plafond.imageUris.size.toString()
                        )
                    )
                }
            }

            item {
                SectionCard("Plancher") {
                    DetailRows(
                        rows = listOf(
                            "Donne sur" to detailText(entry.buildingComponents.plancher.donneSur),
                            "Type de plancher" to detailText(entry.buildingComponents.plancher.typePlancher),
                            "État isolation ajoutée" to detailIsolationStatus(entry.buildingComponents.plancher.isolationAjoutee.status),
                            "Isolation intérieure" to detailYesNo(entry.buildingComponents.plancher.isolationAjoutee.interieur),
                            "Isolation extérieure" to detailYesNo(entry.buildingComponents.plancher.isolationAjoutee.exterieur),
                            "Isolation répartie" to detailYesNo(entry.buildingComponents.plancher.isolationAjoutee.repartie),
                            "Rupture ponts thermiques" to detailYesNo(entry.buildingComponents.plancher.isolationAjoutee.rupturePontsThermiques),
                            "R isolant" to detailNumber(entry.buildingComponents.plancher.isolationAjoutee.rIsolantValue),
                            "Épaisseur isolant" to detailNumber(entry.buildingComponents.plancher.isolationAjoutee.epaisseurIsolantCm, "cm"),
                            "Année isolation" to detailText(entry.buildingComponents.plancher.isolationAjoutee.anneeIsolation),
                            "Inertie" to detailText(entry.buildingComponents.plancher.inertie),
                            "U connu" to detailYesNo(entry.buildingComponents.plancher.uConnu),
                            "Valeur U" to detailNumber(entry.buildingComponents.plancher.uValue),
                            "Photos du plancher" to entry.buildingComponents.plancher.imageUris.size.toString()
                        )
                    )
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
        colors = CardDefaults.elevatedCardColors(containerColor = Color(0xFFFFFBF3))
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(
                text = entry.fullName.ifBlank { "Sans nom" },
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold
            )
            Text(text = "Visite: ${entry.visitDate.ifBlank { "-" }}")
            Text(text = "Murs: $wallCount")
            Text(text = "Mur principal: ${firstWall.ifBlank { "-" }}")
            Text(text = "Plafond: ${entry.buildingComponents.plafond.typePlafond.ifBlank { "-" }}")
            Text(text = "Plancher: ${entry.buildingComponents.plancher.typePlancher.ifBlank { "-" }}")
            Text(text = "Photos: ${entry.imageUris.size}")
            Text(
                text = "Enregistré: ${formatDate(entry.createdAt)}",
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFF585858)
            )
        }
    }
}

private fun formatDate(time: Long): String {
    val formatter = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
    return formatter.format(Date(time))
}
