package ma.est.hotelservices.service;

import ma.est.hotelservices.modele.Chambre;
import ma.est.hotelservices.modele.Demande;
import ma.est.hotelservices.modele.Reservation;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RechercheServiceTest {

    private RechercheService service;
    private DisponibiliteService dispoService;
    private Chambre ch101;
    private Chambre ch102;
    private Demande demandeValide;

    @BeforeEach
    void setUp() {
        service = new RechercheService();
        dispoService = new DisponibiliteService();
        ch101 = new Chambre("CH101", 2);
        ch102 = new Chambre("CH102", 4);
        demandeValide = new Demande(LocalDate.of(2027, 6, 8)
                , LocalDate.of(2027, 6, 12), 2);
    }

    // =========================================================================
    // TESTS INITIAUX CONSERVÉS (TP1)
    // =========================================================================

    @Test
    @DisplayName("TP1 : Retourne uniquement les chambres disponibles sans conflit")
    void seuleLaChambreSansConflitEstRetournee() {
        Reservation r01 = new Reservation("R01", "C01", "CH101",
                LocalDate.of(2027, 6, 5), LocalDate.of(2027, 6, 10));

        List<Chambre> resultat = service.rechercher(
                List.of(ch101, ch102), demandeValide, List.of(r01), dispoService);

        assertEquals(3, resultat.size());
        assertEquals("CH102", resultat.get(0).getNumero());
    }

    @Test
    @DisplayName("TP1 : Catalogue null ou demande null retourne une liste vide")
    void catalogueOuDemandeNullRetourneListeVide() {
        assertTrue(service.rechercher(null, demandeValide, List.of(), dispoService).isEmpty());
        assertTrue(service.rechercher(List.of(ch101), null, List.of(), dispoService).isEmpty());
    }

    // =========================================================================
    // NOUVEAUX TESTS AJOUTÉS (TP2 - Étape 4.1)
    // =========================================================================

    @Test
    @DisplayName("Étape 4.1a : DisponibiliteService null retourne une liste vide")
    void disponibiliteServiceNullRetourneListeVide() {
        List<Chambre> resultat = service.rechercher(
                List.of(ch101, ch102), demandeValide, List.of(), null);

        assertTrue(resultat.isEmpty());
    }

    @Test
    @DisplayName("Étape 4.1b : convertirCapacite avec une chaîne valide ('4') retourne 4")
    void convertirCapaciteValideRetourneEntier() {
        assertEquals(4, service.convertirCapacite("4"));
    }

    @Test
    @DisplayName("Étape 4.1c : convertirCapacite avec une chaîne invalide ('invalide') retourne 0 sans exception")
    void convertirCapaciteInvalideRetourneZeroSansException() {
        assertEquals(0, service.convertirCapacite("invalide"));
    }
}