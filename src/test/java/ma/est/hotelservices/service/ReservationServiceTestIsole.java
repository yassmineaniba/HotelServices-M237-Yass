
package ma.est.hotelservices.service;

import ma.est.hotelservices.modele.Chambre;
import ma.est.hotelservices.modele.Demande;
import ma.est.hotelservices.modele.Reservation;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReservationServiceTestIsole {

    @Mock
    private DisponibiliteService mockDispo;

    @Mock
    private NotificationService mockNotif;

    private ReservationService reservationService;

    @BeforeEach
    void prepare() {
        reservationService = new ReservationService(mockDispo, mockNotif);
    }

    @Test
    void reservationReussie_declencheUneNotification() {
        Chambre ch101 = new Chambre("CH101", 2);

        Demande demande = new Demande(
                LocalDate.of(2027, 6, 8),
                LocalDate.of(2027, 6, 12), 2);

        when(mockDispo.disponible(eq(ch101), eq(demande), anyList()))
                .thenReturn(true);

        Reservation reservation =
                reservationService.reserver(ch101, demande, "C01");

        assertNotNull(reservation);

        verify(mockNotif, times(1))
                .simuler(eq("C01"), anyString());
    }

    @Test
    void reservationRefusee_neDeclencheAucuneNotification() {
        Chambre ch101 = new Chambre("CH101", 2);

        Demande demande = new Demande(
                LocalDate.of(2027, 6, 8),
                LocalDate.of(2027, 6, 12), 2);

        when(mockDispo.disponible(eq(ch101), eq(demande), anyList()))
                .thenReturn(false);

        Reservation reservation =
                reservationService.reserver(ch101, demande, "C01");

        assertNull(reservation);
        assertTrue(reservationService.getReservations().isEmpty());

        verify(mockNotif, never())
                .simuler(anyString(), anyString());
    }

    @Test
    void annulationReussie_declencheNotificationAnnulation() {
        Chambre ch101 = new Chambre("CH101", 2);

        Demande demande = new Demande(
                LocalDate.of(2027, 6, 8),
                LocalDate.of(2027, 6, 12), 2);

        when(mockDispo.disponible(eq(ch101), eq(demande), anyList()))
                .thenReturn(true);

        Reservation reservation =
                reservationService.reserver(ch101, demande, "C01");

        assertNotNull(reservation);

        String idReservation = reservation.getId();

        boolean resultat = reservationService.annuler(
                idReservation, "C01", false);

        assertTrue(resultat);

        verify(mockNotif, times(2))
                .simuler(eq("C01"), anyString());

        verify(mockNotif)
                .simuler(eq("C01"), contains("annulée"));
    }
}
