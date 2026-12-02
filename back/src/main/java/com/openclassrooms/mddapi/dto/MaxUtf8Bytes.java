package com.openclassrooms.mddapi.dto;

import jakarta.validation.Constraint;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import jakarta.validation.Payload;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.nio.charset.StandardCharsets;

/**
 * Limite la taille d'un texte en octets UTF-8. {@code @Size} compte des caractères, alors que
 * BCrypt refuse plus de 72 octets (un caractère accentué ou un symbole en occupe plusieurs).
 */
@Target(ElementType.FIELD)
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = MaxUtf8Bytes.Validator.class)
public @interface MaxUtf8Bytes {

	/** Nombre maximal d'octets. */
	int value();

	/** Message d'erreur. */
	String message();

	/** Groupes de validation (exigé par Bean Validation). */
	Class<?>[] groups() default {};

	/** Métadonnées (exigé par Bean Validation). */
	Class<? extends Payload>[] payload() default {};

	/** Compare la taille UTF-8 à la limite ; {@code null} est accepté (rôle de {@code @NotBlank}). */
	class Validator implements ConstraintValidator<MaxUtf8Bytes, String> {

		private int max;

		@Override
		public void initialize(MaxUtf8Bytes constraint) {
			this.max = constraint.value();
		}

		@Override
		public boolean isValid(String value, ConstraintValidatorContext context) {
			return value == null || value.getBytes(StandardCharsets.UTF_8).length <= max;
		}
	}
}
