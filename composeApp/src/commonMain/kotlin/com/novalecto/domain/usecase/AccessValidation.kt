package com.novalecto.domain.usecase

internal object AccessValidation {
    const val MIN_PIN_LENGTH = 4
    const val MAX_PIN_LENGTH = 6
    const val MIN_NICKNAME_LENGTH = 2
    const val MAX_NICKNAME_LENGTH = 24
    const val MIN_AGE = 5
    const val MAX_AGE = 18

    fun validatePin(pin: String): String? = when {
        pin.length !in MIN_PIN_LENGTH..MAX_PIN_LENGTH ->
            "El PIN debe tener entre $MIN_PIN_LENGTH y $MAX_PIN_LENGTH dígitos."
        !pin.all { it.isDigit() } ->
            "El PIN solo debe contener números."
        else -> null
    }

    fun validatePinPair(pin: String, confirmPin: String): String? =
        validatePin(pin) ?: if (pin != confirmPin) {
            "Los códigos PIN no coinciden."
        } else {
            null
        }

    fun validateProfile(nickname: String, age: Int): String? {
        val trimmed = nickname.trim()
        return when {
            trimmed.length < MIN_NICKNAME_LENGTH ->
                "Escribe un apodo de al menos $MIN_NICKNAME_LENGTH letras."
            trimmed.length > MAX_NICKNAME_LENGTH ->
                "El apodo no puede superar $MAX_NICKNAME_LENGTH caracteres."
            age !in MIN_AGE..MAX_AGE ->
                "Ingresa una edad entre $MIN_AGE y $MAX_AGE años."
            else -> null
        }
    }
}
