package ma.est.hotelservices.service;

import ma.est.hotelservices.modele.Chambre;
import ma.est.hotelservices.modele.Demande;
import ma.est.hotelservices.modele.Reservation;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DisponibiliteServiceTest {

    private DisponibiliteService service;
    private Chambre chambre;

    @BeforeEach
    void setUp() {
        // Initialisation d'un service neuf et d'une chambre de capacité 2 avant chaque test
        service = new DisponibiliteService();
        chambre = new Chambre("CH101", 2);
    }

    // Méthode utilitaire pour alléger la création des demandes en juin 2027
    private Demande demande(int jourArrivee, int jourDepart, int nbPersonnes) {
        return new Demande(
                LocalDate.of(2027, 6, jourArrivee),
                LocalDate.of(2027, 6, jourDepart),
                nbPersonnes
        );
    }

    // =========================================================================
    // TESTS INITIAUX CONSERVÉS (TP1)
    // =========================================================================

    @Test
    @DisplayName("TP1 : Chambre null doit retourner false")
    void chambreNullDoitRetournerFalse() {

        assertFalse(service.disponible(null, demande(8, 12, 2), List.of()));
    }

    @Test
    @DisplayName("TP1 : Demande null doit retourner false")
    void demandeNullDoitRetournerFalse() {
        assertFalse(service.disponible(chambre, null, List.of()));
    }

    @Test
    @DisplayName("TP1 : Chambre disponible si liste des réservations est vide")
    void chambreDisponibleSiAucuneReservation() {
        assertTrue(service.disponible(chambre, demande(8, 12, 2), List.of()));
    }

    @Test
    @DisplayName("TP1 : Conflit de dates avec une réservation existante retourne false")
    void conflitAvecReservationExistanteDoitRetournerFalse() {
        Reservation r01 = new Reservation("R01", "C01", "CH101",
                LocalDate.of(2027, 6, 5), LocalDate.of(2027, 6, 10));

        assertFalse(service.disponible(chambre, demande(8, 12, 2), List.of(r01)));
    }

    // =========================================================================
    // NOUVEAUX TESTS AJOUTÉS (TP2 - Étape 2)
    // =========================================================================

    @ParameterizedTest(name = "Capacité demandée = {0} (chambre cap. 2) -> doit retourner false")
    @ValueSource(ints = {0, -1, 3})
    @DisplayName("Étape 2.1 : Valeurs limites de capacité invalide (<= 0 ou > capacité)")
    void capaciteInvalideDoitEtreRefusee(int nbPersonnes) {
        // ACT & ASSERT : 0, -1 et 3 dépassent les bornes autorisées [1..2]
        assertFalse(service.disponible(chambre, demande(8, 12, nbPersonnes), List.of()));
    }

    @ParameterizedTest(name = "Dates arrivée={0}, départ={1} -> doit retourner false")
    @CsvSource({
            "10, 10", // Séjour de 0 nuit (arrivée == départ)
            "12, 10"  // Dates inversées (arrivée > départ)
    })
    @DisplayName("Étape 2.2a : Dates de demande invalides (arrivée >= départ)")
    void datesDemandeInvalidesDoiventRetournerFalse(int jourArrivee, int jourDepart) {
        assertFalse(service.disponible(chambre, demande(jourArrivee, jourDepart, 2), List.of()));
    }

    @Test
    @DisplayName("Étape 2.2b : Demande avec arrivée null ou départ null retourne false")
    void datesNullDansDemandeDoiventRetournerFalse() {
        Demande arriveeNull = new Demande(null, LocalDate.of(2027, 6, 10), 2);
        Demande departNull = new Demande(LocalDate.of(2027, 6, 8), null, 2);

        assertFalse(service.disponible(chambre, arriveeNull, List.of()));
        assertFalse(service.disponible(chambre, departNull, List.of()));
    }

    @ParameterizedTest(name = "Demande du {0} au {1} face à R01 [5..10] -> attendu : {2}")
    @CsvSource({
            "2,  5,  true",  // Séjour terminé juste avant R01 (borne départ == arrivée R01)
            "10, 12, true",  // Séjour démarrant le jour du départ de R01
            "8,  12, false", // Chevauchement partiel sur la fin de R01
            "4,  11, false"  // Séjour englobant complètement R01
    })
    @DisplayName("Étape 2.2c : Analyse des bornes et chevauchements face à R01 (5 au 10 juin)")
    void bornesSejourFaceAReservationExistante(int jourArrivee, int jourDepart, boolean attendu) {
        // ARRANGE : réservation existante du 5 au 10 juin 2027
        Reservation r01 = new Reservation("R01", "C01", "CH101",
                LocalDate.of(2027, 6, 5), LocalDate.of(2027, 6, 10));

        // ACT & ASSERT
        boolean resultat = service.disponible(chambre, demande(jourArrivee, jourDepart, 2), List.of(r01));
        assertTrue(resultat == attendu);
    }

    @Test
    @DisplayName("Étape 2.3 : Liste de réservations null est tolérée sans NullPointerException")
    void listeReservationsNullDoitRetournerTrueSansException() {
        assertTrue(service.disponible(chambre, demande(8, 12, 2), null));
    }
}