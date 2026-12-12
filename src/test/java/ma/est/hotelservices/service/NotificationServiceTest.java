package ma.est.hotelservices.service;

import ma.est.hotelservices.modele.Notification;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class NotificationServiceTest {

    private NotificationService service;

    @BeforeEach
    void setUp() {
        service = new NotificationService();
    }

    @Test
    @DisplayName("Étape 4.2a : simuler() enregistre la notification avec destinataire et message")
    void simulerEnregistreNotificationAvecDestinataireEtMessage() {
        // ACT
        service.simuler("C01", "Confirmation R01");

        // ASSERT
        List<Notification> notifications = service.getNotifications();
        assertEquals(1, notifications.size());
        Notification notif = notifications.get(0);
        assertEquals("C01", notif.getDestinataire());
        assertEquals("Confirmation R01", notif.getMessage());
    }

    @Test
    @DisplayName("Étape 4.2b : La liste retournée par getNotifications() est non modifiable")
    void listeNotificationsEstNonModifiable() {
        service.simuler("C01", "Confirmation R01");

        assertThrows(UnsupportedOperationException.class,
                () -> service.getNotifications().clear());
    }
}