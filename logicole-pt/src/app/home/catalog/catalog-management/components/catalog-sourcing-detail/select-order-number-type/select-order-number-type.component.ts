import {Component, EventEmitter, Input, OnChanges, OnInit, Output, SimpleChanges, ViewChild} from '@angular/core';
import {UtilService} from '../../../../../../services/util.service';
import {CatalogService} from '../../../services/catalog.service';
import {LcSelectInputModel} from '../../../../../../common-components/form-inputs/lc-select-input/lc-select-input.model';
import {SourcingLookupService} from '../../../services/sourcing-lookup.service';

@Component({
  selector: 'lc-select-order-number-type',
  templateUrl: './select-order-number-type.component.html'
})
export class SelectOrderNumberTypeComponent implements OnInit, OnChanges {
  @Input() public inputId: string;
  @Input() public label: string;
  @Input() public orderNumberType: string;
  @Output() public orderNumberTypeChange: EventEmitter<string> = new EventEmitter<string>();

  public selectedOrderNumberType: string = '';
  public orderNumberTypeList: Array<any> = [];

  constructor(private catalogService: CatalogService,
              private utilService: UtilService,
              private sourcingLookupService: SourcingLookupService) {
  }

  public ngOnInit(): void {
    this.buildOrderNumberTypeList();
  }

  public ngOnChanges(changes: SimpleChanges): void {
    if (changes['orderNumberType']) {
      const change = changes['orderNumberType'];
      if (change && !this.utilService.isNullOrUndefined(this.orderNumberType)) {
        this.buildOrderNumberTypeList();
        this.selectedOrderNumberType = this.orderNumberType;
      }
    }
  }

  public onOrderNumberTypeChanged(): void {
    this.orderNumberTypeChange.emit(this.selectedOrderNumberType);
  }

  public getOrderNumberTypeFromCode(orderNumberTypeCode: string): string {
    let orderNumberType: string = '';
    this.orderNumberTypeList.forEach((entry) => {
      if (entry.value.toString() === orderNumberTypeCode) {
        orderNumberType = entry.text;
      }
    });
    return orderNumberType;
  }

  private buildOrderNumberTypeList(): void {
    this.orderNumberTypeList = [];
    for (let key of this.sourcingLookupService.supplierIdentifierTypeMap.keys()) {
      const mapValue: string = this.sourcingLookupService.supplierIdentifierTypeMap.get(key);
      this.orderNumberTypeList.push({
        text: mapValue,
        value: key,
      });
    }
  }
}
