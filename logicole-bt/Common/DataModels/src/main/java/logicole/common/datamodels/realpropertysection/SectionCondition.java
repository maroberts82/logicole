package logicole.common.datamodels.realpropertysection;

import logicole.common.datamodels.realpropertysection.lookupdata.ESectionInspectionType;
import logicole.common.general.annotations.LcJsonFormatDate;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class SectionCondition {
    public String dataSource;                       // data_source_tx, -- Source ; BUILDER; TODO: Change to ESectionDataSource
    public String conditionType;                    // condition Rating
    public Double currentConditionIndex;            // current CSCI
    public String inspectorName;                    // Inspector Name
    public ESectionInspectionType inspectionType;   // Inspection Type
    public String inspectionSampledInd;             // Inspection Method; Sampled='Y'
    public String inspectionEvent;                  // Inspection source; (InstallDate, Inspection)
    @LcJsonFormatDate
    public Date inspectionDate;                     // Last Inspection Date
    public Double initialConditionIndex;            // Last inspection CSCI
    public String inspectionComments;               // Comments
    public Boolean isCurrent;                        // Current condition is active.

    public List<SectionConditionDistress> distressDetails = new ArrayList<>();
}
