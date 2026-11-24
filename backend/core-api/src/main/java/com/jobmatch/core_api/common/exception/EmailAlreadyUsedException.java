
package com.jobmatch.core_api.common.exception;

public class EmailAlreadyUsedException extends RuntimeException {

    public EmailAlreadyUsedException(String email) {
        super("Cette adresse email est déjà utilisée : " + email);
    }
}
