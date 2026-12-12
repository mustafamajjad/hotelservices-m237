package ma.est.hotelservices.service;

import ma.est.hotelservices.modele.Chambre;
import ma.est.hotelservices.modele.Demande;
import ma.est.hotelservices.modele.Reservation;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class ReservationIntegrationTest {
    @Test
    @DisplayName("Une réservation confirmée bloque une seconde réservation")
    void integrationReservationEtDisponibilite() {
        // ARRANGE : créer les vrais services
        DisponibiliteService dispoService = new DisponibiliteService();
        NotificationService notifService = new NotificationService();
        ReservationService resService = new ReservationService(dispoService, notifService);
        Chambre ch101 = new Chambre("CH101", 2);
        Demande demande1 = new Demande(LocalDate.of(2027, 6, 5),LocalDate.of(2027, 6, 10),2);
        Demande demande2 = new Demande(LocalDate.of(2027, 6, 8),LocalDate.of(2027, 6, 12),2);
        // ACT
        // première réservation
        Reservation r1 = resService.reserver(ch101,demande1,"C01");
        // Deuxième réservation avec conflit
        Reservation r2 = resService.reserver(ch101,demande2,"C02");
        // ASSERT : vérifier la cohérence globale
        assertAll(
                () -> assertNotNull(r1),
                () -> assertNull(r2),
                () -> assertEquals(1, resService.getReservations().size()),
                () -> assertEquals(1, notifService.getNotifications().size()),
                () -> assertEquals("C01",notifService.getNotifications().get(0).getDestinataire())
        );
    }
}
