package ma.est.hotelservices.service;

import ma.est.hotelservices.modele.Chambre;
import ma.est.hotelservices.modele.Demande;
import ma.est.hotelservices.modele.Reservation;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReservationServiceIsoleTest {
    @Mock
    DisponibiliteService mockDispo;
    @Mock
    NotificationService mockNotif;
    @Test
    void reservationReussie_declencheUneNotification() {
        // ARRANGE
        ReservationService service = new ReservationService(mockDispo, mockNotif);
        Chambre ch101 = new Chambre("CH101", 2);
        Demande demande = new Demande(LocalDate.of(2027, 6, 8), LocalDate.of(2027, 6, 12),2);
        // STUBBING
        when(mockDispo.disponible(eq(ch101), eq(demande), anyList())).thenReturn(true);
        // ACT
        Reservation resultat = service.reserver(ch101, demande, "C01");
        // ASSERT
        assertNotNull(resultat);
        // VERIFICATION
        verify(mockNotif, times(1)).simuler(eq("C01"), anyString());
    }
}