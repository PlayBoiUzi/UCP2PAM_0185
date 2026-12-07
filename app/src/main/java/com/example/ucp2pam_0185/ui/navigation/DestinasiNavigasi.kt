package com.example.ucp2pam_0185.ui.navigation

interface DestinasiNavigasi {
    val route: String
    val titleRes: String
}

object DestinasiLogin : DestinasiNavigasi {
    override val route = "login"
    override val titleRes = "Masuk TernakKU"
}

object DestinasiRegister : DestinasiNavigasi {
    override val route = "register"
    override val titleRes = "Daftar Akun"
}

object DestinasiHome : DestinasiNavigasi {
    override val route = "home"
    override val titleRes = "Katalog TernakKU"
}

object DestinasiTambah : DestinasiNavigasi {
    override val route = "hewan_tambah"
    override val titleRes = "Tambah Hewan Ternak"
}

object DestinasiDetail : DestinasiNavigasi {
    override val route = "hewan_detail"
    override val titleRes = "Detail Hewan Ternak"
    const val HEWAN_ID_ARG = "hewanId"
    val routeWithArgs = "$route/{$HEWAN_ID_ARG}"
    fun createRoute(hewanId: Int) = "$route/$hewanId"
}

object DestinasiEdit : DestinasiNavigasi {
    override val route = "hewan_edit"
    override val titleRes = "Edit Hewan Ternak"
    const val HEWAN_ID_ARG = "hewanId"
    val routeWithArgs = "$route/{$HEWAN_ID_ARG}"
    fun createRoute(hewanId: Int) = "$route/$hewanId"
}
