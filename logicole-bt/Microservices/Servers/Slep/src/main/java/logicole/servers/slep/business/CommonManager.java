package logicole.servers.slep.business;

import logicole.common.datamodels.slep.*;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.exception.FatalProcessingException;
import logicole.common.general.exception.ValidationException;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.business.BaseManager;
import logicole.servers.slep.dao.CustomerDao;
import logicole.servers.slep.dao.LotStatusDao;
import logicole.servers.slep.dao.ManufacturerDao;
import logicole.servers.slep.utils.ErrMsgStr;
import logicole.servers.slep.utils.FilterUtil;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@ApplicationScoped
public class CommonManager extends BaseManager {

    @Inject
    private LotStatusDao lotStatusDao;
    @Inject
    private ManufacturerDao manufacturerDao;
    @Inject
    private CustomerDao customerDao;
    @Inject
    private SlepUserManager userManager;

    private Map<String, String> dodaacFilterMap = new HashMap<>();
    private Map<String, String> customerFilterMap = new HashMap<>();
    private List<SlepLotStatus> lotNumberStatusList = null;

    @PostConstruct
    public void start() {
        try {
            dodaacFilterMap = FilterUtil.createFilterMap(SlepDodaac.class);
            customerFilterMap = FilterUtil.createFilterMap(SlepCustomer.class);
            lotNumberStatusList = getLotNumberStatusList();
        } catch (ApplicationException e) {
            throw new FatalProcessingException("Error during start", e);
        }
    }

    protected List<SlepLotStatus> getLotNumberStatusList() {
        if (lotNumberStatusList == null || lotNumberStatusList.isEmpty()) {
            lotNumberStatusList = lotStatusDao.getLotStatuses();
        }
        return lotNumberStatusList;
    }

    public List<SlepLotStatus> getLotNumberStatusList(Boolean isFdaStatus) {
        if (isFdaStatus == null) {
            return getLotNumberStatusList();
        }
        return lotStatusDao.getLotStatusesByIsFdaStatus(isFdaStatus);
    }

    protected List<SlepLotStatus> getInventoryEligibleStatusList() {
        List<SlepLotStatus> statusList = lotStatusDao.getStatusListByInventoryEligibility(true);
        if (statusList == null) {
            return Collections.emptyList();
        }
        return statusList;
    }

    public List<String> getManufacturerList() {
        return manufacturerDao.getManufacturers();
    }

    public List<SlepCustomer> getCustomerList(APIFetchListFilter filter) {
        List<SlepCustomer> customerList = customerDao.getCustomers(filter);

        if (customerList == null) {
            return Collections.emptyList();
        }
        return customerList;
    }
	
	public boolean validateDodaacFilter(APIFetchListFilter filter) throws ValidationException {
	    return validateFilter(filter, dodaacFilterMap);
	}
	
	public boolean validateCustomerFilter(APIFetchListFilter filter) throws ValidationException {
	    return validateFilter(filter, customerFilterMap);
	}
	
	private boolean validateFilter(APIFetchListFilter filter, Map<String, String> filterMap) throws ValidationException {
	    if (filter==null) {
	        return true;
	    }
	    
	    return filter.validateInput(filterMap);
	}
	
	public void addManufacturer (String name) throws ApplicationException  {
		if ( StringUtil.isEmptyOrNull(name) ) {
    		throw new ValidationException("ManufacturerName cannot be empty");
		}
		
		if (  name.length() > LotNumberManager.LOTNUM_MANUFACTURE_MAX_SIZE ) {
	    	throw new ValidationException("ManufacturerName excceeds the maximum length: " + LotNumberManager.LOTNUM_MANUFACTURE_MAX_SIZE );
		}

		name = name.toUpperCase();
	
		// check if the same manufacuter exists
		if ( manufacturerDao.getManufacturerByName(name) != null ) {
			throw new ValidationException(ErrMsgStr.STR_ERR_MANUFACTURER_ALREADY_EXISTS);
		}
		SlepManufacturerName entity = new SlepManufacturerName();
		entity.setManufacturerName(name);
		
		manufacturerDao.addManufacturer(entity, getCurrentUser().fullName);
	}
}
