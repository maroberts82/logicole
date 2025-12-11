package logicole.servers.abi;

import logicole.common.restserver.JaxRsModuleApplication;

import javax.enterprise.context.ApplicationScoped;
import javax.ws.rs.ApplicationPath;

@ApplicationPath("/")
@ApplicationScoped
public class JaxRsActivator extends JaxRsModuleApplication {

    public JaxRsActivator() {
        super("abi");

        moduleResources.add(AbiCatalogMicroservice.class);
        moduleResources.add(AbiSearchMicroservice.class);
        moduleResources.add(BusinessMicroservice.class);
        moduleResources.add(PackageUnitMicroservice.class);
        moduleResources.add(ReferenceDataMicroservice.class);
        moduleResources.add(AbiStagingMicroservice.class);
        moduleResources.add(AbiStagingJoinMicroservice.class);
        moduleResources.add(AbiStagingLookupMicroservice.class);
        moduleResources.add(AbiStagingMoveRecordsMicroservice.class);
        moduleResources.add(AbiTaskHistoryMicroservice.class);
        moduleResources.add(AbiTaxonomyMicroservice.class);
        moduleResources.add(AbiFileManagerMicroservice.class);
        moduleResources.add(AbiCollectionMicroservice.class);
        moduleResources.add(AbiDeltaMicroservice.class);
        moduleResources.add(AbiConfigurationMicroservice.class);
        moduleResources.add(AbiToSiteRecordLinkMicroservice.class);
        moduleResources.add(CatalogDataLoadMicroservice.class);
        moduleResources.add(ItemMicroservice.class);
        moduleResources.add(SiteCatalogRequestMicroservice.class);
        moduleResources.add(EnterpriseCatalogLookupMicroservice.class);
        moduleResources.add(ItemChangeHistoryMicroservice.class);
        moduleResources.add(ItemNotesMicroservice.class);
        moduleResources.add(ItemUploadMicroservice.class);
        moduleResources.add(ItemCatalogImportDataMicroservice.class);
        moduleResources.add(ItemCatalogImportDataMicroservice.class);
        moduleResources.add(ItemTaskRequestMicroservice.class);
    }
}
