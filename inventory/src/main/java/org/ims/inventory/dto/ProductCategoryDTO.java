package org.ims.inventory.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter @Setter
public class ProductCategoryDTO {

    @NotBlank
    @Size(max=60)
    private String title;

}
