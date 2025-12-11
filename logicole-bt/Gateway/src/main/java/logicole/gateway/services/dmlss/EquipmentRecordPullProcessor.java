package logicole.gateway.services.dmlss;

import logicole.common.datamodels.dmlss.DmlssFunction;
import logicole.common.datamodels.dmlss.DmlssServer;
import logicole.common.datamodels.reccurringfunctions.RecurringFunction;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.inject.Named;
import java.util.List;
import java.util.stream.Collectors;

@ApplicationScoped
@Named("Equipment Record Pull")
public class EquipmentRecordPullProcessor extends DmlssFunctionProcessor {

    @Inject
    EquipmentRecordPullServerProcessor serverProcessor;

    @Override
    public DmlssFunctionRequest createRequest(RecurringFunction recurringFunction) {
        return new EquipmentRecordPullRequest(recurringFunction);
    }

    @Override
    public DmlssFunctionRequest executeSpecificFunctionality(DmlssFunctionRequest dmlssFunctionRequest) {
        EquipmentRecordPullRequest equipmentRecordPullRequest = (EquipmentRecordPullRequest) dmlssFunctionRequest;
        List<DmlssServer> dmlssServers = dmlssService.getDmlssServersForFunction(dmlssFunctionRequest.dmlssFunctionDefinition.id);

        List<EquipmentRecordPullServerRequest> serverRequests =
                dmlssServers.stream()
                        .map((dmlssServer) -> new EquipmentRecordPullServerRequest(dmlssServer.getRef(), equipmentRecordPullRequest))
                        .collect(Collectors.toList());

        serverProcessor.executeServerRequests(serverRequests);

        return equipmentRecordPullRequest;
    }
}
