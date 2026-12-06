package com.novalecto.domain.model

/**
 * Libros originales de demostración para poblar inicialmente la biblioteca local.
 * Incluye un borrador sin revisar para validar que no se muestre al lector infantil.
 */
object DemoLibraryCatalog {

    data class DemoBookSeed(
        val book: Book,
        val chapters: List<String>,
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
            chapters = listOf("La escalera de cristal", "El mapa del cielo"),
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
            chapters = listOf("Sendero de hojas", "El claro escondido"),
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
            chapters = listOf("La vitrina abierta", "Huellas de tiza", "La torre del reloj"),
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
            chapters = listOf("El amanecer gris", "El refugio del valle"),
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
            chapters = listOf("Planetas interiores", "Gigantes gaseosos", "Más allá de Neptuno"),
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
            chapters = listOf("Despegue al alba", "Corrientes de altura", "El puerto aéreo"),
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
            chapters = listOf("Borrador inicial"),
        ),
    )
}
