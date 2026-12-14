package ma.est.hotelservices.service;

import ma.est.hotelservices.modele.Chambre;
import ma.est.hotelservices.modele.Demande;
import ma.est.hotelservices.modele.Reservation;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RechercheIntegrationTest {

    @Test
    void rechercheExclutChambreReservee_etFiltreParCapacite() {
        DisponibiliteService dispo = new DisponibiliteService();
        NotificationService notif = new NotificationService();
        ReservationService reservationService = new ReservationService(dispo, notif);
        RechercheService recherche = new RechercheService();

        Chambre ch101 = new Chambre("CH101", 2);
        Chambre ch102 = new Chambre("CH102", 4);
        Chambre ch103 = new Chambre("CH103", 2);
        List<Chambre> catalogue = List.of(ch101, ch102, ch103);

        Demande resaC01 = new Demande(LocalDate.of(2027, 8, 1), LocalDate.of(2027, 8, 5), 2);
        assertNotNull(reservationService.reserver(ch101, resaC01, "C01"));

        Demande recherche2Pers = new Demande(LocalDate.of(2027, 8, 2), LocalDate.of(2027, 8, 4), 2);
        List<Chambre> res2 = recherche.rechercher(catalogue, recherche2Pers, reservationService.getReservations(), dispo);
        assertEquals(2, res2.size());
        assertTrue(res2.containsAll(List.of(ch102, ch103)));
        assertFalse(res2.contains(ch101));

        Demande recherche3Pers = new Demande(LocalDate.of(2027, 8, 2), LocalDate.of(2027, 8, 4), 3);
        List<Chambre> res3 = recherche.rechercher(catalogue, recherche3Pers, reservationService.getReservations(), dispo);
        assertEquals(1, res3.size());
        assertEquals("CH102", res3.get(0).getNumero());
    }

    @Test
    void annulationReintegreLaChambreDansLaRecherche() {
        DisponibiliteService dispo = new DisponibiliteService();
        NotificationService notif = new NotificationService();
        ReservationService reservationService = new ReservationService(dispo, notif);
        RechercheService recherche = new RechercheService();

        Chambre ch101 = new Chambre("CH101", 2);
        Chambre ch102 = new Chambre("CH102", 4);
        Chambre ch103 = new Chambre("CH103", 2);
        List<Chambre> catalogue = List.of(ch101, ch102, ch103);

        Demande resaC01 = new Demande(LocalDate.of(2027, 8, 1), LocalDate.of(2027, 8, 5), 2);
        Reservation r1 = reservationService.reserver(ch101, resaC01, "C01");
        assertNotNull(r1);

        assertTrue(reservationService.annuler(r1.getId(), "C01", false));

        Demande recherche2Pers = new Demande(LocalDate.of(2027, 8, 2), LocalDate.of(2027, 8, 4), 2);
        List<Chambre> disponibles = recherche.rechercher(catalogue, recherche2Pers, reservationService.getReservations(), dispo);
        assertEquals(3, disponibles.size());
        assertTrue(disponibles.containsAll(List.of(ch101, ch102, ch103)));
    }
}