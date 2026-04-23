package com.oosd.tracker.command;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.oosd.tracker.domain.model.Observation;
import com.oosd.tracker.dto.RejectObservationRequest;
import com.oosd.tracker.exception.BadRequestException;

public class RejectObservationCommand implements Command<Observation> {

    private final Long observationId;
    private final RejectObservationRequest request;
    private final ObjectMapper objectMapper;
    private final RejectOperation operation;

    public RejectObservationCommand(
            Long observationId,
            RejectObservationRequest request,
            ObjectMapper objectMapper,
            RejectOperation operation
    ) {
        this.observationId = observationId;
        this.request = request;
        this.objectMapper = objectMapper;
        this.operation = operation;
    }

    @Override
    public Observation execute() {
        return operation.reject();
    }

    @Override
    public String getCommandType() {
        return "RejectObservationCommand";
    }

    @Override
    public String getPayload() {
        try {
            return objectMapper.writeValueAsString(new RejectPayload(observationId, request.reason()));
        } catch (JsonProcessingException exception) {
            throw new BadRequestException("Unable to serialize reject observation payload");
        }
    }

    public record RejectPayload(Long observationId, String reason) {
    }

    @FunctionalInterface
    public interface RejectOperation {
        Observation reject();
    }
}
