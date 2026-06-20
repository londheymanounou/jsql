package metier;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Scanner;

// Métier : lecture du fichier .sql, extraction des tables (CREATE) et des données (INSERT INTO).
public class Analyseur
{
	// Concatène tous les fichiers puis parse : CREATE et INSERT peuvent être dans des fichiers séparés.
	public static ArrayList<Table> analyserFichiers(File... fichiers) throws IOException
	{
		StringBuilder tout = new StringBuilder();
		for (File f : fichiers) tout.append(lireFichier(f)).append(" ");
		return analyserContenu(tout.toString());
	}

	static String lireFichier(File fichier) throws IOException
	{
		StringBuilder contenu = new StringBuilder();
		try (Scanner lecteur = new Scanner(fichier))
		{
			while (lecteur.hasNextLine()) contenu.append(lecteur.nextLine()).append(" ");
		}
		return contenu.toString();
	}

	static ArrayList<Table> analyserContenu(String contenu)
	{
		ArrayList<Table> tables = new ArrayList<>();

		// --- CREATE TABLE ---
		String[] crea = contenu.split("(?i)CREATE TABLE");
		for (int i = 1; i < crea.length; i++)
		{
			String m = crea[i].trim();
			int debut = m.indexOf("(");
			int fin = finParenthese(m, debut);
			if (debut < 0 || fin < 0) continue;

			Table table = new Table();
			table.nom = m.substring(0, debut).trim();
			table.colonnes = extraireElements(m.substring(debut + 1, fin));
			tables.add(table);
		}

		// --- INSERT INTO ---
		String[] ins = contenu.split("(?i)INSERT INTO");
		for (int i = 1; i < ins.length; i++)
		{
			String m = ins[i].trim();
			int v = indexOfIgnoreCase(m, "VALUES");
			if (v < 0) continue;

			String nom = m.substring(0, v).trim().split("[\\s(]")[0]; // ignore la liste (col,...) optionnelle
			Table table = trouver(tables, nom);
			if (table == null) continue;

			parserValeurs(m.substring(v + "VALUES".length()), table);
		}
		return tables;
	}

	// Découpe la suite de tuples "(...),(...)" en lignes, s'arrête au ';'.
	static void parserValeurs(String s, Table table)
	{
		int i = 0;
		while (true)
		{
			int open = s.indexOf('(', i);
			int semi = s.indexOf(';', i);
			if (open < 0 || (semi >= 0 && semi < open)) break;

			int close = finParenthese(s, open);
			if (close < 0) break;

			ArrayList<String> valeurs = extraireElements(s.substring(open + 1, close));
			valeurs.replaceAll(Analyseur::sansGuillemets);
			table.lignes.add(valeurs);
			i = close + 1;
		}
	}

	static String sansGuillemets(String v)
	{
		v = v.trim();
		if (v.length() >= 2 && v.startsWith("'") && v.endsWith("'")) return v.substring(1, v.length() - 1);
		return v;
	}

	// Parenthèse fermante correspondant à l'ouvrante en `debut` (ignore parenthèses dans les '...').
	static int finParenthese(String s, int debut)
	{
		int profondeur = 0;
		boolean chaine = false;
		for (int i = debut; i < s.length(); i++)
		{
			char c = s.charAt(i);
			if (c == '\'') chaine = !chaine;
			else if (!chaine)
			{
				if (c == '(') profondeur++;
				else if (c == ')' && --profondeur == 0) return i;
			}
		}
		return -1;
	}

	// Découpe sur les virgules de niveau 0, en ignorant parenthèses imbriquées et chaînes '...'.
	static ArrayList<String> extraireElements(String bloc)
	{
		ArrayList<String> elements = new ArrayList<>();
		int profondeur = 0, debut = 0;
		boolean chaine = false;
		for (int i = 0; i <= bloc.length(); i++)
		{
			char c = i < bloc.length() ? bloc.charAt(i) : ',';
			if (c == '\'') chaine = !chaine;
			else if (!chaine)
			{
				if (c == '(') profondeur++;
				else if (c == ')') profondeur--;
				else if (c == ',' && profondeur == 0)
				{
					String e = bloc.substring(debut, i).trim();
					if (!e.isEmpty()) elements.add(e);
					debut = i + 1;
				}
			}
		}
		return elements;
	}

	static Table trouver(ArrayList<Table> tables, String nom)
	{
		for (Table t : tables) if (t.nom.equalsIgnoreCase(nom)) return t;
		return null;
	}

	static int indexOfIgnoreCase(String s, String mot)
	{
		return s.toUpperCase().indexOf(mot.toUpperCase());
	}

	// ponytail: auto-test du parseur — `java -ea metier.Analyseur`
	public static void main(String[] args)
	{
		ArrayList<Table> t = analyserContenu(
			"CREATE TABLE Personne ( id INT, age INT CHECK (age > 0), nom VARCHAR(50) ); "
			+ "INSERT INTO Personne VALUES (1, 25, 'Bob, Jr'), (2, 30, 'Alice');");
		assert t.size() == 1 : "1 table attendue";
		assert t.get(0).colonnes.size() == 3 : "3 colonnes";
		assert t.get(0).lignes.size() == 2 : "2 lignes insérées";
		assert t.get(0).lignes.get(0).get(2).equals("Bob, Jr") : "la virgule dans la chaîne ne coupe pas";
		System.out.println("OK : " + t.get(0).lignes);
	}
}
