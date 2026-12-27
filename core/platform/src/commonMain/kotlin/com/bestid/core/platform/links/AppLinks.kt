package com.bestid.core.platform.links

/** Enlaces de Ajustes (AJU-01..04) y de la Bienvenida. Las páginas viven en el sitio de Nekodojo (NEK-01, NEK-02). */
object AppLinks {
    private const val BASE = "https://nekodojo.app/apps/bestid"
    const val PRIVACY = "$BASE/privacy"
    const val TERMS = "$BASE/terms"
    /** Redirige a la tienda de cada teléfono (AJU-04). */
    const val DOWNLOAD = "$BASE/descargar"
    /** Quién hace BestID: página del estudio Nekodojo. */
    const val ABOUT_US = "https://nekodojo.app/about"
    const val SUPPORT_EMAIL = "nekodojo.apps@gmail.com"
}
