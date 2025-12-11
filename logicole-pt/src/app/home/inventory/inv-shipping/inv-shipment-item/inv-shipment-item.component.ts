import {Component, OnInit} from '@angular/core';
import {InvShippingService} from '../services/inv-shipping.service';
import {InvShipmentItem} from '../models/inv-shipment-item.model';
import {NotificationService} from '@lc-services/*';

@Component({
  selector: 'lc-inv-shipment-item',
  templateUrl: './inv-shipment-item.component.html',
  styles: []
})
export class InvShipmentItemComponent implements OnInit {

  public shipmentItems: InvShipmentItem[];
  public shipmentItemsCopy: InvShipmentItem[] = [];

  public collapseShipmentItem: boolean = false;
  public confirmingDelete: boolean = false;
  public isShipmentItemFormEnabled: boolean = true;
  public shipmentItemSectionEditable: boolean = false;
  public loadingShipmentItems = false;

  constructor(private invShippingService: InvShippingService, private notificationService: NotificationService) {
  }

  public ngOnInit() {
    this.getShipmentItems();
  }

  private getShipmentItems(): void {
    this.shipmentItems = this.invShippingService.getShipmentItems();
    if (this.shipmentItems === null) {
      this.shipmentItems = [];
    }
  }

  public goToShipmentItemEditMode() {
    this.shipmentItemsCopy = [];
    // this.logger.debug(`goToShipmentItemEditMode() - this.shipmentItems = ${JSON.stringify(this.shipmentItems)}`);
    for (let i = 0; i < this.shipmentItems.length; i++) {
      const newShipmentItem = new InvShipmentItem();
      newShipmentItem.id = this.shipmentItems[i].id;
      newShipmentItem.itemId = this.shipmentItems[i].itemId;
      newShipmentItem.itemDescription = this.shipmentItems[i].itemDescription;
      newShipmentItem.quantity = this.shipmentItems[i].quantity;
      newShipmentItem.unitOfSale = this.shipmentItems[i].unitOfSale;
      newShipmentItem.documentNumber = this.shipmentItems[i].documentNumber;
      newShipmentItem.isHazardous = this.shipmentItems[i].isHazardous;
      newShipmentItem.requiresSignatureTally = this.shipmentItems[i].requiresSignatureTally;
      newShipmentItem.isRefrigerated = this.shipmentItems[i].isRefrigerated;
      newShipmentItem.isFrozen = this.shipmentItems[i].isFrozen;
      // this.logger.debug(`goToShipmentItemEditMode() - newShipmentItem = ${JSON.stringify(newShipmentItem)}`);
      this.shipmentItemsCopy.push(newShipmentItem);
    }
    // this.logger.debug(`goToShipmentItemEditMode() - this.shipmentItemsCopy = ${JSON.stringify(this.shipmentItemsCopy)}`);
    this.shipmentItemSectionEditable = true;
  }

  public saveShipmentItemSection() {
    if (this.shipmentItemFormIsValid()) {
      this.save();
      this.shipmentItemSectionEditable = false;
    }
  }

  public save() {
    if (this.shipmentItemFormIsValid()) {
      this.notificationService.successMsg('The Shipment Items have been saved');
    }
  }

  public clearShipmentItems() {
    this.shipmentItems = [];
  }

  public addShipmentItem() {
    if (this.shipmentItems === undefined) {
      this.clearShipmentItems();
    }
    if (this.shipmentItems.length === 0) {
      const newShipmentItem = new InvShipmentItem();
      this.shipmentItems.push(newShipmentItem);
    } else {
      const newShipmentItem = new InvShipmentItem();
      this.shipmentItems.unshift(newShipmentItem);
    }
    // this.verifyShippingAddressForm();
  }

  public removeShipmentItem(itemToRemove: InvShipmentItem) {
    this.shipmentItems.splice(this.shipmentItems.indexOf(itemToRemove), 1);
  }

  public saveShipmentItems() {
    this.loadingShipmentItems = true;
    this.save();
  }

  public cancelShipmentItemEdit() {
    // restore previous values
    this.shipmentItems = [];
    for (let i = 0; i < this.shipmentItemsCopy.length; i++) {
      const newShipmentItem = new InvShipmentItem();
      newShipmentItem.id = this.shipmentItemsCopy[i].id;
      newShipmentItem.itemId = this.shipmentItemsCopy[i].itemId;
      newShipmentItem.itemDescription = this.shipmentItemsCopy[i].itemDescription;
      newShipmentItem.quantity = this.shipmentItemsCopy[i].quantity;
      newShipmentItem.unitOfSale = this.shipmentItemsCopy[i].unitOfSale;
      newShipmentItem.documentNumber = this.shipmentItemsCopy[i].documentNumber;
      newShipmentItem.isHazardous = this.shipmentItemsCopy[i].isHazardous;
      newShipmentItem.requiresSignatureTally = this.shipmentItemsCopy[i].requiresSignatureTally;
      newShipmentItem.isRefrigerated = this.shipmentItemsCopy[i].isRefrigerated;
      newShipmentItem.isFrozen = this.shipmentItemsCopy[i].isFrozen;
      this.shipmentItems.push(newShipmentItem);
    }
    this.shipmentItemSectionEditable = false;
  }

  public shipmentItemFormIsValid() {
    return true;
  }

  public verifyShipmentItemForm() {
    return true;
  }
}
