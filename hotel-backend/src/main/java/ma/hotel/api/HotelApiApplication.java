package ma.hotel.api;

import jakarta.persistence.*;
import lombok.*;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@SpringBootApplication
public class HotelApiApplication {
    public static void main(String[] args) {
        SpringApplication.run(HotelApiApplication.class, args);
    }
}

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
class Client {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String nom;
    private String prenom;
    private String email;
    private String telephone;
}

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
class Chambre {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String type;
    private double prix;
    private boolean disponible;
}

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
class Reservation {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne private Client client;
    @ManyToOne private Chambre chambre;
    private String dateDebut;
    private String dateFin;
    @Column(length = 4096)
    private String preferences;
}

interface ClientRepository extends JpaRepository<Client, Long> {}
interface ChambreRepository extends JpaRepository<Chambre, Long> {}
interface ReservationRepository extends JpaRepository<Reservation, Long> {}

@RestController
@RequestMapping("/api/reservations")
@RequiredArgsConstructor
class ReservationRestController {
    private final ReservationRepository reservationRepo;
    private final ClientRepository clientRepo;
    private final ChambreRepository chambreRepo;

    @GetMapping
    public List<Reservation> all() { return reservationRepo.findAll(); }

    @GetMapping("/{id}")
    public Reservation one(@PathVariable Long id) { return reservationRepo.findById(id).orElseThrow(); }

    @PostMapping
    public Reservation create(@RequestBody Map<String, Object> body) {
        Client c = clientRepo.save(new Client(null, "Lahsaini", "Yassine", "yassine@hotel.ma", "0600000000"));
        Chambre ch = chambreRepo.save(new Chambre(null, "Suite", 1200.0, true));
        return reservationRepo.save(new Reservation(null, c, ch,
                body.getOrDefault("dateDebut", "2026-12-20").toString(),
                body.getOrDefault("dateFin", "2026-12-25").toString(),
                body.getOrDefault("preferences", "Vue mer").toString()));
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) { reservationRepo.deleteById(id); }

    @QueryMapping
    public List<Reservation> reservations() { return reservationRepo.findAll(); }

    @QueryMapping
    public Reservation reservation(@Argument Long id) { return reservationRepo.findById(id).orElse(null); }

    @MutationMapping
    public Reservation createReservation(@Argument Long clientId, @Argument Long chambreId,
                                         @Argument String dateDebut, @Argument String dateFin,
                                         @Argument String preferences) {
        Client c = clientRepo.findById(clientId).orElseGet(() -> clientRepo.save(new Client(null, "Lahsaini", "Yassine", "yassine@hotel.ma", "0600000000")));
        Chambre ch = chambreRepo.findById(chambreId).orElseGet(() -> chambreRepo.save(new Chambre(null, "Suite", 1200.0, true)));
        return reservationRepo.save(new Reservation(null, c, ch, dateDebut, dateFin, preferences));
    }

    @MutationMapping
    public Boolean deleteReservation(@Argument Long id) {
        reservationRepo.deleteById(id);
        return true;
    }
}
