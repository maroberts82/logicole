package logicole.servers.asset.business;

import logicole.common.datamodels.asset.management.Asset;
import logicole.common.datamodels.asset.management.AssetRef;
import logicole.common.servers.business.BaseManager;
import logicole.servers.asset.dao.AssetParentDao;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.List;
import java.util.stream.Collectors;

@ApplicationScoped
public class AssetParentManager extends BaseManager {

    @Inject
    private AssetParentDao assetParentDao;

    public List<AssetRef> getParentManagedChildAssets(List<String> parentAssetIds, String facilityId) {
        List<Asset> assets = assetParentDao.findParentManagedChildAssets(parentAssetIds, facilityId);
        return assets.stream().map(Asset::getRef).collect(Collectors.toList());
    }
}
