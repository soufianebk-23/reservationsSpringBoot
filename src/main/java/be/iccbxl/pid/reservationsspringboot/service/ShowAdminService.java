package be.iccbxl.pid.reservationsspringboot.service;

import java.util.ArrayList;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import be.iccbxl.pid.reservationsspringboot.dto.ShowFormDto;
import be.iccbxl.pid.reservationsspringboot.model.Show;
import be.iccbxl.pid.reservationsspringboot.repository.LocationRepository;
import be.iccbxl.pid.reservationsspringboot.repository.ShowRepository;

@Service
public class ShowAdminService {

    private final ShowRepository showRepository;
    private final LocationRepository locationRepository;

    public ShowAdminService(ShowRepository showRepository, LocationRepository locationRepository) {
        this.showRepository = showRepository;
        this.locationRepository = locationRepository;
    }

    // Le slug est calculé à partir du titre et doit être unique
    public boolean isTitleTaken(String title, Long currentId) {
        Show candidate = new Show();
        candidate.setTitle(title);
        Show existing = showRepository.findBySlug(candidate.getSlug());
        return existing != null && !existing.getId().equals(currentId);
    }

    @Transactional
    public Show create(ShowFormDto dto) {
        return save(new Show(), dto);
    }

    @Transactional
    public Show update(Long id, ShowFormDto dto) {
        return save(showRepository.findById(id).orElseThrow(), dto);
    }

    @Transactional
    public void delete(Long id) {
        Show show = showRepository.findById(id).orElseThrow();

        // On retire d'abord les artistes de la distribution, sinon la base refuse la suppression
        new ArrayList<>(show.getArtistTypes()).forEach(show::removeArtistType);
        showRepository.delete(show);
    }

    private Show save(Show show, ShowFormDto dto) {
        show.setTitle(dto.getTitle().trim());
        show.setDescription(emptyToNull(dto.getDescription()));
        show.setPosterUrl(emptyToNull(dto.getPosterUrl()));
        show.setLocation(dto.getLocationId() == null ? null
                : locationRepository.findById(dto.getLocationId()).orElse(null));
        show.setBookable(dto.isBookable());
        show.setPrice(dto.getPrice().doubleValue());
        return showRepository.save(show);
    }

    private String emptyToNull(String text) {
        return text == null || text.isBlank() ? null : text.trim();
    }
}