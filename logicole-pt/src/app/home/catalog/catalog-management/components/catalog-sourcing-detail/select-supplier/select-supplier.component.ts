import {Component, EventEmitter, Input, OnChanges, OnInit, Output, SimpleChanges, ViewChild} from '@angular/core';
import {NotificationService} from '@lc-services/*';
import {NgForm} from '@angular/forms';
import {LcSelectInputModel} from '../../../../../../common-components/form-inputs/lc-select-input/lc-select-input.model';
import {BuyerSellerAccountDTO} from '../../../../../order/models/buyer-seller-account-dto.model';
import {UtilService} from '../../../../../../services/util.service';
import {CatalogService} from '../../../services/catalog.service';

@Component({
  selector: 'lc-select-supplier',
  templateUrl: './select-supplier.component.html'
})
export class SelectSupplierComponent implements OnInit, OnChanges {
  @Input() public inputId: string;
  @Input() public label: string;
  @Input() public supplier: BuyerSellerAccountDTO;
  @Input() public authorizedSellers: Array<BuyerSellerAccountDTO>;
  @Output() public supplierChange: EventEmitter<BuyerSellerAccountDTO> = new EventEmitter<BuyerSellerAccountDTO>();

  public authorizedSellersDropdownList: Array<LcSelectInputModel> = [];

  constructor(private catalogService: CatalogService,
              private utilService: UtilService) {
  }

  public ngOnInit(): void {
    this.buildSellerList();
  }

  public ngOnChanges(changes: SimpleChanges): void {
    if (changes['authorizedSellers']) {
      const change = changes['authorizedSellers'];
      if (change && !this.utilService.isNullOrUndefined(this.authorizedSellers)) {
        this.buildSellerList();
      }
    }
  }

  public onSupplierChanged(): void {
    this.supplierChange.emit(this.supplier);
  }

  private buildSellerList(): void {
    if (!this.utilService.isNullOrUndefined(this.authorizedSellers)) {
      this.authorizedSellersDropdownList = [];
      for (let i: number = 0; i < this.authorizedSellers.length; i++) {
        const supplier: LcSelectInputModel = new LcSelectInputModel();
        supplier.text = this.authorizedSellers[i].sellerName;
        supplier.value = this.authorizedSellers[i];
        this.authorizedSellersDropdownList.push(supplier);
      }
    }
  }
}
