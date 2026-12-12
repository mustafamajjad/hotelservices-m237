package ma.est.hotelservices.service;

import ma.est.hotelservices.modele.Chambre;
import ma.est.hotelservices.modele.Demande;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RechercheServiceIsoleTest {
    @Mock
    DisponibiliteService mockDispo;
    @Mock
    NotificationService mockNotif;
    @Test
    void seuleLaChambreSansConflitEstRetournee() {
        // ARRANGE
        RechercheService service = new RechercheService();
        Chambre ch101 = new Chambre("CH101", 2);
        Chambre ch102 = new Chambre("CH102", 4);
        Demande demande = new Demande(LocalDate.of(2027, 6, 8),LocalDate.of(2027, 6, 12),2);
        // STUBBING
        when(mockDispo.disponible(eq(ch101), eq(demande), anyList())).thenReturn(false);
        when(mockDispo.disponible(eq(ch102), eq(demande), anyList())).thenReturn(true);
        // ACT
        List<Chambre> resultat = service.rechercher(List.of(ch101, ch102),demande,List.of(),mockDispo);
        // ASSERT
        assertEquals(1, resultat.size());
        assertEquals("CH102", resultat.get(0).getNumero());
        // VERIFICATION
        verify(mockDispo, times(2)).disponible(any(), eq(demande), anyList());
    }
}