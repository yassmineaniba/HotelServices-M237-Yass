
package ma.est.hotelservices.service;

import ma.est.hotelservices.modele.Chambre;
import ma.est.hotelservices.modele.Demande;
import ma.est.hotelservices.modele.Reservation;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class RechercheIntegrationTest {

    @Test
    void rechercheExclutChambreReservee_etFiltreParCapacite() {

        // Arrange
        DisponibiliteService dispo = new DisponibiliteService();
        NotificationService notif = new NotificationService();
        RechercheService recherche = new RechercheService();
        ReservationService reservationService =
                new ReservationService(dispo, notif);

        List<Chambre> catalogue = List.of(
                new Chambre("CH101", 2),
                new Chambre("CH102", 4),
                new Chambre("CH103", 2)
        );

        Demande demandeReservation = new Demande(
                LocalDate.of(2027, 8, 1),
                LocalDate.of(2027, 8, 5), 2);

        Demande demandeDeuxPersonnes = new Demande(
                LocalDate.of(2027, 8, 2),
                LocalDate.of(2027, 8, 4), 2);

        Demande demandeTroisPersonnes = new Demande(
                LocalDate.of(2027, 8, 2),
                LocalDate.of(2027, 8, 4), 3);

        // Act
        Reservation reservation = reservationService.reserver(
                catalogue.get(0), demandeReservation, "C01");

        List<Chambre> resultatDeux = recherche.rechercher(
                catalogue, demandeDeuxPersonnes,
                reservationService.getReservations(), dispo);

        List<Chambre> resultatTrois = recherche.rechercher(
                catalogue, demandeTroisPersonnes,
                reservationService.getReservations(), dispo);

        // Assert
        assertNotNull(reservation);

        assertEquals(2, resultatDeux.size());
        assertTrue(resultatDeux.contains(catalogue.get(1)));
        assertTrue(resultatDeux.contains(catalogue.get(2)));

        assertEquals(1, resultatTrois.size());
        assertTrue(resultatTrois.contains(catalogue.get(1)));
    }

    @Test
    void annulationReintegreLaChambreDansLaRecherche() {

        // Arrange
        DisponibiliteService dispo = new DisponibiliteService();
        NotificationService notif = new NotificationService();
        RechercheService recherche = new RechercheService();
        ReservationService reservationService =
                new ReservationService(dispo, notif);

        List<Chambre> catalogue = List.of(
                new Chambre("CH101", 2),
                new Chambre("CH102", 4),
                new Chambre("CH103", 2)
        );

        Demande demandeReservation = new Demande(
                LocalDate.of(2027, 8, 1),
                LocalDate.of(2027, 8, 5), 2);

        Demande demandeRecherche = new Demande(
                LocalDate.of(2027, 8, 2),
                LocalDate.of(2027, 8, 4), 2);

        // Act
        Reservation reservation = reservationService.reserver(
                catalogue.get(0), demandeReservation, "C01");

        boolean annulee = reservationService.annuler(
                reservation.getId(), "C01", false);

        List<Chambre> resultat = recherche.rechercher(
                catalogue, demandeRecherche,
                reservationService.getReservations(), dispo);

        // Assert
        assertNotNull(reservation);
        assertTrue(annulee);
        assertEquals(3, resultat.size());
        assertTrue(resultat.containsAll(catalogue));
    }
}
