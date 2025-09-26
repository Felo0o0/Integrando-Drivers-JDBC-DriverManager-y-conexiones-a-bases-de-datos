/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.cine.magenta.util;

import com.cine.magenta.config.DatabaseConfig;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import javax.swing.JOptionPane;

/**
 * Utilidad para manejo de conexiones a la base de datos MySQL.
 * Implementa patron Singleton para garantizar conexion unica.
 * Proporciona metodos seguros para establecer y cerrar conexiones.
 *
 * @author Sistema Cine Magenta
 * @version 1.0
 */
public class DatabaseConnection {
    
    /** Instancia unica de la clase (patron Singleton) */
    private static DatabaseConnection instance;
    
    /** Conexion activa a la base de datos */
    private static Connection connection;
    
    /** Indica si el driver JDBC fue cargado exitosamente */
    private static boolean driverLoaded = false;
    
    /**
     * Constructor privado para implementar patron Singleton.
     * Carga automaticamente el driver JDBC al crear la instancia.
     */
    private DatabaseConnection() {
        loadJdbcDriver();
    }
    
    /**
     * Obtiene la instancia unica de DatabaseConnection.
     * Implementa patron Singleton con sincronizacion para thread safety.
     * 
     * @return instancia unica de DatabaseConnection
     */
    public static synchronized DatabaseConnection getInstance() {
        if (instance == null) {
            instance = new DatabaseConnection();
        }
        return instance;
    }
    
    /**
     * Carga el driver JDBC de MySQL en memoria.
     * Solo se ejecuta una vez durante el ciclo de vida de la aplicacion.
     */
    private void loadJdbcDriver() {
        if (!driverLoaded) {
            try {
                Class.forName(DatabaseConfig.JDBC_DRIVER);
                driverLoaded = true;
                System.out.println("Driver JDBC MySQL cargado correctamente");
            } catch (ClassNotFoundException e) {
                System.err.println("ERROR: Driver JDBC MySQL no encontrado");
                System.err.println("Verificar que mysql-connector-j este en el classpath");
                e.printStackTrace();
                
                showErrorDialog("Driver JDBC no encontrado", 
                    "Error critico: Driver JDBC MySQL no encontrado\n" +
                    "Verificar que mysql-connector-j este en las librerias del proyecto");
            }
        }
    }
    
    /**
     * Establece una conexion a la base de datos MySQL.
     * Reutiliza conexiones existentes si estan activas.
     * 
     * @return Connection objeto de conexion activa
     * @throws SQLException si ocurre error en la conexion
     */
    public Connection getConnection() throws SQLException {
        try {
            // Verificar si existe conexion activa
            if (connection == null || connection.isClosed()) {
                connection = DriverManager.getConnection(
                    DatabaseConfig.DB_URL,
                    DatabaseConfig.DB_USERNAME,
                    DatabaseConfig.DB_PASSWORD
                );
                
                if (connection != null) {
                    System.out.println("Conexion exitosa a base de datos: " + DatabaseConfig.DB_NAME);
                    return connection;
                }
            } else {
                // Reutilizar conexion existente
                return connection;
            }
            
        } catch (SQLException e) {
            handleConnectionError(e);
            throw e;
        }
        
        return null;
    }
    
    /**
     * Maneja errores de conexion mostrando informacion detallada.
     * Proporciona diagnosticos y sugerencias para resolver problemas.
     * 
     * @param e excepcion SQL ocurrida
     */
    private void handleConnectionError(SQLException e) {
        System.err.println("ERROR de conexion a la base de datos");
        System.err.println("Codigo de error SQL: " + e.getErrorCode());
        System.err.println("Mensaje: " + e.getMessage());
        System.err.println("Estado SQL: " + e.getSQLState());
        
        System.err.println("\nVerificaciones necesarias:");
        System.err.println("- Servidor MySQL ejecutandose");
        System.err.println("- Base de datos '" + DatabaseConfig.DB_NAME + "' existe");
        System.err.println("- Credenciales correctas");
        System.err.println("- Firewall/puertos configurados");
        System.err.println("- URL: " + DatabaseConfig.DB_URL);
        
        String errorMessage = String.format(
            "Error de conexion a la base de datos\n\n" +
            "Codigo: %d\n" +
            "Mensaje: %s\n\n" +
            "Verificaciones necesarias:\n" +
            "• Servidor MySQL ejecutandose\n" +
            "• Base de datos '%s' existe\n" +
            "• Usuario y contraseña correctos\n" +
            "• Configuracion de red/firewall",
            e.getErrorCode(), e.getMessage(), DatabaseConfig.DB_NAME
        );
        
        showErrorDialog("Error de Conexion", errorMessage);
    }
    
    /**
     * Cierra la conexion activa de forma segura.
     * Libera recursos y actualiza el estado interno.
     */
    public void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                connection = null;
                System.out.println("Conexion cerrada correctamente");
            }
        } catch (SQLException e) {
            System.err.println("Error al cerrar conexion: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * Verifica si existe una conexion activa a la base de datos.
     * 
     * @return true si hay conexion activa
     */
    public boolean isConnected() {
        try {
            return connection != null && !connection.isClosed();
        } catch (SQLException e) {
            return false;
        }
    }
    
    /**
     * Ejecuta una prueba completa de conexion.
     * Incluye verificacion de metadatos y estado de la base de datos.
     * 
     * @return true si la prueba es exitosa
     */
    public boolean testConnection() {
        try {
            Connection testConn = getConnection();
            if (testConn != null) {
                System.out.println("Prueba de conexion exitosa");
                System.out.println("Base de datos activa: " + testConn.getCatalog());
                System.out.println("URL de conexion: " + testConn.getMetaData().getURL());
                System.out.println("Usuario conectado: " + testConn.getMetaData().getUserName());
                return true;
            }
        } catch (SQLException e) {
            System.err.println("Prueba de conexion fallida: " + e.getMessage());
            return false;
        }
        return false;
    }
    
    /**
     * Obtiene informacion detallada del estado de la conexion.
     * Utilizado para debugging y monitoreo del sistema.
     * 
     * @return String con informacion detallada de la conexion
     */
    public String getConnectionInfo() {
        try {
            if (isConnected()) {
                return String.format(
                    "Estado: Conectado\n" +
                    "Base de datos: %s\n" +
                    "URL: %s\n" +
                    "Usuario: %s\n" +
                    "Driver: %s",
                    connection.getCatalog(),
                    connection.getMetaData().getURL(),
                    connection.getMetaData().getUserName(),
                    connection.getMetaData().getDriverName()
                );
            } else {
                return "Estado: Desconectado\n" + DatabaseConfig.getConfigInfo();
            }
        } catch (SQLException e) {
            return "Error al obtener informacion: " + e.getMessage();
        }
    }
    
    /**
     * Muestra ventanas de dialogo de error al usuario.
     * Centraliza el manejo de mensajes de error de la interfaz.
     * 
     * @param title titulo de la ventana
     * @param message mensaje de error detallado
     */
    private void showErrorDialog(String title, String message) {
        JOptionPane.showMessageDialog(null, message, title, JOptionPane.ERROR_MESSAGE);
    }
    
    /**
     * Metodo principal para pruebas de conexion.
     * Cumple con los requisitos de evaluacion de la Semana 6.
     * Ejecuta prueba completa y muestra resultados al usuario.
     */
    public static void main(String[] args) {
        System.out.println("=== PRUEBA DE CONEXION - CINE MAGENTA ===");
        System.out.println(DatabaseConfig.getConfigInfo());
        System.out.println("==========================================");
        
        DatabaseConnection dbConnection = DatabaseConnection.getInstance();
        boolean connectionSuccess = dbConnection.testConnection();
        
        if (connectionSuccess) {
            // Mostrar mensaje de exito con informacion detallada
            String successMessage = String.format(
                "CONEXION EXITOSA\n\n" +
                "%s v%s\n" +
                "Conectado exitosamente a la base de datos\n\n" +
                "Detalles de conexion:\n" +
                "Base de datos: %s\n" +
                "Servidor: %s:%s\n" +
                "Usuario: %s",
                DatabaseConfig.APP_NAME, DatabaseConfig.APP_VERSION,
                DatabaseConfig.DB_NAME,
                DatabaseConfig.DB_HOST, DatabaseConfig.DB_PORT,
                DatabaseConfig.DB_USERNAME
            );
            
            JOptionPane.showMessageDialog(null, successMessage,
                "Conexion Exitosa - Cine Magenta", JOptionPane.INFORMATION_MESSAGE);
            
            System.out.println("Informacion de conexion:");
            System.out.println(dbConnection.getConnectionInfo());
            
        } else {
            System.err.println("No se pudo establecer conexion con la base de datos");
            JOptionPane.showMessageDialog(null,
                "ERROR DE CONEXION\n\n" +
                "No se pudo conectar a la base de datos\n" +
                "Revisar configuracion en DatabaseConfig.java\n\n" +
                "Verificar que MySQL este ejecutandose\n" +
                "y que la base de datos 'Cine_DB' exista",
                "Error de Conexion", JOptionPane.ERROR_MESSAGE);
        }
        
        // Limpiar recursos y finalizar
        dbConnection.closeConnection();
        System.out.println("=== FIN DE PRUEBA ===");
        System.exit(0);
    }
}