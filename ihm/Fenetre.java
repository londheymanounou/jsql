package ihm;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import javax.swing.event.ListSelectionListener;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionListener;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import java.util.List;

// IHM : la vue Swing. Expose des composants/méthodes au contrôleur, sans connaître le métier.
public class Fenetre
{
	private final JButton bouton = new JButton("Ouvrir un fichier .sql");
	private final JMenuItem menuOuvrir = new JMenuItem("Ouvrir...", KeyEvent.VK_O);
	private final DefaultListModel<String> modele = new DefaultListModel<>();
	private final JList<String> listeTables = new JList<>(modele);
	private final DefaultTableModel modeleColonnes =
			new DefaultTableModel(new String[]{"Colonne", "Type"}, 0)
			{
				@Override public boolean isCellEditable(int r, int c) { return false; }
			};
	private final JTable tableColonnes = new JTable(modeleColonnes);
	private final JScrollPane scrollDonnees = new JScrollPane(tableColonnes);
	private final TitledBorder bordureDonnees = BorderFactory.createTitledBorder("Données");
	private final JLabel statut = new JLabel("Ouvrez un ou plusieurs fichiers .sql");

	public Fenetre()
	{
		JFrame fenetre = new JFrame("JSQL");
		fenetre.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		fenetre.setSize(720, 460);
		fenetre.setMinimumSize(new Dimension(420, 280));
		fenetre.setLocationRelativeTo(null); // centre l'écran
		fenetre.setJMenuBar(barreMenus());

		listeTables.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		listeTables.setBorder(BorderFactory.createTitledBorder("Tables"));

		tableColonnes.setRowHeight(24);
		tableColonnes.setFillsViewportHeight(true);
		tableColonnes.setAutoResizeMode(JTable.AUTO_RESIZE_OFF); // colonnes larges + scroll horizontal
		tableColonnes.getTableHeader().setReorderingAllowed(false);

		scrollDonnees.setBorder(bordureDonnees);

		JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT,
				new JScrollPane(listeTables), scrollDonnees);
		split.setDividerLocation(200);

		bouton.setMnemonic(KeyEvent.VK_O);
		JPanel haut = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
		haut.add(bouton);

		statut.setBorder(new EmptyBorder(4, 6, 2, 6));

		JPanel racine = new JPanel(new BorderLayout(0, 8));
		racine.setBorder(new EmptyBorder(8, 8, 8, 8));
		racine.add(haut, BorderLayout.NORTH);
		racine.add(split, BorderLayout.CENTER);
		racine.add(statut, BorderLayout.SOUTH);

		fenetre.setContentPane(racine);
		fenetre.setVisible(true);
	}

	private JMenuBar barreMenus()
	{
		menuOuvrir.setAccelerator(
				KeyStroke.getKeyStroke(KeyEvent.VK_O, InputEvent.CTRL_DOWN_MASK));

		JMenuItem quitter = new JMenuItem("Quitter", KeyEvent.VK_Q);
		quitter.addActionListener(e -> System.exit(0));

		JMenu fichier = new JMenu("Fichier");
		fichier.setMnemonic(KeyEvent.VK_F);
		fichier.add(menuOuvrir);
		fichier.addSeparator();
		fichier.add(quitter);

		JMenuBar barre = new JMenuBar();
		barre.add(fichier);
		return barre;
	}

	// Le bouton et l'entrée de menu déclenchent la même action.
	public void surOuvrir(ActionListener l) { bouton.addActionListener(l); menuOuvrir.addActionListener(l); }
	public void surSelection(ListSelectionListener l) { listeTables.addListSelectionListener(l); }
	public int tableSelectionnee() { return listeTables.getSelectedIndex(); }

	public void afficherTables(List<String> noms)
	{
		modele.clear();
		noms.forEach(modele::addElement);
		modeleColonnes.setDataVector(new Object[0][0], new Object[0]);
		titreDonnees("Données");
	}

	// entetes = noms des colonnes, lignes = données des INSERT INTO
	public void afficherDonnees(String nomTable, List<String> entetes, List<List<String>> lignes)
	{
		Object[][] data = lignes.stream().map(List::toArray).toArray(Object[][]::new);
		modeleColonnes.setDataVector(data, entetes.toArray());
		for (int c = 0; c < tableColonnes.getColumnCount(); c++)
			tableColonnes.getColumnModel().getColumn(c).setPreferredWidth(150);
		titreDonnees("Données — " + nomTable);
	}

	public void setStatut(String texte) { statut.setText(texte); }

	private void titreDonnees(String titre)
	{
		bordureDonnees.setTitle(titre);
		scrollDonnees.repaint();
	}

	public void erreur(String message)
	{
		JOptionPane.showMessageDialog(null, "Erreur : " + message);
	}
}
