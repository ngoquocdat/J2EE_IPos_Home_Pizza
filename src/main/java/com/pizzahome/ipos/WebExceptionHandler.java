package com.pizzahome.ipos;

import java.util.NoSuchElementException;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;

@ControllerAdvice
class WebExceptionHandler {

    @ExceptionHandler(CatalogQueryException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    String invalidCatalog(CatalogQueryException exception, Model model) {
        model.addAttribute("message", exception.getMessage());
        return "problem";
    }

    @ExceptionHandler({IllegalArgumentException.class, NoSuchElementException.class,
            DataIntegrityViolationException.class})
    String invalid(Exception exception, Model model) {
        String message = exception instanceof IllegalArgumentException
                ? exception.getMessage() : "Record unavailable or duplicate data";
        model.addAttribute("message", message);
        return "problem";
    }
}
