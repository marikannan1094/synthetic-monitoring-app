package com.synthetic.incident.service;

import com.synthetic.incident.client.NotificationClient;
import com.synthetic.incident.client.WebsiteClient;
import com.synthetic.incident.dto.MonitoringResultDto;
import com.synthetic.incident.dto.NotificationRequest;
import com.synthetic.incident.dto.WebsiteDto;
import com.synthetic.incident.entity.Incident;
import com.synthetic.incident.repository.IncidentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class IncidentServiceTest {

    @Mock
    private IncidentRepository repository;

    @Mock
    private WebsiteClient websiteClient;

    @Mock
    private NotificationClient notificationClient;

    @InjectMocks
    private IncidentService service;

    private WebsiteDto mockWebsite;

    @BeforeEach
    void setUp() {
        mockWebsite = new WebsiteDto(1L, "Google", "https://google.com", true, LocalDateTime.now(), LocalDateTime.now());
    }

    @Test
    void evaluateResults_WhenNewOutage_ShouldSaveIncidentAndNotify() {
        MonitoringResultDto failedCheck = new MonitoringResultDto(10L, 1L, LocalDateTime.now(), 2000L, 500, false, "Internal Server Error");
        
        when(repository.findFirstByWebsiteIdAndEndTimeIsNull(1L)).thenReturn(Optional.empty());
        when(websiteClient.getWebsiteById(1L)).thenReturn(mockWebsite);

        service.evaluateResults(List.of(failedCheck));

        verify(repository, times(1)).save(any(Incident.class));
        verify(notificationClient, times(1)).sendNotification(any(NotificationRequest.class));
    }

    @Test
    void evaluateResults_WhenRecovery_ShouldResolveIncidentAndNotify() {
        MonitoringResultDto successCheck = new MonitoringResultDto(11L, 1L, LocalDateTime.now(), 150L, 200, true, null);
        Incident activeIncident = Incident.builder()
                .id("incident-uuid")
                .websiteId(1L)
                .websiteName("Google")
                .websiteUrl("https://google.com")
                .startTime(LocalDateTime.now().minusMinutes(5))
                .build();

        when(repository.findFirstByWebsiteIdAndEndTimeIsNull(1L)).thenReturn(Optional.of(activeIncident));

        service.evaluateResults(List.of(successCheck));

        verify(repository, times(1)).save(activeIncident);
        verify(notificationClient, times(1)).sendNotification(any(NotificationRequest.class));
    }
}
