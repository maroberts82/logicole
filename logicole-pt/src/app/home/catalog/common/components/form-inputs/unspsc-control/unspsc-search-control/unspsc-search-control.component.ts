import {Component, EventEmitter, Input, OnInit, Output} from '@angular/core';
import {ControlContainer, NgForm} from '@angular/forms';
import {LoggerService} from '@lc-logger-service';
import {TaxonomyDataService} from '../../../../../../jmlfdc-admin/abi-management/services/taxonomy-data.service';
import {UtilService} from '../../../../../../../services/util.service';
import {AbiUtilityApiService} from '../../../../../../jmlfdc-admin/abi-management/services/abi-utility-api.service';
import {UnspscRecord} from '../../../../../../jmlfdc-admin/abi-management/models/unspsc-record.model';
import {AbiTaxonomyApiService} from '../../../../../../jmlfdc-admin/abi-management/services/abi-taxonomy-api.service';
import {NotificationService} from '@lc-services/*';

@Component({
  selector: 'lc-unspsc-search-control',
  templateUrl: './unspsc-search-control.component.html',
  viewProviders: [{provide: ControlContainer, useExisting: NgForm}]
})
export class UnspscSearchControlComponent implements OnInit {
  @Input() public inputId: string;
  @Input() public unspscCode: string;
  @Output() public commoditySelected: EventEmitter<string> = new EventEmitter<string>();
  @Output() public unspscRecordSelected: EventEmitter<UnspscRecord> = new EventEmitter<UnspscRecord>();
  @Output() public searchCancelled: EventEmitter<string> = new EventEmitter<string>();

  public startsWithCode: string;
  public commodityTitleContains: string;
  public searchButtonIsDisabled: boolean;
  public unspscFilter: string;
  public selectedUnspscRecord: UnspscRecord;

  constructor(private logger: LoggerService,
              public taxonomyDataService: TaxonomyDataService,
              public abiTaxonomyApiService: AbiTaxonomyApiService,
              private utilService: UtilService,
              private notificationService: NotificationService,
              private abiUtilityService: AbiUtilityApiService) {
  }

  public ngOnInit() {
    this.searchButtonIsDisabled = true;
    this.selectedUnspscRecord = null;
    this.resetUnspscCode();
    if (!this.utilService.isNullOrEmpty(this.unspscCode)) {
      this.startsWithCode = this.unspscCode;
      this.onSearchUnspscClicked();
    }
  }

  private resetUnspscCode(): void {
    this.startsWithCode = '';
    this.commodityTitleContains = '';
    this.taxonomyDataService.clearSearch();
  }

  public onSearchUnspscClicked(): void {
    this.taxonomyDataService.records = null;
    this.taxonomyDataService.isBusy = true;
    this.abiTaxonomyApiService.search(this.startsWithCode, this.commodityTitleContains).subscribe(response => {
        this.taxonomyDataService.records = response;
        this.taxonomyDataService.setCustomColumnsBasedOnData(this.taxonomyDataService.records);
        this.taxonomyDataService.filteredRecords = this.taxonomyDataService.records;
        this.onTaxonomySearchResultsUpdated();
        this.taxonomyDataService.isBusy = false;
      },
      () => {
        this.notificationService.errorMsg('An error occurred while searching for the taxonomy matches.', null);
        this.taxonomyDataService.isBusy = false;
      });
  }

  public onStartsWithCodeChanged(): void {
    this.updateSearchButtonIsDisabled();
  }

  public onCommodityTitleContainsChanged(): void {
    this.updateSearchButtonIsDisabled();
  }

  public itemClicked(record: UnspscRecord): void {
    if (this.selectedUnspscRecord) {
      this.selectedUnspscRecord.checked = false;
    }
    this.selectedUnspscRecord = record;
    this.selectedUnspscRecord.checked = true;
  }

  public onSelectUnspscButtonClicked(): void {
    if (!this.utilService.isNullOrEmpty(this.selectedUnspscRecord.commodityId)) {
      this.unspscCode = this.selectedUnspscRecord.commodityId;
    } else if (!this.utilService.isNullOrEmpty(this.selectedUnspscRecord.classId)) {
      this.unspscCode = this.selectedUnspscRecord.classId;
    } else if (!this.utilService.isNullOrEmpty(this.selectedUnspscRecord.familyId)) {
      this.unspscCode = this.selectedUnspscRecord.familyId;
    } else {
      this.unspscCode = this.selectedUnspscRecord.segmentId;
    }
    this.commoditySelected.emit(this.unspscCode);
    this.unspscRecordSelected.emit(this.selectedUnspscRecord);
  }

  public onCancelUnspscButtonClicked(): void {
    this.searchCancelled.emit(null);
  }

  public onUnspscFilterChanged(): void {
    this.taxonomyDataService.applyUnspscFilter(this.unspscFilter);
  }

  public updateSearchButtonIsDisabled(): void {
    if ((!this.utilService.isNullOrEmpty(this.startsWithCode)) && (this.startsWithCode.length > 3)) {
      this.searchButtonIsDisabled = false;
    } else if ((!this.utilService.isNullOrEmpty(this.commodityTitleContains)) && (this.commodityTitleContains.length > 2)) {
      this.searchButtonIsDisabled = false;
    } else {
      this.searchButtonIsDisabled = true;
    }
  }

  public trackByKey(index, value: UnspscRecord) {
    return value.key;
  }

  public onTaxonomySearchResultsUpdated(): void {
    if (this.startsWithCode !== null) {
      if (!this.utilService.isArrayNullOrEmpty(this.taxonomyDataService.records)) {
        for (let i = 0; i < this.taxonomyDataService.records.length; i++) {
          const record: UnspscRecord = this.taxonomyDataService.records[i];
          if (this.startsWithCode.toString() === record.commodityId) {
            record.checked = true;
            this.selectedUnspscRecord = record;
            break;
          }
        }
      }
    }
  }

  public onSubmit(): void {
    this.onSearchUnspscClicked();
  }

  public checkForEnterSubmit(event: KeyboardEvent) {
    if (event.key === 'Enter') {
      this.onSubmit();
    }
  }

  public onPasteToStartsWithCode(event: ClipboardEvent): void {
    const pastedData: string = event.clipboardData.getData('text');
    this.updateSearchButtonIsDisabledFromPastedData(pastedData);
  }

  public onPasteToCommodityTitleContains(event: ClipboardEvent): void {
    const pastedData: string = event.clipboardData.getData('text');
    this.updateSearchButtonIsDisabledFromPastedData(pastedData);
  }

  public updateSearchButtonIsDisabledFromPastedData(pastedData: string): void {
    if ((!this.utilService.isNullOrEmpty(pastedData)) && (pastedData.length > 3)) {
      this.searchButtonIsDisabled = false;
    }
  }
}
