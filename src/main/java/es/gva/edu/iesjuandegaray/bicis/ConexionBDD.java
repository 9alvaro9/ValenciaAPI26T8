package es.gva.edu.iesjuandegaray.bicis;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.awt.EventQueue;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;
import javax.swing.JButton;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.JLabel;
import javax.swing.JScrollPane;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class ConexionBDD extends JFrame {

	private static final long serialVersionUID = 1L;
	private JPanel contentPane;
	private JTextField textFieldNEstaciones;
	private JTextArea textAreaDatos;
	private JLabel lblEstado;

	// Conexión a MySQL
	private static Connection con;
	private static Statement s;
	private static DatosJSon dJSon;
	private static int numEst = 3;

	private static final String driver = "com.mysql.cj.jdbc.Driver";
	private static final String user = "root";
	private static final String pass = "agm28042007";
	private static final String url = "jdbc:mysql://localhost:3306/valenbicibd";

	// Lanzamos la aplicación
	public static void main(String[] args) {
		EventQueue.invokeLater(new Runnable() {
			public void run() {
				try {
					ConexionBDD frame = new ConexionBDD();
					frame.setVisible(true);
				} catch (Exception e) {
					e.printStackTrace();
				}
			}
		});
	}

	// Constructor: crea el JFrame con todos sus componentes
	public ConexionBDD() {

		dJSon = new DatosJSon(numEst);

		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setBounds(100, 100, 450, 379);
		contentPane = new JPanel();
		contentPane.setBorder(new EmptyBorder(5, 5, 5, 5));
		setContentPane(contentPane);
		contentPane.setLayout(null);

		// Label: número de estaciones
		JLabel lblNumEst = new JLabel("Introduce el número de estaciones a consultar:");
		lblNumEst.setBounds(40, 13, 275, 14);
		contentPane.add(lblNumEst);

		// TextField: número de estaciones
		textFieldNEstaciones = new JTextField();
		textFieldNEstaciones.setBounds(314, 11, 86, 20);
		textFieldNEstaciones.setColumns(10);
		textFieldNEstaciones.setText("" + numEst);
		contentPane.add(textFieldNEstaciones);

		// Label: obtener datos
		JLabel lblDatos = new JLabel("Obtener Datos de Estaciones:");
		lblDatos.setBounds(145, 49, 221, 14);
		contentPane.add(lblDatos);

		// TextArea con ScrollPane para mostrar los datos
		textAreaDatos = new JTextArea();
		JScrollPane scrollPane = new JScrollPane(textAreaDatos);
		scrollPane.setBounds(145, 64, 255, 107);
		scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
		scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
		contentPane.add(scrollPane);

		// Label: estado conexión
		JLabel lblEstadoTexto = new JLabel("Estado Conexión:");
		lblEstadoTexto.setBounds(145, 202, 215, 14);
		contentPane.add(lblEstadoTexto);

		// Label dinámico que muestra si conectado o no
		lblEstado = new JLabel("");
		lblEstado.setBounds(179, 225, 215, 14);
		contentPane.add(lblEstado);

		// Label: aviso añadir BDD
		JLabel lblAviso = new JLabel("Primero Obtener Datos de Estaciones y Conectar con BDD");
		lblAviso.setBounds(145, 254, 320, 14);
		contentPane.add(lblAviso);

		// BOTÓN DATOS
		JButton btnDatos = new JButton("Datos");
		btnDatos.addMouseListener(new MouseAdapter() {
			@Override
			public void mouseClicked(MouseEvent e) {
				// Leemos el número de estaciones del textField
				numEst = Integer.parseInt(textFieldNEstaciones.getText().trim());
				dJSon = new DatosJSon(numEst);
				dJSon.mostrarDatos(numEst);
				// Mostramos los datos en el textArea
				textAreaDatos.setText(dJSon.getDatos());
			}
		});
		btnDatos.setBounds(10, 45, 111, 23);
		contentPane.add(btnDatos);

		// BOTÓN CONECTAR
		JButton btnConectar = new JButton("Conectar");
		btnConectar.addMouseListener(new MouseAdapter() {
			@Override
			public void mouseClicked(MouseEvent e) {
				con = conector();
				if (con != null) {
					lblEstado.setText("Conexion establecida");
				} else {
					lblEstado.setText("Error al conectar");
				}
			}
		});
		btnConectar.setBounds(10, 198, 111, 23);
		contentPane.add(btnConectar);

		// BOTÓN AÑADIR A BDD
		JButton btnAnadir = new JButton("Añadir a BDD");
		btnAnadir.addMouseListener(new MouseAdapter() {
			@Override
			public void mouseClicked(MouseEvent e) {
				if (con == null || dJSon == null) {
					lblEstado.setText("Primero conecta y obtén datos");
					return;
				}
				// Insertamos cada estación en la base de datos
				String[] values = dJSon.getValues();
				for (int i = 0; i < values.length; i++) {
					if (!values[i].isEmpty()) {
						try {
							s.executeUpdate("INSERT INTO historico " +
									"(estacion_id, direccion, bicis_disponibles, anclajes_libres, estado_operativo) " +
									"VALUES " + values[i]);
						} catch (SQLException ex) {
							ex.printStackTrace();
						}
					}
				}
				lblEstado.setText("Datos añadidos a la BDD");
			}
		});
		btnAnadir.setBounds(10, 250, 111, 23);
		contentPane.add(btnAnadir);

		// BOTÓN CERRAR CONEXIÓN
		JButton btnCerrar = new JButton("Cerrar Conexión");
		btnCerrar.addMouseListener(new MouseAdapter() {
			@Override
			public void mouseClicked(MouseEvent e) {
				if (con != null) {
					try {
						con.close();
						con = null;
						lblEstado.setText("Conexión cerrada");
					} catch (SQLException ex) {
						ex.printStackTrace();
					}
				}
			}
		});
		btnCerrar.setBounds(145, 296, 124, 23);
		contentPane.add(btnCerrar);

		textFieldNEstaciones.setText("" + numEst);
	}

	// Método que conecta con MySQL
	public Connection conector() {
		con = null;
		try {
			Class.forName(driver);
			con = (Connection) DriverManager.getConnection(url, user, pass);
			s = con.createStatement();
			return con;
		} catch (ClassNotFoundException | SQLException e) {
			return null;
		}
	}
}
