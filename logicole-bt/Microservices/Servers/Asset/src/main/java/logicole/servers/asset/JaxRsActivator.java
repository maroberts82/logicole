package logicole.servers.asset;

import logicole.common.restserver.JaxRsModuleApplication;

import javax.enterprise.context.ApplicationScoped;
import javax.ws.rs.ApplicationPath;

@ApplicationPath("/")
@ApplicationScoped
public class JaxRsActivator extends JaxRsModuleApplication {

    public JaxRsActivator() {
        super("asset");
        moduleResources.add(AssetClassificationMicroservice.class);
        moduleResources.add(AssetMicroservice.class);
        moduleResources.add(AssetMaintenanceProcedureMicroservice.class);
        moduleResources.add(AssetDataLoadMicroservice.class);
        moduleResources.add(AssetDataImportMicroservice.class);
        moduleResources.add(AssetScheduleMicroservice.class);
        moduleResources.add(BusinessContactMicroservice.class);
        moduleResources.add(AssetGroupMicroservice.class);
        moduleResources.add(MinimumEssentialCharacteristicsMicroservice.class);
        moduleResources.add(AssetLookupMicroservice.class);
        moduleResources.add(MedicalEquipmentMicroservice.class);
        moduleResources.add(CustodianMicroservice.class);
    }

}
