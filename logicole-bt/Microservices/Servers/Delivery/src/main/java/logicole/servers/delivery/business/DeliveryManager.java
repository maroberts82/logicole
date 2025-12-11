package logicole.servers.delivery.business;

import logicole.common.datamodels.delivery.DeliveryList;
import logicole.common.datamodels.delivery.DeliveryListItem;
import logicole.common.datamodels.delivery.DueOut;
import logicole.common.datamodels.inventory.PickDetails;
import logicole.common.datamodels.inventory.PickList;
import logicole.common.datamodels.sale.fulfillment.AutomaticFulfillmentDTO;
import logicole.common.datamodels.sale.fulfillment.DueOutItemDetailDTO;
import logicole.common.datamodels.sale.fulfillment.FulfillmentHistory;
import logicole.common.general.util.DateUtil;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.business.BaseManager;
import logicole.servers.delivery.dao.DeliveryListDao;

import java.text.SimpleDateFormat;
import java.util.*;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;

@ApplicationScoped
public class DeliveryManager extends BaseManager {

    private static final String DATE_PATTERN = "yyyyMMdd";

    @Inject
    private DeliveryListDao deliveryListDao;

    @Inject
    private DueOutManager dueOutManager;
    @Inject
    private StringUtil stringUtil;
    @Inject
    private DateUtil dateUtil;

    public boolean generateDeliveryList(PickList pickList) {
        boolean deliveryListGenerated = false;
        //DeliveryList deliveryList;

        pickList.pickDetails.forEach(pickDetail -> {
            if (pickDetail.quantityPicked > 0) {
                String controlledItemCode = pickDetail.controlledInventoryItemCodeRef.code;
                Boolean isHazardous = pickDetail.isHazardous;
                Boolean isControlledItem = false;

                if( controlledItemCode != null && (controlledItemCode.equals("J") || controlledItemCode.equals("R") || controlledItemCode.equals("Q"))){
                    isControlledItem = true;
                }

                DeliveryList openDeliveryList = deliveryListDao.getLatestGeneratedDeliveryListByBuyer(pickList.buyerRef.id, pickList.inventorySystemId, isHazardous, isControlledItem, "Picklist" );
                DeliveryList deliveryList = new DeliveryList();

                if (Objects.isNull(openDeliveryList)) {
                    SimpleDateFormat formatter = new SimpleDateFormat(DATE_PATTERN);
                    String dateString = formatter.format(new Date());

                    deliveryList.deliveryListItems = new ArrayList<>();
                    deliveryList.buyerRef = pickList.buyerRef;
                    deliveryList.inventorySystemId = pickList.inventorySystemId;
                    deliveryList.status = "Generated";
                    deliveryList.source = "Picklist";
                    deliveryList.sellerName = pickList.sellerName;
                    deliveryList.shippingAddress = pickList.shippingAddress;
                    deliveryList.updateDate = new Date();
                    deliveryList.isControlledItem = isControlledItem;
                    deliveryList.isHazardous = isHazardous;
                    deliveryList.hazardCode = pickDetail.hazardCode;
                    deliveryList.controlledInventoryItemCodeRef = pickDetail.controlledInventoryItemCodeRef;
                    List<DeliveryList> lastDeliveryLists = deliveryListDao.getDeliveryListByDateInventorySystemId(deliveryList.inventorySystemId,
                            dateString, deliveryList.buyerRef.id);
                    if (!Objects.isNull(lastDeliveryLists) && !lastDeliveryLists.isEmpty()) {
                        DeliveryList lastDeliveryList = lastDeliveryLists.get(0); // will get the highest sequence number
                        deliveryList.sequence = lastDeliveryList.sequence + 1;
                    } else {
                        deliveryList.sequence = 1;
                    }

                    deliveryList.dateString = dateString;

                    deliveryList.name = this.getDeliveryTicketNumber(deliveryList.buyerRef.currentNodeRef.nodeIdentifier, dateString, deliveryList.sequence);
                } else{
                    deliveryList = openDeliveryList;
                }

                addDeliveryListItem(pickDetail, deliveryList);

                if (!deliveryList.deliveryListItems.isEmpty()) {
                    String id = deliveryList.getId();
                    if (Objects.isNull(id)) {
                        deliveryListDao.insert(deliveryList);
                    } else {
                        deliveryList.updateDate = new Date();
                        deliveryListDao.update(deliveryList);
                    }
                }
            }
        });
        deliveryListGenerated = true;

        return deliveryListGenerated;
    }

    public List<DeliveryList> generateBackOrderDeliveryList(AutomaticFulfillmentDTO automaticFulfillmentDTO) {
        DueOut firstDueOut = automaticFulfillmentDTO.getFirstDueOut();
        List<DeliveryList> deliveryLists = new ArrayList<>();

        if (Objects.isNull(firstDueOut)) {
            return null;
        }

        for (DueOutItemDetailDTO dueOutItemDetailDTO : automaticFulfillmentDTO.dueOutReceiptItemAssociation) {
            //Process BRS to dueouts until itemsReceivedQuantity > 0
            if (automaticFulfillmentDTO.itemsReceivedQuantity > 0) {

                String controlledItemCode = dueOutItemDetailDTO.controlledInventoryItemCodeRef.code;

                Boolean isHazardous = dueOutItemDetailDTO.isHazardous==null? false: dueOutItemDetailDTO.isHazardous;
                Boolean isControlledItem = false;

                if( controlledItemCode != null && (controlledItemCode.equals("J") || controlledItemCode.equals("R") || controlledItemCode.equals("Q"))){
                    isControlledItem = true;
                }

                //create new delivery list for BRS delivery list.
                DeliveryList deliveryList = deliveryListDao.getLatestGeneratedDeliveryListByBuyer(dueOutItemDetailDTO.dueOut.buyerRef.id,
                        dueOutItemDetailDTO.dueOut.inventorySystemId, isHazardous, isControlledItem, "Receipts" );


                if (Objects.isNull(deliveryList)) {
                    SimpleDateFormat formatter = new SimpleDateFormat(DATE_PATTERN);
                    String dateString = formatter.format(new Date());

                    deliveryList = new DeliveryList();
                    deliveryList.deliveryListItems = new ArrayList<>();
                    deliveryList.buyerRef = dueOutItemDetailDTO.dueOut.buyerRef;
                    deliveryList.inventorySystemId = dueOutItemDetailDTO.dueOut.inventorySystemId;
                    deliveryList.status = "Generated";
                    deliveryList.source = "Receipts";
                    deliveryList.sellerName = dueOutItemDetailDTO.dueOut.sellerRef.sellerName;
                    deliveryList.shippingAddress = automaticFulfillmentDTO.shippingAddress;

                    deliveryList.updateDate = new Date();
                    deliveryList.isControlledItem = isControlledItem;
                    deliveryList.isHazardous = isHazardous;
                    deliveryList.hazardCode = dueOutItemDetailDTO.hazardCode;
                    deliveryList.controlledInventoryItemCodeRef = dueOutItemDetailDTO.controlledInventoryItemCodeRef;

                    List<DeliveryList> lastDeliveryLists = deliveryListDao.getDeliveryListByDateInventorySystemId(deliveryList.inventorySystemId,
                            dateString, deliveryList.buyerRef.id);
                    if (!Objects.isNull(lastDeliveryLists) && !lastDeliveryLists.isEmpty()) {
                        DeliveryList lastDeliveryList = lastDeliveryLists.get(0); // will get the highest sequence number
                        deliveryList.sequence = lastDeliveryList.sequence + 1;
                    } else {
                        deliveryList.sequence = 1;
                    }

                    deliveryList.dateString = dateString;

                    deliveryList.name = this.getDeliveryTicketNumber(deliveryList.buyerRef.currentNodeRef.nodeIdentifier, dateString, deliveryList.sequence);

                }

                addBackOrderDeliveryListItem(dueOutItemDetailDTO, deliveryList, automaticFulfillmentDTO.itemsReceivedQuantity);

                if (!deliveryList.deliveryListItems.isEmpty()) {
                    String id = deliveryList.getId();
                    if (Objects.isNull(id)) {
                        deliveryListDao.insert(deliveryList);
                    } else {
                        deliveryList.updateDate = new Date();
                        deliveryListDao.update(deliveryList);
                    }
                }
                automaticFulfillmentDTO.itemsReceivedQuantity = automaticFulfillmentDTO.itemsReceivedQuantity - dueOutItemDetailDTO.dueOut.dueOutQuantity;
                deliveryLists.add(deliveryList);
            }
        }
        return deliveryLists;
    }

    private void addDeliveryListItem(PickDetails pickDetail, DeliveryList deliveryList) {
        if (pickDetail.quantityPicked > 0) {
            DeliveryListItem deliveryListItem = new DeliveryListItem();

            deliveryListItem.deliveryListItemIdentifier = stringUtil.getUUID();
            deliveryListItem.pickDetailId = pickDetail.pickDetailId;
            deliveryListItem.fulfillmentRefId = pickDetail.fulfillmentRefId;
            deliveryListItem.dueOutId = pickDetail.dueoutId;
            deliveryListItem.inventoryRecordId = pickDetail.inventoryRecordId;
            deliveryListItem.itemId = pickDetail.enterpriseProductIdentifier;
            deliveryListItem.itemDescription = pickDetail.itemDescription;
            deliveryListItem.location = pickDetail.locationName;
            deliveryListItem.quantityPicked = pickDetail.quantityPicked;
            deliveryListItem.fulfillmentPrice = pickDetail.fulfillmentPrice;
            deliveryListItem.unitOfFulfillment = pickDetail.unitOfFulfillment;
            deliveryListItem.unitOfFulfillmentQty = pickDetail.unitOfFulfillmentQty;
            deliveryListItem.lotNumber = pickDetail.lotNumber;
            deliveryListItem.manufacturerDate = pickDetail.manufacturerDate;
            deliveryListItem.expirationDate = pickDetail.expirationDate;
            deliveryListItem.revisedExpirationDate = pickDetail.revisedExpirationDate;
            // deliveryListItem from Receipt BRS will have 'Created' to update dueouts
            deliveryListItem.status ="Processed";
            if (!Objects.isNull(pickDetail.controlledInventoryItemCodeRef)) {
                deliveryListItem.controlledInventoryItemCode = pickDetail.controlledInventoryItemCodeRef.code;
            }
            deliveryListItem.hazmatCode = pickDetail.hazardCode;
            DueOut dueOut = dueOutManager.getDueOutById(pickDetail.dueoutId);
            if (!Objects.isNull(dueOut)) {
                deliveryListItem.quantityRequested = dueOut.queuedForPickQuantity < 0 ? 0 : dueOut.queuedForPickQuantity;
                deliveryListItem.backOrderQuantity = dueOut.backOrderQuantity < 0 ? 0 : dueOut.backOrderQuantity;
            }
            deliveryListItem.extendedPrice = pickDetail.fulfillmentPrice.multiply(pickDetail.quantityPicked);
            deliveryList.deliveryListItems.add(deliveryListItem);
        }
    }

    private void addBackOrderDeliveryListItem(DueOutItemDetailDTO dueOutItemDetailDTO , DeliveryList deliveryList, Integer receiptQty) {

        if (dueOutItemDetailDTO.dueOut.dueOutQuantity > 0) {
            DeliveryListItem deliveryListItem = new DeliveryListItem();

            deliveryListItem.deliveryListItemIdentifier = stringUtil.getUUID();
            deliveryListItem.fulfillmentRefId = dueOutItemDetailDTO.dueOut.fulfillmentRef.id;
            deliveryListItem.dueOutId = dueOutItemDetailDTO.dueOut.getId();
            deliveryListItem.documentNumber = dueOutItemDetailDTO.dueOut.documentNumber;
            deliveryListItem.itemId = dueOutItemDetailDTO.dueOut.enterpriseProductIdentifier;
            deliveryListItem.itemDescription = dueOutItemDetailDTO.dueOut.productDescription;
            //if itemsReceivedQuantity is greater than dueout qty - pickedqty is only the dueout qty.
            deliveryListItem.quantityPicked = receiptQty < dueOutItemDetailDTO.dueOut.dueOutQuantity ? receiptQty : dueOutItemDetailDTO.dueOut.dueOutQuantity;
            deliveryListItem.fulfillmentPrice = dueOutItemDetailDTO.dueOut.unitPrice;
            //deliveryListItem.unitOfFulfillment = dueOutItemDetailDTO.dueOut.packageUnit.packageBase.packageUnit;
            deliveryListItem.unitOfFulfillment = dueOutItemDetailDTO.dueOut.unitOfPackaging;
            deliveryListItem.unitOfFulfillmentQty = dueOutItemDetailDTO.dueOut.packageUnit.packageBase.qty;

            if (!Objects.isNull(dueOutItemDetailDTO.controlledInventoryItemCodeRef)) {
                deliveryListItem.controlledInventoryItemCode = dueOutItemDetailDTO.controlledInventoryItemCodeRef.code;
            }
            deliveryListItem.quantityRequested = dueOutItemDetailDTO.dueOut.queuedForPickQuantity;
            deliveryListItem.extendedPrice = dueOutItemDetailDTO.dueOut.unitPrice.multiply(deliveryListItem.quantityPicked);
            deliveryListItem.enterpriseProductIdentifier = dueOutItemDetailDTO.dueOut.enterpriseProductIdentifier;
            deliveryListItem.inventorySystemId = dueOutItemDetailDTO.dueOut.inventorySystemId;
            //receipt service sets to 'Processed' after updating dueouts.
            deliveryListItem.status ="Created";
            deliveryList.deliveryListItems.add(deliveryListItem);
        }
    }


    private String getDeliveryTicketNumber(String buyerName, String dateString, int sequenceNumber) {
        return "DL" + buyerName + dateString + String.format("%04d", sequenceNumber);
    }


    public List<DeliveryList> getGeneratedDeliveryListsByInventorySystemId(String inventorySystemId) {
        return deliveryListDao.getGeneratedDeliveryListsByInventorySystemId(inventorySystemId);
    }

    public List<DeliveryList> getProcessedDeliveryListsByInventorySystemId(String inventorySystemId) {
        Date todayMinus30days = dateUtil.manipulateDate(Calendar.DATE, -30);
        return deliveryListDao.getProcessedDeliveryListsByInventorySystemId(inventorySystemId, todayMinus30days);
    }

    public DeliveryList processDeliveryList(DeliveryList deliveryList) {
        deliveryList.deliveryListItems.forEach( deliveryListItem -> {
            deliveryListItem.backOrderQuantity = deliveryListItem.backOrderQuantity < 0 ? 0 : deliveryListItem.backOrderQuantity;
            deliveryListItem.quantityPicked = deliveryListItem.quantityPicked < 0 ? 0 : deliveryListItem.quantityPicked;
            deliveryListItem.quantityRequested = deliveryListItem.quantityRequested < 0 ? 0 : deliveryListItem.quantityRequested;
        });
        deliveryList = deliveryListDao.update(deliveryList);
        setProcessedStatus(deliveryList);
        finalizeDueOuts(deliveryList);
        return deliveryList;
    }

    public void setProcessedStatus(DeliveryList deliveryList) {
        DeliveryList processedDeliveryList = deliveryListDao.findById(deliveryList.getId());
        processedDeliveryList.updateDate = new Date();
        processedDeliveryList.status = "Processed";
        deliveryListDao.update(processedDeliveryList);
    }


    private void finalizeDueOuts(DeliveryList deliveryList) {
        deliveryList.deliveryListItems.forEach(deliveryListItem -> {
            DueOut dueOut = dueOutManager.getDueOutById(deliveryListItem.dueOutId);
            if ((null != dueOut) && dueOut.dueOutQuantity == 0) {
                dueOutManager.deleteDueOutById(dueOut.getId());
            }
        });
    }

    public DeliveryList getDeliveryListById(String deliveryListId) {
        return deliveryListDao.findById(deliveryListId);
    }

    public DeliveryList updateDeliveryListItem(String deliveryListId,String deliveryListItemIdentifier, String status){
        DeliveryList deliveryList = deliveryListDao.findById(deliveryListId);
        for (DeliveryListItem deliveryListItem: deliveryList.deliveryListItems) {
            if (deliveryListItem.deliveryListItemIdentifier.equals(deliveryListItemIdentifier)){
                deliveryListItem.status = status;
            }
        }
        return deliveryListDao.update(deliveryList);
    }
}
