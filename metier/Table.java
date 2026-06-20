package metier;

import java.util.ArrayList;

public class Table
{
	public String nom;
	public ArrayList<String> colonnes = new ArrayList<>();        // ex: "id INT"
	public ArrayList<ArrayList<String>> lignes = new ArrayList<>(); // données des INSERT INTO
}
