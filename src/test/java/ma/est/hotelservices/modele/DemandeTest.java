package ma.est.hotelservices.modele;

import static org.junit.jupiter.api.Assertions.assertFalse;

import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class DemandeTest {
  
    @Test
    void arriveeNullDoitRetournerFalse() {
        Demande demande = new Demande(
                null, LocalDate.of(2027, 6, 10), 2);
        assertFalse(demande.datesValides());
    }

    @Test
    void departNullDoitRetournerFalse() {
        Demande demande = new Demande(
                LocalDate.of(2027, 6, 5), null, 2);
        assertFalse(demande.datesValides());
    }

    @Test
    void memesDatesDoiventRetournerFalse() {
        LocalDate date = LocalDate.of(2027, 6, 10);
        Demande demande = new Demande(date, date, 2);
        assertFalse(demande.datesValides());
    }

    @Test
    void arriveeApresDepartDoitRetournerFalse() {
        Demande demande = new Demande(
                LocalDate.of(2027, 6, 12),
                LocalDate.of(2027, 6, 5), 2);
        assertFalse(demande.datesValides());
    }
}