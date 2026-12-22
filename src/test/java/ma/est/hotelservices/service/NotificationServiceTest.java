package ma.est.hotelservices.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class NotificationServiceTest {
    private NotificationService service;

    @BeforeEach
    void preparer() {
        service = new NotificationService();
    }

    @Test
    @DisplayName("simuler() ajoute une notification avec le bon destinataire et le bon message")
    void simulerDoitAjouterUneNotificationValide() {
        service.simuler("C01", "Confirmation R01");

        assertEquals(1, service.getNotifications().size());
        assertEquals("C01", service.getNotifications().get(0).getDestinataire());
        assertEquals("Confirmation R01", service.getNotifications().get(0).getMessage());
    }

    @Test
    @DisplayName("simuler() conserve l'ordre d'insertion et le cumul de plusieurs notifications")
    void simulerDoitConserverOrdreEtCumul() {
        service.simuler("C01", "Confirmation R01");
        service.simuler("C02", "Confirmation R02");
        service.simuler("RECEPTION", "Annulation R01");

        var notifications = service.getNotifications();
        assertEquals(3, notifications.size());
        assertEquals("C01", notifications.get(0).getDestinataire());
        assertEquals("Confirmation R01", notifications.get(0).getMessage());
        assertEquals("C02", notifications.get(1).getDestinataire());
        assertEquals("Confirmation R02", notifications.get(1).getMessage());
        assertEquals("RECEPTION", notifications.get(2).getDestinataire());
        assertEquals("Annulation R01", notifications.get(2).getMessage());
    }

    @Test
    @DisplayName("La liste retournée par getNotifications() est non modifiable")
    void getNotificationsDoitRetournerUneListeNonModifiable() {
        var notifications = service.getNotifications();

        assertThrows(UnsupportedOperationException.class, notifications::clear);
    }
}