package logicole.common.datamodels.space;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import logicole.common.datamodels.Attachment;
import logicole.common.datamodels.realproperty.SiteRef;
import logicole.common.datamodels.realproperty.facility.FacilityRef;
import logicole.common.general.annotations.LcJsonFormatDate;

import java.util.Date;

@JsonIgnoreProperties(ignoreUnknown = true)
public class DrawingSummary {
    public String installationId;
    public String installationName;

    public SiteRef siteRef;
    public FacilityRef facilityRef;
    public FloorRef floorRef;
    public String unitOfMeasure;

    public Attachment drawing;
    public String drawingName;
    public String drawingDescription;

    public boolean isDrawingActive;
    public boolean isConvertedDrawing;
}
