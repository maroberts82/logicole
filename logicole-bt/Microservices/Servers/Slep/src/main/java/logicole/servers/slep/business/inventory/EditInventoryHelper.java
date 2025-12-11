package logicole.servers.slep.business.inventory;

import logicole.common.datamodels.slep.*;
import logicole.common.general.exception.ApplicationException;
import logicole.servers.slep.business.LotNumberManager;
import logicole.servers.slep.utils.ErrMsgStr;

import java.util.*;
import java.util.stream.Collectors;


class EditInventoryHelper {
	private LotNumberManager lotManager;
	
	private String currentUserFullName;
	private Date currentDate;
	private SlepInventory inventory;
	private Map<String, InventoryLotNumber> idInventoryMap;
	private boolean areLotNumbersValid;
	List<LotNumberIdentifier> addableLots;
	
	EditInventoryHelper(
			LotNumberManager lotManager,
			String currentUserFullName,
			List<InventoryLotNumber> newInventoryLotList
	) {
		this.currentUserFullName = currentUserFullName;
		currentDate = new Date();
		this.lotManager = lotManager;
		idInventoryMap = new HashMap<>();
		
		
		if ( newInventoryLotList==null || newInventoryLotList.isEmpty() ) {
			newInventoryLotList = new ArrayList<>(0);
			areLotNumbersValid = true;
			return;
		}
		
		Map<LotNumberIdentifier, InventoryLotNumber> identifierInventoryMap = new HashMap<>( newInventoryLotList.size() );
		for (InventoryLotNumber inventoryLot : newInventoryLotList) {
			LotNumberIdentifier identifier = new LotNumberIdentifier( inventoryLot.lotNumberInfo );
			identifierInventoryMap.put(identifier, inventoryLot);
		}
		
		List<SlepLotNumber> matchingLots = lotManager.getLotNumberListByLotNumberIdentifiers(
				new ArrayList<>(identifierInventoryMap.keySet()) );
		
		//if less matches are returned than what were supplied, then some lot identifiers must be invalid
		areLotNumbersValid = matchingLots.size()==newInventoryLotList.size();
		
		for (SlepLotNumber lot : matchingLots) {
			LotNumberIdentifier identifier = new LotNumberIdentifier(lot.slepCatalogRef.nsn, lot.lotNum);
			InventoryLotNumber inventoryLot = identifierInventoryMap.get(identifier);
			idInventoryMap.put(lot.getId(), inventoryLot);
		}
	}
	
	void updateLotNumbersOfInventory(SlepInventory existingInventory) throws ApplicationException {
		if (!areLotNumbersValid) {
			throw new ApplicationException(ErrMsgStr.STR_ERR_LOTNUMBER_NOT_EXISTS);
		}
		
		inventory = existingInventory;
		
		List<String> alreadyMatchedLots = deleteOrUpdateLotNumbersOfInventory();
		
		//remove already matched lots so that only lots that need added remain
		alreadyMatchedLots.stream().forEach(idInventoryMap::remove);

		addableLots = lotManager.getInventoriedLotNumberListExcludeIds(alreadyMatchedLots).stream()
									.map(LotNumberIdentifier::new)
									.collect(Collectors.toList());
		
		addLotNumbersToInventory();
	}
	
	/**
	 * Delete or Update existing lot numbers
	 * 
	 * @return List of ids that were checked for updating/deleting
	 */
	private List<String> deleteOrUpdateLotNumbersOfInventory() {
		List<InventoryLotNumber> inputLotNumbers = inventory.slepLotNumbers;
		
		if ( inputLotNumbers==null ) {
			inputLotNumbers = new ArrayList<>(0);
		}
		
		List<String> matchedLots = new ArrayList<>();
		List<InventoryLotNumber> removeList = new ArrayList<>();
		List<InventoryLotNumber> addList = new ArrayList<>();
		
		for ( InventoryLotNumber inventoryLot : inputLotNumbers ) {
			InventoryLotNumber inputLot = idInventoryMap.get( inventoryLot.id );
			matchedLots.add( inventoryLot.id );
			
			if ( inputLot==null || inputLot.ohQuantity==null || inputLot.ohQuantity < 1) {
				removeList.add(inventoryLot);
				continue;
			}
			
			if ( !isLotNumInfoEqualInventoryLotNumDO(inventoryLot, inputLot) ) {
				InventoryLotNumber newLot = new InventoryLotNumber(
													inventoryLot.id,
													inputLot.lotNumberInfo.slepCatalogRef.nsn,
													inputLot.lotNumberInfo.lotNum,
													inputLot.ohQuantity,
													inputLot.comment,
													currentUserFullName,
													currentDate);
				removeList.add(inventoryLot);
				addList.add(newLot);
			}
		}
		
		if ( !removeList.isEmpty() ) {
			inventory.removeLotNumbers(removeList);
		}
		
		if ( !addList.isEmpty() ) {
			inventory.addLotNumbers(addList);
		}
		
		return matchedLots;
	}
	
	private void addLotNumbersToInventory() throws ApplicationException {
		for ( Map.Entry<String,InventoryLotNumber> entry : idInventoryMap.entrySet() ) {
			String id = entry.getKey();
			InventoryLotNumber inventoryLot = entry.getValue();
			
			if ( !addableLots.contains( new LotNumberIdentifier(inventoryLot.lotNumberInfo)) ) {
				throw new ApplicationException(ErrMsgStr.STR_ERR_INVENTORY_LOTNUMBER_NOT_ADDABLE);
			}
			
			InventoryLotNumber newLot = new InventoryLotNumber(
												id,
												inventoryLot.lotNumberInfo.slepCatalogRef.nsn,
												inventoryLot.lotNumberInfo.lotNum,
												inventoryLot.ohQuantity,
												inventoryLot.comment,
												currentUserFullName,
												currentDate);
			inventory.addLotNumber(newLot);
		}
	}
	
	private boolean isLotNumInfoEqualInventoryLotNumDO(InventoryLotNumber a, InventoryLotNumber b) {
		if ( a.comment==null) {
			if (b.comment!=null) {
				return false;
			}
		} else if ( !a.comment.equals(b.comment) ) {
			return false;
		}
		
		if ( a.ohQuantity==null) {
			if(b.ohQuantity!=null) {
				return false;
			}
		} else if (!a.ohQuantity.equals( b.ohQuantity ) ) {
			return false;
		}
		
		return true;
	}
}
