package com.openclassrooms.mddapi.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Corps JSON de création de commentaire.
 */
@Getter
@Setter
@NoArgsConstructor
public class CreateCommentRequest {

	@NotBlank(message = "Le contenu du commentaire est obligatoire.")
	private String content;
}
