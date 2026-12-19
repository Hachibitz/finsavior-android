package br.com.finsavior.ui.auth

data class PasswordCriteria(
    val hasMinLength: Boolean = false,
    val hasUpperCase: Boolean = false,
    val hasLowerCase: Boolean = false,
    val hasNumber: Boolean = false,
    val hasSpecialChar: Boolean = false
) {
    val isValid: Boolean
        get() = hasMinLength && hasUpperCase && hasLowerCase && hasNumber && hasSpecialChar
}

object PasswordValidator {
    private val upperRegex = Regex("[A-Z]")
    private val lowerRegex = Regex("[a-z]")
    private val numberRegex = Regex("[0-9]")
    private val specialRegex = Regex("[@\$!%*?&]")

    fun evaluate(password: String): PasswordCriteria = PasswordCriteria(
        hasMinLength = password.length >= 8,
        hasUpperCase = upperRegex.containsMatchIn(password),
        hasLowerCase = lowerRegex.containsMatchIn(password),
        hasNumber = numberRegex.containsMatchIn(password),
        hasSpecialChar = specialRegex.containsMatchIn(password)
    )
}
