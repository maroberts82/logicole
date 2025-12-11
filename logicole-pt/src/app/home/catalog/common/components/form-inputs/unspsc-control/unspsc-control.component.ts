import {Component, EventEmitter, Input, OnInit, Output} from '@angular/core';
import {ControlContainer, NgForm} from '@angular/forms';
import {UnspscRecord} from '../../../../../jmlfdc-admin/abi-management/models/unspsc-record.model';
import {UtilService} from '../../../../../../services/util.service';
import {TaxonomyDataService} from '../../../../../jmlfdc-admin/abi-management/services/taxonomy-data.service';
import {AbiTaxonomyApiService} from '../../../../../jmlfdc-admin/abi-management/services/abi-taxonomy-api.service';
import {NotificationService} from '@lc-services/*';

@Component({
  selector: 'lc-unspsc-control',
  templateUrl: './unspsc-control.component.html',
  viewProviders: [{provide: ControlContainer, useExisting: NgForm}]
})
export class UnspscControlComponent implements OnInit {
  @Input() public inputId: string;
  @Input() public label: string;
  @Input() public unspscCode: string;
  @Input() public isRequired: boolean;
  @Input() public isReadOnly: boolean;
  @Output() public unspscCodeChange: EventEmitter<string> = new EventEmitter<string>();
  @Output() public unspscRecordSelected: EventEmitter<UnspscRecord> = new EventEmitter<UnspscRecord>();

  public unspscDisplayText: string;

  public showPanel: boolean;

  constructor(private taxonomyDataService: TaxonomyDataService,
              private abiTaxonomyApiService: AbiTaxonomyApiService,
              private notificationService: NotificationService,
              private utilService: UtilService) {
  }

  public ngOnInit() {
    this.showPanel = false;
    this.setUnspscDisplayText(this.unspscCode);
  }

  public onClick(): void {
    this.showPanel = !this.showPanel;
  }

  public onUnspscCodeSelected(unspscCode: string): void {
    this.unspscCodeChange.emit(unspscCode);
    this.taxonomyDataService.clearSearch();
    this.showPanel = false;
  }

  public onUnspscRecordSelected(unspscRecord: UnspscRecord): void {
    this.unspscRecordSelected.emit(unspscRecord);
    this.unspscDisplayText = this.taxonomyDataService.getDisplayName(unspscRecord);
    this.showPanel = false;
  }

  public onUnspscSearchCancelled(value: string): void {
    this.showPanel = false;
  }

  public onUnspscCodeChanged(): void {
    this.unspscCodeChange.emit(this.unspscCode);
  }

  public setUnspscDisplayText(unspscCode: string): void {
    this.abiTaxonomyApiService.search(unspscCode, null).subscribe(response => {
        const records: Array<UnspscRecord> = response;
        if (!this.utilService.isArrayNullOrEmpty(records)) {
          this.unspscDisplayText = this.taxonomyDataService.getDisplayName(records[0]);
        }
      },
      () => {
        this.notificationService.errorMsg('An error occurred while looking for taxonomy record.', null);
      });
  }
}
