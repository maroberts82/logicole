import {Component, EventEmitter, Input, OnChanges, OnInit, Output, SimpleChanges, ViewChild} from '@angular/core';
import {NotificationService} from '@lc-services/*';
import {NgForm} from '@angular/forms';
import {LcSelectInputModel} from '../../../../../../common-components/form-inputs/lc-select-input/lc-select-input.model';
import {BuyerSellerAccountDTO} from '../../../../../order/models/buyer-seller-account-dto.model';
import {UtilService} from '../../../../../../services/util.service';
import {CatalogService} from '../../../services/catalog.service';
import {PackagingDetail} from '../../../../models/packaging-detail.model';
import {CatalogItem} from '../../../../models/catalog-item.model';

@Component({
  selector: 'lc-select-buyer-packaging',
  templateUrl: './select-buyer-packaging.component.html'
})
export class SelectBuyerPackagingComponent implements OnInit, OnChanges {
  @Input() public inputId: string;
  @Input() public label: string;
  @Input() public catalogItemRecord: CatalogItem;
  @Input() public buyerPackaging: PackagingDetail;
  @Output() public buyerPackagingChange: EventEmitter<PackagingDetail> = new EventEmitter<PackagingDetail>();
  @Output() public selectionChanged: EventEmitter<PackagingDetail> = new EventEmitter<PackagingDetail>();

  public buyerPackagingDropdownList: Array<LcSelectInputModel> = [];
  public selectedPackaging: PackagingDetail = new PackagingDetail();

  constructor(private catalogService: CatalogService,
              private utilService: UtilService) {
  }

  public ngOnInit(): void {
  }

  public ngOnChanges(changes: SimpleChanges): void {
    if (changes['catalogItemRecord']) {
      const change = changes['catalogItemRecord'];
      if (change && !this.utilService.isNullOrUndefined(this.catalogItemRecord)) {
        this.buildBuyerPackagingList();
      }
    }
    if (changes['buyerPackaging']) {
      const change = changes['buyerPackaging'];
      if (change && !this.utilService.isNullOrUndefined(this.buyerPackaging)) {
        this.selectedPackaging = this.buyerPackaging;
      }
    }
  }

  public onPackagingChanged(): void {
    this.buyerPackagingChange.emit(this.selectedPackaging);
    this.selectionChanged.emit(this.selectedPackaging);
  }

  private buildBuyerPackagingList(): void {
    this.buyerPackagingDropdownList = [];
    for (let i: number = 0; i < this.catalogItemRecord.item.packaging.length; i++) {
      const buyerPackaging: LcSelectInputModel = new LcSelectInputModel();
      buyerPackaging.text = this.catalogItemRecord.item.packaging[i].packageUnitDescription;
      buyerPackaging.value = this.catalogItemRecord.item.packaging[i];
      this.buyerPackagingDropdownList.push(buyerPackaging);
    }
  }
}
