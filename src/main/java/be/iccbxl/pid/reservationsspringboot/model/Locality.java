package be.iccbxl.pid.reservationsspringboot.model;

import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "localities")
public class Locality {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "postal_code")
    private String postalCode;

    private String locality;

    @Setter(AccessLevel.NONE)
    @OneToMany(mappedBy = "locality")
    private List<Location> locations = new ArrayList<>();

    public Locality(String postalCode, String locality) {
        this.postalCode = postalCode;
        this.locality = locality;
    }

    public Locality addLocation(Location location) {
        if (!locations.contains(location)) {
            locations.add(location);
            location.setLocality(this);
        }
        return this;
    }

    public Locality removeLocation(Location location) {
        locations.remove(location);
        return this;
    }

    @Override
    public String toString() {
        return postalCode + " " + locality;
    }
}