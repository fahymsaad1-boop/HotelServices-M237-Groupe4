package ma.est.hotelservices.service;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import ma.est.hotelservices.modele.Chambre;
import ma.est.hotelservices.modele.Demande;
import ma.est.hotelservices.modele.Reservation;
import ma.est.hotelservices.modele.StatutReservation;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ReservationServiceTest {
    private NotificationService notificationService;
    private ReservationService service;
    private Chambre chambre;

    @BeforeEach
    void preparer() {
        DisponibiliteService disponibiliteService = new DisponibiliteService();
        notificationService = new NotificationService();
        service = new ReservationService(disponibiliteService, notificationService);
        chambre = new Chambre("CH101", 2);
    }

    @Test
    void reserverAvecIdClientNullDoitLeverExceptionEtNeRienEnregistrer() {
        Demande demande = demande(5, 8, 2);

        assertThrows(IllegalArgumentException.class,
                () -> service.reserver(chambre, demande, null));
        assertTrue(service.getReservations().isEmpty());
        assertTrue(notificationService.getNotifications().isEmpty());
    }

    @Test
    void reservationDisponibleDoitEtreConfirmeeEtNotifieeLocalement() {
        Demande demande = demande(5, 8, 2);

        Reservation reservation = service.reserver(chambre, demande, "C01");

        assertNotNull(reservation);
        assertAll("Etat de la reservation creee",
                () -> assertNotNull(reservation.getId()),
                () -> assertEquals("C01", reservation.getIdClient()),
                () -> assertEquals("CH101", reservation.getNumeroChambre()),
                () -> assertEquals(StatutReservation.CONFIRMEE, reservation.getStatut())
        );
        assertEquals(1, notificationService.getNotifications().size());
    }

    @Test
    void consulterParTiersDoitRetournerNull() {
        Reservation r01 = creerReservationC01();

        Reservation resultat = service.consulter(r01.getId(), "C02", false);

        assertNull(resultat);
    }

    @Test
    void consulterParReceptionDoitRetournerLaReservation() {
        Reservation r01 = creerReservationC01();

        Reservation resultat = service.consulter(r01.getId(), "REC01", true);

        assertNotNull(resultat);
        assertEquals(r01.getId(), resultat.getId());
    }

    @Test
    void consulterIdentifiantInexistantSurListeVidePuisNonVideDoitRetournerNull() {
        assertNull(service.consulter("R99", "REC01", true));

        creerReservationC01();

        assertNull(service.consulter("R99", "REC01", true));
    }

    @Test
    void annulerParProprietaireDoitReussirEtGenererDeuxiemeNotification() {
        Reservation r01 = creerReservationC01();

        boolean resultat = service.annuler(r01.getId(), "C01", false);

        assertAll("Annulation par proprietaire",
                () -> assertTrue(resultat),
                () -> assertEquals(StatutReservation.ANNULEE, r01.getStatut()),
                () -> assertEquals(2, notificationService.getNotifications().size())
        );
    }

    @Test
    void annulerParReceptionDoitReussir() {
        Reservation r01 = creerReservationC01();

        boolean resultat = service.annuler(r01.getId(), "REC01", true);

        assertTrue(resultat);
        assertEquals(StatutReservation.ANNULEE, r01.getStatut());
    }

    @Test
    void doubleAnnulationNeDoitPasGenererDeNotificationSupplementaire() {
        Reservation r01 = creerReservationC01();
        service.annuler(r01.getId(), "C01", false);
        int notificationsAvant = notificationService.getNotifications().size();

        boolean deuxiemeAnnulation = service.annuler(r01.getId(), "C01", false);

        assertFalse(deuxiemeAnnulation);
        assertEquals(notificationsAvant, notificationService.getNotifications().size());
    }

    @Test
    void annulerReservationInexistanteDoitRetournerFalse() {
        creerReservationC01();

        boolean resultat = service.annuler("R99", "REC01", true);

        assertFalse(resultat);
    }

    private Reservation creerReservationC01() {
        return service.reserver(chambre, demande(5, 8, 2), "C01");
    }

    private Demande demande(int jourArrivee, int jourDepart, int personnes) {
        return new Demande(LocalDate.of(2027, 6, jourArrivee),
                LocalDate.of(2027, 6, jourDepart), personnes);
    }
}
