package com.example.model

data class PresetPattern(
    val title: String,
    val sourceName: String,
    val themeName: String,
    val materials: List<String>,
    val sections: Map<String, List<Pair<String, String>>>
)

object SamplePatterns {
    val samples = listOf(
        PresetPattern(
            title = "Osito Amigurumi 🧸",
            sourceName = "osito_amigurumi.pdf",
            themeName = "PINK",
            materials = listOf(
                "Ganchillo 2.5 mm",
                "Lana café / beige 50g",
                "Ojos de seguridad 8 mm",
                "Relleno sintético (algodón)",
                "Aguja lanera y tijeras"
            ),
            sections = mapOf(
                "cabeza" to listOf(
                    "6 pb en anillo mágico [6]" to "am",
                    "6 aum (12 pb) [12]" to "aum",
                    "(1 pb, 1 aum) x 6 [18]" to "aum",
                    "(2 pb, 1 aum) x 6 [24]" to "aum",
                    "(3 pb, 1 aum) x 6 [30]" to "aum",
                    "Tejer 1 pb en cada punto (30 pb) [30]" to "pb",
                    "Tejer 1 pb en cada punto (30 pb) [30]" to "pb",
                    "Colocar ojos de seguridad entre las rondas 5 y 6" to "pb",
                    "(3 pb, 1 dism) x 6 [24]" to "dism",
                    "(2 pb, 1 dism) x 6 [18]" to "dism",
                    "Rellar firmemente con algodón sintético" to "pb",
                    "(1 pb, 1 dism) x 6 [12]" to "dism",
                    "6 dism y cerrar con aguja lanera [6]" to "dism"
                ),
                "orejas" to listOf(
                    "6 pb en anillo mágico [6]" to "am",
                    "6 aum (12 pb) [12]" to "aum",
                    "Tejer 12 pb alrededor [12]" to "pb",
                    "Cerrar dejando hebra larga para coser a la cabeza" to "pe"
                ),
                "cuerpo" to listOf(
                    "6 pb en anillo mágico [6]" to "am",
                    "6 aum [12]" to "aum",
                    "(1 pb, 1 aum) x 6 [18]" to "aum",
                    "(2 pb, 1 aum) x 6 [24]" to "aum",
                    "Rondas 5 a 8: Tejer 24 pb [24]" to "pb",
                    "(2 pb, 1 dism) x 6 [18]" to "dism",
                    "Tejer 18 pb [18]" to "pb",
                    "(1 pb, 1 dism) x 6 [12]" to "dism",
                    "Rellenar y rematar" to "pe"
                )
            )
        ),
        PresetPattern(
            title = "Flor Kawaii 🌸",
            sourceName = "flor_kawaii_patron.pdf",
            themeName = "LILAC",
            materials = listOf(
                "Ganchillo 3.0 mm",
                "Lana rosa pastel 30g",
                "Lana amarillo pastel 15g",
                "Aguja lanera"
            ),
            sections = mapOf(
                "centro" to listOf(
                    "Con lana amarilla: 6 pb en anillo mágico [6]" to "am",
                    "6 aum en lana amarilla (12 pb) [12]" to "aum",
                    "Cambio de color a lana rosa pastel con pe [12]" to "pe"
                ),
                "petalos" to listOf(
                    "Pétalo 1: (1 cad, 3 pa, 1 pe) en el primer punto [1]" to "pa",
                    "Pétalo 2: Repetir en el siguiente punto [2]" to "pa",
                    "Pétalo 3: (1 cad, 3 pa, 1 pe) en el 3er punto [3]" to "pa",
                    "Pétalo 4: (1 cad, 3 pa, 1 pe) en el 4to punto [4]" to "pa",
                    "Pétalo 5: (1 cad, 3 pa, 1 pe) en el 5to punto [5]" to "pa",
                    "Pétalo 6: (1 cad, 3 pa, 1 pe) en el 6to punto [6]" to "pa",
                    "Rematar y esconder hebras traseras [12]" to "pe"
                )
            )
        ),
        PresetPattern(
            title = "Gorro Beanie 🧶",
            sourceName = "beanie_crochet.pdf",
            themeName = "MINT",
            materials = listOf(
                "Ganchillo 5.0 mm",
                "Lana gruesa suave Mint 100g",
                "Tijeras y marcador de puntos"
            ),
            sections = mapOf(
                "base" to listOf(
                    "Tejer 35 cadenetas sueltas de base [35]" to "cad",
                    "Fila 1: 34 mpb comenzando en la 2da cadeneta [34]" to "mpb",
                    "Fila 2 a 30: 1 cad, 34 mpb tomando la hebra trasera (BLO) [34]" to "mpb",
                    "Unir ambos extremos con puntos deslizados (pe) [34]" to "pe",
                    "Cerrar la corona superior frunciendo con aguja lanera" to "pe"
                )
            )
        ),
        PresetPattern(
            title = "Granny Square Corazón 👜",
            sourceName = "granny_heart.pdf",
            themeName = "BLUE",
            materials = listOf(
                "Ganchillo 3.5 mm",
                "Lana azul / blanco / rosa",
                "Marcador de vueltas"
            ),
            sections = mapOf(
                "cuadro" to listOf(
                    "Anillo mágico de 8 pb [8]" to "am",
                    "(3 pa, 2 cad, 3 pa) en la misma esquina x 4 [24]" to "pa",
                    "Vuelta 3: 1 pa en cada pa y (2 pa, 2 cad, 2 pa) en esquinas [36]" to "pa",
                    "Vuelta 4: Rematar con punto deslizado [36]" to "pe"
                )
            )
        )
    )
}
