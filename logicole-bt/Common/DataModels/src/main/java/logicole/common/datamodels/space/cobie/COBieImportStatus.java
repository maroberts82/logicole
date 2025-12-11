package logicole.common.datamodels.space.cobie;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.realproperty.facility.FacilityRef;
import logicole.common.general.annotations.LcJsonFormatDate;


import java.util.Date;

@JsonIgnoreProperties(ignoreUnknown = true)
public class COBieImportStatus {
    public FacilityRef facilityRef;
    public String cobieFileImportId;
    public String importFileName;
    @LcJsonFormatDate
    public Date uploadDate;
    public String processingStatus;
}
