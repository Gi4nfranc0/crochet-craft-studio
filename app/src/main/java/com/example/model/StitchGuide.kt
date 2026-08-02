package com.example.model

data class StitchInfo(
    val code: String,
    val fullName: String,
    val description: String,
    val steps: List<String>,
    val tips: String
)

object StitchGuide {
    val items = listOf(
        StitchInfo(
            code = "am",
            fullName = "Anillo Mágico (Magic Ring)",
            description = "Técnica fundamental para iniciar piezas redondas de amigurumi sin dejar un agujero central.",
            steps = listOf(
                "Enrolla la hebra de lana dos veces alrededor de tus dedos índice y medio.",
                "Inserta el ganchillo por debajo del primer bucle y engancha la hebra de trabajo.",
                "Haz 1 cadeneta para asegurar el anillo.",
                "Teje el número indicado de puntos bajos (pb) dentro del anillo abrazando ambas hebras.",
                "Tira firmemente de la hebra corta para cerrar completamente el agujero central."
            ),
            tips = "Asegúrate de dejar una cola de lana de al menos 8 cm para tirar con fuerza sin romperla."
        ),
        StitchInfo(
            code = "pb",
            fullName = "Punto Bajo (Single Crochet)",
            description = "El punto principal en la elaboración de amigurumis por su estructura firme y apretada.",
            steps = listOf(
                "Inserta el ganchillo en el punto indicado de la ronda anterior.",
                "Toma hebra y pásala a través del punto (tendrás 2 bucles en el ganchillo).",
                "Toma hebra de nuevo y pásala a través de ambos bucles."
            ),
            tips = "Mantén una tensión uniforme para evitar que el relleno del amigurumi sea visible."
        ),
        StitchInfo(
            code = "aum",
            fullName = "Aumento (Increase)",
            description = "Se realizan 2 puntos bajos en un mismo punto de la ronda anterior para expandir la labor.",
            steps = listOf(
                "Haz 1 punto bajo (pb) en el punto indicado.",
                "Inserta el ganchillo exactamente en el MISMO punto de la ronda anterior.",
                "Haz un segundo punto bajo (pb) en ese mismo lugar."
            ),
            tips = "Cuenta tus puntos al finalizar cada ronda para verificar que sumes los aumentos correctos."
        ),
        StitchInfo(
            code = "dism",
            fullName = "Disminución Invisible (Invisible Decrease)",
            description = "Técnica limpia para reducir el número de puntos sin dejar huecos visibles.",
            steps = listOf(
                "Inserta el ganchillo tomando ÚNICAMENTE la hebra delantera del primer punto.",
                "Sin tomar hebra, inserta de inmediato en la hebra delantera del siguiente punto.",
                "Toma hebra y pásala por los dos primeros bucles.",
                "Toma hebra nuevamente y pásala por los dos bucles restantes."
            ),
            tips = "Usar las hebras delanteras (FL) evita que quede una masa abultada en el tejido."
        ),
        StitchInfo(
            code = "mpb",
            fullName = "Medio Punto Alto / Medio Punto (Half Double Crochet)",
            description = "Un punto de altura intermedia, ideal para prendas, flores o elementos con relieve.",
            steps = listOf(
                "Toma hebra sobre el ganchillo antes de insertar.",
                "Inserta en el punto y toma hebra tirando hacia adelante (3 bucles en el ganchillo).",
                "Toma hebra y pásala de una sola vez a través de los 3 bucles."
            ),
            tips = "Aporta elasticidad suave manteniendo buena cobertura."
        ),
        StitchInfo(
            code = "pa",
            fullName = "Punto Alto (Double Crochet)",
            description = "Punto alto y rápido de tejer, perfecto para pétalos, gorros o granny squares.",
            steps = listOf(
                "Toma hebra en el ganchillo e insértalo en el punto indicado.",
                "Toma hebra de nuevo y pásala por el punto (3 bucles).",
                "Toma hebra y pasa por los primeros 2 bucles.",
                "Toma hebra y pasa por los 2 bucles restantes."
            ),
            tips = "Mantén los bucles erguidos para que la altura del punto quede recta y bonita."
        ),
        StitchInfo(
            code = "pe",
            fullName = "Punto Enano / Deslizado (Slip Stitch)",
            description = "Punto raso utilizado para rematar rondas, unir piezas o desplazar el hilo.",
            steps = listOf(
                "Inserta el ganchillo en el punto indicado.",
                "Toma hebra y pásala directamente por el punto Y por el bucle en el ganchillo de un solo tirón."
            ),
            tips = "No apliques demasiada tensión o será difícil tejer sobre él en la siguiente ronda."
        ),
        StitchInfo(
            code = "cad",
            fullName = "Cadeneta (Chain)",
            description = "Base fundamental para iniciar tejiendo en plano o para ganar altura al inicio de ronda.",
            steps = listOf(
                "Haz un nudo deslizado e insértalo en el ganchillo.",
                "Toma hebra y pásala a través del bucle existente."
            ),
            tips = "Crea cadenas sueltas para que la base no se curve."
        )
    )

    fun getByCode(code: String): StitchInfo {
        val cleanCode = code.lowercase().trim()
        return items.find { it.code == cleanCode } ?: StitchInfo(
            code = cleanCode,
            fullName = "Punto $cleanCode",
            description = "Técnica técnica recomendada para realizar [$cleanCode] con la tensión adecuada.",
            steps = listOf(
                "Inserta el ganchillo según la especificación del patrón.",
                "Asegura la hebra manteniendo tensión constante.",
                "Completa el movimiento hasta cerrar el punto."
            ),
            tips = "Mantén la vista en el patrón y verifica el contador de puntos al cerrar la ronda."
        )
    }
}
