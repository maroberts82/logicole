import {Component, Input} from '@angular/core';
import {AbiCatalogStagingRecord} from '../../models/abi-catalog-staging-record.model';

@Component({
  selector: 'lc-join-critical-item-label-value',
  templateUrl: './join-critical-item-label-value.component.html'
})
export class JoinCriticalItemLabelValueComponent {

  @Input()
  public slvLabel: string;
  @Input()
  public slvDestinationModel: AbiCatalogStagingRecord;
  @Input()
  public slvSourceModelList: Array<AbiCatalogStagingRecord>;
  @Input()
  public slvPropertyName: string = 'criticalItemCategoryRef';

  constructor() {
  }

  public getPropertyText(record): string {
    let text: string = '';
    if (record && record[this.slvPropertyName]) {
      text = record[this.slvPropertyName].name;
    }
    return text;
  }

}
