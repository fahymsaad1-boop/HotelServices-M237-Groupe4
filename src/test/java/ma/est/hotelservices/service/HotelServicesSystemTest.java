package ma.est.hotelservices.service;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTimeout;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Duration;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import ma.est.hotelservices.modele.Chambre;
import ma.est.hotelservices.modele.Demande;
import ma.est.hotelservices.modele.Reservation;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class HotelServicesSystemTest {

    @Test
    @DisplayName("Parcours complet client et réception : recherche, réservation, conflit et annulation")
    void parcoursCompletClientEtReception() {
        DisponibiliteService dispo = new DisponibiliteService();
        NotificationService notif = new NotificationService();
        RechercheService recherche = new RechercheService();
        ReservationService reservationService = new ReservationService(dispo, notif);

        List<Chambre> catalogue = List.of(
                new Chambre("CH101", 2),
                new Chambre("CH102", 4)
        );
        Demande sejour = new Demande(
                LocalDate.of(2027, 8, 10),
                LocalDate.of(2027, 8, 15),
                2
        );

        List<Chambre> dispoAvant = recherche.rechercher(
                catalogue,
                sejour,
                reservationService.getReservations(),
                dispo
        );
        Reservation r1 = reservationService.reserver(dispoAvant.get(0), sejour, "C01");
        Reservation r2 = reservationService.reserver(catalogue.get(0), sejour, "C02");
        boolean annulee = reservationService.annuler(r1.getId(), "RECEPTION", true);
        List<Chambre> dispoApres = recherche.rechercher(
                catalogue,
                sejour,
                reservationService.getReservations(),
                dispo
        );

        assertAll(
                () -> assertEquals(2, dispoAvant.size()),
                () -> assertNotNull(r1),
                () -> assertNull(r2),
                () -> assertTrue(annulee),
                () -> assertEquals(2, dispoApres.size()),
                () -> assertEquals(2, notif.getNotifications().size())
        );
    }

    @Test
    @DisplayName("Parcours client avec dates invalides puis réservation d'une chambre alternative")
    void parcoursClientAvecErreursMetierPuisReservationAlternative() {
        DisponibiliteService dispo = new DisponibiliteService();
        NotificationService notif = new NotificationService();
        RechercheService recherche = new RechercheService();
        ReservationService reservationService = new ReservationService(dispo, notif);

        Chambre ch101 = new Chambre("CH101", 2);
        Chambre ch102 = new Chambre("CH102", 4);
        List<Chambre> catalogue = List.of(ch101, ch102);

        Demande demandeDatesInvalides = new Demande(
                LocalDate.of(2027, 9, 15),
                LocalDate.of(2027, 9, 10),
                2
        );
        Demande demandeCorrigee4Pers = new Demande(
                LocalDate.of(2027, 9, 10),
                LocalDate.of(2027, 9, 14),
                4
        );

        List<Chambre> resultatDatesInvalides = recherche.rechercher(
                catalogue,
                demandeDatesInvalides,
                reservationService.getReservations(),
                dispo
        );
        List<Chambre> resultatCorrigee4Pers = recherche.rechercher(
                catalogue,
                demandeCorrigee4Pers,
                reservationService.getReservations(),
                dispo
        );
        Reservation reservationCh101Echec = reservationService.reserver(
                ch101,
                demandeCorrigee4Pers,
                "C03"
        );
        Reservation reservationCh102Succes = reservationService.reserver(
                ch102,
                demandeCorrigee4Pers,
                "C03"
        );

        assertAll(
                () -> assertTrue(resultatDatesInvalides.isEmpty()),
                () -> assertEquals(1, resultatCorrigee4Pers.size()),
                () -> assertEquals("CH102", resultatCorrigee4Pers.get(0).getNumero()),
                () -> assertNull(reservationCh101Echec),
                () -> assertNotNull(reservationCh102Succes),
                () -> assertEquals(1, notif.getNotifications().size())
        );
    }

    @Test
    @DisplayName("Performance : la recherche sur un catalogue de 500 chambres s'exécute en moins de 100 ms")
    void performanceRechercheCatalogueVolumineuxMoinsDe100ms() {
        DisponibiliteService dispo = new DisponibiliteService();
        NotificationService notif = new NotificationService();
        RechercheService recherche = new RechercheService();
        ReservationService reservationService = new ReservationService(dispo, notif);

        List<Chambre> catalogue = new ArrayList<>();
        for (int i = 1; i <= 500; i++) {
            catalogue.add(new Chambre(String.format("CH%03d", i), 2));
        }

        Demande periodeReservation = new Demande(
                LocalDate.of(2027, 10, 1),
                LocalDate.of(2027, 10, 5),
                2
        );
        for (int i = 0; i < 200; i++) {
            assertNotNull(reservationService.reserver(catalogue.get(i), periodeReservation, "C" + i));
        }

        Demande demandeRecherche = new Demande(
                LocalDate.of(2027, 10, 1),
                LocalDate.of(2027, 10, 5),
                2
        );

        List<Chambre> chambresDisponibles = assertTimeout(
                Duration.ofMillis(100),
                () -> recherche.rechercher(
                        catalogue,
                        demandeRecherche,
                        reservationService.getReservations(),
                        dispo
                )
        );

        assertEquals(300, chambresDisponibles.size());
    }
}