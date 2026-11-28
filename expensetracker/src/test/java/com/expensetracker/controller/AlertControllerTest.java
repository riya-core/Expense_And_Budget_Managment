
package com.expensetracker.controller;

import com.expensetracker.dto.AlertResponse;
import com.expensetracker.service.AlertService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class AlertControllerTest {

    @Mock
    private AlertService alertService;

    @InjectMocks
    private AlertController alertController;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders
                .standaloneSetup(alertController)
                .build();
    }

    @Test
    void shouldGetAllAlerts() throws Exception {

        when(alertService.list()).thenReturn(List.of());

        mockMvc.perform(get("/api/alerts"))
                .andExpect(status().isOk())
                .andExpect(content().json("[]"));

        verify(alertService).list();
    }

    @Test
    void shouldGetUnreadAlertCount() throws Exception {

        when(alertService.unreadCount()).thenReturn(3L);

        mockMvc.perform(get("/api/alerts/unread-count"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.count").value(3));

        verify(alertService).unreadCount();
    }

    @Test
    void shouldMarkAlertAsRead() throws Exception {

        when(alertService.markRead(1L)).thenReturn(null);

        mockMvc.perform(put("/api/alerts/1/read"))
                .andExpect(status().isOk());

        verify(alertService).markRead(1L);
    }

    @Test
    void shouldMarkAllAlertsAsRead() throws Exception {

        doNothing().when(alertService).markAllRead();

        mockMvc.perform(put("/api/alerts/read-all"))
                .andExpect(status().isNoContent());

        verify(alertService).markAllRead();
    }
}
