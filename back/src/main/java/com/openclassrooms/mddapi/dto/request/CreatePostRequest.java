package com.openclassrooms.mddapi.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Corps JSON de création d'article.
 */
@Getter
@Setter
@NoArgsConstructor
public class CreatePostRequest {

	@NotBlank(message = "Le titre est obligatoire.")
	@Size(max = 200, message = "Le titre ne peut pas dépasser 200 caractères.")
	private String title;

	@NotBlank(message = "Le contenu est obligatoire.")
	private String content;

	@NotNull(message = "Le thème est obligatoire.")
	private Long topicId;
}
