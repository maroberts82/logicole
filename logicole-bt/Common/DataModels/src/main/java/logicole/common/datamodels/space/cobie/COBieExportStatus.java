package logicole.common.datamodels.space.cobie;

import logicole.common.datamodels.realproperty.SiteRef;
import logicole.common.datamodels.realproperty.facility.FacilityRef;
import logicole.common.general.annotations.LcJsonFormatDate;

import java.util.Date;

public class COBieExportStatus {
    public SiteRef siteRef;
    public FacilityRef facilityRef;
    public String cobieFileExportId;
    public String exportFileName;
    @LcJsonFormatDate
    public Date requestDate;
    public String exportedBy;
    public String processingStatus;
}
