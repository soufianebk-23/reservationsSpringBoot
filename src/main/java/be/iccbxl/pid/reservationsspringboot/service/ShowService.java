package be.iccbxl.pid.reservationsspringboot.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import be.iccbxl.pid.reservationsspringboot.model.Location;
import be.iccbxl.pid.reservationsspringboot.model.Show;
import be.iccbxl.pid.reservationsspringboot.repository.ShowRepository;

@Service
public class ShowService {

    @Autowired
    private ShowRepository repository;

    public List<Show> getAll() {
        List<Show> shows = new ArrayList<>();
        repository.findAll().forEach(shows::add);
        return shows;
    }

    public Show get(long id) {
        return repository.findById(id).orElse(null);
    }

    public void add(Show show) {
        repository.save(show);
    }

    public void update(long id, Show show) {
        repository.save(show);
    }

    public void delete(long id) {
        repository.deleteById(id);
    }

    public List<Show> getFromLocation(Location location) {
        return repository.findByLocation(location);
    }
}