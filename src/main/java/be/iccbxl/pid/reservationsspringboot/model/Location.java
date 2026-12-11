package be.iccbxl.pid.reservationsspringboot.model;

import com.github.slugify.Slugify;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.util.ArrayList;
import java.util.List;
import jakarta.persistence.OneToMany;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "locations")
public class Location {

    private static final Slugify SLUGIFY = Slugify.builder().build();

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Setter(AccessLevel.NONE)
    @Column(unique = true)
    private String slug;

    private String designation;
    private String address;

    @ManyToOne
    @JoinColumn(name = "locality_id", nullable = false)
    private Locality locality;

    private String website;
    private String phone;
    
    @Setter(AccessLevel.NONE)
    @OneToMany(mappedBy = "location")
    private List<Show> shows = new ArrayList<>();

    public Location(String designation, String address, Locality locality, String website, String phone) {
        setDesignation(designation);
        this.address = address;
        this.locality = locality;
        this.website = website;
        this.phone = phone;
    }

    public void setDesignation(String designation) {
        this.designation = designation;
        this.slug = SLUGIFY.slugify(designation);
    }

    public Location addShow(Show show) {
        if (!shows.contains(show)) {
            shows.add(show);
            show.setLocation(this);
        }
        return this;
    }

    public Location removeShow(Show show) {
        shows.remove(show);
        return this;
    }
    
    @Setter(AccessLevel.NONE)
    @OneToMany(mappedBy = "location")
    private List<Representation> representations = new ArrayList<>();
    
    public Location addRepresentation(Representation representation) {
        if (!representations.contains(representation)) {
            representations.add(representation);
            representation.setLocation(this);
        }
        return this;
    }

    public Location removeRepresentation(Representation representation) {
        representations.remove(representation);
        return this;
    }
    
    @Override
    public String toString() {
        return designation;
    }
}