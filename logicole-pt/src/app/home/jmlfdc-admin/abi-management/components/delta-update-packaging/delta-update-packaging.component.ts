import {Component, Input} from '@angular/core';

@Component({
  selector: 'lc-delta-update-packaging',
  templateUrl: './delta-update-packaging.component.html'
})
export class DeltaUpdatePackagingComponent {

  @Input()
  public dupDeltaRecord: any;
  @Input()
  public dupStagingRecord: any;
  @Input()
  public dupSelectedRecord: any;

  constructor() {
  }

  public packagingChanged(): boolean {
    let packagingChanged = false;
    packagingChanged = JSON.stringify(this.dupStagingRecord.packaging) !== JSON.stringify(this.dupDeltaRecord.packaging);
    if (!packagingChanged) {
      packagingChanged = JSON.stringify(this.dupStagingRecord.packagingDescription) !== JSON.stringify(this.dupDeltaRecord.packagingDescription);
    }
    if (!packagingChanged) {
      packagingChanged = JSON.stringify(this.dupStagingRecord.netContentQuantity) !== JSON.stringify(this.dupDeltaRecord.netContentQuantity);
    }
    if (!packagingChanged) {
      packagingChanged = JSON.stringify(this.dupStagingRecord.netContentText) !== JSON.stringify(this.dupDeltaRecord.netContentText);
    }
    return packagingChanged;
  }

  public useStaging(): void {
    this.dupSelectedRecord.packagingDescription = this.dupStagingRecord.packagingDescription;
    this.dupSelectedRecord.netContentQuantity = this.dupStagingRecord.netContentQuantity;
    this.dupSelectedRecord.netContentText = this.dupStagingRecord.netContentText;
    this.dupSelectedRecord.packaging = this.dupStagingRecord.packaging;
  }

  public useDelta(): void {
    this.dupSelectedRecord.packagingDescription = this.dupDeltaRecord.packagingDescription;
    this.dupSelectedRecord.netContentQuantity = this.dupDeltaRecord.netContentQuantity;
    this.dupSelectedRecord.netContentText = this.dupDeltaRecord.netContentText;
    this.dupSelectedRecord.packaging = this.dupDeltaRecord.packaging;
  }

}
