import {Component, Input} from '@angular/core';
import {AbiUtilityApiService} from '../../services/abi-utility-api.service';

@Component({
  selector: 'lc-delta-update-string-list',
  templateUrl: './delta-update-string-list.component.html'
})
export class DeltaUpdateStringListComponent {

  @Input()
  public duslId: string;
  @Input()
  public duslDeltaRecord: any;
  @Input()
  public duslStagingRecord: any;
  @Input()
  public duslSelectedRecord: any;
  @Input()
  public duslLabel: string;
  @Input()
  public duslPropertyName: string;
  @Input()
  public printFunction: Function;

  constructor(private abiUtilityService: AbiUtilityApiService) {
  }

  public getRowText(row: any): string {
    return this.printFunction(row);
  }

  public propertyChanged(): boolean {
    let propertyChanged: boolean = false;

    if ((!this.abiUtilityService.isNullOrUndefined(this.duslStagingRecord)) &&
      (!this.abiUtilityService.isNullOrUndefined(this.duslDeltaRecord)) &&
      (!this.abiUtilityService.isNullOrUndefined(this.duslPropertyName))) {
      const stagingValue = this.duslStagingRecord[this.duslPropertyName];
      const deltaValue = this.duslDeltaRecord[this.duslPropertyName];

      propertyChanged = JSON.stringify(stagingValue) !== JSON.stringify(deltaValue);
    }
    return propertyChanged;
  }

  public useStaging(): void {
    this.duslSelectedRecord[this.duslPropertyName] = this.duslStagingRecord[this.duslPropertyName];
  }

  public useDelta(): void {
    this.duslSelectedRecord[this.duslPropertyName] = this.duslDeltaRecord[this.duslPropertyName];
  }

}
