import {Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {LoggerService} from '@lc-logger-service';
import {StateNavigationService} from '../../../../../services/state-navigation.service';
import {AssetService} from '../../services/asset.service';
import {AssetManagementBulkUpdateService} from '../../services/asset-management-bulk-update.service';
import {RouteConstants} from '../../../../../constants';
import {Subject} from 'rxjs';
import {Asset} from '../../models/asset.model';
import {takeUntil, tap} from 'rxjs/operators';
import {CustomFieldValue} from '../../../../../models/custom-field-value.model';
import {BusinessContactsApiService} from '../../../../utilities/business-contacts/services/business-contacts-api-service';

@Component({
  selector: 'equipment-record-bulk-update-confirm',
  templateUrl: './bulk-update-confirm.component.html',
  styles: []
})
export class BulkUpdateConfirmComponent implements OnInit, OnDestroy {
  private destroy$: Subject<boolean> = new Subject<boolean>();

  public isLoadingAssets: boolean = true;
  public assets: Array<Asset> = [];
  public assetsList: any[] = [];
  public customFieldsMapList: Array<Map<string, CustomFieldValue>> = [];

  public selectedFieldsTitle: string = 'Selected Fields for Bulk Update';
  public selectedEquipmentTitle: string = 'Selected Equipment for Bulk Update';

  constructor(private logger: LoggerService,
              private navigationService: StateNavigationService,
              public assetService: AssetService,
              public businessContactsService: BusinessContactsApiService,
              public assetManagementBulkUpdateService: AssetManagementBulkUpdateService) { }

  public ngOnInit() {
    if (!this.assetManagementBulkUpdateService.hasSelectedAssets()) {
      this.navigationService.navigateTo(RouteConstants.EQUIPMENT_RECORDS);
    }
    this.getSelectedAssets();
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public goBack() {
    this.navigationService.back();
  }

  private getSelectedAssets(): void {
    this.isLoadingAssets = true;
    const assetIds: Array<string> = this.assetManagementBulkUpdateService.getSelectedAssetIds();
    this.assetManagementBulkUpdateService.getAssetsByAssetIds(assetIds).pipe(
      tap(_ => this.isLoadingAssets = false),
      takeUntil(this.destroy$)
    ).subscribe(results => {
      this.assets = results || [];

      if (this.assetManagementBulkUpdateService.selectedBulkUpdateType === this.assetManagementBulkUpdateService.WARRANTY_INFORMATION_TYPE) {
        this.assetsList = [];
        this.assets.forEach((asset, i) => {
          let contractPoc;
          let vendorContactId;

          if (asset.acquisitionInformation) {
            contractPoc = asset.acquisitionInformation.contractPoc;
            vendorContactId = asset.acquisitionInformation.vendorContactId;
            if (vendorContactId) {
              this.businessContactsService.getBusinessContactById(vendorContactId)
                .pipe(takeUntil(this.destroy$))
                .subscribe(businessContact => {
                  asset['vendorName'] = businessContact.name;
                  const contact = businessContact.contacts.find(el => el.contactId === contractPoc);
                  asset['contact'] = contact.lastName + ', ' + contact.firstName;
                });
            } else {
              asset['vendorName'] = '';
              asset['contact'] = '';
            }
          }
          this.assetsList.push(asset);
        });
        this.assetsList.sort((x, y) => {
          return (x.identifier < y.identifier) ? -1 : 1;
          return 0;
        });
      }

      if (this.assetManagementBulkUpdateService.selectedBulkUpdateType === this.assetManagementBulkUpdateService.CUSTOM_FIELDS_TYPE) {
        this.assets.forEach(asset => {
          const customFieldsMap: Map<string, CustomFieldValue> = new Map();
          asset.customFieldValues.forEach(field => {
            customFieldsMap.set(field.customFieldRef.label, field);
          });
          this.customFieldsMapList.push(customFieldsMap);
        });
      }
      if (this.assetManagementBulkUpdateService.selectedBulkUpdateType === this.assetManagementBulkUpdateService.SPACE_ROOMS_TYPE) {
        this.assets = this.assets.map(asset => {
          asset.spaceRefList = asset.spaceRefList.map(spaceRef => {
            return {
              ...spaceRef,
              roomNameNumber: Array.of(spaceRef.identifier, spaceRef.localName).join(' - ')
            };
          });
          return asset;
        });
      }
    });
  }

}
