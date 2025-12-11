import {Component, OnInit, OnDestroy, Input} from '@angular/core';
import {StateNavigationService} from 'app/services/state-navigation.service';
import {StateService} from '@uirouter/angular';
import {InvRecord} from '../../models/inv-record.model';
import {InventoryService} from '../../services/inventory.service';
import {LoggerService, NotificationService} from '@lc-services/*';
import {RouteConstants} from '@lc-constants/*';
import {Subject} from 'rxjs';
import {InvPackageUnit} from '../../models/inv-package-unit.model';

@Component({
  selector: 'lc-inv-location-item-details',
  templateUrl: './inv-location-item-details.component.html'
})
export class InvLocationItemDetailsComponent implements OnInit, OnDestroy {

  @Input()
  public locationItems: InvRecord[];
  public locationItemsCopy: InvRecord[] = [];

  public collapsed: boolean = false;
  public confirmingDelete: boolean = false;
  public locationItemSectionEditable: boolean = false;
  public loadingLocationItems = false;
  protected destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(private logger: LoggerService,
              public inventoryService: InventoryService,
              private navigationService: StateNavigationService,
              private stateService: StateService,
              private notificationService: NotificationService) {
  }

  public ngOnInit() {
    this.locationItems = [];
    this.locationItemsCopy = [];
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public goToDetailsGivenRow(row) {
    // this.logger.debug(`goToDetailsGivenRow - row = ${JSON.stringify(row)}`);

    this.inventoryService.setSelectedInventoryRecord(row);
    if (this.stateService.includes(RouteConstants.INVENTORY_MANAGEMENT.name)) {
      this.navigationService.navigateTo(RouteConstants.INVENTORY_REC_DETAILS_FROM_INVENTORY_MANAGEMENT);
    } else {
      this.navigationService.navigateTo(RouteConstants.INVENTORY_REC_DETAILS);
    }
  }

  public goToLocationItemEditMode() {
    this.locationItemsCopy = [];
    // this.logger.debug(`goToLocationItemEditMode() - this.locationItems = ${JSON.stringify(this.locationItems)}`);
    for (let i = 0; i < this.locationItems.length; i++) {
      const newLocationItem = new InvRecord();
      newLocationItem.itemRef.commodityType = this.locationItems[i].itemRef.commodityType;
      newLocationItem.itemRef.shortItemDescription = this.locationItems[i].itemRef.shortItemDescription;
      newLocationItem.itemRef.enterpriseProductIdentifier = this.locationItems[i].itemRef.enterpriseProductIdentifier;
      newLocationItem.movingAverageCost = this.locationItems[i].movingAverageCost;

      newLocationItem.unitOfInventory.name = this.locationItems[i].unitOfInventory.name;
      // newLocationItem.isCriticalItem = this.locationItems[i].isCriticalItem;
      // this.logger.debug(`goToLocationItemEditMode() - newLocationItem = ${JSON.stringify(newLocationItem)}`);
      this.locationItemsCopy.push(newLocationItem);
    }
    // this.logger.debug(`goToLocationItemEditMode() - this.locationItemsCopy = ${JSON.stringify(this.locationItemsCopy)}`);
    this.locationItemSectionEditable = true;
  }

  public saveLocationItemSection() {
    if (this.locationItemFormIsValid()) {
      this.save();
      this.locationItemSectionEditable = false;
    }
  }

  public save() {
    if (this.locationItemFormIsValid()) {
      this.notificationService.successMsg('The Storage Item Locations have been saved');
    }
  }

  public clearLocationItems() {
    this.locationItems = [];
  }

  public addLocationItem() {
    if (this.locationItems === undefined) {
      this.clearLocationItems();
    }
    if (this.locationItems.length === 0) {
      const newLocationItem = new InvRecord();
      this.locationItems.push(newLocationItem);
    } else {
      const newLocationItem = new InvRecord();
      this.locationItems.unshift(newLocationItem);
    }
    // this.verifyShippingAddressForm();
  }

  public removeLocationItem(itemToRemove: InvRecord) {
    this.locationItems.splice(this.locationItems.indexOf(itemToRemove), 1);
  }

  public saveLocationItems() {
    this.loadingLocationItems = true;
    this.save();
  }

  public cancelLocationItemEdit() {
    // restore previous values
    this.locationItems = [];
    // this.logger.debug(`cancelLocationItemEdit() - this.locationItemsCopy = ${JSON.stringify(this.locationItemsCopy)}`);
    for (let i = 0; i < this.locationItemsCopy.length; i++) {
      const newLocationItem = new InvRecord();

      newLocationItem.itemRef.commodityType = this.locationItemsCopy[i].itemRef.commodityType;
      newLocationItem.itemRef.shortItemDescription = this.locationItemsCopy[i].itemRef.shortItemDescription;
      newLocationItem.itemRef.enterpriseProductIdentifier = this.locationItemsCopy[i].itemRef.enterpriseProductIdentifier;
      newLocationItem.movingAverageCost = this.locationItemsCopy[i].movingAverageCost;
      newLocationItem.unitOfInventory.name = this.locationItemsCopy[i].unitOfInventory.name;
      // newLocationItem.isCriticalItem = this.locationItemsCopy[i].isCriticalItem;
      // this.logger.debug(`goToLocationItemEditMode() - newLocationItem = ${JSON.stringify(newLocationItem)}`);
      this.locationItems.push(newLocationItem);
    }
    // this.logger.debug(`goToLocationItemEditMode() - this.locationItems = ${JSON.stringify(this.locationItems)}`);
    this.locationItemSectionEditable = false;
  }

  public locationItemFormIsValid() {
    return true;
  }

  public verifyLocationItemForm() {
    return true;
  }

  public getUnit(packageUnit: InvPackageUnit): string {
    this.logger.debug('hitting getUnit........');
    return `${packageUnit.packageBase.packageUnit} of ${packageUnit.packageBase.qty}`;
  }

}

