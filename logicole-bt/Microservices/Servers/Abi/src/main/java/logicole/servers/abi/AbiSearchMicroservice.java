package logicole.servers.abi;

import logicole.apis.abi.IAbiSearchMicroserviceApi;
import logicole.common.datamodels.abi.BarcodeInformation;
import logicole.common.datamodels.abi.staging.SearchAbiInput;
import logicole.common.datamodels.search.request.DmlesSearchRequest;
import logicole.common.general.exception.ApplicationException;
import logicole.common.servers.servers.Microservice;
import logicole.servers.abi.business.search.AbiSearchManager;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.ws.rs.QueryParam;
import java.util.List;

@ApplicationScoped
public class AbiSearchMicroservice extends Microservice implements IAbiSearchMicroserviceApi {

    @Inject
    private AbiSearchManager abiSearchManager;

    public AbiSearchMicroservice() {
        super("ABi Search");
    }

    @PostConstruct
    @Override
    protected void postConstruct(){
        manager = abiSearchManager;
    }

    @Override
    public DmlesSearchRequest buildAbiSearchRequest(SearchAbiInput searchAbiInput) {
        return abiSearchManager.buildAbiSearchRequest(searchAbiInput);
    }

    @Override
    public String parseBarcodeSearchString(String barcodeString) throws ApplicationException {
        return abiSearchManager.parseBarcodeSearchString(barcodeString);
    }

    public BarcodeInformation parseBarcodeString(@QueryParam("barcodeString") String barcodeString) throws ApplicationException {
        return abiSearchManager.parseBarcodeString(barcodeString);
    }

    @Override
    public List<String> getCommodityTypes() {
        return abiSearchManager.getCommodityTypes();
    }

    @Override
    public List<String> getProductNouns() {
        return abiSearchManager.getProductNouns();
    }

    @Override
    public List<String> getProductTypes() {
        return abiSearchManager.getProductTypes();
    }

    @Override
    public List<String> getUnspscSegments() {
        return abiSearchManager.getUnspscSegments();
    }

}
