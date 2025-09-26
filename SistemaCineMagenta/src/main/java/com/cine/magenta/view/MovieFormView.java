/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.cine.magenta.view;

import com.cine.magenta.controller.MovieController;
import com.cine.magenta.model.Movie;
import com.cine.magenta.config.DatabaseConfig;
import com.cine.magenta.util.MessageUtil;
import com.cine.magenta.util.ValidationUtil;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/**
 * Formulario para agregar y editar peliculas.
 * Proporciona interfaz para operaciones CRUD sobre Movie.
 * Incluye validaciones y manejo de errores en tiempo real.
 *
 * @author Sistema Cine Magenta
 * @version 1.0
 */
public class MovieFormView extends JDialog {
    
    /** Controlador para operaciones con peliculas */
    private final MovieController movieController;
    
    /** Pelicula en edicion (null para nueva pelicula) */
    private Movie currentMovie;
    
    /** Indica si el formulario esta en modo edicion */
    private boolean editMode;
    
    // Componentes del formulario
    private JTextField titleField;
    private JTextField directorField;
    private JSpinner yearSpinner;
    private JSpinner durationSpinner;
    private JComboBox<String> genreComboBox;
    
    // Botones de accion
    private JButton saveButton;
    private JButton clearButton;
    private JButton cancelButton;
    
    /**
     * Constructor para crear nueva pelicula.
     * 
     * @param parent ventana padre
     * @param movieController controlador de peliculas
     */
    public MovieFormView(Frame parent, MovieController movieController) {
        this(parent, movieController, null);
    }
    
    /**
     * Constructor para editar pelicula existente.
     * 
     * @param parent ventana padre
     * @param movieController controlador de peliculas
     * @param movie pelicula a editar (null para nueva)
     */
    public MovieFormView(Frame parent, MovieController movieController, Movie movie) {
        super(parent, true);
        this.movieController = movieController;
        this.currentMovie = movie;
        this.editMode = (movie != null);
        
        initializeComponents();
        setupLayout();
        setupEventListeners();
        
        if (editMode) {
            loadMovieData();
        } else {
            clearForm(null);
        }
        
        pack();
        setLocationRelativeTo(parent);
    }
    
    /**
     * Inicializa todos los componentes del formulario.
     */
    private void initializeComponents() {
        // Configuracion basica del dialogo
        setTitle(editMode ? "Editar Película" : "Agregar Nueva Película");
        setModal(true);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setResizable(false);
        
        // Campo titulo
        titleField = new JTextField(20);
        titleField.setToolTipText("Título de la película (máximo " + DatabaseConfig.MAX_TITLE_LENGTH + " caracteres)");
        
        // Campo director
        directorField = new JTextField(20);
        directorField.setToolTipText("Director de la película (máximo " + DatabaseConfig.MAX_DIRECTOR_LENGTH + " caracteres)");
        
        // Spinner año
        yearSpinner = new JSpinner(new SpinnerNumberModel(
            DatabaseConfig.MIN_YEAR, // valor inicial válido
            DatabaseConfig.MIN_YEAR, // min
            DatabaseConfig.MAX_YEAR, // max
            1
        ));
        JSpinner.NumberEditor yearEditor = new JSpinner.NumberEditor(yearSpinner, "#");
        yearEditor.getFormat().setGroupingUsed(false);
        yearSpinner.setEditor(yearEditor);
        yearSpinner.setToolTipText("Año de estreno (" + DatabaseConfig.MIN_YEAR + "-" + DatabaseConfig.MAX_YEAR + ")");
        // Mostrar vacío visualmente
        ((JSpinner.NumberEditor) yearSpinner.getEditor()).getTextField().setText("");
        
        // Spinner duración
        durationSpinner = new JSpinner(new SpinnerNumberModel(
            DatabaseConfig.MIN_DURATION, // valor inicial válido
            DatabaseConfig.MIN_DURATION, // min
            DatabaseConfig.MAX_DURATION, // max
            1
        ));
        JSpinner.NumberEditor durationEditor = new JSpinner.NumberEditor(durationSpinner, "#");
        durationEditor.getFormat().setGroupingUsed(false);
        durationSpinner.setEditor(durationEditor);
        durationSpinner.setToolTipText("Duración en minutos (" + DatabaseConfig.MIN_DURATION + "-" + DatabaseConfig.MAX_DURATION + ")");
        // Mostrar vacío visualmente
        ((JSpinner.NumberEditor) durationSpinner.getEditor()).getTextField().setText("");
        
        // ComboBox género
        genreComboBox = new JComboBox<>(DatabaseConfig.AVAILABLE_GENRES);
        genreComboBox.setToolTipText("Seleccionar género cinematográfico");
        
        // Botones de acción
        saveButton = new JButton(editMode ? "Actualizar" : "Guardar");
        clearButton = new JButton("Limpiar");
        cancelButton = new JButton("Cancelar");
        
        // Configurar botones
        saveButton.setPreferredSize(new Dimension(100, 30));
        clearButton.setPreferredSize(new Dimension(100, 30));
        cancelButton.setPreferredSize(new Dimension(100, 30));
        
        // Colores de botones (texto negro para mejor visibilidad)
        saveButton.setBackground(new Color(0, 128, 0));
        saveButton.setForeground(Color.BLACK);
        clearButton.setBackground(new Color(255, 165, 0));
        clearButton.setForeground(Color.BLACK);
        cancelButton.setBackground(new Color(128, 128, 128));
        cancelButton.setForeground(Color.BLACK);
    }
    
    /**
     * Configura el layout del formulario.
     */
    private void setupLayout() {
        setLayout(new BorderLayout());
        
        // Panel principal con formulario
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;
        
        // Título
        gbc.gridx = 0; gbc.gridy = 0;
        formPanel.add(new JLabel("Título:"), gbc);
        gbc.gridx = 1;
        formPanel.add(titleField, gbc);
        
        // Director
        gbc.gridx = 0; gbc.gridy = 1;
        formPanel.add(new JLabel("Director:"), gbc);
        gbc.gridx = 1;
        formPanel.add(directorField, gbc);
        
        // Año
        gbc.gridx = 0; gbc.gridy = 2;
        formPanel.add(new JLabel("Año:"), gbc);
        gbc.gridx = 1;
        formPanel.add(yearSpinner, gbc);
        
        // Duración
        gbc.gridx = 0; gbc.gridy = 3;
        formPanel.add(new JLabel("Duración (min):"), gbc);
        gbc.gridx = 1;
        formPanel.add(durationSpinner, gbc);
        
        // Género
        gbc.gridx = 0; gbc.gridy = 4;
        formPanel.add(new JLabel("Género:"), gbc);
        gbc.gridx = 1;
        formPanel.add(genreComboBox, gbc);
        
        // Panel de botones
        JPanel buttonPanel = new JPanel(new FlowLayout());
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));
        
        buttonPanel.add(saveButton);
        buttonPanel.add(clearButton);
        buttonPanel.add(cancelButton);
        
        add(formPanel, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);
    }
    
    /**
     * Configura los event listeners.
     */
    private void setupEventListeners() {
        saveButton.addActionListener(this::saveMovie);
        clearButton.addActionListener(this::clearForm);
        cancelButton.addActionListener(e -> dispose());
        
        // Validación en tiempo real
        titleField.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                validateTitle();
            }
        });
        
        directorField.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                validateDirector();
            }
        });
    }
    
    /**
     * Carga datos de la película en modo edición.
     */
    private void loadMovieData() {
        if (currentMovie != null) {
            titleField.setText(currentMovie.getTitle());
            directorField.setText(currentMovie.getDirector());
            yearSpinner.setValue(currentMovie.getYear());
            durationSpinner.setValue(currentMovie.getDuration());
            genreComboBox.setSelectedItem(currentMovie.getGenre());
        }
    }
    
    /**
     * Valida el campo título en tiempo real.
     */
    private void validateTitle() {
        String title = titleField.getText();
        if (!ValidationUtil.isValidTitle(title)) {
            titleField.setBackground(new Color(255, 200, 200));
            titleField.setToolTipText(ValidationUtil.getTitleErrorMessage(title));
        } else {
            titleField.setBackground(Color.WHITE);
            titleField.setToolTipText("Título válido");
        }
    }
    
    /**
     * Valida el campo director en tiempo real.
     */
    private void validateDirector() {
        String director = directorField.getText();
        if (!ValidationUtil.isValidDirector(director)) {
            directorField.setBackground(new Color(255, 200, 200));
            directorField.setToolTipText(ValidationUtil.getDirectorErrorMessage(director));
        } else {
            directorField.setBackground(Color.WHITE);
            directorField.setToolTipText("Director válido");
        }
    }
    
    /**
     * Guarda o actualiza la película.
     * 
     * @param e evento de acción
     */
    private void saveMovie(ActionEvent e) {
        try {
            // Obtener datos del formulario
            String title = titleField.getText().trim();
            String director = directorField.getText().trim();
            
            // Validar título
            if (!ValidationUtil.isValidTitle(title)) {
                MessageUtil.showError(this, "Título inválido", ValidationUtil.getTitleErrorMessage(title));
                titleField.requestFocus();
                return;
            }
            
            // Validar director
            if (!ValidationUtil.isValidDirector(director)) {
                MessageUtil.showError(this, "Director inválido", ValidationUtil.getDirectorErrorMessage(director));
                directorField.requestFocus();
                return;
            }
            
            // Validar año
            int year;
            String yearText = ((JSpinner.NumberEditor) yearSpinner.getEditor()).getTextField().getText().trim();
            if (yearText.isEmpty()) {
                MessageUtil.showError(this, "Año requerido", "Debe ingresar un año válido.");
                yearSpinner.requestFocus();
                return;
            }
            try {
                year = Integer.parseInt(yearText);
            } catch (NumberFormatException ex) {
                MessageUtil.showError(this, "Año inválido", "El año debe ser un número válido.");
                yearSpinner.requestFocus();
                return;
            }
            if (year < DatabaseConfig.MIN_YEAR || year > DatabaseConfig.MAX_YEAR) {
                MessageUtil.showError(this, "Año inválido", "El año debe estar entre " + DatabaseConfig.MIN_YEAR + " y " + DatabaseConfig.MAX_YEAR);
                yearSpinner.requestFocus();
                return;
            }
            
            // Validar duración
            int duration;
            String durationText = ((JSpinner.NumberEditor) durationSpinner.getEditor()).getTextField().getText().trim();
            if (durationText.isEmpty()) {
                MessageUtil.showError(this, "Duración requerida", "Debe ingresar una duración válida.");
                durationSpinner.requestFocus();
                return;
            }
            try {
                duration = Integer.parseInt(durationText);
            } catch (NumberFormatException ex) {
                MessageUtil.showError(this, "Duración inválida", "La duración debe ser un número válido.");
                durationSpinner.requestFocus();
                return;
            }
            if (duration < DatabaseConfig.MIN_DURATION || duration > DatabaseConfig.MAX_DURATION) {
                MessageUtil.showError(this, "Duración inválida", "La duración debe estar entre " + DatabaseConfig.MIN_DURATION + " y " + DatabaseConfig.MAX_DURATION + " minutos.");
                durationSpinner.requestFocus();
                return;
            }
            
            String genre = (String) genreComboBox.getSelectedItem();
            
            // Crear o actualizar película
            Movie movie;
            if (editMode) {
                movie = new Movie(currentMovie.getId(), title, director, year, duration, genre);
                movie = movieController.updateMovie(movie);
                MessageUtil.showUpdateSuccess(this, "película '" + movie.getTitle() + "'");
            } else {
                movie = movieController.createMovie(title, director, year, duration, genre);
                MessageUtil.showCreateSuccess(this, "película '" + movie.getTitle() + "'");
                clearForm(null);
            }
            
        } catch (Exception ex) {
            MessageUtil.showError(this, 
                "Error al " + (editMode ? "actualizar" : "guardar") + " película:\n" + ex.getMessage());
        }
    }
    
    /**
     * Limpia todos los campos del formulario.
     * 
     * @param e evento de acción
     */
    private void clearForm(ActionEvent e) {
        titleField.setText("");
        directorField.setText("");
        ((JSpinner.NumberEditor) yearSpinner.getEditor()).getTextField().setText("");
        ((JSpinner.NumberEditor) durationSpinner.getEditor()).getTextField().setText("");
        genreComboBox.setSelectedIndex(0);
        
        titleField.setBackground(Color.WHITE);
        directorField.setBackground(Color.WHITE);
        
        titleField.requestFocus();
    }
}