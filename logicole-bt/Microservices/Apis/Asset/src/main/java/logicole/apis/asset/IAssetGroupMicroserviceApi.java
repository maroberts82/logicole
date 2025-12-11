package logicole.apis.asset;

import logicole.common.api.IMicroserviceApi;
import logicole.common.datamodels.asset.classification.NomenclatureRef;
import logicole.common.datamodels.asset.management.AssetGroup;
import logicole.common.datamodels.asset.management.AssetGroupRef;
import logicole.common.datamodels.general.search.ESearchEngine;
import logicole.common.datamodels.general.search.SearchInput;
import logicole.common.datamodels.general.search.SearchResult;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.realproperty.InstallationRef;
import logicole.common.datamodels.realproperty.SiteRef;
import logicole.common.datamodels.realproperty.facility.FacilityRef;

import javax.validation.constraints.NotNull;
import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import java.util.List;

@Path("/group")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public interface IAssetGroupMicroserviceApi extends IMicroserviceApi {

    @GET
    @Path("/getMedicalEquipmentAssetGroupRefs")
    List<AssetGroupRef> getMedicalEquipmentAssetGroupRefs();

    @GET
    @Path("/getRealPropertyEquipmentAssetGroupRefs")
    List<AssetGroupRef> getRealPropertyEquipmentAssetGroupRefs(@QueryParam("nomenclatureId") String nomenclatureId,
                                                               @QueryParam("facilityId") String facilityId);

    @GET
    @Path("/getAssetGroupById")
    AssetGroup getAssetGroupById(@QueryParam("assetGroupId") String assetGroupId);

    @GET
    @Path("/getAssetGroupRefById")
    AssetGroupRef getAssetGroupRefById(@QueryParam("assetGroupId") String assetGroupId);

    @POST
    @Path("/getAssetGroupSearchResults")
    SearchResult<AssetGroup> getAssetGroupSearchResults(SearchInput searchInput);

    @GET
    @Path("/getAssetGroupSearchEngine")
    ESearchEngine getAssetGroupSearchEngine();

    @POST
    @Path("/saveAssetGroup")
    AssetGroup saveAssetGroup(AssetGroup assetGroup);

    @POST
    @Path("/updateFacilityRefInAssetGroups")
    void updateFacilityRefInAssetGroups(FacilityRef facilityRef);

    @POST
    @Path("/updateInstallationRefsInAssetGroups")
    void updateInstallationRefsInAssetGroups(InstallationRef installationRef);

    @POST
    @Path("/updateInstallationSiteRefsInAssetGroups")
    void updateInstallationSiteRefsInAssetGroups(SiteRef installationSiteRef);

    @POST
    @Path("/updateNomenclatureRefInAssetGroups")
    void updateNomenclatureRefInAssetGroups(NomenclatureRef nomenclatureRef);

    @POST
    @Path("/updateOrganizationRefInAssetGroups")
    void updateOrganizationRefInAssetGroups(OrganizationRef organizationRef);

    @POST
    @Path("/deleteAssetGroupById")
    void deleteAssetGroupById(@QueryParam("assetGroupId") String assetGroupId);

    @GET
    @Path("/getAssetGroupsByFacilityId")
    List<AssetGroup> getAssetGroupsByFacilityId(@QueryParam("facilityId") String facilityId);

    @GET
    @Path("/getAssetGroupsByFacilityIdAndNomenclatureId")
    List<AssetGroup> getAssetGroupsByFacilityIdAndNomenclatureId(@QueryParam("facilityId") String facilityId, @QueryParam("nomenclatureId") String nomenclatureId);

    @POST
    @Path("/getAssetGroupCountByIndex")
    long getAssetGroupCountByUniqueIndex(AssetGroup assetGroup);
    
    @POST
    @Path("/syncFacilityManagedByNodeRef")
    int syncFacilityManagedByNodeRef(@NotNull @QueryParam("facilityId") String facilityId, @NotNull OrganizationRef organizationRef);
}
