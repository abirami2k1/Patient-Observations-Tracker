package com.oosd.tracker.client;

import java.util.List;

import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.oosd.tracker.domain.Protocol;
import com.oosd.tracker.dto.CreateProtocolRequest;
import com.oosd.tracker.dto.ProtocolResponse;
import com.oosd.tracker.manager.ProtocolManager;

import jakarta.validation.Valid;

@Validated
@RestController
@RequestMapping("/api/protocols")
public class ProtocolController {

    private final ProtocolManager protocolManager;

    public ProtocolController(ProtocolManager protocolManager) {
        this.protocolManager = protocolManager;
    }

    @GetMapping
    public List<ProtocolResponse> listProtocols() {
        return protocolManager.listProtocols().stream()
                .map(this::toResponse)
                .toList();
    }

    @PostMapping
    public ProtocolResponse create(@Valid @RequestBody CreateProtocolRequest request) {
        return toResponse(protocolManager.create(request));
    }

    @PutMapping("/{id}")
    public ProtocolResponse update(@PathVariable Long id, @Valid @RequestBody CreateProtocolRequest request) {
        return toResponse(protocolManager.update(id, request));
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        protocolManager.delete(id);
    }

    private ProtocolResponse toResponse(Protocol protocol) {
        return new ProtocolResponse(
                protocol.getId(),
                protocol.getName(),
                protocol.getDescription(),
                protocol.getAccuracyRating()
        );
    }
}
