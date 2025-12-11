package logicole.gateway.services.system.businessevent;

import logicole.common.datamodels.businessevent.BusinessEventHistory;
import logicole.common.datamodels.general.search.SearchInput;
import logicole.common.datamodels.general.search.SearchResult;
import logicole.common.general.exception.ApplicationException;
import logicole.gateway.common.BaseGatewayService;
import logicole.gateway.services.system.SystemService;
import logicole.gateway.services.system.SystemService.EServiceName;

import org.apache.commons.lang3.StringUtils;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.validation.constraints.NotNull;
import java.util.ArrayList;
import java.util.List;

@ApplicationScoped
public class BusinessEventHistoryService extends BaseGatewayService<IBusinessEventMicroserviceApi> {

    @Inject
    SystemService systemService;

    public BusinessEventHistoryService() {super("BusinessEventService");}

    public List<BusinessEventHistory> searchBusinessEventHistory(String subsystem, String searchString) {
        SystemService.EServiceName serviceName = SystemService.EServiceName.valueOf(StringUtils.upperCase(subsystem));
        BaseGatewayService baseGatewayService = systemService.getBusinessEventService(serviceName);

        List<BusinessEventHistory> histories = new ArrayList<>();

        if (baseGatewayService != null) {
            histories = baseGatewayService.searchBusinessEventHistory(searchString);
        }
        return histories;
    }

    public List<String> getBusinessEventHistoryServices() {
        return systemService.getBusinessEventHistoryServices();
    }

    public List<BusinessEventHistory> findByReferencObjectId(String id) {
        List<BusinessEventHistory> histories = new ArrayList<>();

        for (SystemService.EServiceName serviceName: SystemService.EServiceName.values()) {
            BaseGatewayService baseGatewayService = systemService.getBusinessEventService(serviceName);
            histories.addAll(baseGatewayService.findByReferencObjectId(id));
        }
        return histories;
    }

    public BusinessEventHistory getBusinessEventById(@NotNull String id, @NotNull String area) {
        SystemService.EServiceName serviceName = EServiceName.MAP.get(area);
        BaseGatewayService baseGatewayService = systemService.getBusinessEventService(serviceName);
        BusinessEventHistory returnValue;

        if (serviceName != null) {
            try {
                returnValue = baseGatewayService.getBusinessEventById(id);
            } catch(ApplicationException applicationException){
                throw new ApplicationException("Unable to locate transaction: " + id + " area: " + area);
            }

        } else {
            throw new ApplicationException("Unable to identify the Transaction Area");
        }

        return returnValue;
    }

    public SearchResult<BusinessEventHistory> getTransactionHistorySearchResults(String subsystem, SearchInput searchInput) {
        SystemService.EServiceName serviceName = EServiceName.MAP.get(subsystem);//SystemService.EServiceName.valueOf(StringUtils.upperCase(subsystem));
        BaseGatewayService baseGatewayService = systemService.getBusinessEventService(serviceName);
        SearchResult<BusinessEventHistory> searchResult;

        if (serviceName != null) {
            searchResult = baseGatewayService.getTransactionHistorySearchResults(searchInput);
        } else {
            throw new ApplicationException("Unable to identify the Transaction Area");
        }

        return searchResult;
    }

}
