package logicole.common.datamodels.workorder;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.general.annotations.LcJsonFormatDate;

import java.util.Date;

@JsonIgnoreProperties(ignoreUnknown = true)
public class QualitySelection {
    public EQualitySelectionCriteria selectionCriteria;
    @LcJsonFormatDate
    public Date selectionDate;
    public Float samplePercent;
}
