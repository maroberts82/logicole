package logicole.common.datamodels.equipment.request;

import logicole.common.datamodels.asset.classification.ModalityRef;

import java.util.ArrayList;
import java.util.List;

public class AcquisitionInformation {

    public List<AcquisitionRequirement> acquisitionRequirements = new ArrayList<>();
    public ModalityRef modalityRef;
}
