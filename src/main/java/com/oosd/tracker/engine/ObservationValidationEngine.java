package com.oosd.tracker.engine;

import org.springframework.stereotype.Service;

import com.oosd.tracker.domain.model.MeasurementKind;
import com.oosd.tracker.domain.model.Phenomenon;
import com.oosd.tracker.domain.model.PhenomenonType;
import com.oosd.tracker.exception.ValidationException;

@Service
public class ObservationValidationEngine {

    public void requireQuantitativeType(PhenomenonType phenomenonType) {
        if (phenomenonType.getMeasurementKind() != MeasurementKind.QUANTITATIVE) {
            throw new ValidationException("Measurement requires a quantitative phenomenon type");
        }
    }

    public void requireQualitativePhenomenon(Phenomenon phenomenon) {
        if (phenomenon.getPhenomenonType().getMeasurementKind() != MeasurementKind.QUALITATIVE) {
            throw new ValidationException("Category observation requires a qualitative phenomenon");
        }
    }

    public void requirePhenomenonBelongsToDeclaredType(Phenomenon phenomenon) {
        if (phenomenon.getPhenomenonType().getPhenomena().stream().noneMatch(existing -> existing.getId().equals(phenomenon.getId()))) {
            throw new ValidationException("Phenomenon does not belong to its declared phenomenon type");
        }
    }

    public void validateUnit(PhenomenonType phenomenonType, String unit) {
        if (!phenomenonType.getAllowedUnits().contains(unit)) {
            throw new ValidationException("Unit is not allowed for the selected phenomenon type");
        }
    }
}
