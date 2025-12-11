import {Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {Subject} from 'rxjs';
import {StateNavigationService} from '../../../../services/state-navigation.service';
import {LcDataWrapperComponent, LcDataWrapperSettings} from '@lc-common-components';
import {CatalogSearchService} from '../../../order/catalog/catalog-search/services/catalog-search.service';
import {AssetReviewLocationsModel} from '../../models/asset-review-locations.model';
import {UtilService} from '../../../../services/util.service';
import {NotificationService} from '@lc-services/*';
import {takeUntil} from 'rxjs/operators';
import {InvRecord} from '../../../inventory/models/inv-record.model';
import {InventoryApiService} from '../../../inventory/services/inventory-api.service';
import {InvItemLocation} from '../../../inventory/models/inv-item-location.model';
import {AssemblageApiService} from '../../services/assemblage-api.service';
import {AssemblageItem} from '../../models/assemblage-item.model';
import {InventoryStorageLocationRef} from '../../../inventory/models/inventory-storage-location-ref.model';
import {InvItemStorage} from '../../../inventory/models/inv-item-storage.model';
import {AssemblageItemRef} from '../../models/assemblage-item-ref.model';
import {AssemblageBusinessEventInfo} from '../../models/assemblage-business-event-info.model';
import {BusinessEventTypeAssemblageEnum} from '../../constants/business-event-type-assemblage.enum';
import {AssemblageService} from '../../services/assemblage.service';
import {RouteAssemblageConstants} from '../../constants/route-assemblage.constants';

@Component({
  selector: 'lc-assemblage-asset-internal-transfer',
  templateUrl: './assemblage-asset-internal-transfer.component.html'
})
export class AssemblageAssetInternalTransferComponent implements OnInit, OnDestroy {
  public areResultsLoading: boolean = false;
  public minTransferQuantity: number = 1;
  public transferToLocation: InventoryStorageLocationRef;
  public displayAssemblageAssetReviewLocationDetails: AssetReviewLocationsModel [];

  @ViewChild('assemblageTransferToWrapper')
  public assemblageTransferWrapperToComponent: LcDataWrapperComponent;
  public assemblageTransferToWrapperSettings: LcDataWrapperSettings = {
    id: 'assemblageTransferToWrapper',
    title: 'Transfer To',
    dataFields: [
      {name: 'assemblageRef.identifier', label: 'Assemblage', filterable: false, sortable: false},
      {name: 'catalogRef.catalogItemIdentifier', label: 'Customer Item Identifier', filterable: false, sortable: false},
      {name: 'itemRef.enterpriseProductIdentifier', label: 'Enterprise Product Identifier', filterable: false, sortable: false},
      {name: 'itemRef.shortItemDescription', label: 'Item Description', filterable: false, sortable: false},
      {name: 'orderQuantity', label: 'Order Quantity', filterable: false, sortable: false},
      {name: 'catalogSearchService.inventoryStorageLocationRef', label: 'Location', filterable: false, sortable: false}
    ],
    headerButtons: []
  };

  @ViewChild('assemblageTransferWrapper')
  public assemblageTransferWrapperComponent: LcDataWrapperComponent;
  public assemblageTransferWrapperSettings: LcDataWrapperSettings = {
    id: 'assemblageTransferWrapper',
    title: 'Transfer From',
    dataFields: [
      {name: 'displayAssemblageAssetReviewLocationDetails.assemblage', label: 'Assemblage', filterable: false, sortable: false},
      {name: 'displayAssemblageAssetReviewLocationDetails.catalogItemIdentifier', label: 'Customer Item Identifier', filterable: false, sortable: false},
      {name: 'displayAssemblageAssetReviewLocationDetails.enterpriseProductIdentifier', label: 'Enterprise Product Identifier', filterable: false, sortable: false},
      {name: 'displayAssemblageAssetReviewLocationDetails.itemDescription', label: 'Item Description', filterable: false, sortable: false},
      {name: 'displayAssemblageAssetReviewLocationDetails.location', label: 'Location', filterable: false, sortable: false},
      {name: 'displayAssemblageAssetReviewLocationDetails.stratificationRef.name', label: 'Stratification', filterable: false, sortable: false},
      {name: 'displayAssemblageAssetReviewLocationDetails.lotNumber', label: 'Lot Number', filterable: false, sortable: false},
      {name: 'displayAssemblageAssetReviewLocationDetails.manufacturerName', label: 'Manufacturer Name', filterable: false, sortable: false},
      {name: 'displayAssemblageAssetReviewLocationDetails.expiredDate', label: 'Expired Date', filterable: false, sortable: false},
      {name: 'displayAssemblageAssetReviewLocationDetails.quantityAllowed', label: 'Allow Quantity', filterable: false, sortable: false},
      {name: 'displayAssemblageAssetReviewLocationDetails.onHandQuantity', label: 'On Hand Quantity', filterable: false, sortable: false},
      {name: 'displayAssemblageAssetReviewLocationDetails.transferQuantity', label: 'Transfer Quantity', filterable: false, sortable: false}
    ],
    headerButtons: []
  };

  private destroy$: Subject<boolean> = new Subject<boolean>();
  constructor(private stateNavigationService: StateNavigationService,
              public utilService: UtilService,
              public notificationService: NotificationService,
              public inventoryApiService: InventoryApiService,
              public assemblageApiService: AssemblageApiService,
              public assemblageService: AssemblageService,
              public catalogSearchService: CatalogSearchService) { }

  public ngOnInit() {}

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public goBack(): void {
    this.stateNavigationService.back();
  }

  public saveTransfer(): void {
    if (this.validateTransferData()) {
      this.inventoryApiService.getInventoryRecordByAssemblageAndItem(this.catalogSearchService.selectedNonCatalogSearchItem.assemblageRef.id, this.catalogSearchService.selectedNonCatalogSearchItem.item.id)
        .pipe(takeUntil(this.destroy$))
        .subscribe((inventoryRecord: InvRecord) => {
          if (inventoryRecord === null) {
            this.assemblageApiService.getAssemblageItemById(this.catalogSearchService.selectedNonCatalogSearchItem.assemblageItemId)
              .pipe(takeUntil(this.destroy$))
              .subscribe((item: AssemblageItem) => {
                this.saveInventoryRecordsForTransfer(this.buildNewInventoryRecordForTransferTo(item));
              });
          } else {
            this.saveInventoryRecordsForTransfer(inventoryRecord);
          }
        });
    }
  }

  private saveInventoryRecordsForTransfer(inventoryRecord: InvRecord) {
    for (let newLocation of this.catalogSearchService.displayAssemblageAssetReviewLocationDetails) {
      if (newLocation.transferQuantity > 0) {
        let itemStorage = new InvItemStorage()
        let itemLocation = new InvItemLocation();
        itemStorage.onHandQty = newLocation.transferQuantity;
        itemStorage.stratificationRef = newLocation.stratificationRef;
        itemStorage.incompleteFlag = true;
        itemStorage.lotNumber = newLocation.lotNumber;
        itemStorage.manufacturerName = newLocation.manufacturerName;
        itemStorage.manufacturerDate = newLocation.manufacturerDate;
        itemStorage.expirationDate = newLocation.expiredDate;
        itemStorage.revisedExpirationDate = newLocation.revisedExpiredDate;
        itemStorage.authorityForExtension = newLocation.authorityForExtension;
        itemStorage.emergencyUseAuthorization = newLocation.emergencyUseAuthorization;
        itemLocation.locationRef = this.transferToLocation;
        itemLocation.itemStorage.push(itemStorage);
        inventoryRecord.itemLocations.push(itemLocation);
      }
    }
    this.inventoryApiService.saveInventoryRecordForAssemblage(inventoryRecord)
     .pipe(takeUntil(this.destroy$))
     .subscribe((record) => {
       let total: number = 0;
       this.catalogSearchService.displayAssemblageAssetReviewLocationDetails.forEach(location => total += location.transferQuantity);
       this.saveBusinessEventHistory(inventoryRecord.assemblageRef.id, inventoryRecord, BusinessEventTypeAssemblageEnum.INVENTORY_GAIN, total);
        let invRecordUpdates: Array<InvRecord> = [];
        for (let ir of this.catalogSearchService.selectedNonCatalogSearchItem.inventoryRecords) {
          let updateRecord: boolean = false;
          for (let il of ir.itemLocations) {
            let model = this.catalogSearchService.displayAssemblageAssetReviewLocationDetails.find(m => m.inventoryRecordId=== ir.id && m.itemLocationIdentifier === il.itemLocationIdentifier)
            if (!this.utilService.isNullOrUndefined(model) && model.transferQuantity > 0) {
              il.itemStorage[0].onHandQty = il.itemStorage[0].onHandQty - model.transferQuantity;
              updateRecord = true;
            }
          }
          if (updateRecord) {
            invRecordUpdates.push(ir);
            let t: number = 0;
            ir.itemLocations.forEach(location => t += location.itemStorage[0].onHandQty);
            this.saveBusinessEventHistory(ir.assemblageRef.id, ir, BusinessEventTypeAssemblageEnum.INVENTORY_LOSS, t);
          }
        }
       this.inventoryApiService.updateInventoryRecords(invRecordUpdates)
         .pipe(takeUntil(this.destroy$))
         .subscribe((results) => {
           this.notificationService.successMsg(`The items have been transferred.`);

           this.stateNavigationService.navigateToStateWithDataParameters(RouteAssemblageConstants.ASSEMBLAGE_DETAILS, {
              id: this.catalogSearchService.selectedNonCatalogSearchItem.assemblageRef.id,
              activeTab: 'Replenishment'
           }, true);

         });
     });
  }

  private buildNewInventoryRecordForTransferTo(item: AssemblageItem): InvRecord {
    let inventoryRecord = new InvRecord()
    inventoryRecord.catalogRef = item.catalogRef
    inventoryRecord.itemLocations = new Array<InvItemLocation>();
    inventoryRecord.itemRef = item.itemRef;
    inventoryRecord.assemblageRef = item.assemblageRef;
    const assemblageItemRef = new AssemblageItemRef();
    assemblageItemRef.id = item.id;
    assemblageItemRef.minimumQuantityAllowance = item.minimumQuantityAllowance;
    assemblageItemRef.isCommingled = item.isCommingled;
    inventoryRecord.assemblageItemRef = assemblageItemRef;
    return inventoryRecord;
  }

  private validateTransferData(): boolean {
    let valid = true;
    if (this.utilService.isNullOrUndefined(this.transferToLocation) || this.utilService.isNullOrUndefined(this.transferToLocation.id)) {
      this.notificationService.errorMsg('The Transfer To Location is required.');
      valid = false;
    }
    let total: number = 0;
    this.catalogSearchService.displayAssemblageAssetReviewLocationDetails.forEach(location => {
      if (location.transferQuantity !== 0 && location.transferQuantity !== null && location.transferQuantity < this.minTransferQuantity) {
        this.notificationService.errorMsg('For Assemblage ' + location.assemblage + ', Location ' + location.location + ', the transfer quantity cannot be less than ' + this.minTransferQuantity + '.');
        valid = false;
      } else {
        total += location.transferQuantity;
        if (location.transferQuantity > 0 && location.transferQuantity > location.onHandQuantity) {
          this.notificationService.errorMsg('For Assemblage ' + location.assemblage + ', Location ' + location.location
            + ', the transfer quantity of ' + location.transferQuantity + ' must be less than the On Hand Quantity of ' + location.onHandQuantity + '.');
          valid = false;
        }
      }
    });
    if (total === 0 && valid) {
      this.notificationService.errorMsg('The total Transfer Quantity must be greater than 0.');
      valid = false;
    }
    return valid;
  }

  public saveBusinessEventHistory(assemblageId: string, inventoryRecord: InvRecord, businessEventType: string, quantity: number): void {
    let assemblageBusinessEventInfo: AssemblageBusinessEventInfo = new AssemblageBusinessEventInfo();
    this.assemblageApiService.getAssemblageById(assemblageId)
      .pipe(takeUntil(this.destroy$))
      .subscribe(currentAssemblage => {
        if(currentAssemblage) {
          assemblageBusinessEventInfo = this.assemblageService.buildBusinessEventHistory(currentAssemblage, inventoryRecord, businessEventType,
            quantity, '', '', '', '');
          this.assemblageApiService.saveBusinessEventHistory(assemblageBusinessEventInfo)
            .pipe(takeUntil(this.destroy$))
            .subscribe(() => {});
        }
      });
  }

  public assemblageTransferDataDisplayUpdated(data: any): void {
    if (data) {
      this.displayAssemblageAssetReviewLocationDetails = data.length ? data : [];
    }
  }

  public trackActiveAssemblageTransferSectionSummary(index: number, item: any): string {
    return item.id;
  }
}
