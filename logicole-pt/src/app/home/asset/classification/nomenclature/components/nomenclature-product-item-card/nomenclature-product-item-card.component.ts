import {Component, Input, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {LcDataWrapperComponent, LcDataWrapperSettings} from '@lc-common-components';
import {Nomenclature} from '../../models/nomenclature.model';
import {Subject} from 'rxjs';
import {Item} from '../../../../../catalog/models/item.model';
import {NomenclatureDetailsService} from '../../services/nomenclature-details.service';
import {finalize, takeUntil} from 'rxjs/operators';
import {UtilService} from '../../../../../../services/util.service';

@Component({
  selector: 'nomenclature-product-item-card',
  templateUrl: './nomenclature-product-item-card.component.html',
  styles: [
  ]
})
export class NomenclatureProductItemCardComponent implements OnInit, OnDestroy {
  @Input() public nomenclature: Nomenclature = new Nomenclature();

  private destroy$: Subject<boolean> = new Subject<boolean>();

  public productItems: Array<Item> = [];
  public isLoadingProductItems: boolean = false;

  @ViewChild('productItemWrapper', {static: false})
  public productItemWrapperComponent: LcDataWrapperComponent;

  public productItemWrapperSettings: LcDataWrapperSettings = {
    id: 'productItemWrapper',
    title: 'Product',
    paginationSettings: {itemsPerPage: 25},
    showRefresh: true,
    dataFields: [
      {name: 'enterpriseProductIdentifier', label: 'Enterprise Product Identifier', sortable: true, filterable: true, exportable: true},
      {name: 'longItemDescription', label: 'Description', sortable: true, filterable: true, exportable: true},
      {name: 'manufacturer', label: 'Manufacturer', sortable: true, filterable: true, exportable: true},
      {name: 'commonModel', label: 'Common / Product Model', sortable: true, filterable: true, exportable: true}
    ],
    exportSettings: {
      generateHeaders: true,
      fileName: 'nomenclature-associated-products',
      exportAsExcelCsv: true
    }
  };

  constructor(public nomenclatureDetailsService: NomenclatureDetailsService,
              public utilService: UtilService) { }

  public ngOnInit(): void {
    this.subscribeToProductItemsAfterUpdate();
    this.loadProductItems(this.nomenclature);
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public loadProductItems(nomenclature: Nomenclature): void {
    this.isLoadingProductItems = true;
    this.nomenclatureDetailsService.getProductItemsByDeviceCode(nomenclature.nomenclatureCode)
      .pipe(
        takeUntil(this.destroy$),
        finalize(() => this.isLoadingProductItems = false)
      )
      .subscribe((results: Array<Item>) => {
        this.productItems = results;
        if (this.productItemWrapperComponent) {
          this.productItemWrapperComponent.populateDataList(this.productItems);
        }
      });
  }

  public subscribeToProductItemsAfterUpdate() {
    this.utilService.subscribeToRefresh(
      this.destroy$,
      this.nomenclatureDetailsService.refreshProductItemsList$,
      this.loadProductItems.bind(this));
  }

}
