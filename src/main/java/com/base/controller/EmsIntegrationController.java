package com.base.controller;

import com.base.dto.request.EmsActionEventRequest;
import com.base.dto.response.EmsActionEventResponse;
import com.base.service.impl.EmsActionIntegrationService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/integrations/ems")
public class EmsIntegrationController {
    private final EmsActionIntegrationService integration;
    public EmsIntegrationController(EmsActionIntegrationService integration) { this.integration = integration; }

    @PostMapping("/action-events")
    @PreAuthorize("hasAuthority('SCOPE_plts.ems.write')")
    public ResponseEntity<EmsActionEventResponse> accept(@Valid @RequestBody EmsActionEventRequest request) {
        return ResponseEntity.status(HttpStatus.ACCEPTED).body(integration.accept(request));
    }
}
