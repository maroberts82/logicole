package logicole.servers.abi.business.staging.business;

import logicole.common.servers.business.BaseManager;
import logicole.servers.abi.dao.packageunit.PackageUnitDao;
import logicole.servers.abi.dao.staging.MmcNsnMapDao;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;

@ApplicationScoped
public class PackagingManager extends BaseManager {

    @Inject
    private MmcNsnMapDao mmcNsnMapDao;
    @Inject
    private PackageUnitDao packageUnitDao;
    @Inject
    private PackagingNsnManager packagingNsnManager;






}
