import {Component, Input, OnInit} from '@angular/core';
import {CriticalItemCategoryRef} from '../../models/critical-item-category-record.model';
import {AbiCatalogStagingRecord} from '../../models/abi-catalog-staging-record.model';
import {SelectOption} from '../../../../../models/select-option.model';

@Component({
  selector: 'lc-join-critical-item-picker',
  templateUrl: './join-critical-item-picker.component.html'
})
export class JoinCriticalItemPickerComponent {

  @Input()
  public ddlId: string;
  @Input()
  public ddlLabel: string;
  @Input()
  public ddlDestinationModel: AbiCatalogStagingRecord;
  @Input()
  public ddlSourceModelList: Array<AbiCatalogStagingRecord>;
  @Input()
  public ddlPropertyName: string = 'criticalItemCategoryRef';
  @Input()
  public ddlValueList: Array<SelectOption>;

  constructor() { }

  public getPropertyText(record) {
    let text: string = '';
    if (record && record[this.ddlPropertyName]) {
      text = record[this.ddlPropertyName].name;
    }
    return text;
  }

  public changeCriticalItem(event) {
    const selectedOption = this.ddlValueList.find(item => item.value === this.ddlDestinationModel[this.ddlPropertyName].id);

    this.ddlDestinationModel[this.ddlPropertyName].id = selectedOption.value;
    this.ddlDestinationModel[this.ddlPropertyName].name = selectedOption.text;
  }

  public setCriticalItem(record) {
    this.ddlDestinationModel[this.ddlPropertyName].id = record[this.ddlPropertyName].id;
    this.ddlDestinationModel[this.ddlPropertyName].name = record[this.ddlPropertyName].name;
  }
}
