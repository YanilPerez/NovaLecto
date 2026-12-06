package com.novalecto.domain.model

/**
 * Vocabulario inicial del diccionario local de NovaLecto con definiciones sencillas para niños (8+ años).
 */
object DefaultDictionaryCatalog {

    private data class SeedWord(
        val word: String,
        val partOfSpeech: String,
        val definition: String,
        val exampleSentence: String,
    )

    fun createEntries(timestamp: Long): List<DictionaryEntry> = seeds.map { seed ->
        DictionaryEntry(
            word = seed.word,
            normalizedWord = SpanishWordNormalizer.normalize(seed.word),
            partOfSpeech = seed.partOfSpeech,
            definition = seed.definition,
            exampleSentence = seed.exampleSentence,
            createdAt = timestamp,
        )
    }

    private val seeds = listOf(
        SeedWord("crepúsculo", "Sustantivo", "Momento del día en que el sol se oculta y el cielo empieza a oscurecer.", "Al caer el crepúsculo, aparecieron las primeras estrellas."),
        SeedWord("tintineo", "Sustantivo", "Sonido suave y alegre parecido al de una campanita pequeña.", "Se escuchó el tintineo de los cristales con la brisa."),
        SeedWord("faro", "Sustantivo", "Torre alta junto al mar con una luz muy fuerte que guía a los barcos.", "El faro iluminaba la costa durante la noche."),
        SeedWord("acantilado", "Sustantivo", "Pared alta y rocosa que cae casi en línea recta frente al mar.", "El faro estaba construido sobre un acantilado seguro."),
        SeedWord("linterna", "Sustantivo", "Lámpara portátil que sirve para alumbrar lugares oscuros.", "Encendió su linterna para mirar el camino."),
        SeedWord("peldaño", "Sustantivo", "Cada uno de los escalones que forman una escalera.", "Subió cada peldaño de cristal con mucho cuidado."),
        SeedWord("arcoíris", "Sustantivo", "Arco de siete colores que aparece en el cielo cuando llueve y sale el sol.", "Un arcoíris brilló después de la lluvia."),
        SeedWord("telescopio", "Sustantivo", "Instrumento con lentes que permite ver de cerca estrellas y planetas lejanos.", "Con el telescopio observaron la Luna con detalle."),
        SeedWord("bronce", "Sustantivo", "Metal resistente de color dorado oscuro hecho de cobre y estaño.", "El telescopio antiguo tenía tubos de bronce."),
        SeedWord("esfera", "Sustantivo", "Cuerpo redondo en tres dimensiones, como una pelota o un globo.", "Las esferas flotaban suavemente bajo la cúpula."),
        SeedWord("constelación", "Sustantivo", "Grupo de estrellas que, al unirlas con la imaginación, forman una figura en el cielo.", "Reconocieron la constelación del dragón brillante."),
        SeedWord("cúpula", "Sustantivo", "Techo con forma de media esfera que cubre la parte alta de un edificio.", "La cúpula del faro dejaba pasar la luz lunar."),
        SeedWord("leyenda", "Sustantivo", "Historia antigua que mezcla hechos reales con fantasía y se cuenta de generación en generación.", "El mapa escondía una leyenda del puerto."),
        SeedWord("coordenadas", "Sustantivo", "Datos numéricos que indican la ubicación exacta de un lugar en un mapa.", "Anotó las coordenadas de la isla en su libreta."),
        SeedWord("entusiasmo", "Sustantivo", "Alegría grande y muchas ganas de hacer o descubrir algo.", "Abrió el libro con enorme entusiasmo."),
        SeedWord("brújula", "Sustantivo", "Instrumento con una aguja imantada que ayuda a orientarse señalando hacia dónde ir.", "La brújula los guió por el sendero."),
        SeedWord("roble", "Sustantivo", "Árbol muy fuerte de tronco grueso que puede vivir cientos de años.", "Descansaron bajo la sombra de un gran roble."),
        SeedWord("centenario", "Adjetivo", "Que tiene cien años o más de antigüedad.", "El árbol centenario guardaba nidos en sus ramas."),
        SeedWord("cobre", "Sustantivo", "Metal de color rojizo brillante que conduce muy bien la electricidad.", "La aguja de cobre giró lentamente."),
        SeedWord("ámbar", "Sustantivo", "Color dorado cálido parecido al de la miel; también es resina fósil de árbol.", "Las hojas tenían un brillo color ámbar."),
        SeedWord("helecho", "Sustantivo", "Planta verde con hojas largas y divididas que crece en lugares húmedos y sombreados.", "El camino estaba rodeado de helechos verdes."),
        SeedWord("murmullo", "Sustantivo", "Sonido suave y continuo, como el agua que corre o alguien hablando bajito.", "El murmullo del arroyo acompañaba sus pasos."),
        SeedWord("arroyo", "Sustantivo", "Corriente pequeña de agua natural, más angosta y tranquila que un río.", "Saltaron sobre las piedras de un arroyo claro."),
        SeedWord("luciérnaga", "Sustantivo", "Insecto pequeño que produce su propia luz en la oscuridad de la noche.", "Decenas de luciérnagas iluminaron el claro."),
        SeedWord("latón", "Sustantivo", "Metal de color amarillo dorado que se usa para hacer llaves, cerraduras e instrumentos.", "El cofre tenía tres cerraduras de latón."),
        SeedWord("acertijo", "Sustantivo", "Pregunta o pista ingeniosa que hay que pensar para descubrir la respuesta.", "Resolvieron el acertijo antes de abrir el cofre."),
        SeedWord("pergamino", "Sustantivo", "Hoja antigua hecha de piel preparada donde antes se escribían libros y mapas.", "El cofre guardaba pergaminos muy antiguos."),
        SeedWord("explorador", "Sustantivo", "Persona curiosa que viaja y observa lugares desconocidos para aprender sobre ellos.", "Cada explorador dibujaba lo que descubría."),
        SeedWord("enigma", "Sustantivo", "Misterio o situación difícil de explicar que invita a investigar.", "El reloj detenido era un verdadero enigma."),
        SeedWord("insólito", "Adjetivo", "Muy raro, sorprendente y poco común.", "Presenciaron un fenómeno insólito en el museo."),
        SeedWord("lupa", "Sustantivo", "Lente de aumento que hace que las cosas pequeñas se vean más grandes.", "Usó su lupa para leer la inscripción diminuta."),
        SeedWord("ébano", "Sustantivo", "Madera muy dura y oscura, casi negra, usada en muebles finos.", "El reloj tenía un elegante marco de ébano."),
        SeedWord("tiza", "Sustantivo", "Barrita blanca o de colores que se usa para escribir o dibujar en pizarras.", "Siguieron las marcas de tiza en el pasillo."),
        SeedWord("cartografía", "Sustantivo", "Ciencia y arte de dibujar mapas de la Tierra o de otros lugares.", "En la sala de cartografía había globos terráqueos."),
        SeedWord("engranaje", "Sustantivo", "Rueda con dientes que encaja con otra para mover máquinas o relojes.", "Un pequeño engranaje hacía funcionar todo el reloj."),
        SeedWord("péndulo", "Sustantivo", "Objeto que cuelga de un punto y se balancea de un lado a otro con ritmo regular.", "El péndulo volvió a moverse suavemente."),
        SeedWord("guardabosques", "Sustantivo", "Persona encargada de cuidar los bosques, sus árboles y los animales que viven allí.", "El guardabosques conocía todos los senderos."),
        SeedWord("binoculares", "Sustantivo", "Aparato con dos lentes que se sostiene frente a los ojos para ver lejos.", "Miró las montañas a través de sus binoculares."),
        SeedWord("sendero", "Sustantivo", "Camino estrecho por donde se camina en el campo o el bosque.", "El sendero subía entre los pinos."),
        SeedWord("mirador", "Sustantivo", "Lugar alto desde el cual se puede observar un paisaje amplio.", "Desde el mirador se veía todo el valle."),
        SeedWord("baya", "Sustantivo", "Fruto pequeño, redondeado y jugoso que crece en algunos arbustos.", "Los pájaros buscaban bayas silvestres."),
        SeedWord("manantial", "Sustantivo", "Lugar donde brota agua limpia de forma natural desde la tierra.", "El agua del manantial estaba fresca."),
        SeedWord("bitácora", "Sustantivo", "Cuaderno donde un viajero o investigador anota lo que observa cada día.", "Dibujó cada huella en su bitácora."),
        SeedWord("ecosistema", "Sustantivo", "Conjunto formado por los seres vivos de un lugar y el ambiente donde habitan.", "Todos los animales ayudan a equilibrar el ecosistema."),
        SeedWord("planeta", "Sustantivo", "Cuerpo grande del espacio que gira alrededor de una estrella y no tiene luz propia.", "La Tierra es nuestro planeta."),
        SeedWord("estrella", "Sustantivo", "Esfera enorme de gas muy caliente que brilla con luz propia en el espacio.", "El Sol es la estrella más cercana a nosotros."),
        SeedWord("atmósfera", "Sustantivo", "Capa de gases que rodea a un planeta como si fuera una manta invisible.", "La atmósfera terrestre nos permite respirar."),
        SeedWord("asteroide", "Sustantivo", "Roca espacial más pequeña que un planeta que gira alrededor del Sol.", "Muchos asteroides orbitan entre Marte y Júpiter."),
        SeedWord("cometa", "Sustantivo", "Cuerpo de hielo, polvo y roca que forma una cola brillante al acercarse al Sol.", "El cometa cruzó el cielo nocturno."),
        SeedWord("sonda", "Sustantivo", "Nave espacial sin tripulantes equipada con cámaras y sensores para estudiar el universo.", "La sonda envió fotografías de Saturno."),
        SeedWord("órbita", "Sustantivo", "Camino curvo que recorre un planeta o luna alrededor de otro cuerpo espacial.", "Cada planeta sigue su propia órbita."),
        SeedWord("dirigible", "Sustantivo", "Aeronave parecida a un gran globo alargado que puede guiarse por el aire.", "El dirigible volaba por encima de las nubes."),
        SeedWord("hélice", "Sustantivo", "Pieza con aspas giratorias que impulsa aviones, barcos o dirigibles.", "Las hélices giraron con fuerza al despegar."),
        SeedWord("manómetro", "Sustantivo", "Instrumento que mide la presión de un gas o de un líquido.", "La capitana revisó el manómetro antes de partir."),
        SeedWord("horizonte", "Sustantivo", "Línea lejana donde parece que el cielo se junta con la tierra o el mar.", "El sol iluminaba el horizonte."),
        SeedWord("archipiélago", "Sustantivo", "Conjunto de varias islas agrupadas en una misma zona.", "Cartografiaron un archipiélago entre las nubes."),
        SeedWord("barómetro", "Sustantivo", "Instrumento que mide la presión del aire para ayudar a predecir cambios del clima.", "El barómetro indicó que el viento cambiaría."),
        SeedWord("cascada", "Sustantivo", "Caída natural de agua desde un lugar alto hacia abajo.", "El sonido de la cascada se oía a lo lejos."),
        SeedWord("aventura", "Sustantivo", "Experiencia emocionante llena de descubrimientos y retos.", "Cada libro abre la puerta a una nueva aventura."),
        SeedWord("misterio", "Sustantivo", "Algo oculto o desconocido que despierta curiosidad por resolverlo.", "Juntaron todas las pistas del misterio."),
        SeedWord("ciencia", "Sustantivo", "Conocimiento que se obtiene observando, preguntando y experimentando.", "La ciencia explica cómo funciona el universo."),
        SeedWord("historia", "Sustantivo", "Relato de sucesos reales o imaginados que se cuenta para aprender o disfrutar.", "Leyeron una historia antes de dormir."),
    )
}
