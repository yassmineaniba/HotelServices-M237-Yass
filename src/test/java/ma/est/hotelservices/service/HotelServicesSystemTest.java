
package ma.est.hotelservices.service;

import ma.est.hotelservices.modele.Chambre;
import ma.est.hotelservices.modele.Demande;
import ma.est.hotelservices.modele.Reservation;

import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class HotelServicesSystemTest {

    @Test
    void parcoursCompletClientEtReception() {

        // Arrange
        DisponibiliteService dispo = new DisponibiliteService();
        NotificationService notif = new NotificationService();
        RechercheService recherche = new RechercheService();
        ReservationService reservationService =
                new ReservationService(dispo, notif);

        List<Chambre> catalogue = List.of(
                new Chambre("CH101", 2),
                new Chambre("CH102", 4)
        );

        Demande sejour = new Demande(
                LocalDate.of(2027, 8, 10),
                LocalDate.of(2027, 8, 15), 2);

        // Act
        List<Chambre> dispoAvant = recherche.rechercher(
                catalogue, sejour,
                reservationService.getReservations(), dispo);

        Reservation r1 = reservationService.reserver(
                dispoAvant.get(0), sejour, "C01");

        Reservation r2 = reservationService.reserver(
                catalogue.get(0), sejour, "C02");

        boolean annulee = reservationService.annuler(
                r1.getId(), "RECEPTION", true);

        List<Chambre> dispoApres = recherche.rechercher(
                catalogue, sejour,
                reservationService.getReservations(), dispo);

        // Assert
        assertAll(
                () -> assertEquals(2, dispoAvant.size()),
                () -> assertNotNull(r1),
                () -> assertNull(r2),
                () -> assertTrue(annulee),
                () -> assertEquals(2, dispoApres.size()),
                () -> assertEquals(2, notif.getNotifications().size())
        );
    }

    @Test
    void parcoursClientAvecErreursMetier_puisReservationAlternative() {

        // Arrange
        DisponibiliteService dispo = new DisponibiliteService();
        NotificationService notif = new NotificationService();
        RechercheService recherche = new RechercheService();
        ReservationService reservationService =
                new ReservationService(dispo, notif);

        List<Chambre> catalogue = List.of(
                new Chambre("CH101", 2),
                new Chambre("CH102", 4)
        );

        Demande demandeInvalide = new Demande(
                LocalDate.of(2027, 9, 15),
                LocalDate.of(2027, 9, 10), 4);

        Demande demandeValide = new Demande(
                LocalDate.of(2027, 9, 10),
                LocalDate.of(2027, 9, 14), 4);

        // Act
        List<Chambre> resultatInvalide = recherche.rechercher(
                catalogue, demandeInvalide,
                reservationService.getReservations(), dispo);

        List<Chambre> resultatValide = recherche.rechercher(
                catalogue, demandeValide,
                reservationService.getReservations(), dispo);

        Reservation refus = reservationService.reserver(
                catalogue.get(0), demandeValide, "C03");

        Reservation reservation = reservationService.reserver(
                catalogue.get(1), demandeValide, "C03");

        // Assert
        assertAll(
                () -> assertEquals(0, resultatInvalide.size()),
                () -> assertEquals(1, resultatValide.size()),
                () -> assertTrue(resultatValide.contains(catalogue.get(1))),
                () -> assertNull(refus),
                () -> assertNotNull(reservation),
                () -> assertEquals(1, notif.getNotifications().size())
        );
    }

    @Test
    void performanceRechercheCatalogueVolumineux_moinsDe100ms() {

        // Arrange
        DisponibiliteService dispo = new DisponibiliteService();
        NotificationService notif = new NotificationService();
        RechercheService recherche = new RechercheService();
        ReservationService reservationService =
                new ReservationService(dispo, notif);

        List<Chambre> catalogue = new ArrayList<>();

        for (int i = 1; i <= 500; i++) {
            catalogue.add(new Chambre(
                    String.format("CH%03d", i), 2));
        }

        Demande sejour = new Demande(
                LocalDate.of(2027, 10, 1),
                LocalDate.of(2027, 10, 5), 2);

        for (int i = 0; i < 200; i++) {
            Reservation reservation = reservationService.reserver(
                    catalogue.get(i), sejour, "C" + (i + 1));
            assertNotNull(reservation);
        }

        // Act & Assert
        List<Chambre>[] resultat = new List[1];

        assertTimeout(Duration.ofMillis(100), () -> {
            resultat[0] = recherche.rechercher(
                    catalogue, sejour,
                    reservationService.getReservations(), dispo);
        });

        assertEquals(300, resultat[0].size());
    }
}
