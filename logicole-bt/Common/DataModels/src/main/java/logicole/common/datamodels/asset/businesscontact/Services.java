package logicole.common.datamodels.asset.businesscontact;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.MonetaryValue;

import java.util.ArrayList;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class Services {
    public SkillRef skillRef;
    public MonetaryValue defaultLaborRate;
    public List<Personnel> personnel = new ArrayList();
}