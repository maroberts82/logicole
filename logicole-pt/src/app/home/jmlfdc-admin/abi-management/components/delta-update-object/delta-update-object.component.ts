import {Component, Input} from '@angular/core';
import {AbiUtilityApiService} from '../../services/abi-utility-api.service';

@Component({
  selector: 'lc-delta-update-object',
  templateUrl: './delta-update-object.component.html'
})
export class DeltaUpdateObjectComponent {

  @Input()
  public duoLabel: string;
  @Input()
  public duoDeltaRecord: any;
  @Input()
  public duoStagingRecord: any;
  @Input()
  public duoSelectedRecord: any;
  @Input()
  public duoLabelPropertyObjectArray: Array<any>;

  constructor(private abiUtilityService: AbiUtilityApiService) {
  }

  public assignProperties(record: any): void {
    for (let i = 0; i < this.duoLabelPropertyObjectArray.length; i++) {
      const propertyName = this.duoLabelPropertyObjectArray[i].property;
      this.duoSelectedRecord[propertyName] = record[propertyName];
    }
  }

  public propertyChanged(): boolean {
    let propertyChanged = false;

    if ((!this.abiUtilityService.isNullOrUndefined(this.duoLabelPropertyObjectArray)) &&
      (!this.abiUtilityService.isNullOrUndefined(this.duoStagingRecord)) &&
      (!this.abiUtilityService.isNullOrUndefined(this.duoDeltaRecord))) {
      for (let i = 0; i < this.duoLabelPropertyObjectArray.length; i++) {
        const propertyName = this.duoLabelPropertyObjectArray[i].property;
        const stagingValue = this.duoStagingRecord[propertyName];
        const deltaValue = this.duoDeltaRecord[propertyName];
        propertyChanged = JSON.stringify(stagingValue) !== JSON.stringify(deltaValue);
        if (propertyChanged) {
          break;
        }
      }
    }
    return propertyChanged;
  }

}
