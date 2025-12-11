package logicole.common.datamodels.realpropertyproject.project;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.realpropertyproject.RealPropertyProjectFund;
import logicole.common.datamodels.realpropertyproject.lookupdata.project.EProjectContractType;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class ProjectContract {
    public EProjectContractType contractType;
    public String contractNumber;
    public String contractTitle;
    public String callDoNumber;
    public String fundingDocument;
    public String contractor;
    public Date awardDate;
    public String duration;
    
    public List<RealPropertyProjectFund> awardFundList = new ArrayList<>();

}
