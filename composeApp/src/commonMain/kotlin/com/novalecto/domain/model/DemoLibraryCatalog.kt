package com.novalecto.domain.model

/**
 * Libros originales de demostración para poblar inicialmente la biblioteca local.
 * Incluye borradores/pendientes sin revisar para validar que no se muestren al lector infantil.
 */
object DemoLibraryCatalog {

    data class DemoBlockSeed(
        val blockType: ContentBlockType,
        val textContent: String? = null,
        val imagePath: String? = null,
        val caption: String? = null,
    )

    data class DemoChapterSeed(
        val title: String,
        val blocks: List<DemoBlockSeed>,
    )

    data class DemoBookSeed(
        val book: Book,
        val chapters: List<DemoChapterSeed>,
    )

    fun createEntries(timestamp: Long): List<DemoBookSeed> = listOf(
        DemoBookSeed(
            book = Book(
                title = "El Faro de las Estrellas",
                description = "Lucía descubre un antiguo faro cuya luz proyecta constelaciones con pistas hacia historias olvidadas.",
                author = "Colección NovaLecto (Demo)",
                ageGroup = BookAgeGroup.AGE_8_9,
                genre = BookGenre.FANTASY,
                difficulty = BookDifficulty.EASY,
                lengthCategory = BookLength.SHORT,
                coverPath = "cover_faro",
                publicationStatus = PublicationStatus.PUBLISHED,
                isReviewed = true,
                createdAt = timestamp,
                updatedAt = timestamp,
            ),
            chapters = listOf(
                DemoChapterSeed(
                    title = "La escalera de cristal",
                    blocks = listOf(
                        DemoBlockSeed(
                            blockType = ContentBlockType.SUBTITLE,
                            textContent = "Un destello sobre la colina",
                        ),
                        DemoBlockSeed(
                            blockType = ContentBlockType.TEXT,
                            textContent = "Al caer el crepúsculo sobre el puerto, Lucía escuchó un suave tintineo que llegaba desde el viejo faro del acantilado. Aunque llevaba años apagado, aquella tarde una linterna dorada giraba en silencio detrás de los cristales.",
                        ),
                        DemoBlockSeed(
                            blockType = ContentBlockType.IMAGE,
                            imagePath = "illus_faro_luz",
                            caption = "El antiguo faro proyectaba un haz dorado hacia el cielo nocturno.",
                        ),
                        DemoBlockSeed(
                            blockType = ContentBlockType.TEXT,
                            textContent = "Con su cuaderno bajo el brazo, subió por la escalera en espiral. Cada peldaño reflejaba un color distinto, como si alguien hubiera guardado fragmentos de arcoíris dentro del vidrio.",
                        ),
                    ),
                ),
                DemoChapterSeed(
                    title = "El mapa del cielo",
                    blocks = listOf(
                        DemoBlockSeed(
                            blockType = ContentBlockType.SUBTITLE,
                            textContent = "Constelaciones en la cúpula",
                        ),
                        DemoBlockSeed(
                            blockType = ContentBlockType.TEXT,
                            textContent = "En la sala más alta no había lámparas comunes, sino un telescopio de bronce y decenas de esferas flotantes. Cuando Lucía giró la rueda central, las paredes se cubrieron de constelaciones luminosas.",
                        ),
                        DemoBlockSeed(
                            blockType = ContentBlockType.IMAGE,
                            imagePath = "illus_constelaciones",
                            caption = "Las estrellas dibujaban senderos luminosos entre las nubes.",
                        ),
                        DemoBlockSeed(
                            blockType = ContentBlockType.TEXT,
                            textContent = "Cada constelación señalaba una isla cercana y narraba una leyenda olvidada. Lucía comprendió que su aventura apenas comenzaba y anotó las coordenadas con entusiasmo.",
                        ),
                    ),
                ),
            ),
        ),
        DemoBookSeed(
            book = Book(
                title = "La Brújula del Bosque Dorado",
                description = "Dos hermanos siguen una brújula que nunca apunta al norte, sino hacia árboles que guardan acertijos.",
                author = "Colección NovaLecto (Demo)",
                ageGroup = BookAgeGroup.AGE_8_9,
                genre = BookGenre.ADVENTURE,
                difficulty = BookDifficulty.EASY,
                lengthCategory = BookLength.SHORT,
                coverPath = "cover_brujula",
                publicationStatus = PublicationStatus.PUBLISHED,
                isReviewed = true,
                createdAt = timestamp,
                updatedAt = timestamp,
            ),
            chapters = listOf(
                DemoChapterSeed(
                    title = "Sendero de hojas",
                    blocks = listOf(
                        DemoBlockSeed(
                            blockType = ContentBlockType.SUBTITLE,
                            textContent = "Una aguja inquieta",
                        ),
                        DemoBlockSeed(
                            blockType = ContentBlockType.TEXT,
                            textContent = "Tomás y Elena encontraron la brújula junto a un roble centenario. Su aguja de cobre vibraba con energía y giraba hacia el corazón del bosque, donde las hojas brillaban con un tono ámbar.",
                        ),
                        DemoBlockSeed(
                            blockType = ContentBlockType.IMAGE,
                            imagePath = "illus_bosque_brujula",
                            caption = "La brújula señalaba un camino cubierto de hojas doradas.",
                        ),
                        DemoBlockSeed(
                            blockType = ContentBlockType.TEXT,
                            textContent = "Caminaron entre helechos húmedos y escucharon el murmullo de un arroyo cercano. Cada diez pasos, una piedra tallada con un símbolo les confirmaba que seguían la ruta correcta.",
                        ),
                    ),
                ),
                DemoChapterSeed(
                    title = "El claro escondido",
                    blocks = listOf(
                        DemoBlockSeed(
                            blockType = ContentBlockType.SUBTITLE,
                            textContent = "El secreto del roble",
                        ),
                        DemoBlockSeed(
                            blockType = ContentBlockType.TEXT,
                            textContent = "Al atravesar un arco de ramas entrelazadas, descubrieron un claro sereno rodeado de luciérnagas. En el centro descansaba un cofre de madera con tres cerraduras de latón.",
                        ),
                        DemoBlockSeed(
                            blockType = ContentBlockType.TEXT,
                            textContent = "Elena leyó en voz alta el acertijo grabado en la tapa y Tomás alineó la brújula con la sombra del mediodía. El cofre se abrió suavemente, revelando antiguos pergaminos de exploradores.",
                        ),
                    ),
                ),
            ),
        ),
        DemoBookSeed(
            book = Book(
                title = "El Misterio del Reloj de Arena",
                description = "En el museo del pueblo, un reloj antiguo se detiene justo a las cinco. ¿Quién movió sus granos dorados?",
                author = "Colección NovaLecto (Demo)",
                ageGroup = BookAgeGroup.AGE_10_11,
                genre = BookGenre.MYSTERY,
                difficulty = BookDifficulty.MEDIUM,
                lengthCategory = BookLength.LONG,
                coverPath = "cover_reloj",
                publicationStatus = PublicationStatus.PUBLISHED,
                isReviewed = true,
                createdAt = timestamp,
                updatedAt = timestamp,
            ),
            chapters = listOf(
                DemoChapterSeed(
                    title = "La vitrina abierta",
                    blocks = listOf(
                        DemoBlockSeed(
                            blockType = ContentBlockType.SUBTITLE,
                            textContent = "Un enigma a las cinco en punto",
                        ),
                        DemoBlockSeed(
                            blockType = ContentBlockType.TEXT,
                            textContent = "Cuando sonó la campana del museo, Mateo notó algo insólito: el reloj de arena permanecía inmóvil en mitad del aire, con sus granos dorados suspendidos como si el tiempo hubiese hecho una pausa.",
                        ),
                        DemoBlockSeed(
                            blockType = ContentBlockType.IMAGE,
                            imagePath = "illus_reloj_arena",
                            caption = "Los granos dorados brillaban sin caer dentro del cristal.",
                        ),
                        DemoBlockSeed(
                            blockType = ContentBlockType.TEXT,
                            textContent = "Sacó su lupa de bolsillo y examinó el marco de ébano. Sobre la base había un diminuto sello en forma de llave que nadie había visto durante las visitas escolares.",
                        ),
                    ),
                ),
                DemoChapterSeed(
                    title = "Huellas de tiza",
                    blocks = listOf(
                        DemoBlockSeed(
                            blockType = ContentBlockType.SUBTITLE,
                            textContent = "Pistas en la galería",
                        ),
                        DemoBlockSeed(
                            blockType = ContentBlockType.TEXT,
                            textContent = "Siguiendo unas tenues marcas de tiza blanca por el pasillo de mármol, Mateo llegó hasta la sala de cartografía. Allí encontró un cajón entreabierto con notas sobre un mecanismo oculto.",
                        ),
                        DemoBlockSeed(
                            blockType = ContentBlockType.TEXT,
                            textContent = "Cada pista conectaba con una fecha histórica del pueblo. Con paciencia y lógica, ordenó los números y descubrió la combinación exacta.",
                        ),
                    ),
                ),
                DemoChapterSeed(
                    title = "La torre del reloj",
                    blocks = listOf(
                        DemoBlockSeed(
                            blockType = ContentBlockType.SUBTITLE,
                            textContent = "El engranaje perdido",
                        ),
                        DemoBlockSeed(
                            blockType = ContentBlockType.TEXT,
                            textContent = "En lo alto de la torre, un pequeño engranaje fuera de lugar impedía que el péndulo completara su recorrido. Al ajustarlo con cuidado, un suave zumbido recorrió el edificio y la arena volvió a fluir.",
                        ),
                    ),
                ),
            ),
        ),
        DemoBookSeed(
            book = Book(
                title = "Huellas en la Niebla",
                description = "Un joven guardabosques aprende a descifrar los rastros de zorros, búhos y ciervos en la montaña.",
                author = "Colección NovaLecto (Demo)",
                ageGroup = BookAgeGroup.AGE_10_11,
                genre = BookGenre.ANIMALS,
                difficulty = BookDifficulty.MEDIUM,
                lengthCategory = BookLength.SHORT,
                coverPath = "cover_huellas",
                publicationStatus = PublicationStatus.PUBLISHED,
                isReviewed = true,
                createdAt = timestamp,
                updatedAt = timestamp,
            ),
            chapters = listOf(
                DemoChapterSeed(
                    title = "El amanecer gris",
                    blocks = listOf(
                        DemoBlockSeed(
                            blockType = ContentBlockType.SUBTITLE,
                            textContent = "Mensajes en la tierra húmeda",
                        ),
                        DemoBlockSeed(
                            blockType = ContentBlockType.TEXT,
                            textContent = "La niebla cubría los pinos cuando Bruno salió de la cabaña con sus binoculares. En el barro fresco del sendero distinguió huellas ligeras y alargadas que se dirigían hacia el mirador.",
                        ),
                        DemoBlockSeed(
                            blockType = ContentBlockType.IMAGE,
                            imagePath = "illus_huellas_niebla",
                            caption = "Entre la neblina matinal, cada rastro contaba una historia distinta.",
                        ),
                        DemoBlockSeed(
                            blockType = ContentBlockType.TEXT,
                            textContent = "Observó el espaciado entre pisadas: pertenecían a un zorro joven que caminaba sin prisa en busca de bayas silvestres.",
                        ),
                    ),
                ),
                DemoChapterSeed(
                    title = "El refugio del valle",
                    blocks = listOf(
                        DemoBlockSeed(
                            blockType = ContentBlockType.SUBTITLE,
                            textContent = "Habitantes silenciosos",
                        ),
                        DemoBlockSeed(
                            blockType = ContentBlockType.TEXT,
                            textContent = "Más abajo, junto al manantial, una familia de ciervos bebía agua cristalina mientras un búho vigilaba desde la rama más alta de un abeto. Bruno guardó silencio absoluto para no asustarlos.",
                        ),
                        DemoBlockSeed(
                            blockType = ContentBlockType.TEXT,
                            textContent = "Dibujó cada huella en su bitácora de campo y comprendió la importancia de cuidar aquel ecosistema para todas las especies del valle.",
                        ),
                    ),
                ),
            ),
        ),
        DemoBookSeed(
            book = Book(
                title = "Secretos del Sistema Solar",
                description = "Un viaje ilustrado por planetas rocosos, anillos de hielo y sondas espaciales contadas de forma clara.",
                author = "Colección NovaLecto (Demo)",
                ageGroup = BookAgeGroup.AGE_12_PLUS,
                genre = BookGenre.SCIENCE,
                difficulty = BookDifficulty.CHALLENGING,
                lengthCategory = BookLength.LONG,
                coverPath = "cover_planetas",
                publicationStatus = PublicationStatus.PUBLISHED,
                isReviewed = true,
                createdAt = timestamp,
                updatedAt = timestamp,
            ),
            chapters = listOf(
                DemoChapterSeed(
                    title = "Planetas interiores",
                    blocks = listOf(
                        DemoBlockSeed(
                            blockType = ContentBlockType.SUBTITLE,
                            textContent = "Mundos rocosos cerca del Sol",
                        ),
                        DemoBlockSeed(
                            blockType = ContentBlockType.TEXT,
                            textContent = "Mercurio, Venus, la Tierra y Marte forman el vecindario rocoso más cercano a nuestra estrella. Aunque comparten una superficie sólida, cada planeta posee una atmósfera y temperaturas muy distintas.",
                        ),
                        DemoBlockSeed(
                            blockType = ContentBlockType.IMAGE,
                            imagePath = "illus_planetas",
                            caption = "Órbitas planetarias alrededor del Sol en el sistema solar.",
                        ),
                        DemoBlockSeed(
                            blockType = ContentBlockType.TEXT,
                            textContent = "En Marte, enormes volcanes inactivos y cañones profundos nos recuerdan que hace millones de años el agua líquida moldeó su paisaje rojizo.",
                        ),
                    ),
                ),
                DemoChapterSeed(
                    title = "Gigantes gaseosos",
                    blocks = listOf(
                        DemoBlockSeed(
                            blockType = ContentBlockType.SUBTITLE,
                            textContent = "Tormentas y anillos brillantes",
                        ),
                        DemoBlockSeed(
                            blockType = ContentBlockType.TEXT,
                            textContent = "Más allá del cinturón de asteroides reinan Júpiter y Saturno. Júpiter es tan colosal que en su interior cabrían más de mil planetas como la Tierra, y su atmósfera gira impulsada por vientos veloces.",
                        ),
                        DemoBlockSeed(
                            blockType = ContentBlockType.TEXT,
                            textContent = "Saturno deslumbra con miles de anillos compuestos por fragmentos de hielo y roca que reflejan la luz solar como un espejo espacial.",
                        ),
                    ),
                ),
                DemoChapterSeed(
                    title = "Más allá de Neptuno",
                    blocks = listOf(
                        DemoBlockSeed(
                            blockType = ContentBlockType.SUBTITLE,
                            textContent = "Sondas en la frontera helada",
                        ),
                        DemoBlockSeed(
                            blockType = ContentBlockType.TEXT,
                            textContent = "En las regiones más frías orbitan cometas antiguos y planetas enanos. Naves robóticas han viajado durante décadas para enviarnos fotografías y datos científicos de esos confines remotos.",
                        ),
                    ),
                ),
            ),
        ),
        DemoBookSeed(
            book = Book(
                title = "La Ciudad bajo las Nubes",
                description = "A bordo de un dirigible de madera, una tripulación joven cartografía islas flotantes desconocidas.",
                author = "Colección NovaLecto (Demo)",
                ageGroup = BookAgeGroup.AGE_12_PLUS,
                genre = BookGenre.ADVENTURE,
                difficulty = BookDifficulty.CHALLENGING,
                lengthCategory = BookLength.LONG,
                coverPath = "cover_ciudad",
                publicationStatus = PublicationStatus.PUBLISHED,
                isReviewed = true,
                createdAt = timestamp,
                updatedAt = timestamp,
            ),
            chapters = listOf(
                DemoChapterSeed(
                    title = "Despegue al alba",
                    blocks = listOf(
                        DemoBlockSeed(
                            blockType = ContentBlockType.SUBTITLE,
                            textContent = "Amarras sueltas sobre el océano de nubes",
                        ),
                        DemoBlockSeed(
                            blockType = ContentBlockType.TEXT,
                            textContent = "La capitana Valeria revisó los manómetros mientras las hélices del dirigible comenzaban a zumbar. Al soltar las amarras, la embarcación ascendió con elegancia hacia un horizonte teñido de violeta.",
                        ),
                        DemoBlockSeed(
                            blockType = ContentBlockType.IMAGE,
                            imagePath = "illus_dirigible",
                            caption = "El dirigible surcaba las corrientes de aire sobre islas suspendidas.",
                        ),
                        DemoBlockSeed(
                            blockType = ContentBlockType.TEXT,
                            textContent = "Desde la cubierta observaron cómo las nubes se abrían como un telón blanco, revelando archipiélagos flotantes unidos por puentes colgantes.",
                        ),
                    ),
                ),
                DemoChapterSeed(
                    title = "Corrientes de altura",
                    blocks = listOf(
                        DemoBlockSeed(
                            blockType = ContentBlockType.SUBTITLE,
                            textContent = "Navegación entre vientos cruzados",
                        ),
                        DemoBlockSeed(
                            blockType = ContentBlockType.TEXT,
                            textContent = "A cuatro mil metros de altitud, las corrientes de aire cambiaban de dirección sin aviso. El navegante ajustó el timón y midió la presión con un barómetro de latón para mantener estable la nave.",
                        ),
                        DemoBlockSeed(
                            blockType = ContentBlockType.TEXT,
                            textContent = "Trazaron cada islote en el pergamino cartográfico, marcando las cascadas que caían al vacío convertidas en fina lluvia.",
                        ),
                    ),
                ),
                DemoChapterSeed(
                    title = "El puerto aéreo",
                    blocks = listOf(
                        DemoBlockSeed(
                            blockType = ContentBlockType.SUBTITLE,
                            textContent = "Bienvenida entre faroles",
                        ),
                        DemoBlockSeed(
                            blockType = ContentBlockType.TEXT,
                            textContent = "Al caer la tarde, las torres del puerto aéreo encendieron sus faroles azulados para guiar el aterrizaje. La tripulación celebró haber completado el mapa más preciso del cielo.",
                        ),
                    ),
                ),
            ),
        ),
        DemoBookSeed(
            book = Book(
                title = "Borrador: Diario del Dragón",
                description = "Historia en preparación pendiente de revisión administrativa.",
                author = "Colección NovaLecto (Demo)",
                ageGroup = BookAgeGroup.AGE_8_9,
                genre = BookGenre.FANTASY,
                difficulty = BookDifficulty.EASY,
                lengthCategory = BookLength.SHORT,
                coverPath = "cover_faro",
                publicationStatus = PublicationStatus.DRAFT,
                isReviewed = false,
                createdAt = timestamp,
                updatedAt = timestamp,
            ),
            chapters = listOf(
                DemoChapterSeed(
                    title = "Borrador inicial",
                    blocks = listOf(
                        DemoBlockSeed(
                            blockType = ContentBlockType.TEXT,
                            textContent = "Contenido en borrador.",
                        ),
                    ),
                ),
            ),
        ),
        DemoBookSeed(
            book = Book(
                title = "Pendiente de revisión: El Jardín de Cristal",
                description = "Relato demostrativo en revisión editorial; no debe mostrarse en la biblioteca infantil.",
                author = "Colección NovaLecto (Demo)",
                ageGroup = BookAgeGroup.AGE_10_11,
                genre = BookGenre.MYSTERY,
                difficulty = BookDifficulty.MEDIUM,
                lengthCategory = BookLength.SHORT,
                coverPath = "cover_reloj",
                publicationStatus = PublicationStatus.REVIEWED,
                isReviewed = false,
                createdAt = timestamp,
                updatedAt = timestamp,
            ),
            chapters = listOf(
                DemoChapterSeed(
                    title = "Capítulo preliminar",
                    blocks = listOf(
                        DemoBlockSeed(
                            blockType = ContentBlockType.TEXT,
                            textContent = "Texto pendiente de revisión.",
                        ),
                    ),
                ),
            ),
        ),
    )
}
