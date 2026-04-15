package com.oosd.tracker.manager;

import java.util.List;

import org.springframework.stereotype.Service;

import com.oosd.tracker.domain.Protocol;
import com.oosd.tracker.dto.CreateProtocolRequest;
import com.oosd.tracker.resourceaccess.ProtocolRepository;

@Service
public class ProtocolManager {

    private final ProtocolRepository protocolRepository;

    public ProtocolManager(ProtocolRepository protocolRepository) {
        this.protocolRepository = protocolRepository;
    }

    public List<Protocol> listProtocols() {
        return protocolRepository.findAll();
    }

    public Protocol getProtocol(Long id) {
        return protocolRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Protocol not found"));
    }

    public Protocol create(CreateProtocolRequest request) {
        Protocol protocol = new Protocol();
        protocol.setName(request.name());
        protocol.setDescription(request.description());
        protocol.setAccuracyRating(request.accuracyRating());
        return protocolRepository.save(protocol);
    }

    public Protocol update(Long id, CreateProtocolRequest request) {
        Protocol protocol = getProtocol(id);
        protocol.setName(request.name());
        protocol.setDescription(request.description());
        protocol.setAccuracyRating(request.accuracyRating());
        return protocolRepository.save(protocol);
    }

    public void delete(Long id) {
        protocolRepository.delete(getProtocol(id));
    }
}
