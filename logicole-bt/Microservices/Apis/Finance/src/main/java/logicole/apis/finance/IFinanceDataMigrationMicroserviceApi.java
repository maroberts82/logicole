package logicole.apis.finance;

import logicole.common.api.IMicroserviceApi;
import logicole.common.datamodels.finance.referencedata.CommodityCodeRef;
import logicole.common.datamodels.finance.FundingNode;
import logicole.common.datamodels.finance.FundingNodeChild;
import logicole.common.datamodels.finance.FundingNodeRef;
import logicole.common.datamodels.finance.datamigration.CommodityCodeRefMigrationWrapper;
import logicole.common.datamodels.finance.datamigration.FundingNodeChildMigrationWrapper;
import logicole.common.datamodels.finance.datamigration.FundingNodeMigrationWrapper;
import logicole.common.datamodels.finance.datamigration.FundingSourceMigrationWrapper;
import logicole.common.datamodels.finance.fundingsource.FundingSource;

import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.core.MediaType;

@Path("/dataMigration")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public interface IFinanceDataMigrationMicroserviceApi extends IMicroserviceApi {

    @POST
    @Path("/convertFundingNode")
    FundingNode convertFundingNode(FundingNodeMigrationWrapper fundingNodeMigrationWrapper);

    @POST
    @Path("/convertFundingNodeChild")
    FundingNodeChild convertFundingNodeChild(FundingNodeChildMigrationWrapper childMigrationWrapper);

    @POST
    @Path("/convertFundingSource")
    FundingSource convertFundingSource(FundingSourceMigrationWrapper fundingSourceMigrationWrapper);

    @GET
    @Path("/getFundingNodeByMigrationKey")
    FundingNode getFundingNodeByMigrationKey(@QueryParam("migrationKey") String migrationKey);

    @GET
    @Path("/getExpenseCenterByMigrationId")
    FundingNodeRef getExpenseCenterByMigrationId(@QueryParam("migrationKey") String migrationKey);

    @POST
    @Path("/getCommodityCodeRef")
    CommodityCodeRef getCommodityCodeRef(@QueryParam("financialSystemId") String financialSystemId,
                                         CommodityCodeRefMigrationWrapper commodityCodeRefMigrationWrapper);
}
