package logicole.servers.communications;

import logicole.apis.communications.IEhrOutgoingTrafficMicroserviceApi;
import logicole.common.datamodels.communications.ehr.WebServiceClientLogRecord;
import logicole.common.datamodels.general.DateRange;
import logicole.common.servers.servers.Microservice;
import logicole.servers.communications.business.electronichealthrecords.EhrOutgoingTrafficManager;

import java.util.List;
import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.List;

@ApplicationScoped
public class EhrOutgoingTrafficMicroservice extends Microservice implements IEhrOutgoingTrafficMicroserviceApi {
    @Inject
    private EhrOutgoingTrafficManager ehrOutgoingTrafficManager;

    public EhrOutgoingTrafficMicroservice() {
        super("Communications EHR Outgoing Traffic");
    }

    @PostConstruct
    @Override
    protected void postConstruct(){
        manager = ehrOutgoingTrafficManager;
    }

    @Override
    public List<Integer> getResponseCodeList() {
        return ehrOutgoingTrafficManager.getResponseCodeList();
    }

    @Override
    public List<WebServiceClientLogRecord> getOutgoingTrafficRecords(DateRange dateRange,
                                                                     Integer responseCode) {
        return ehrOutgoingTrafficManager.getOutgoingTrafficRecords(
            dateRange,
            responseCode);
    }
}
