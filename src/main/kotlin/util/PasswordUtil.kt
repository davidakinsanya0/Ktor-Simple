package com.example.util

import org.mindrot.jbcrypt.BCrypt

object PasswordUtil {

    /**
     * Hash a plain text password using BCrypt.
     *
     * @param password the plain password to hash
     * @return hashed password string
     */
    fun hash(password: String): String {
        return BCrypt.hashpw(password, BCrypt.gensalt())
    }

    /**
     * Verify a plain text password against a stored BCrypt hash.
     *
     * @param password the plain password to check
     * @param hashed the stored BCrypt hash
     * @return true if the password matches, false otherwise
     */
    fun verify(password: String, hashed: String): Boolean {
        return BCrypt.checkpw(password, hashed)
    }
}