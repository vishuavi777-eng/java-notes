package com.vishwambhar.microservices.employee_service;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.context.annotation.Import;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.mockito.Mockito.verify;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(EmployeeController.class)
@Import(LabSecurity.class)
class EmployeeControllerTest {
    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private EmployeeService service;

    @Test
    void createsEmployee() throws Exception {
        when(service.create("Asha")).thenReturn(new EmployeeView(7L, "Asha"));
        mvc.perform(post("/employees").contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"Asha\"}"))
            .andExpect(status().isCreated())
            .andExpect(header().string("Location", "/employees/7"))
            .andExpect(jsonPath("$.name").value("Asha"));
        verify(service).create("Asha");
    }

    @Test
    void returnsEmployeeJson() throws Exception {
        when(service.find(7L)).thenReturn(new EmployeeView(7L, "Asha"));

        mvc.perform(get("/employees/{id}", 7L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(7))
                .andExpect(jsonPath("$.name").value("Asha"));
    }

    @Test
    void mapsMissingEmployeeTo404() throws Exception {
        when(service.find(99L)).thenThrow(new EmployeeNotFound());

        mvc.perform(get("/employees/{id}", 99L))
                .andExpect(status().isNotFound());
    }

    @Test
    void rejectsBlankNameBeforeCallingService() throws Exception {
        mvc.perform(post("/employees")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"  \"}"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(service);
    }
}
