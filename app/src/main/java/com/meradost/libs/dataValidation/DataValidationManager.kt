package com.meradost.libs.dataValidation

/**
 *  INTERFACE FOR DATA VALIDATION MANAGER
 * */
interface DataValidationManager {
    /**
     * function to validate email
     * @param emailToValidate - email to validate
     * @param callback - callback to return error message
     * @return true if email is valid
     * */
    fun validateEmail(
        emailToValidate: String,
        errorMessage: String? = null,
        callback: (String?) -> Unit
    ): Boolean

    /**
     * function to validate password
     * @param valueToValidate- value to validate
     * @param callback - callback to return error message
     * @return true if password is valid
     * */
    fun validateNotEmpty(
        valueToValidate: String,
        errorMessage: String? = null,
        callback: (String?) -> Unit
    ): Boolean

    /** * function to validate mobile number
     * @param valueToValidate - mobile number to validate
     * @param callback - callback to return error message
     * @return true if mobile number is valid or empty (optional)
     * */
    fun validateMobileNumber(
        valueToValidate: String,
        errorMessage: String? = null,
        callback: (String?) -> Unit
    ): Boolean

    fun validateOptionalMobileNumber(
        valueToValidate: String,
        errorMessage: String?,
        callback: (String?) -> Unit
    ): Boolean
}