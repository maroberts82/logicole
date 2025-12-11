import {AfterContentChecked, Component, Input, OnInit} from '@angular/core';
import {ItemService} from 'app/home/catalog/item-management/services/item.service';
import {UtilService} from '../../../../../services/util.service';
import {NotificationService} from '@lc-services/*';
import {AbiCatalogRecord} from '../../../ehr/ehr-item-sync/models/abi-catalog-record.model';


@Component({
  selector: 'lc-abi-enterprise-product-identifier',
  templateUrl: './abi-enterprise-product-identifier.component.html'
})
export class AbiEnterpriseProductIdentifierComponent implements OnInit, AfterContentChecked {

  @Input()
  public enterpriseProductIdentifierId: string;
  @Input()
  public abiCatalogRecordModel: any = new AbiCatalogRecord();
  @Input()
  public isRequired: boolean = true;

  private init: boolean = true;

  private NDC = 'NDC';
  private PROVISIONAL = 'Provisional';

  constructor(private itemService: ItemService, private utilService: UtilService, private notificationService: NotificationService) {
  }

  public ngOnInit() {
    if (!this.utilService.isNullOrUndefined(this.abiCatalogRecordModel) &&
      ((this.utilService.isNullOrUndefined(this.abiCatalogRecordModel.enterpriseProductIdentifier) ||
        (!this.utilService.isNullOrUndefined(this.abiCatalogRecordModel.enterpriseProductIdentifier) &&
          this.utilService.isNullOrEmpty(this.abiCatalogRecordModel.enterpriseProductIdentifier.trim())
        )))
    ) {
      this.onApplySuggestedTextClicked();
    }
  }

  public ngAfterContentChecked(): void {

  }

  public onApplySuggestedTextClicked(): void {

    if (!this.utilService.isNullOrEmpty(this.abiCatalogRecordModel.ndc)) {
      this.abiCatalogRecordModel.enterpriseProductIdentifier = this.abiCatalogRecordModel.ndc.toUpperCase();
      this.abiCatalogRecordModel.enterpriseProductIdentifierType = this.NDC;
    } else if (!this.utilService.isNullOrEmpty(this.abiCatalogRecordModel.manufacturer) && !(this.utilService.isNullOrEmpty(this.abiCatalogRecordModel.manufacturerCatalogNumber))) {
      this.setSuggestedProvisionalEPI();
      this.abiCatalogRecordModel.enterpriseProductIdentifierType = this.PROVISIONAL;
    } else {
      if (this.init) {
        this.init = false;
      } else {
        this.notificationService.warningMsg('Either NDC or Manufacturer Name and Catalog Number is required to generate an Enterprise Product Identifier');
      }
    }
  }

  public setSuggestedProvisionalEPI(): void {
    this.itemService.getProvisionalEPI(this.abiCatalogRecordModel.manufacturer, this.abiCatalogRecordModel.manufacturerCatalogNumber).subscribe(data => {
      return this.abiCatalogRecordModel.enterpriseProductIdentifier = data;
    });
  }
}
