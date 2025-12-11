package logicole.common.datamodels.realpropertysection;

import logicole.common.general.annotations.LcJsonFormatDate;

import java.util.Date;

public class SectionConditionDistress {
    public String subcomponentName;                 // VARCHAR2(255) not null,
    public String subcomponentUomCode;              // VARCHAR2(10),
    public Double subcomponentQuantity;             // NUMBER(10) not null,
    public String distressText;                     // VARCHAR2(255),
    public String distressSeverityText;             // VARCHAR2(10),
    public Double distressQuantity;                 // NUMBER,
    public String densityPercentText;               // VARCHAR2(20),
    public String criticalIndicator;                // VARCHAR2(1),
    public String emergencyServiceCallInd;          // VARCHAR2(1) not null,
    public String emergencyServiceCallNumber;       // VARCHAR2(20),
    @LcJsonFormatDate
    public Date emergencyServiceCallDate;           // DATE
}
