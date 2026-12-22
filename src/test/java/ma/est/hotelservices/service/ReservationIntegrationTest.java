package ma.est.hotelservices.service;

import ma.est.hotelservices.modele.Chambre;
import ma.est.hotelservices.modele.Demande;
import ma.est.hotelservices.modele.Reservation;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ReservationIntegrationTest {

    @Test
    void conflitEntreDeuxClients_bloqueLaSecondeReservation() {
        DisponibiliteService dispo = new DisponibiliteService();
        NotificationService notif = new NotificationService();
        ReservationService reservationService = new ReservationService(dispo, notif);

        Chambre ch101 = new Chambre("CH101", 2);
        Demande demandeC01 = new Demande(LocalDate.of(2027, 7, 10), LocalDate.of(2027, 7, 15), 2);
        Demande demandeC02 = new Demande(LocalDate.of(2027, 7, 12), LocalDate.of(2027, 7, 14), 2);

        Reservation r1 = reservationService.reserver(ch101, demandeC01, "C01");
        Reservation r2 = reservationService.reserver(ch101, demandeC02, "C02");

        assertNotNull(r1);
        assertNull(r2);
        assertEquals(1, reservationService.getReservations().size());
        assertEquals(1, notif.getNotifications().size());
    }

    @Test
    void annulationLibereLaChambre_pourUnAutreClient() {
        DisponibiliteService dispo = new DisponibiliteService();
        NotificationService notif = new NotificationService();
        ReservationService reservationService = new ReservationService(dispo, notif);

        Chambre ch101 = new Chambre("CH101", 2);
        Demande demandeC01 = new Demande(LocalDate.of(2027, 7, 10), LocalDate.of(2027, 7, 15), 2);
        Demande demandeC02 = new Demande(LocalDate.of(2027, 7, 12), LocalDate.of(2027, 7, 14), 2);

        Reservation r1 = reservationService.reserver(ch101, demandeC01, "C01");
        assertNotNull(r1);
        assertNull(reservationService.reserver(ch101, demandeC02, "C02"));

        assertTrue(reservationService.annuler(r1.getId(), "C01", false));

        Reservation r2 = reservationService.reserver(ch101, demandeC02, "C02");
        assertNotNull(r2);
        assertTrue(reservationService.getReservations().contains(r2));
        assertEquals(3, notif.getNotifications().size());
    }

    @Test
    void consultationClient_filtreUniquementSesReservations() {
        DisponibiliteService dispo = new DisponibiliteService();
        NotificationService notif = new NotificationService();
        ReservationService reservationService = new ReservationService(dispo, notif);

        Chambre ch101 = new Chambre("CH101", 2);
        Chambre ch102 = new Chambre("CH102", 4);

        Demande d1 = new Demande(LocalDate.of(2027, 7, 1), LocalDate.of(2027, 7, 4), 2);
        Demande d2 = new Demande(LocalDate.of(2027, 7, 10), LocalDate.of(2027, 7, 14), 2);
        Demande d3 = new Demande(LocalDate.of(2027, 7, 2), LocalDate.of(2027, 7, 6), 3);

        Reservation r1 = reservationService.reserver(ch101, d1, "C01");
        Reservation r2 = reservationService.reserver(ch101, d2, "C01");
        Reservation r3 = reservationService.reserver(ch102, d3, "C02");

        assertNotNull(r1);
        assertNotNull(r2);
        assertNotNull(r3);

        List<Reservation> resC01 = reservationService.getReservations().stream()
                .filter(r -> "C01".equals(r.getIdClient()))
                .toList();
        List<Reservation> resC02 = reservationService.getReservations().stream()
                .filter(r -> "C02".equals(r.getIdClient()))
                .toList();

        assertEquals(2, resC01.size());
        assertTrue(resC01.stream().allMatch(r -> "C01".equals(r.getIdClient())));
        assertEquals(1, resC02.size());
        assertEquals("C02", resC02.get(0).getIdClient());
        assertEquals(3, reservationService.getReservations().size());
    }
}
