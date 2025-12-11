package logicole.apis.system;

import logicole.common.api.IConfigurationMicroserviceApi;
import logicole.common.datamodels.VersionInformation;
import logicole.common.datamodels.notification.EmailMessage;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.system.*;
import logicole.common.datamodels.system.frequency.Frequency;
import logicole.common.datamodels.system.frequency.FrequencyRef;

import javax.validation.constraints.NotNull;
import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import java.util.List;
import java.util.Map;

@Path("/system")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public interface ISystemMicroserviceApi extends IConfigurationMicroserviceApi {

    @GET
    @Path("/getNewUniqueFinanceId")
    NewIdValue getNextUniqueId(@QueryParam("uniqueIdType") EUniqueIdType uniqueIdType);

    @GET
    @Path("/getDatabaseVersionInformation")
    VersionInformation getDatabaseVersionInformation();

    @GET
    @Path("/getTestEmailMessage")
    EmailMessage getTestEmailMessage(@QueryParam("emailId") String emailId);

    @GET
    @Path("/getInitializationRoutines")
    Map<String, InitializationRoutine> getInitializationRoutines();

    @POST
    @Path("/recordInitializationResults")
    void recordInitializationResults(List<InitializationRoutine> initializationRoutines);

    @GET
    @Path("/getAllAuthoritativeSources")
    List<AuthoritativeSource> getAllAuthoritativeSources();

    @GET
    @Path("/getAllAuthoritativeSourceRefs")
    List<AuthoritativeSourceRef> getAllAuthoritativeSourceRefs();

    @GET
    @Path("/getAuthoritativeSourceById")
    AuthoritativeSource getAuthoritativeSourceById(@NotNull @QueryParam("id") String id);

    @GET
    @Path("/getAuthoritativeSourceRefById")
    AuthoritativeSourceRef getAuthoritativeSourceRefById(@NotNull @QueryParam("id") String id);

    @GET
    @Path("/getAuthoritativeSourceByCode")
    AuthoritativeSource getAuthoritativeSourceByCode(@NotNull @QueryParam("code") String code);

    @GET
    @Path("/getAuthoritativeSourceRefByCode")
    AuthoritativeSourceRef getAuthoritativeSourceRefByCode(@NotNull @QueryParam("code") String code);

    @GET
    @Path("/updateAuthoritativeSourceName")
    AuthoritativeSource updateAuthoritativeSourceName(@NotNull @QueryParam("id") String id,
                                                      @NotNull @QueryParam("name") String name);

    @GET
    @Path("/addDataCategoryToAuthoritativeSource")
    AuthoritativeSource addDataCategoryToAuthoritativeSource(@NotNull @QueryParam("id") String id,
                                                             @NotNull @QueryParam("dataCategory") String dataCategory);

    @GET
    @Path("/removeDataCategoryFromAuthoritativeSource")
    AuthoritativeSource removeDataCategoryFromAuthoritativeSource(@NotNull @QueryParam("id") String id,
                                                                  @NotNull @QueryParam("dataCategory") String dataCategory);

    @POST
    @Path("/updateAuthoritativeSourceScopeNodeRefs")
    AuthoritativeSource updateAuthoritativeSourceScopeNodeRefs(@NotNull @QueryParam("id") String id,
                                                               List<OrganizationRef> scopeNodeRefs);

    @GET
    @Path("/deleteAuthoritativeSource")
    void deleteAuthoritativeSource(@NotNull @QueryParam("id") String id);

    @POST
    @Path("/addFrequency")
    Frequency addFrequency(Frequency frequency);

    @POST
    @Path("/updateFrequency")
    Frequency updateFrequency(Frequency frequency);

    @POST
    @Path("/deleteFrequency")
    void deleteFrequency(Frequency frequency);

    @GET
    @Path("/deleteFrequencyById")
    void deleteFrequencyById(@NotNull @QueryParam("frequencyId") String frequencyId);

    @GET
    @Path("/getAllFrequencyRefs")
    List<FrequencyRef> getAllFrequencyRefs();

    @GET
    @Path("/getFrequencyById")
    Frequency getFrequencyById(@NotNull @QueryParam("id") String id);

    @GET
    @Path("/getFrequencyByName")
    Frequency getFrequencyByName(@NotNull @QueryParam("frequency") String frequency);

    @POST
    @Path("/loadFrequency")
    void loadFrequency(Frequency frequency);

    @POST
    @Path("/loadAuthoritativeSource")
    void loadAuthoritativeSource(AuthoritativeSource authoritativeSource);

    @GET
    @Path("/updateEnumCollections")
    void updateEnumCollections();

}
