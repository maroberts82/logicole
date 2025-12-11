package logicole.common.datamodels.system;

import logicole.common.datamodels.search.filter.RequestFilter;
import logicole.common.general.annotations.LcJsonFormatDate;


import java.util.Date;
import java.util.List;

public class ApplicationHistorySearch {

    @LcJsonFormatDate
    public Date startDate;
    @LcJsonFormatDate
    public Date endDate;
    public String searchString;
    public List<RequestFilter> filters;

}
