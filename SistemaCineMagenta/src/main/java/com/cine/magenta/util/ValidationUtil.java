/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.cine.magenta.util;

import com.cine.magenta.config.DatabaseConfig;
import java.util.Arrays;

/**
 * Utilidades para validacion de datos del sistema.
 * Proporciona metodos estaticos para validaciones comunes.
 * Centraliza la logica de validacion para reutilizacion.
 *
 * @author Sistema Cine Magenta
 * @version 1.0
 */
public class ValidationUtil {
    
    /**
     * Valida si una cadena no esta vacia o nula.
     * 
     * @param value cadena a validar
     * @return true si la cadena es valida
     */
    public static boolean isNotEmpty(String value) {
        return value != null && !value.trim().isEmpty();
    }
    
    /**
     * Valida la longitud de una cadena.
     * 
     * @param value cadena a validar
     * @param maxLength longitud maxima permitida
     * @return true si la longitud es valida
     */
    public static boolean isValidLength(String value, int maxLength) {
        return value != null && value.length() <= maxLength;
    }
    
    /**
     * Valida que un numero este dentro de un rango.
     * 
     * @param value numero a validar
     * @param min valor minimo inclusivo
     * @param max valor maximo inclusivo
     * @return true si el valor esta en el rango
     */
    public static boolean isInRange(int value, int min, int max) {
        return value >= min && value <= max;
    }
    
    /**
     * Valida el titulo de una pelicula.
     * 
     * @param title titulo a validar
     * @return true si el titulo es valido
     */
    public static boolean isValidTitle(String title) {
        return isNotEmpty(title) && isValidLength(title, DatabaseConfig.MAX_TITLE_LENGTH);
    }
    
    /**
     * Valida el nombre de un director.
     * 
     * @param director nombre del director a validar
     * @return true si el nombre es valido
     */
    public static boolean isValidDirector(String director) {
        return isNotEmpty(director) && isValidLength(director, DatabaseConfig.MAX_DIRECTOR_LENGTH);
    }
    
    /**
     * Valida un año de estreno.
     * 
     * @param year año a validar
     * @return true si el año es valido
     */
    public static boolean isValidYear(int year) {
        return isInRange(year, DatabaseConfig.MIN_YEAR, DatabaseConfig.MAX_YEAR);
    }
    
    /**
     * Valida la duracion de una pelicula.
     * 
     * @param duration duracion en minutos a validar
     * @return true si la duracion es valida
     */
    public static boolean isValidDuration(int duration) {
        return isInRange(duration, DatabaseConfig.MIN_DURATION, DatabaseConfig.MAX_DURATION);
    }
    
    /**
     * Valida si un genero esta en la lista de generos permitidos.
     * 
     * @param genre genero a validar
     * @return true si el genero es valido
     */
    public static boolean isValidGenre(String genre) {
        return isNotEmpty(genre) && Arrays.asList(DatabaseConfig.AVAILABLE_GENRES).contains(genre);
    }
    
    /**
     * Obtiene mensaje de error para titulo invalido.
     * 
     * @param title titulo que fallo la validacion
     * @return mensaje de error descriptivo
     */
    public static String getTitleErrorMessage(String title) {
        if (title == null || title.trim().isEmpty()) {
            return "El titulo es obligatorio";
        } else if (title.length() > DatabaseConfig.MAX_TITLE_LENGTH) {
            return "El titulo no puede exceder " + DatabaseConfig.MAX_TITLE_LENGTH + " caracteres";
        }
        return "Titulo valido";
    }
    
    /**
     * Obtiene mensaje de error para director invalido.
     * 
     * @param director director que fallo la validacion
     * @return mensaje de error descriptivo
     */
    public static String getDirectorErrorMessage(String director) {
        if (director == null || director.trim().isEmpty()) {
            return "El director es obligatorio";
        } else if (director.length() > DatabaseConfig.MAX_DIRECTOR_LENGTH) {
            return "El director no puede exceder " + DatabaseConfig.MAX_DIRECTOR_LENGTH + " caracteres";
        }
        return "Director valido";
    }
    
    /**
     * Obtiene mensaje de error para año invalido.
     * 
     * @param year año que fallo la validacion
     * @return mensaje de error descriptivo
     */
    public static String getYearErrorMessage(int year) {
        if (year < DatabaseConfig.MIN_YEAR) {
            return "El año no puede ser menor a " + DatabaseConfig.MIN_YEAR;
        } else if (year > DatabaseConfig.MAX_YEAR) {
            return "El año no puede ser mayor a " + DatabaseConfig.MAX_YEAR;
        }
        return "Año valido";
    }
    
    /**
     * Obtiene mensaje de error para duracion invalida.
     * 
     * @param duration duracion que fallo la validacion
     * @return mensaje de error descriptivo
     */
    public static String getDurationErrorMessage(int duration) {
        if (duration < DatabaseConfig.MIN_DURATION) {
            return "La duracion debe ser al menos " + DatabaseConfig.MIN_DURATION + " minuto";
        } else if (duration > DatabaseConfig.MAX_DURATION) {
            return "La duracion no puede exceder " + DatabaseConfig.MAX_DURATION + " minutos";
        }
        return "Duracion valida";
    }
    
    /**
     * Obtiene mensaje de error para genero invalido.
     * 
     * @param genre genero que fallo la validacion
     * @return mensaje de error descriptivo
     */
    public static String getGenreErrorMessage(String genre) {
        if (genre == null || genre.trim().isEmpty()) {
            return "El genero es obligatorio";
        } else if (!Arrays.asList(DatabaseConfig.AVAILABLE_GENRES).contains(genre)) {
            return "Genero no valido. Generos disponibles: " + Arrays.toString(DatabaseConfig.AVAILABLE_GENRES);
        }
        return "Genero valido";
    }
    
    /**
     * Constructor privado para evitar instanciacion.
     * Esta clase contiene solo metodos estaticos.
     */
    private ValidationUtil() {
        // Clase de utilidad - no debe ser instanciada
    }
}