package logicole.common.datamodels.realproperty.facility;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.general.annotations.LcJsonFormatDate;

import java.util.Date;

@JsonIgnoreProperties(ignoreUnknown = true)
public class InstrumentAmendment {

    public String amendmentNumber;                   //   Instrument Amendment Number
    @LcJsonFormatDate
    public Date amendmentDate;                       //    Instrument Amendment Date, -- Date
    public String amendmentReasonTx;                 //    Instrument Amendment Reason, -- text
    public String amendmentNoteTx;                   //    Instrument Amendment Note. -- text
}
