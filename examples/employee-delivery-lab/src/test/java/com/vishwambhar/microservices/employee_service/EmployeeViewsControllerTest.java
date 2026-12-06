package com.vishwambhar.microservices.employee_service;

import org.junit.jupiter.api.Test;
import org.mockito.Answers;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class EmployeeViewsControllerTest {
    @Test
    void returnsTheUpdatedViewCount() throws Exception {
        var redis = mock(StringRedisTemplate.class, Answers.RETURNS_DEEP_STUBS);
        when(redis.opsForValue().increment("employee-delivery-lab:views:42")).thenReturn(3L);

        var mvc = MockMvcBuilders.standaloneSetup(new EmployeeViewsController(redis)).build();
        mvc.perform(post("/employees/42/views"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.employeeId").value(42))
                .andExpect(jsonPath("$.views").value(3));
    }
}
