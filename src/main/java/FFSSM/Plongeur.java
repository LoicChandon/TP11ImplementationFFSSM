package FFSSM;

import java.time.LocalDate;
import java.util.ArrayList;

import lombok.Getter;
import lombok.Setter;

public class Plongeur extends Personne{
    @Getter @Setter
	public int niveau;

    ArrayList<Licence> ListeLicences = new ArrayList<>();
    public Plongeur(String nom, int niveau) {
        super(nom);
        this.niveau = niveau;
    }
    // public Plongeur(String nom, String prenom, String adresse, String telephone, int niveau) {
    //     super(nom, prenom, adresse, telephone);
    //     this.niveau = niveau;
    // }

    public void ajouteLicence(String numero, LocalDate delivrance, Club club) {
        Licence nouvelleLicence = new Licence(this, numero, delivrance, club);
        ListeLicences.add(nouvelleLicence);
    }

    public Licence derniereLicence() {
        if (ListeLicences.isEmpty()) {
            return null;
        }
        return ListeLicences.get(ListeLicences.size() - 1);
    }

}
