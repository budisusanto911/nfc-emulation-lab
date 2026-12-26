package id.accesslib

enum class Milestone(val title: String) {
    CONFIRMED("Pengelola mengonfirmasi jalur ini"),
    ACTIVATED("Aktivasi di aplikasi penerbit selesai"),
    TESTED("HP berhasil dipakai di pembaca"),
    RECOVERY("Cara mencabut akses sudah dikonfirmasi")
}

// User-reported progress is independent of NFC detection and never grants access.
data class AccessPlan(
    val route: AccessRoute = AccessRoute.UNKNOWN,
    val completed: Int = 0,
    val companionPackage: String? = null
) {
    val digital get() = route != AccessRoute.UNKNOWN && route != AccessRoute.UNSUPPORTED
    val confirmed get() = completed > 0
    val status get() = when {
        route == AccessRoute.UNKNOWN -> "Menunggu pengelola"
        !confirmed -> "Pilihan sementara"
        !digital -> "Gunakan kartu fisik"
        completed == Milestone.values().size -> "Uji selesai menurut pengguna"
        else -> "Catatan uji $completed/4"
    }

    fun choose(value: AccessRoute) = if (value == route) this else AccessPlan(value)

    fun toggle(step: Milestone): AccessPlan {
        if (route == AccessRoute.UNKNOWN || step.ordinal > completed) return this
        if (!digital && step != Milestone.CONFIRMED) return this
        val count = if (step.ordinal == completed) completed + 1 else step.ordinal
        return copy(completed = count, companionPackage = companionPackage.takeIf { count > 0 })
    }

    fun link(packageName: String?): AccessPlan {
        if (!digital || !confirmed || packageName == companionPackage) return this
        return copy(companionPackage = packageName, completed = 1)
    }
}

fun restorePlan(routeName: String?, target: String?): AccessPlan {
    val route = AccessRoute.values().firstOrNull { it.name == routeName } ?: return AccessPlan()
    return AccessPlan(route).toggle(Milestone.CONFIRMED).link(target?.takeIf { it.isNotBlank() })
}
