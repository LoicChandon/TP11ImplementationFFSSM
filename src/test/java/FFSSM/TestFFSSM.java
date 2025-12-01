package FFSSM;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

class TestFFSSM {

    @Test
    public void testLicenceEstValideEtPlongeurDerniereLicence() {
        Plongeur p = new Plongeur("Dupont", 2);
        Club club = new Club(null, "ClubTest");

        LocalDate delivrance = LocalDate.of(2023, 1, 1);
        p.ajouteLicence("L001", delivrance, club);

        Licence lic = p.derniereLicence();
        assertNotNull(lic);
        // valide à la date de délivrance
        assertTrue(lic.estValide(delivrance));
        // valide exactement un an après
        assertTrue(lic.estValide(delivrance.plusYears(1)));
        // plus d'un an + 1 jour => invalide
        assertFalse(lic.estValide(delivrance.plusYears(1).plusDays(1)));

        // ajouter une nouvelle licence et vérifier que derniereLicence retourne la nouvelle
        LocalDate delivrance2 = LocalDate.of(2024, 2, 1);
        p.ajouteLicence("L002", delivrance2, club);
        assertEquals("L002", p.derniereLicence().numero);
    }

    @Test
    public void testPlongeeConformeEtNonConforme() {
        Plongeur p1 = new Plongeur("Alice", 1);
        Plongeur p2 = new Plongeur("Bob", 1);
        Club club = new Club(null, "ClubTest");

        LocalDate del1 = LocalDate.of(2024, 1, 1);
        LocalDate del2 = LocalDate.of(2022, 1, 1); // expirée

        p1.ajouteLicence("A1", del1, club);
        p2.ajouteLicence("B1", del2, club);

        DiplomeDeMoniteur moniteur = new DiplomeDeMoniteur(p1, 1234);
        Site site = new Site("SiteTest", "Details");

        // plongée à une date où p1 a une licence valide mais p2 non
        LocalDate datePlongee = LocalDate.of(2024, 6, 1);
        Plongee plongee = new Plongee(site, moniteur, datePlongee, 20, 50);
        plongee.ajouteParticipant(p1.derniereLicence());
        plongee.ajouteParticipant(p2.derniereLicence());

        assertFalse(plongee.estConforme());

        // rendre la seconde licence valide en la renouvelant
        p2.ajouteLicence("B2", LocalDate.of(2024, 5, 1), club);
        Plongee plongee2 = new Plongee(site, moniteur, datePlongee, 20, 50);
        plongee2.ajouteParticipant(p1.derniereLicence());
        plongee2.ajouteParticipant(p2.derniereLicence());
        assertTrue(plongee2.estConforme());
    }

    @Test
    public void testClubPlongeesNonConformesEtOrganisePlongee() {
        Plongeur p1 = new Plongeur("Alice", 1);
        Plongeur p2 = new Plongeur("Bob", 1);
        Club club = new Club(null, "ClubTest");

        LocalDate val = LocalDate.of(2024, 1, 1);
        LocalDate exp = LocalDate.of(2022, 1, 1);

        p1.ajouteLicence("A1", val, club);
        p2.ajouteLicence("B1", exp, club);

        DiplomeDeMoniteur moniteur = new DiplomeDeMoniteur(p1, 42);
        Site site = new Site("SiteX", "D");

        Plongee conforme = new Plongee(site, moniteur, LocalDate.of(2024, 6, 1), 10, 30);
        conforme.ajouteParticipant(p1.derniereLicence());

        Plongee nonConforme = new Plongee(site, moniteur, LocalDate.of(2024, 6, 1), 10, 30);
        nonConforme.ajouteParticipant(p1.derniereLicence());
        nonConforme.ajouteParticipant(p2.derniereLicence());

        club.organisePlongee(conforme);
        club.organisePlongee(nonConforme);

        assertEquals(1, club.plongeesNonConformes().size());
        assertTrue(club.plongeesNonConformes().contains(nonConforme));
    }

    @Test
    public void testDiplomeDeMoniteurEmbaucheEtEmployeurActuel() {
        Plongeur p = new Plongeur("Moniteur", 3);
        DiplomeDeMoniteur dipl = new DiplomeDeMoniteur(p, 99);

        Club club = new Club(dipl, "ClubEmbauche");
        LocalDate debut = LocalDate.of(2024, 1, 1);

        dipl.nouvelleEmbauche(club, debut);
        assertEquals(club, dipl.employeurActuel());

        // récupérer l'embauche et la terminer
        List<Embauche> emplois = dipl.emplois();
        assertFalse(emplois.isEmpty());
        Embauche e = emplois.get(emplois.size() - 1);
        e.terminer(LocalDate.of(2024, 12, 31));

        assertNull(dipl.employeurActuel());
    }

}
