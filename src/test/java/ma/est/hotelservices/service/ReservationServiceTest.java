package ma.est.hotelservices.service;

import ma.est.hotelservices.modele.Chambre;
import ma.est.hotelservices.modele.Demande;
import ma.est.hotelservices.modele.Reservation;
import ma.est.hotelservices.modele.StatutReservation;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ReservationServiceTest {

    private DisponibiliteService dispoService;
    private NotificationService notifService;
    private ReservationService service;
    private Chambre ch101;
    private Demande demandeValide;

    @BeforeEach
    void setUp() {
        dispoService = new DisponibiliteService();
        notifService = new NotificationService();
        service = new ReservationService(dispoService, notifService);
        ch101 = new Chambre("CH101", 2);
        demandeValide = new Demande(LocalDate.of(2027, 6, 8), LocalDate.of(2027, 6, 12), 2);
    }

    // =========================================================================
    // TESTS INITIAUX CONSERVÉS (TP1) & ENRICHIS (TP2 - Étape 3.1)
    // =========================================================================

    @Test
    @DisplayName("TP1 + Étape 3.1 : Réservation disponible confirmée et notifiée avec assertAll")
    void reservationDisponibleDoitEtreConfirmeeEtNotifieeLocalement() {
        // ACT
        Reservation r = service.reserver(ch101, demandeValide, "C01");

        // ASSERT : regroupement des vérifications d'état dans un bloc assertAll
        assertNotNull(r);
        assertAll("Vérification complète de la réservation créée",
                () -> assertEquals("R01", r.getId()),
                () -> assertEquals("C01", r.getIdClient()),
                () -> assertEquals("CH101", r.getNumeroChambre()),
                () -> assertEquals(StatutReservation.CONFIRMEE, r.getStatut()),
                () -> assertEquals(1, notifService.getNotifications().size())
        );
    }

    @Test
    @DisplayName("TP1 : Réservation refusée en cas de conflit de dates")
    void reservationEnConflitDoitRetournerNull() {
        service.reserver(ch101, demandeValide, "C01");
        Reservation seconde = service.reserver(ch101, demandeValide, "C02");

        assertNull(seconde);
        assertEquals(1, service.getReservations().size());
    }

    @Test
    @DisplayName("TP1 : Client id vide ou blanc lève IllegalArgumentException")
    void clientIdVideDoitLeverException() {
        assertThrows(IllegalArgumentException.class,
                () -> service.reserver(ch101, demandeValide, "   "));
    }

    // =========================================================================
    // NOUVEAUX TESTS AJOUTÉS (TP2 - Étapes 3.1, 3.2 et 3.3)
    // =========================================================================

    @Test
    @DisplayName("Étape 3.1 : idClient null lève IllegalArgumentException sans enregistrer de réservation")
    void clientIdNullDoitLeverIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class,
                () -> service.reserver(ch101, demandeValide, null));
        assertTrue(service.getReservations().isEmpty());
    }

    @Test
    @DisplayName("Étape 3.2a : Un autre client (C02, reception=false) ne peut pas consulter R01")
    void autreClientNePeutPasConsulterReservationDUnTiers() {
        Reservation r01 = service.reserver(ch101, demandeValide, "C01");

        Reservation resultat = service.consulter(r01.getId(), "C02", false);
        assertNull(resultat);
    }

    @Test
    @DisplayName("Étape 3.2b : La réception (reception=true) peut consulter la réservation de C01")
    void receptionPeutConsulterReservationDeNImporteQuelClient() {
        Reservation r01 = service.reserver(ch101, demandeValide, "C01");

        Reservation resultat = service.consulter(r01.getId(), "REC01", true);
        assertNotNull(resultat);
        assertEquals("R01", resultat.getId());
    }

    @Test
    @DisplayName("Étape 3.2c : Consultation d'un identifiant inexistant (R99) sur liste vide et non vide")
    void consultationIdentifiantInexistantRetourneNull() {
        // Sur liste vide
        assertNull(service.consulter("R99", "C01", false));

        // Sur liste non vide
        service.reserver(ch101, demandeValide, "C01");
        assertNull(service.consulter("R99", "REC01", true));
    }

    @Test
    @DisplayName("Étape 3.3a : Le propriétaire (C01) peut annuler sa réservation")
    void proprietairePeutAnnulerSaReservation() {
        Reservation r01 = service.reserver(ch101, demandeValide, "C01");

        boolean annulee = service.annuler(r01.getId(), "C01", false);

        assertAll("Vérification de l'annulation par le client propriétaire",
                () -> assertTrue(annulee),
                () -> assertEquals(StatutReservation.ANNULEE, r01.getStatut()),
                () -> assertEquals(2, notifService.getNotifications().size())
        );
    }

    @Test
    @DisplayName("Étape 3.3b : La réception (REC01, reception=true) peut annuler la réservation de C01")
    void receptionPeutAnnulerReservationClient() {
        Reservation r01 = service.reserver(ch101, demandeValide, "C01");

        boolean annulee = service.annuler(r01.getId(), "REC01", true);

        assertTrue(annulee);
        assertEquals(StatutReservation.ANNULEE, r01.getStatut());
    }

    @Test
    @DisplayName("Étape 3.3c : Annuler une réservation déjà annulée retourne false sans nouvelle notification")
    void doubleAnnulationRetourneFalseSansNotificationSupplementaire() {
        Reservation r01 = service.reserver(ch101, demandeValide, "C01");
        service.annuler(r01.getId(), "C01", false); // 1re annulation (2 notifications)

        boolean secondeAnnulation = service.annuler(r01.getId(), "C01", false);

        assertFalse(secondeAnnulation);
        assertEquals(2, notifService.getNotifications().size());
    }

    @Test
    @DisplayName("Étape 3.3d : Annulation d'une réservation inexistante (R99) retourne false")
    void annulationReservationInexistanteRetourneFalse() {
        assertFalse(service.annuler("R99", "REC01", true));
    }
}