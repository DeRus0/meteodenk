package cz.utb.meteodenik.model

data class MeteoZaznam(
    val teplotaC: Double,
    val vlhkost: Int,
    val vitrKmh: Double,
    val stav: StavPocasi,
    val cas: String
)

enum class StavPocasi {
    JASNO, POLOJASNO, ZATAZENO, MLHA, MRHOLENI, DEST, SNIH, BOURKA, NEZNAMO;

    companion object {
        // Kódy WMO podle dokumentace Open-Meteo
        fun zKodu(kod: Int): StavPocasi = when (kod) {
            0 -> JASNO
            1, 2 -> POLOJASNO
            3 -> ZATAZENO
            45, 48 -> MLHA
            51, 53, 55, 56, 57 -> MRHOLENI
            61, 63, 65, 66, 67, 80, 81, 82 -> DEST
            71, 73, 75, 77, 85, 86 -> SNIH
            95, 96, 99 -> BOURKA
            else -> NEZNAMO
        }
    }
}
