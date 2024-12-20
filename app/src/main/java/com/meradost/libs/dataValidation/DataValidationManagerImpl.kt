package com.meradost.libs.dataValidation

import com.wajahatkarim3.easyvalidation.core.view_ktx.validator
import javax.inject.Inject

/**
 * Implementation class of the DataValidationManager interface
 *
 * @see DataValidationManager - Interface methods
 * @see com.meradost.di.libs.dataValidation.DataValidationModule - Dagger Hilt module for providing the DataValidationManagerImpl
 * */
class DataValidationManagerImpl @Inject constructor() : DataValidationManager {
    /**
     * override function to validate email
     * @param emailToValidate - email to validate
     * @param callback - callback to return error message
     * @return true if email is valid
     * */
    override fun validateEmail(
        emailToValidate: String,
        errorMessage: String?,
        callback: (String?) -> Unit
    ): Boolean {
        return emailToValidate.validator()
            .nonEmpty("Email is required")
            .validEmail(errorMessage ?: "Enter a valid email")
            .addErrorCallback { callback(it) }
            .addSuccessCallback { callback(null) }
            .check()
    }

    /**
     * override function to validate password
     * @param valueToValidate - value to validate
     * @param callback - callback to return error message
     * @return true if value is not empty
     * */
    override fun validateNotEmpty(
        valueToValidate: String,
        errorMessage: String?,
        callback: (String?) -> Unit
    ): Boolean {
        return valueToValidate.validator()
            .nonEmpty(errorMessage ?: "Field is required")
            .addErrorCallback { callback(it) }
            .addSuccessCallback { callback(null) }
            .check()
    }

    override fun validateMobileNumber(
        valueToValidate: String,
        errorMessage: String?,
        callback: (String?) -> Unit
    ): Boolean {
        return valueToValidate.validator()
            .onlyNumbers(errorMessage ?: "Enter a valid mobile number")
            .addErrorCallback { callback(it) }
            .addSuccessCallback { callback(null) }
            .check()
    }


    override fun validateOptionalMobileNumber(
        valueToValidate: String,
        errorMessage: String?,
        callback: (String?) -> Unit
    ): Boolean {
        // Check if the mobile number is empty (optional field)
        if (valueToValidate.isEmpty()) {
            callback(null)  // No error message since it's optional
            return true  // Validation passes since it's optional
        }

        // Perform validation if the mobile number is not empty
        return valueToValidate.validator()
            .onlyNumbers(errorMessage ?: "Enter a valid mobile number")
            .addErrorCallback { callback(it) }
            .addSuccessCallback { callback(null) }
            .check()
    }


}