package ma.est.hotelservices.modele;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DemandeTest {

    // Méthode utilitaire pour créer une demande en juin 2027
    private Demande demande(int jourArrivee, int jourDepart, int nbPersonnes) {
        return new Demande(
                LocalDate.of(2027, 6, jourArrivee),
                LocalDate.of(2027, 6, jourDepart),
                nbPersonnes
        );
    }

    @Test
    @DisplayName("Cas 1 (arrivee == null) : datesValides() retourne false")
    void arriveeNullRetourneFalse() {
        Demande d = new Demande(null, LocalDate.of(2027, 6, 10), 2);
        assertFalse(d.datesValides());
    }

    @Test
    @DisplayName("Cas 2 (depart == null) : datesValides() retourne false")
    void departNullRetourneFalse() {
        Demande d = new Demande(LocalDate.of(2027, 6, 8), null, 2);
        assertFalse(d.datesValides());
    }

    @Test
    @DisplayName("Cas 3 (arrivee == depart, 0 nuit) : datesValides() retourne false")
    void arriveeEgaleDepartRetourneFalse() {
        Demande d = demande(10, 10, 2);
        assertFalse(d.datesValides());
    }

    @Test
    @DisplayName("Cas 4 (arrivee > depart, dates inversées) : datesValides() retourne false")
    void arriveePosterieureADepartRetourneFalse() {
        Demande d = demande(12, 10, 2);
        assertFalse(d.datesValides());
    }

    @Test
    @DisplayName("Cas nominal (arrivee < depart) : datesValides() retourne true")
    void datesValidesRetourneTrue() {
        Demande d = demande(8, 12, 2);
        assertTrue(d.datesValides());
    }
}