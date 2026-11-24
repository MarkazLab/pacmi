
package com.jobmatch.core_api.user.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegisterRequest(

    @NotBlank(message = "L'email est obligatoire")
    @Email(message = "Format d'email invalide")
    @Size(max = 255)
    String email,

    @NotBlank(message = "Le mot de passe est obligatoire")
    @Size(min = 8, max = 72,
          message = "Le mot de passe doit contenir entre 8 et 72 caractères")
    String password,

    @Size(max = 100)
    String firstName,

    @Size(max = 100)
    String lastName

) {}
