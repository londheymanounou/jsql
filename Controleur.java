import ihm.Fenetre;
import metier.Analyseur;
import metier.Table;

import javax.swing.*;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

// Contrôleur : relie l'IHM au métier. Seule classe qui connaît les deux.
public class Controleur
{
	private final Fenetre fenetre = new Fenetre();
	private List<Table> tables = new ArrayList<>();

	public Controleur()
	{
		fenetre.surOuvrir(e -> ouvrirFichier());
		fenetre.surSelection(e -> afficherColonnes());
	}

	private void ouvrirFichier()
	{
		JFileChooser choisisseur = new JFileChooser();
		choisisseur.setMultiSelectionEnabled(true); // ouvrir CREATE + INSERT ensemble
		if (choisisseur.showOpenDialog(null) != JFileChooser.APPROVE_OPTION) return;

		try
		{
			tables = Analyseur.analyserFichiers(choisisseur.getSelectedFiles());
			fenetre.afficherTables(tables.stream().map(t -> t.nom).collect(Collectors.toList()));
			fenetre.setStatut(tables.size() + " table(s) chargée(s)");
		}
		catch (Exception erreur)
		{
			fenetre.erreur(erreur.getMessage());
		}
	}

	private void afficherColonnes()
	{
		int i = fenetre.tableSelectionnee();
		if (i < 0) return;
		Table t = tables.get(i);
		// entête = 1er mot de chaque définition de colonne ("id INT" -> "id")
		List<String> entetes = t.colonnes.stream()
				.map(c -> c.split("\\s+")[0]).collect(Collectors.toList());
		fenetre.afficherDonnees(t.nom, entetes, new ArrayList<>(t.lignes));
		fenetre.setStatut("Table " + t.nom + " : "
				+ entetes.size() + " colonne(s), " + t.lignes.size() + " ligne(s)");
	}

	public static void main(String[] args)
	{
		SwingUtilities.invokeLater(Controleur::new);
	}
}
