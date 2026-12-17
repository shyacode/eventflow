package com.eventflow.controller;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.eventflow.exception.ResourceNotFoundException;
import com.eventflow.service.interfaces.EventService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(EventController.class)
class EventControllerTest {
    @Autowired MockMvc mvc;
    @MockitoBean EventService service;

    @Test
    void missingEventGivesConsistent404() throws Exception {
        when(service.getById(99L)).thenThrow(new ResourceNotFoundException("Event not found with id 99"));
        mvc.perform(get("/api/events/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.path").value("/api/events/99"))
                .andExpect(jsonPath("$.timestamp").exists());
    }

    @Test
    void invalidBodyListsFieldErrors() throws Exception {
        mvc.perform(post("/api/events").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.validationErrors.title").exists())
                .andExpect(jsonPath("$.validationErrors.venueId").exists());
    }

    @Test
    void unexpectedErrorsDoNotLeakDetails() throws Exception {
        when(service.getAll()).thenThrow(new IllegalStateException("secret table name"));
        mvc.perform(get("/api/events"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.message").value("Something went wrong. Please try again."));
    }
}
