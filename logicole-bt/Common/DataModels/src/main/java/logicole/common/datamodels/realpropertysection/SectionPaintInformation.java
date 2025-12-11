package logicole.common.datamodels.realpropertysection;

import logicole.common.datamodels.realpropertysection.lookupdata.PaintTypeRef;

public class SectionPaintInformation {
    public String sectionId;
    public Boolean paintedInd;                      // Section_painted_ind
    public String paintedYear;                      // last_painted_year
    public PaintTypeRef paintTypeRef;               // paint_type_serial
    public Integer remainingPaintLife;              // paint_remain_svc_life_num
}
