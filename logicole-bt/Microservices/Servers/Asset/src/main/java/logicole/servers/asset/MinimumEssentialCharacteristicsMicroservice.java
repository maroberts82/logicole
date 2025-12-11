package logicole.servers.asset;

import logicole.apis.asset.IMinimumEssentialCharacteristicsMicroserviceApi;
import logicole.common.datamodels.asset.minimumessentialcharacteristics.MinimumEssentialCharacteristics;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.servers.servers.Microservice;
import logicole.servers.asset.business.MinimumEssentialCharacteristicsManager;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.validation.constraints.NotNull;
import java.util.List;

@ApplicationScoped
public class MinimumEssentialCharacteristicsMicroservice extends Microservice implements IMinimumEssentialCharacteristicsMicroserviceApi {

    @Inject
    private MinimumEssentialCharacteristicsManager minimumEssentialCharacteristicsManager;

    public MinimumEssentialCharacteristicsMicroservice() {
        super("Minimum Essential Characteristics");
    }

    @Override
    @PostConstruct
    protected void postConstruct() {
        manager = minimumEssentialCharacteristicsManager;
    }

    @Override
    public List<MinimumEssentialCharacteristics> getAllMinimumEssentialCharacteristics(OrganizationRef currentNodeRef) {
        return minimumEssentialCharacteristicsManager.getAllMinimumEssentialCharacteristics(currentNodeRef);
    }

    @Override
    public MinimumEssentialCharacteristics getMinimumEssentialCharacteristicById(String id) {
        return minimumEssentialCharacteristicsManager.getMinimumEssentialCharacteristicById(id);
    }

    @Override
    public MinimumEssentialCharacteristics addMinimumEssentialCharacteristic(MinimumEssentialCharacteristics mec) {
        return minimumEssentialCharacteristicsManager.addMinimumEssentialCharacteristic(mec);
    }

    @Override
    public MinimumEssentialCharacteristics updateMinimumEssentialCharacteristic(MinimumEssentialCharacteristics mec) {
        return minimumEssentialCharacteristicsManager.updateMinimumEssentialCharacteristic(mec);
    }

    @Override
    public void deleteMinimumEssentialCharacteristic(String mecId) {
        minimumEssentialCharacteristicsManager.deleteMinimumEssentialCharacteristic(mecId);
    }

    @Override
    public MinimumEssentialCharacteristics getMinimumEssentialCharacteristicByJsn(@NotNull String jsn, OrganizationRef currentNodeRef) {
        return minimumEssentialCharacteristicsManager.getMinimumEssentialCharacteristicByJsn(jsn, currentNodeRef);
    }

    @Override
    public List<MinimumEssentialCharacteristics> getMinimumEssentialCharacteristicsByDeviceCode(@NotNull String deviceCode, OrganizationRef currentNodeRef) {
        return minimumEssentialCharacteristicsManager.getMinimumEssentialCharacteristicsByDeviceCode(deviceCode, currentNodeRef);
    }
}
