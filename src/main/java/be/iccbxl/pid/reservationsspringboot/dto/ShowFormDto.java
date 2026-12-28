package be.iccbxl.pid.reservationsspringboot.dto;

import java.math.BigDecimal;

import be.iccbxl.pid.reservationsspringboot.model.Show;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class ShowFormDto {

    @NotBlank(message = "Le titre est obligatoire")
    @Size(max = 60, message = "Le titre ne peut pas dépasser 60 caractères")
    private String title;

    @Size(max = 2000, message = "La description ne peut pas dépasser 2000 caractères")
    private String description;

    @Pattern(regexp = "^$|^[A-Za-z0-9._-]+\\.(jpg|jpeg|png|webp)$",
            message = "Nom de fichier invalide (exemple : ayiti.jpg)")
    private String posterUrl;

    private Long locationId;

    private boolean bookable;

    @NotNull(message = "Le prix est obligatoire")
    @DecimalMin(value = "0", message = "Le prix ne peut pas être négatif")
    @Digits(integer = 6, fraction = 2, message = "Le prix doit avoir au maximum 2 décimales")
    private BigDecimal price;

    public static ShowFormDto from(Show show) {
        ShowFormDto dto = new ShowFormDto();
        dto.setTitle(show.getTitle());
        dto.setDescription(show.getDescription());
        dto.setPosterUrl(show.getPosterUrl());
        dto.setLocationId(show.getLocation() == null ? null : show.getLocation().getId());
        dto.setBookable(show.isBookable());
        dto.setPrice(BigDecimal.valueOf(show.getPrice()));
        return dto;
    }
}