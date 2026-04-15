package com.oosd.tracker.factory;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import org.springframework.stereotype.Component;

import com.oosd.tracker.domain.CategoryObservation;
import com.oosd.tracker.domain.Measurement;
import com.oosd.tracker.domain.MeasurementKind;
import com.oosd.tracker.domain.Patient;
import com.oosd.tracker.domain.Phenomenon;
import com.oosd.tracker.domain.PhenomenonType;
import com.oosd.tracker.domain.Presence;
import com.oosd.tracker.domain.Protocol;
import com.oosd.tracker.manager.BadRequestException;

@Component
public class ObservationFactory {

    public Measurement createMeasurement(
            Patient patient,
            PhenomenonType phenomenonType,
            BigDecimal amount,
            String unit,
            Protocol protocol,
            LocalDateTime recordingTime,
            LocalDateTime applicabilityTime
    ) {
        if (phenomenonType.getMeasurementKind() != MeasurementKind.QUANTITATIVE) {
            throw new BadRequestException("Measurement requires a quantitative phenomenon type");
        }
        if (!phenomenonType.getAllowedUnits().contains(unit)) {
            throw new BadRequestException("Unit is not allowed for the selected phenomenon type");
        }

        Measurement measurement = new Measurement();
        measurement.setPatient(patient);
        measurement.setPhenomenonType(phenomenonType);
        measurement.setAmount(amount);
        measurement.setUnit(unit);
        measurement.setProtocol(protocol);
        measurement.setRecordingTime(recordingTime);
        measurement.setApplicabilityTime(applicabilityTime);
        return measurement;
    }

    public CategoryObservation createCategoryObservation(
            Patient patient,
            Phenomenon phenomenon,
            Presence presence,
            Protocol protocol,
            LocalDateTime recordingTime,
            LocalDateTime applicabilityTime
    ) {
        if (phenomenon.getPhenomenonType().getMeasurementKind() != MeasurementKind.QUALITATIVE) {
            throw new BadRequestException("Category observation requires a qualitative phenomenon");
        }
        if (phenomenon.getPhenomenonType().getPhenomena().stream().noneMatch(existing -> existing.getId().equals(phenomenon.getId()))) {
            throw new BadRequestException("Phenomenon does not belong to its declared phenomenon type");
        }

        CategoryObservation categoryObservation = new CategoryObservation();
        categoryObservation.setPatient(patient);
        categoryObservation.setPhenomenon(phenomenon);
        categoryObservation.setPresence(presence);
        categoryObservation.setProtocol(protocol);
        categoryObservation.setRecordingTime(recordingTime);
        categoryObservation.setApplicabilityTime(applicabilityTime);
        return categoryObservation;
    }
}
