package com.example.csmetrics.ui.theme

import com.example.csmetrics.R
import com.example.csmetrics.data.remote.PlayerRatingModel

fun getMapBadge(mapName: String): Int {
    return when (mapName.lowercase()) {
        "cs_agency" -> R.drawable.cs_agency
        "cs_alpine" -> R.drawable.cs_alpine
        "cs_italy" -> R.drawable.cs_italy
        "cs_office" -> R.drawable.cs_office
        "de_ancient" -> R.drawable.de_ancient
        "de_anubis" -> R.drawable.de_anubis
        "de_basalt" -> R.drawable.de_basalt
        "de_brewery" -> R.drawable.de_brewery
        "de_cache" -> R.drawable.de_cache
        "de_dogtown" -> R.drawable.de_dogtown
        "de_dust2" -> R.drawable.de_dust2
        "de_edin" -> R.drawable.de_edin
        "de_golden" -> R.drawable.de_golden
        "de_grail" -> R.drawable.de_grail
        "de_inferno" -> R.drawable.de_inferno
        "de_jura" -> R.drawable.de_jura
        "de_mills" -> R.drawable.de_mills
        "de_mirage" -> R.drawable.de_mirage
        "de_nuke" -> R.drawable.de_nuke
        "de_overpass" -> R.drawable.de_overpass
        "de_palacio" -> R.drawable.de_palacio
        "de_poseidon" -> R.drawable.de_poseidon
        "de_rooftop" -> R.drawable.de_rooftop
        "de_sanctum" -> R.drawable.de_sanctum
        "de_stronghold" -> R.drawable.de_stronghold
        "de_thera" -> R.drawable.de_thera
        "de_train" -> R.drawable.de_train
        "de_vertigo" -> R.drawable.de_vertigo
        else -> R.drawable.de_inferno
    }
}

fun getMapBanner( aMapName: String ): Int {
    return when ( aMapName ) {
        "cs_agency" -> R.drawable.bg_cs_agency
        "cs_alpine" -> R.drawable.bg_cs_alpine
        "cs_italy" -> R.drawable.bg_cs_italy
        "cs_office" -> R.drawable.bg_cs_office
        "de_ancient" -> R.drawable.bg_de_ancient
        "de_anubis" -> R.drawable.bg_de_anubis
        "de_basalt" -> R.drawable.bg_de_basalt
        "de_brewery" -> R.drawable.bg_de_brewery
        "de_cache" -> R.drawable.bg_de_cache
        "de_dogtown" -> R.drawable.bg_de_dogtown
        "de_dust2" -> R.drawable.bg_de_dust2
        "de_edin" -> R.drawable.bg_de_edin
        "de_golden" -> R.drawable.bg_de_golden
        "de_grail" -> R.drawable.bg_de_grail
        "de_inferno" -> R.drawable.bg_de_inferno
        "de_jura" -> R.drawable.bg_de_jura
        "de_mills" -> R.drawable.bg_de_mills
        "de_mirage" -> R.drawable.bg_de_mirage
        "de_nuke" -> R.drawable.bg_de_nuke
        "de_overpass" -> R.drawable.bg_de_overpass
        "de_palacio" -> R.drawable.bg_de_palacio
        "de_poseidon" -> R.drawable.bg_de_poseidon
        "de_rooftop" -> R.drawable.bg_de_rooftop
        "de_sanctum" -> R.drawable.bg_de_sanctum
        "de_stronghold" -> R.drawable.bg_de_stronghold
        "de_thera" -> R.drawable.bg_de_thera
        "de_train" -> R.drawable.bg_de_train
        "de_vertigo" -> R.drawable.bg_de_vertigo
        else -> R.drawable.bg_de_mirage
    }
}


object MapBanners {
    val bannerResources: List<Int> = listOf(
        R.drawable.bg_cs_agency,
        R.drawable.bg_cs_alpine,
        R.drawable.bg_cs_italy,
        R.drawable.bg_cs_office,
        R.drawable.bg_de_ancient,
        R.drawable.bg_de_anubis,
        R.drawable.bg_de_basalt,
        R.drawable.bg_de_brewery,
        R.drawable.bg_de_cache,
        R.drawable.bg_de_dogtown,
        R.drawable.bg_de_dust2,
        R.drawable.bg_de_edin,
        R.drawable.bg_de_golden,
        R.drawable.bg_de_grail,
        R.drawable.bg_de_inferno,
        R.drawable.bg_de_jura,
        R.drawable.bg_de_mills,
        R.drawable.bg_de_mirage,
        R.drawable.bg_de_nuke,
        R.drawable.bg_de_overpass,
        R.drawable.bg_de_palacio,
        R.drawable.bg_de_poseidon,
        R.drawable.bg_de_rooftop,
        R.drawable.bg_de_sanctum,
        R.drawable.bg_de_stronghold,
        R.drawable.bg_de_thera,
        R.drawable.bg_de_train,
        R.drawable.bg_de_vertigo,
        R.drawable.bg_de_inferno
    )
}

val PremierSkillGroupRating : List<PlayerRatingModel> = listOf(
    PlayerRatingModel(
        fAimStat = 18.52,
        fPositioningStat = 12.14,
        fUtilityStat = 4.85,
        fClutchStat = 0.015,
        fOpeningStat = 0.001,
        fctRating = 0.002,
        ftRating = 0.002
    ),

    PlayerRatingModel(
        fAimStat = 42.31,
        fPositioningStat = 19.45,
        fUtilityStat = 9.12,
        fClutchStat = 0.038,
        fOpeningStat = 0.003,
        fctRating = 0.005,
        ftRating = 0.006
    ),

    PlayerRatingModel(
        fAimStat = 55.64,
        fPositioningStat = 44.12,
        fUtilityStat = 25.34,
        fClutchStat = 0.078,
        fOpeningStat = 0.005,
        fctRating = 0.011,
        ftRating = 0.010
    ),

    PlayerRatingModel(
        fAimStat = 62.18,
        fPositioningStat = 55.89,
        fUtilityStat = 42.61,
        fClutchStat = 0.112,
        fOpeningStat = 0.007,
        fctRating = 0.015,
        ftRating = 0.014
    ),

    PlayerRatingModel(
        fAimStat = 76.45,
        fPositioningStat = 68.23,
        fUtilityStat = 58.14,
        fClutchStat = 0.145,
        fOpeningStat = 0.009,
        fctRating = 0.019,
        ftRating = 0.018
    ),
    PlayerRatingModel(
        fAimStat = 84.91,
        fPositioningStat = 82.56,
        fUtilityStat = 71.38,
        fClutchStat = 0.172,
        fOpeningStat = 0.012,
        fctRating = 0.024,
        ftRating = 0.023
    ),
    PlayerRatingModel(
        fAimStat = 94.25,
        fPositioningStat = 92.11,
        fUtilityStat = 85.67,
        fClutchStat = 0.215,
        fOpeningStat = 0.016,
        fctRating = 0.029,
        ftRating = 0.028
    )
)