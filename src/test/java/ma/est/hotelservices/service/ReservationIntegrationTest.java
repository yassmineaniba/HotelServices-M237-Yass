
package ma.est.hotelservices.service;

import ma.est.hotelservices.modele.Chambre;
import ma.est.hotelservices.modele.Demande;
import ma.est.hotelservices.modele.Reservation;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class ReservationIntegrationTest {

    @Test
    void conflitEntreDeuxClients_bloqueLaSecondeReservation() {

        // Arrange
        DisponibiliteService dispo = new DisponibiliteService();
        NotificationService notif = new NotificationService();
        ReservationService reservationService =
                new ReservationService(dispo, notif);

        Chambre ch101 = new Chambre("CH101", 2);

        Demande demandeC01 = new Demande(
                LocalDate.of(2027, 7, 10),
                LocalDate.of(2027, 7, 15), 2);

        Demande demandeC02 = new Demande(
                LocalDate.of(2027, 7, 12),
                LocalDate.of(2027, 7, 14), 2);

        // Act
        Reservation r1 = reservationService.reserver(
                ch101, demandeC01, "C01");

        Reservation r2 = reservationService.reserver(
                ch101, demandeC02, "C02");

        // Assert
        assertNotNull(r1);
        assertNull(r2);
        assertEquals(1, reservationService.getReservations().size());
        assertEquals(1, notif.getNotifications().size());
    }

    @Test
    void annulationLibereLaChambre_pourUnAutreClient() {

        // Arrange
        DisponibiliteService dispo = new DisponibiliteService();
        NotificationService notif = new NotificationService();
        ReservationService reservationService =
                new ReservationService(dispo, notif);

        Chambre ch101 = new Chambre("CH101", 2);

        Demande demandeC01 = new Demande(
                LocalDate.of(2027, 7, 10),
                LocalDate.of(2027, 7, 15), 2);

        Demande demandeC02 = new Demande(
                LocalDate.of(2027, 7, 12),
                LocalDate.of(2027, 7, 14), 2);

        // Act
        Reservation r1 = reservationService.reserver(
                ch101, demandeC01, "C01");

        Reservation refus = reservationService.reserver(
                ch101, demandeC02, "C02");

        boolean annulee = reservationService.annuler(
                r1.getId(), "C01", false);

        Reservation r2 = reservationService.reserver(
                ch101, demandeC02, "C02");

        // Assert
        assertNotNull(r1);
        assertNull(refus);
        assertTrue(annulee);
        assertNotNull(r2);
        assertTrue(reservationService.getReservations().contains(r2));
        assertEquals(3, notif.getNotifications().size());
    }

    @Test
    void consultationClient_filtreSelonLeProprietaire() {

        // Arrange
        DisponibiliteService dispo = new DisponibiliteService();
        NotificationService notif = new NotificationService();
        ReservationService reservationService =
                new ReservationService(dispo, notif);

        Chambre ch101 = new Chambre("CH101", 2);
        Chambre ch102 = new Chambre("CH102", 4);

        Demande d1 = new Demande(
                LocalDate.of(2027, 8, 1),
                LocalDate.of(2027, 8, 3), 2);

        Demande d2 = new Demande(
                LocalDate.of(2027, 8, 5),
                LocalDate.of(2027, 8, 7), 2);

        Demande d3 = new Demande(
                LocalDate.of(2027, 8, 1),
                LocalDate.of(2027, 8, 3), 2);

        // Act
        Reservation r1 = reservationService.reserver(ch101, d1, "C01");
        Reservation r2 = reservationService.reserver(ch101, d2, "C01");
        Reservation r3 = reservationService.reserver(ch102, d3, "C02");

        // Assert
        assertNotNull(r1);
        assertNotNull(r2);
        assertNotNull(r3);

        assertNotNull(reservationService.consulter(
                r1.getId(), "C01", false));

        assertNotNull(reservationService.consulter(
                r2.getId(), "C01", false));

        assertNull(reservationService.consulter(
                r3.getId(), "C01", false));

        assertNotNull(reservationService.consulter(
                r3.getId(), "C02", false));

        assertNotNull(reservationService.consulter(
                r3.getId(), "RECEPTION", true));

        assertEquals(3, reservationService.getReservations().size());
    }
}
