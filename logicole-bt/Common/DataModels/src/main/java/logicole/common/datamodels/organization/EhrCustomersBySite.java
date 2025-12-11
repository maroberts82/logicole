package logicole.common.datamodels.organization;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.ArrayList;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class EhrCustomersBySite {
    public String siteOrgId;
    public String siteOrgName;
    public List<EhrCustomer> customers = new ArrayList<>();
}
