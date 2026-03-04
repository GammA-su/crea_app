package com.crea.app

import java.util.UUID
import kotlinx.serialization.Serializable

@Serializable
data class AuditEntry(
    val id: String = UUID.randomUUID().toString(),
    val createdAt: Long = System.currentTimeMillis(),
    val visitDate: String = "",
    val rendezVousDate: String = "",
    val contractDate: String = "",
    val contractFileName: String = "",
    val contractFileUri: String = "",
    val contractDataUrl: String = "",
    val contractMimeType: String = "",
    val fullName: String = "",
    val phone: String = "",
    val address: String = "",
    val email: String = "",
    val associatedClientName: String = "",
    val invoiceAmount: Float? = null,
    val invoiceFileName: String = "",
    val invoiceFileUri: String = "",
    val invoiceDataUrl: String = "",
    val invoiceMimeType: String = "",
    val ecsType: String = "",
    val ecsYear: String = "",
    val ecsVolume: String = "",
    val householdFiscalResources: String = "",
    val householdPeopleCount: String = "",
    val constructionYear: String = "",
    val propertyStatus: String = "",
    val habitableSurface: Float? = null,
    val heatedSurface: Float? = null,
    val levelsCount: Float? = null,
    val imageUris: List<String> = emptyList(),
    val buildingComponents: BuildingComponents = BuildingComponents()
)

@Serializable
data class BuildingComponents(
    val mur: MurComponent = MurComponent(),
    val murs: List<MurComponent> = emptyList(),
    val plafond: PlafondComponent = PlafondComponent(),
    val plafonds: List<PlafondComponent> = emptyList(),
    val plancher: PlancherComponent = PlancherComponent(),
    val planchers: List<PlancherComponent> = emptyList(),
    val porte: PorteComponent = PorteComponent(),
    val portes: List<PorteComponent> = emptyList(),
    val fenetres: FenetreComponent = FenetreComponent(),
    val fenetresList: List<FenetreComponent> = emptyList(),
    val chauffage: ChauffageComponent = ChauffageComponent(),
    val ecs: EcsComponent = EcsComponent()
)

@Serializable
data class OrientationPrincipale(
    val nord: Boolean = false,
    val sud: Boolean = false,
    val ouest: Boolean = false,
    val est: Boolean = false
)

@Serializable
data class IsolationDetails(
    val status: String = "aucune",
    val interieur: Boolean = false,
    val exterieur: Boolean = false,
    val repartie: Boolean = false,
    val rupturePontsThermiques: Boolean = false,
    val rIsolantValue: Float? = null,
    val epaisseurIsolantCm: Float? = null,
    val anneeIsolation: String = "Inconnue"
)

@Serializable
data class MurComponent(
    val surface: Float? = null,
    val donneSur: String = "",
    val sext: Float? = null,
    val sextIsolee: Boolean = false,
    val sch: Float? = null,
    val schIsolee: Boolean = false,
    val isolationParoiDefautInconnu: Boolean = false,
    val orientationPrincipale: OrientationPrincipale = OrientationPrincipale(),
    val typeMur: String = "",
    val epaisseur: String = "",
    val ancienAvecEnduitIsolant: Boolean = false,
    val doublageActive: Boolean = false,
    val doublageType: String = "",
    val isolationAjoutee: IsolationDetails = IsolationDetails(),
    val inertie: String = "",
    val uConnu: Boolean = false,
    val uValue: Float? = null,
    val imageUris: List<String> = emptyList()
)

@Serializable
data class PlafondComponent(
    val donneSur: String = "",
    val typePlafond: String = "",
    val sext: Float? = null,
    val isolationAjoutee: IsolationDetails = IsolationDetails(),
    val inertie: String = "",
    val uConnu: Boolean = false,
    val uValue: Float? = null,
    val imageUris: List<String> = emptyList()
)

@Serializable
data class PlancherComponent(
    val donneSur: String = "",
    val typePlancher: String = "",
    val spb: Float? = null,
    val spbIsolee: Boolean = false,
    val perimetrePlancherExt: Float? = null,
    val isolationAjoutee: IsolationDetails = IsolationDetails(),
    val inertie: String = "",
    val uConnu: Boolean = false,
    val uValue: Float? = null,
    val imageUris: List<String> = emptyList()
)

@Serializable
data class PorteComponent(
    val implantation: String = "",
    val retourIsolant: Boolean = false,
    val nature: String = "",
    val paroiSelectionnee: String = "",
    val soustraireSurfaceParoi: Boolean = false,
    val pasEnContactParoiOpaque: Boolean = false,
    val imageUris: List<String> = emptyList()
)

@Serializable
data class FenetreComponent(
    val typeMenuiserie: String = "",
    val typePose: String = "",
    val materiau: String = "",
    val fermetures: String = "",
    val paroiSelectionnee: String = "",
    val soustraireSurfaceParoi: Boolean = false,
    val verandaOuPasContactOpaque: Boolean = false,
    val inclinaison: String = "",
    val orientation: String = "",
    val imageUris: List<String> = emptyList()
)

@Serializable
data class ChauffageComponent(
    val natureInstallation: String = "",
    val filtreGenerateur: String = "Tous",
    val generateur: String = "",
    val autreGenerateur: String = "",
    val anneeInstallation: String = "Inconnue",
    val anneeEstimee: Boolean = false,
    val emetteurs: String = "",
    val rendements: String = "",
    val commentaires: String = "",
    val recommandations: String = "",
    val justificatifs: String = "",
    val imageUris: List<String> = emptyList()
)

@Serializable
data class EcsComponent(
    val description: String = "",
    val systeme: String = "",
    val type: String = "",
    val filtreGenerateur: String = "Tous",
    val generateur: String = "",
    val autreGenerateur: String = "",
    val energie: String = "",
    val generateurPlaceHorsVolumeChauffe: Boolean = false,
    val chaudiereMurale: Boolean = false,
    val niveauxDesservis: Float? = null,
    val coupleAvecSystemeSolaire: Boolean = false,
    val anneeInstallation: String = "Inconnue",
    val contenanceBallon: String = "",
    val imageUris: List<String> = emptyList()
)
