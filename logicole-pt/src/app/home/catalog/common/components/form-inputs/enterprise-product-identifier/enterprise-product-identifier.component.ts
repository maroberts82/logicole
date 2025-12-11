import {AfterContentChecked, Component, EventEmitter, Input, OnInit, Output} from '@angular/core';
import {ItemService} from 'app/home/catalog/item-management/services/item.service';
import {UtilService} from '../../../../../../services/util.service';
import {NotificationService} from '@lc-services/*';
import {Item} from '../../../../models/item.model';
import {PackagingDetail} from '../../../../models/packaging-detail.model';


@Component({
  selector: 'lc-enterprise-product-identifier',
  templateUrl: './enterprise-product-identifier.component.html'
})
export class EnterpriseProductIdentifierComponent implements OnInit, AfterContentChecked {

  @Input() public enterpriseProductIdentifierId: string;
  @Input() public item: any = new Item();
  @Input() public isRequired: boolean = true;
  @Input() public isReadOnly: boolean;

  @Output() public enterpriseProductIdentifierUpdated: EventEmitter<string> = new EventEmitter<string>();

  private init: boolean = true;
  public packaging: PackagingDetail;

  private NDC = 'NDC';
  private PROVISIONAL = 'Provisional';
  private GTIN = 'GTIN';

  constructor(private itemService: ItemService, private utilService: UtilService, private notificationService: NotificationService) {
  }

  public ngOnInit() {
    if ( !this.utilService.isNullOrUndefined(this.item) &&
      ( (this.utilService.isNullOrUndefined(this.item.enterpriseProductIdentifier) ||
        ( !this.utilService.isNullOrUndefined(this.item.enterpriseProductIdentifier) &&
          this.utilService.isNullOrEmpty(this.item.enterpriseProductIdentifier.trim())
        ) ) )
    ){
      this.onApplySuggestedTextClicked();
    }
  }

  public ngAfterContentChecked(): void {

  }

  public onApplySuggestedTextClicked(): void {
    let gtin: string = null;
    if (!this.utilService.isArrayNullOrEmpty(this.item.packaging)) {
      if (!this.utilService.isNullOrEmpty(this.item.packaging[0].gtin)) {
        gtin = this.item.packaging[0].gtin;
      }
    }

    if (!this.utilService.isNullOrEmpty(this.item.ndc)) {
      this.item.enterpriseProductIdentifier = this.item.ndc.toUpperCase();
      this.item.enterpriseProductIdentifierType = this.NDC;
      const updatedEnterpriseProductIdentifier: string = this.item.enterpriseProductIdentifier;
      this.enterpriseProductIdentifierUpdated.emit(updatedEnterpriseProductIdentifier);

    } else if (!this.utilService.isNullOrEmpty(gtin)) {
      this.item.enterpriseProductIdentifier = this.item.packaging[0].gtin;
      this.item.enterpriseProductIdentifierType = this.GTIN;
      const updatedEnterpriseProductIdentifier: string = this.item.enterpriseProductIdentifier;
      this.enterpriseProductIdentifierUpdated.emit(updatedEnterpriseProductIdentifier);

    } else if (!this.utilService.isNullOrEmpty(this.item.manufacturer) && !(this.utilService.isNullOrEmpty(this.item.manufacturerCatalogNumber))) {
      this.setSuggestedProvisionalEPI();
      this.item.enterpriseProductIdentifierType = this.PROVISIONAL;
    } else {
      if (this.init){
        this.init = false;
      } else {
        this.notificationService.warningMsg('Either NDC or Manufacturer Name and Catalog Number is required to generate an Enterprise Product Identifier');
      }
    }
  }

  public setSuggestedProvisionalEPI(): void {
    this.itemService.getProvisionalEPI(this.item.manufacturer, this.item.manufacturerCatalogNumber).subscribe(data => {
      const updatedEnterpriseProductIdentifier: string = this.item.enterpriseProductIdentifier = data;
      this.enterpriseProductIdentifierUpdated.emit(updatedEnterpriseProductIdentifier);
      return updatedEnterpriseProductIdentifier;
    });
  }

  public onEnterpriseProductIdentifierKeyup(): void {
    if (!this.utilService.isNullOrEmpty(this.item.enterpriseProductIdentifier)) {
      this.item.enterpriseProductIdentifier = this.item.enterpriseProductIdentifier.trim().toUpperCase();
      this.enterpriseProductIdentifierUpdated.emit(this.item.enterpriseProductIdentifier);
    }
  }
}
