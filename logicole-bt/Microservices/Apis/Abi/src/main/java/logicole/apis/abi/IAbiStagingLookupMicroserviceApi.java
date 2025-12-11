package logicole.apis.abi;

import logicole.common.api.IMicroserviceApi;
import logicole.common.datamodels.abi.CriticalItemCategoryRef;
import logicole.common.datamodels.abi.PackageUnit;
import logicole.common.datamodels.abi.staging.CommodityClass;

import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import java.util.List;

@Path("/staging/lookup")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public interface IAbiStagingLookupMicroserviceApi extends IMicroserviceApi {

    @GET
    @Path("/getEnterpriseProductIdentifierTypeList")
    List<String> getEnterpriseProductIdentifierTypeList();

    @GET
    @Path("/getPackageUnitList")
    List<PackageUnit> getPackageUnitList();

    @GET
    @Path("/getProductStatusList")
    List<String> getProductStatusList();

    @GET
    @Path("/getDisposableReusableList")
    List<String> getDisposableReusableList();

    @GET
    @Path("/getSterileNonSterileList")
    List<String> getSterileNonSterileList();

    @GET
    @Path("/getHazardCodeList")
    List<String> getHazardCodeList();

    @GET
    @Path("/getLatexCodeList")
    List<String> getLatexCodeList();

    @GET
    @Path("/getGenderList")
    List<String> getGenderList();

    @GET
    @Path("/getBrandGenericList")
    List<String> getBrandGenericList();

    @GET
    @Path("/getDeaCodeList")
    List<String> getDeaCodeList();

    @GET
    @Path("/getDosageFormList")
    List<String> getDosageFormList();

    @GET
    @Path("/getDrugCategoryCodeList")
    List<String> getDrugCategoryCodeList();

    @GET
    @Path("/getDocumentTypeList")
    List<String> getDocumentTypeList();

    @GET
    @Path("/getCommodityTypeList")
    List<String> getCommodityTypeList();

    @GET
    @Path("/getCommodityClassList")
    List<CommodityClass> getCommodityClassList(@QueryParam("militaryServiceCode") String militaryServiceCode);

    @GET
    @Path("/getGudidIdentifierTypeList")
    List<String> getGudidIdentifierTypeList();

    @GET
    @Path("/getNetContentTextList")
    List<String> getNetContentTextList();

    @GET
    @Path("/getManufacturerTypeaheadList")
    List<String> getManufacturerTypeaheadList();

    @GET
    @Path("/getProductNounList")
    List<String> getProductNounList();

    @GET
    @Path("/getProductTypeList")
    List<String> getProductTypeList();

    @GET
    @Path("/getCriticalItemCategoryList")
    List<CriticalItemCategoryRef> getCriticalItemCategoryList();
}
