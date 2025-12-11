package logicole.servers.asset.business;

import logicole.common.datamodels.asset.minimumessentialcharacteristics.MinimumEssentialCharacteristics;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.ref.DataReferenceUpdate;
import logicole.servers.asset.dao.MinimumEssentialCharacteristicsDao;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.validation.constraints.NotNull;
import java.util.List;

@ApplicationScoped
public class MinimumEssentialCharacteristicsManager extends BaseAssetManager {

    @Inject
    private MinimumEssentialCharacteristicsDao minimumEssentialCharacteristicsDao;


    public List<MinimumEssentialCharacteristics> getAllMinimumEssentialCharacteristics(OrganizationRef currentNodeRef) {
        return minimumEssentialCharacteristicsDao.getAllMinimumEssentialCharacteristicsInScope(currentNodeRef);
    }

    public MinimumEssentialCharacteristics getMinimumEssentialCharacteristicById(String id) {
        return minimumEssentialCharacteristicsDao.findById(id);
    }

    public MinimumEssentialCharacteristics addMinimumEssentialCharacteristic(MinimumEssentialCharacteristics mec) {
        return minimumEssentialCharacteristicsDao.insert(mec);
    }

    public MinimumEssentialCharacteristics updateMinimumEssentialCharacteristic(MinimumEssentialCharacteristics mec) {
        return minimumEssentialCharacteristicsDao.update(mec);
    }

    public void deleteMinimumEssentialCharacteristic(String mecId) {
        MinimumEssentialCharacteristics persistedMec = minimumEssentialCharacteristicsDao.findById(mecId);
        if (persistedMec != null) {
            minimumEssentialCharacteristicsDao.delete(persistedMec);
        }
    }

    public MinimumEssentialCharacteristics getMinimumEssentialCharacteristicByJsn(@NotNull String jsn, OrganizationRef currentNodeRef) {
        return minimumEssentialCharacteristicsDao.findByJsn(jsn, currentNodeRef);
    }

    public List<MinimumEssentialCharacteristics> getMinimumEssentialCharacteristicsByDeviceCode(@NotNull String deviceCode, OrganizationRef currentNodeRef) {
        return minimumEssentialCharacteristicsDao.findByDeviceCode(deviceCode, currentNodeRef);
    }

    @Override
    public void processDataReferenceUpdate(DataReferenceUpdate dataReferenceUpdate) {
        int count;
        var refObjectName = dataReferenceUpdate.getRefObjectName();
        String id;

        switch (refObjectName) {
            case "OrganizationRef":
                var organizationRef = jsonUtil.tryDeserialize(dataReferenceUpdate.getObject(), OrganizationRef.class);
                id = organizationRef.getId();

                count = minimumEssentialCharacteristicsDao.updateOrgRefs(organizationRef);
                logger.info("Updated {} {} in {} MinimumEssentialCharacteristic(s)", refObjectName, id, count);

                break;
            default:
                logger.warn("no {} case found for switch to update data reference", refObjectName);
                break;
        }
    }
}
