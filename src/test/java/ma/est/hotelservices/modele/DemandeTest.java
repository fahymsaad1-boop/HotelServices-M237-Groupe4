package ma.est.hotelservices.modele;

import static org.junit.jupiter.api.Assertions.assertFalse;

import java.time.LocalDate;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class DemandeTest {

    @Test
    @DisplayName("Cas 1 : arrivee == null retourne false")
    void arriveeNulleDoitRetournerFalse() {
        Demande demande = new Demande(null, LocalDate.of(2027, 6, 10), 2);
        assertFalse(demande.datesValides());
    }

    @Test
    @DisplayName("Cas 2 : depart == null retourne false")
    void departNulDoitRetournerFalse() {
        Demande demande = new Demande(LocalDate.of(2027, 6, 8), null, 2);
        assertFalse(demande.datesValides());
    }

    @Test
    @DisplayName("Cas 3 : arrivee == depart (0 nuit) retourne false")
    void arriveeEgaleDepartDoitRetournerFalse() {
        Demande demande = new Demande(LocalDate.of(2027, 6, 10), LocalDate.of(2027, 6, 10), 2);
        assertFalse(demande.datesValides());
    }

    @Test
    @DisplayName("Cas 4 : arrivee > depart (dates inversees) retourne false")
    void arriveeApresDepartDoitRetournerFalse() {
        Demande demande = new Demande(LocalDate.of(2027, 6, 12), LocalDate.of(2027, 6, 10), 2);
        assertFalse(demande.datesValides());
    }

    @Test
    @DisplayName("Cas 5 : nbPersonnes <= 0 (0 ou negatif) retourne false")
    void nbPersonnesInferieurOuEgalAZeroDoitRetournerFalse() {
        Demande demandeZero = new Demande(LocalDate.of(2027, 6, 8), LocalDate.of(2027, 6, 10), 0);
        Demande demandeNegative = new Demande(LocalDate.of(2027, 6, 8), LocalDate.of(2027, 6, 10), -1);
        assertFalse(demandeZero.datesValides());
        assertFalse(demandeNegative.datesValides());
    }
}