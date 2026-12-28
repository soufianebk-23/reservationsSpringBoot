package be.iccbxl.pid.reservationsspringboot.service;

import java.util.Locale;

import org.springframework.stereotype.Service;

import be.iccbxl.pid.reservationsspringboot.model.Representation;
import be.iccbxl.pid.reservationsspringboot.model.Show;

@Service
public class ShowExportService {

    private final ShowService showService;

    public ShowExportService(ShowService showService) {
        this.showService = showService;
    }

    public String toCsv() {
        // Le premier caractère (BOM) indique à Excel que le fichier est en UTF-8, pour les accents
        StringBuilder csv = new StringBuilder("\uFEFF");
        csv.append("Titre;Lieu;Prix;Réservable;Représentations;Places réservées\r\n");

        for (Show show : showService.getAll()) {
            int placesReservees = show.getRepresentations().stream()
                    .mapToInt(Representation::getPlacesReservees)
                    .sum();

            csv.append(escape(show.getTitle())).append(';')
                    .append(escape(show.getLocation() == null ? "" : show.getLocation().getDesignation())).append(';')
                    .append(String.format(Locale.FRANCE, "%.2f", show.getPrice())).append(';')
                    .append(show.isBookable() ? "Oui" : "Non").append(';')
                    .append(show.getRepresentations().size()).append(';')
                    .append(placesReservees).append("\r\n");
        }

        return csv.toString();
    }

    // Entoure le texte de guillemets, pour qu'un ; dans un titre ne décale pas les colonnes
    private String escape(String text) {
        return "\"" + text.replace("\"", "\"\"") + "\"";
    }
}