package logicole.common.datamodels.communications.finance.gfebs.fundingsource2494wbs;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.ArrayList;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class FundingSourceDocumentDTO {

    public List<FundingSourceWbsElementDTO> wbsElements;

    public FundingSourceDocumentDTO() {
        wbsElements = new ArrayList<>();
    }
}