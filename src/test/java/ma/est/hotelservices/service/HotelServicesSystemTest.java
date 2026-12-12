package ma.est.hotelservices.service;

import ma.est.hotelservices.modele.Chambre;
import ma.est.hotelservices.modele.Demande;
import ma.est.hotelservices.modele.Reservation;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class HotelServicesSystemTest {
    @Test
    @DisplayName("Parcours : recherche, réservation, contrôle des droits et annulation")
    void parcoursCompletClientEtReception() {

        // ARRANGE : préparer le système
        DisponibiliteService dispo = new DisponibiliteService();
        NotificationService notif = new NotificationService();
        RechercheService recherche = new RechercheService();
        ReservationService reservation = new ReservationService(dispo, notif);
        List<Chambre> catalogue = List.of(new Chambre("CH101", 2),new Chambre("CH102", 4));
        Demande sejour = new Demande(LocalDate.of(2027, 6, 5),LocalDate.of(2027, 6, 10),2);

        // 1. Avant réservation : deux chambres disponibles ?
        assertEquals( 2, recherche.rechercher( catalogue, sejour, reservation.getReservations(), dispo).size());

        // 2. C01 réserve CH101
        Reservation r1 = reservation.reserver(catalogue.get(0), sejour, "C01");
        // réservation réussite ?
        assertNotNull(r1);
        // Notification envoyée à C01 ?
        assertEquals(1, notif.getNotifications().size());
        assertEquals("C01",notif.getNotifications().get(0).getDestinataire());

        // 3. Après réservation : seule CH102 est disponible
        List<Chambre> apresResa = recherche.rechercher(catalogue,sejour,reservation.getReservations(),dispo);
        // seule CH102 est disponible ?
        assertEquals(1, apresResa.size());
        assertEquals("CH102", apresResa.get(0).getNumero());

        // 4. C02 ne peut pas consuler ou annuler la réservation de C01 ?
        assertNull(reservation.consulter(r1.getId(), "C02", false));
        assertFalse(reservation.annuler(r1.getId(), "C02", false));

        // 5. La réception peut consulter la réservation ?
        assertNotNull(reservation.consulter(r1.getId(), "REC01", true));

        // 6. La réception peut annuler la réservation ?
        assertTrue(reservation.annuler(r1.getId(), "REC01", true));
        // Notification envoyée à REC01 ?
        assertEquals(2, notif.getNotifications().size());
        assertEquals("REC01",notif.getNotifications().get(1).getDestinataire());

        // 7. Après annulation : les deux chambres sont disponibles ?
        assertEquals(2, recherche.rechercher(catalogue,sejour,reservation.getReservations(),dispo).size());
    }
}

