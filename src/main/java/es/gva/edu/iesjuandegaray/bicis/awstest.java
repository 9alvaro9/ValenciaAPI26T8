package es.gva.edu.iesjuandegaray.bicis;

import java.sql.*;
import java.util.Scanner;

public class awstest {


	private static final String AWSDNS = "databasedmp.cmfd5cc4uelf.us-east-1.rds.amazonaws.com";
	private static final String DBNAME = "starwars";
	private static final int PUERTO = 3306;
	private static final String USERNAME = "admin";
	private static final String PASSWORD = "agm28042007";

	public static void main(String args[]) {
		Scanner sc = new Scanner(System.in);
		try (Connection con = DriverManager.getConnection("jdbc:mysql://" +
				AWSDNS + ":" + PUERTO + "/" + DBNAME, USERNAME, PASSWORD);) {
			Statement stmt = con.createStatement();

			ResultSet rs = stmt.executeQuery("select * from films");
			System.out.println("Películas de Star Wars:");
			while (rs.next()) {
				System.out.println(rs.getInt(1) + " " + rs.getString(2) + " " + rs.getString(3));
			}

			System.out.print("Dime el numero de la pelicula que quieras y te dire los personajes que aparecen en esta: ");
			String numPelicula = sc.nextLine();

			PreparedStatement pStmt = con.prepareStatement(
					"SELECT C.id, name, C.height, C.mass, C.hair_color, C.skin_color " +
							"FROM starwars.characters C, starwars.character_films CF, starwars.films F " +
					"WHERE F.id=CF.id_film AND CF.id_character=C.id AND CF.id_film = ?;");
			pStmt.setString(1, numPelicula);

			ResultSet rs2 = pStmt.executeQuery();
			while (rs2.next()) {
				System.out.println(rs2.getInt(1) + " " + rs2.getString(2) + " " +
						rs2.getInt(3) + " " + rs2.getFloat(4) + " " +
						rs2.getString(5) + " " + rs2.getString(6));
			}
			con.close();
		} catch (Exception e) {
			System.out.println(e);
		}
	}
}