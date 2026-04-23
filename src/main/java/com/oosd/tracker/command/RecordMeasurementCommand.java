package com.oosd.tracker.command;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.oosd.tracker.domain.model.Measurement;
import com.oosd.tracker.dto.RecordMeasurementRequest;
import com.oosd.tracker.exception.BadRequestException;

public class RecordMeasurementCommand implements Command<Measurement> {

    private final RecordMeasurementRequest request;
    private final ObjectMapper objectMapper;
    private final MeasurementOperation operation;

    public RecordMeasurementCommand(
            RecordMeasurementRequest request,
            ObjectMapper objectMapper,
            MeasurementOperation operation
    ) {
        this.request = request;
        this.objectMapper = objectMapper;
        this.operation = operation;
    }

    @Override
    public Measurement execute() {
        return operation.record();
    }

    @Override
    public String getCommandType() {
        return "RecordMeasurementCommand";
    }

    @Override
    public String getPayload() {
        try {
            return objectMapper.writeValueAsString(request);
        } catch (JsonProcessingException exception) {
            throw new BadRequestException("Unable to serialize record measurement payload");
        }
    }

    @FunctionalInterface
    public interface MeasurementOperation {
        Measurement record();
    }
}
