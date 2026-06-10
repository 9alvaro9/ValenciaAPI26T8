package es.gva.edu.iesjuandegaray.bicis;

import org.apache.http.HttpEntity;
import org.apache.http.HttpResponse;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.util.EntityUtils;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.IOException;

public class DatosJSon {

	private static String API_URL;
	private String datos = "";       // texto para mostrar en el JTextArea
	private String[] values;         // valores para insertar en la BDD
	private int numEst;

	// Constructor
	public DatosJSon(int nE) {
		numEst = nE;
		datos = "";

		API_URL = "https://geoportal.valencia.es/server/rest/services/OPENDATA/Trafico/MapServer/228/query"
				+ "?where=1%3D1"
				+ "&outFields=*"
				+ "&returnGeometry=true"
				+ "&f=json";

		values = new String[numEst];
		for (int i = 0; i < numEst; i++)
			values[i] = "";
	}

	// Obtiene los datos de la API y rellena "datos" y "values"
	public void mostrarDatos(int nE) {

		numEst = nE;
		datos = "";

		API_URL = "https://geoportal.valencia.es/server/rest/services/OPENDATA/Trafico/MapServer/228/query"
				+ "?where=1%3D1"
				+ "&outFields=*"
				+ "&returnGeometry=true"
				+ "&f=json";

		values = new String[numEst];
		for (int i = 0; i < numEst; i++)
			values[i] = "";

		if (API_URL.isEmpty()) {
			setDatos(getDatos().concat("La URL de la API no está especificada."));
			return;
		}

		try (CloseableHttpClient httpClient = HttpClients.createDefault()) {

			HttpGet request = new HttpGet(API_URL);
			HttpResponse response = httpClient.execute(request);
			HttpEntity entity = response.getEntity();

			if (entity != null) {
				String result = EntityUtils.toString(entity);

				try {
					JSONObject jsonObject = new JSONObject(result);
					JSONArray features = jsonObject.getJSONArray("features");

					// BUCLE: recorre las estaciones y prepara datos y values
					for (int i = 0; i < numEst && i < features.length(); i++) {

						JSONObject feature = features.getJSONObject(i);
						JSONObject attributes = feature.getJSONObject("attributes");
						JSONObject geometryJSON = feature.getJSONObject("geometry");

						// Leemos los campos de la estación
						int number = attributes.optInt("number", 0);
						String address = attributes.optString("address", "Sin dirección");
						int available = attributes.optInt("available", 0);
						int free = attributes.optInt("free", 0);
						int open = attributes.optInt("open", 0);

						// Leemos coordenadas UTM
						double x = geometryJSON.getDouble("x");
						double y = geometryJSON.getDouble("y");

						// Convertimos UTM a latitud/longitud GPS
						String coords = ConversionGeoLongLat.conversion(x, y);
						String[] partes = coords.split(",");
						String lat = partes[0].trim();
						String lon = partes[1].trim();

						// Texto para mostrar en el JTextArea
						datos += "Estación: " + address + "\n";
						datos += "Bicicletas disponibles: " + available + "\n";
						datos += "Espacios disponibles: " + free + "\n";
						datos += "Ubicacion_lat: " + lat + "\n";
						datos += "Ubicacion_lon: " + lon + "\n";
						datos += "---\n";

						// Preparamos el valor para insertar en la BDD
						// (number, address, available, free, open)
						values[i] = "(" + number + ", '" + address + "', " + available + ", " + free + ", " + open + ")";
					}

				} catch (org.json.JSONException e) {
					setDatos(getDatos().concat("Error al procesar los datos JSON: " + e.getMessage()));
				}
			}

		} catch (IOException e) {
			e.printStackTrace();
		}
	}

	// Getters y setters
	public String getDatos() { return datos; }
	public void setDatos(String datos) { this.datos = datos; }
	public String[] getValues() { return values; }
	public void setValues(String[] values) { this.values = values; }
	public int getNumEst() { return numEst; }
	public void setNumEst(int numEst) { this.numEst = numEst; }
}
