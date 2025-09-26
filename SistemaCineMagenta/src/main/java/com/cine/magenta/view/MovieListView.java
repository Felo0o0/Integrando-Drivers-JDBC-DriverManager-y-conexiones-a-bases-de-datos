/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.cine.magenta.view;

import com.cine.magenta.controller.MovieController;
import com.cine.magenta.model.Movie;
import com.cine.magenta.util.MessageUtil;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;

/**
 * Vista para listar y gestionar peliculas.
 * Proporciona interfaz tabular con operaciones CRUD.
 * Incluye funcionalidades de edicion y eliminacion.
 *
 * @author Sistema Cine Magenta
 * @version 1.0
 */
public class MovieListView extends JFrame {
    
    /** Controlador para operaciones con peliculas */
    private final MovieController movieController;
    
    /** Ventana padre */
    private final Frame parentFrame;
    
    /** Tabla para mostrar peliculas */
    private JTable moviesTable;
    
    /** Modelo de datos para la tabla */
    private DefaultTableModel tableModel;
    
    /** Panel de botones */
    private JPanel buttonPanel;
    
    /** Botones de accion */
    private JButton refreshButton;
    private JButton addButton;
    private JButton editButton;
    private JButton deleteButton;
    private JButton closeButton;
    
    /** Barra de estado */
    private JLabel statusLabel;
    
    /** Columnas de la tabla */
    private static final String[] COLUMN_NAMES = {
        "ID", "Titulo", "Director", "Año", "Duracion", "Genero"
    };
    
    /**
     * Constructor que inicializa la vista de lista.
     * 
     * @param parent ventana padre
     * @param movieController controlador de peliculas
     */
    public MovieListView(Frame parent, MovieController movieController) {
        this.parentFrame = parent;
        this.movieController = movieController;
        
        initializeComponents();
        setupLayout();
        setupEventListeners();
        loadMovieData();
        
        pack();
        setLocationRelativeTo(parent);
    }
    
    /**
     * Inicializa todos los componentes de la vista.
     */
    private void initializeComponents() {
        // Configuracion basica de la ventana
        setTitle("Lista de Peliculas - Cine Magenta");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setResizable(true);
        setSize(800, 600);
        
        // Crear modelo de tabla
        tableModel = new DefaultTableModel(COLUMN_NAMES, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Tabla de solo lectura
            }
        };
        
        // Crear tabla
        moviesTable = new JTable(tableModel);
        moviesTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        moviesTable.setRowHeight(25);
        moviesTable.getTableHeader().setReorderingAllowed(false);
        
        // Configurar anchos de columnas
        moviesTable.getColumnModel().getColumn(0).setPreferredWidth(50);  // ID
        moviesTable.getColumnModel().getColumn(1).setPreferredWidth(200); // Titulo
        moviesTable.getColumnModel().getColumn(2).setPreferredWidth(150); // Director
        moviesTable.getColumnModel().getColumn(3).setPreferredWidth(60);  // Año
        moviesTable.getColumnModel().getColumn(4).setPreferredWidth(80);  // Duracion
        moviesTable.getColumnModel().getColumn(5).setPreferredWidth(120); // Genero
        
        // Crear botones
        refreshButton = new JButton("Actualizar");
        addButton = new JButton("Agregar");
        editButton = new JButton("Editar");
        deleteButton = new JButton("Eliminar");
        closeButton = new JButton("Cerrar");
        
        // Configurar botones
        refreshButton.setToolTipText("Actualizar lista de peliculas");
        addButton.setToolTipText("Agregar nueva pelicula");
        editButton.setToolTipText("Editar pelicula seleccionada");
        deleteButton.setToolTipText("Eliminar pelicula seleccionada");
        
        // Colores de botones
        addButton.setBackground(new Color(0, 128, 0));
        addButton.setForeground(Color.WHITE);
        editButton.setBackground(new Color(0, 100, 200));
        editButton.setForeground(Color.WHITE);
        deleteButton.setBackground(new Color(200, 0, 0));
        deleteButton.setForeground(Color.WHITE);
        
        // Deshabilitar botones de edicion/eliminacion inicialmente
        editButton.setEnabled(false);
        deleteButton.setEnabled(false);
        
        // Barra de estado
        statusLabel = new JLabel("Listo");
        statusLabel.setBorder(BorderFactory.createLoweredBevelBorder());
        statusLabel.setPreferredSize(new Dimension(0, 25));
    }
    
    /**
     * Configura el layout de la ventana.
     */
    private void setupLayout() {
        setLayout(new BorderLayout());
        
        // Panel superior con titulo
        JPanel titlePanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        titlePanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));
        
        JLabel titleLabel = new JLabel("Gestion de Peliculas");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 18));
        titleLabel.setForeground(new Color(128, 0, 128));
        titlePanel.add(titleLabel);
        
        // Panel central con tabla
        JScrollPane scrollPane = new JScrollPane(moviesTable);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Peliculas Registradas"));
        scrollPane.setPreferredSize(new Dimension(750, 400));
        
        // Panel de botones
        buttonPanel = new JPanel(new FlowLayout());
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));
        
        buttonPanel.add(refreshButton);
        buttonPanel.add(Box.createHorizontalStrut(10));
        buttonPanel.add(addButton);
        buttonPanel.add(editButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(Box.createHorizontalStrut(20));
        buttonPanel.add(closeButton);
        
        // Ensamblar layout
        add(titlePanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);
        add(statusLabel, BorderLayout.PAGE_END);
    }
    
    /**
     * Configura los event listeners.
     */
    private void setupEventListeners() {
        // Botones
        refreshButton.addActionListener(this::refreshData);
        addButton.addActionListener(this::addMovie);
        editButton.addActionListener(this::editMovie);
        deleteButton.addActionListener(this::deleteMovie);
        closeButton.addActionListener(e -> dispose());
        
        // Seleccion de tabla
        moviesTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                updateButtonStates();
            }
        });
        
        // Doble click para editar
        moviesTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && moviesTable.getSelectedRow() != -1) {
                    editMovie(null);
                }
            }
        });
    }
    
    /**
     * Carga los datos de peliculas en la tabla.
     */
    private void loadMovieData() {
        updateStatus("Cargando peliculas...", true);
        
        SwingWorker<List<Movie>, Void> worker = new SwingWorker<List<Movie>, Void>() {
            @Override
            protected List<Movie> doInBackground() throws Exception {
                return movieController.getAllMovies();
            }
            
            @Override
            protected void done() {
                try {
                    List<Movie> movies = get();
                    updateTable(movies);
                    updateStatus("Peliculas cargadas: " + movies.size(), true);
                } catch (Exception e) {
                    updateStatus("Error al cargar peliculas", false);
                    MessageUtil.showError(MovieListView.this, 
                        "Error al cargar peliculas:\n" + e.getMessage());
                }
            }
        };
        
        worker.execute();
    }
    
    /**
     * Actualiza la tabla con la lista de peliculas.
     * 
     * @param movies lista de peliculas
     */
    private void updateTable(List<Movie> movies) {
        // Limpiar tabla
        tableModel.setRowCount(0);
        
        // Agregar peliculas
        for (Movie movie : movies) {
            Object[] rowData = {
                movie.getId(),
                movie.getTitle(),
                movie.getDirector(),
                movie.getYear(),
                movie.getFormattedDuration(),
                movie.getGenre()
            };
            tableModel.addRow(rowData);
        }
        
        updateButtonStates();
    }
    
    /**
     * Actualiza el estado de los botones segun la seleccion.
     */
    private void updateButtonStates() {
        boolean hasSelection = moviesTable.getSelectedRow() != -1;
        editButton.setEnabled(hasSelection);
        deleteButton.setEnabled(hasSelection);
    }
    
    /**
     * Actualiza la barra de estado.
     * 
     * @param message mensaje a mostrar
     * @param success indica si es mensaje de exito
     */
    private void updateStatus(String message, boolean success) {
        statusLabel.setText(message);
        statusLabel.setForeground(success ? new Color(0, 128, 0) : Color.RED);
    }
    
    /**
     * Obtiene la pelicula seleccionada en la tabla.
     * 
     * @return Movie seleccionada o null si no hay seleccion
     */
    private Movie getSelectedMovie() {
        int selectedRow = moviesTable.getSelectedRow();
        if (selectedRow == -1) {
            return null;
        }
        
        try {
            int movieId = (Integer) tableModel.getValueAt(selectedRow, 0);
            return movieController.getMovieById(movieId);
        } catch (Exception e) {
            MessageUtil.showError(this, "Error al obtener pelicula seleccionada: " + e.getMessage());
            return null;
        }
    }
    
    // Event Handlers
    
    /**
     * Actualiza los datos de la tabla.
     * 
     * @param e evento de accion
     */
    private void refreshData(ActionEvent e) {
        loadMovieData();
    }
    
    /**
     * Abre el formulario para agregar nueva pelicula.
     * 
     * @param e evento de accion
     */
    private void addMovie(ActionEvent e) {
        MovieFormView formView = new MovieFormView(this, movieController);
        formView.setVisible(true);
        
        // Actualizar tabla despues de cerrar formulario
        formView.addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosed(java.awt.event.WindowEvent windowEvent) {
                loadMovieData();
            }
        });
    }
    
    /**
     * Abre el formulario para editar pelicula seleccionada.
     * 
     * @param e evento de accion
     */
    private void editMovie(ActionEvent e) {
        Movie selectedMovie = getSelectedMovie();
        if (selectedMovie == null) {
            MessageUtil.showWarning(this, "Debe seleccionar una pelicula para editar");
            return;
        }
        
        MovieFormView formView = new MovieFormView(this, movieController, selectedMovie);
        formView.setVisible(true);
        
        // Actualizar tabla despues de cerrar formulario
        formView.addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosed(java.awt.event.WindowEvent windowEvent) {
                loadMovieData();
            }
        });
    }
    
    /**
     * Elimina la pelicula seleccionada.
     * 
     * @param e evento de accion
     */
    private void deleteMovie(ActionEvent e) {
        Movie selectedMovie = getSelectedMovie();
        if (selectedMovie == null) {
            MessageUtil.showWarning(this, "Debe seleccionar una pelicula para eliminar");
            return;
        }
        
        // Confirmar eliminacion
        boolean confirmed = MessageUtil.showDeleteConfirm(this, 
            selectedMovie.getTitle() + " (" + selectedMovie.getYear() + ")");
            
        if (confirmed) {
            try {
                boolean deleted = movieController.deleteMovie(selectedMovie.getId());
                
                if (deleted) {
                    MessageUtil.showDeleteSuccess(this, "pelicula '" + selectedMovie.getTitle() + "'");
                    loadMovieData(); // Recargar datos
                } else {
                    MessageUtil.showError(this, "No se pudo eliminar la pelicula");
                }
                
            } catch (Exception ex) {
                MessageUtil.showError(this, "Error al eliminar pelicula:\n" + ex.getMessage());
            }
        }
    }
}