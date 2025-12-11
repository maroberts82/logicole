import {Component, EventEmitter, Input, OnInit, Output} from '@angular/core';
import {UnspscRecord} from '../../models/unspsc-record.model';
import {AbiTaxonomyApiService} from '../../services/abi-taxonomy-api.service';
import {TaxonomyDataService} from '../../services/taxonomy-data.service';
import {LoggerService, NotificationService} from '@lc-services/*';
import {AbiUtilityApiService} from '../../services/abi-utility-api.service';

@Component({
  selector: 'lc-taxonomy-control',
  templateUrl: './taxonomy-control.component.html'
})
export class TaxonomyControlComponent implements OnInit {

  @Input()
  public dtcInitialUnspscCode: string;
  @Input()
  public dtcSelectedUnspscRecord: UnspscRecord;
  @Output()
  public cancelClicked: EventEmitter<void> = new EventEmitter<void>();
  @Output()
  public updateClicked: EventEmitter<UnspscRecord> = new EventEmitter<UnspscRecord>();
  private currentView: string;
  public initialTaxonomyTitle: string;

  constructor(private logger: LoggerService,
              private abiTaxonomyApiService: AbiTaxonomyApiService,
              private taxonomyDataService: TaxonomyDataService,
              private notificationService: NotificationService,
              private abiUtilityService: AbiUtilityApiService) {
  }

  public ngOnInit(): void {
    this.currentView = 'explore';
    if (!this.abiUtilityService.isNullOrUndefined(this.dtcInitialUnspscCode)) {
      this.currentView = 'search';
      this.abiTaxonomyApiService.search(this.dtcInitialUnspscCode, '').subscribe(response => {
        const records: Array<UnspscRecord> = response;
        this.initialTaxonomyTitle = this.getTaxonomyTitle(records[0]);
        this.dtcSelectedUnspscRecord = records[0];
      });
    } else {
      this.currentView = 'explore';
      this.dtcSelectedUnspscRecord = null;
      this.taxonomyDataService.loadSegments();
    }
  }

  public showInitialUnspsc(): boolean {
    return (!this.abiUtilityService.isNullOrUndefined(this.dtcInitialUnspscCode));
  }

  public isExploreMode(): boolean {
    return (this.currentView === 'explore');
  }

  public isSearchMode(): boolean {
    return (this.currentView === 'search');
  }

  public onExploreModeClicked(): void {
    this.currentView = 'explore';
  }

  public onSearchModeClicked(): void {
    this.currentView = 'search';
  }

  private getTaxonomyTitle(record: UnspscRecord): string {
    let title: string = record.commodityTitle;
    if (title === null) {
      title = record.classTitle;
    }
    if (title === null) {
      title = record.familyTitle;
    }
    if (title === null) {
      title = record.segmentTitle;
    }
    return title;
  }

  public onCancelButtonClicked(): void {
    this.cancelClicked.emit();
  }

  public onClearUnspscButtonClicked(): void {
    this.dtcSelectedUnspscRecord = null;
  }

  public onUpdateButtonClicked(): void {
    if (this.dtcSelectedUnspscRecord === null) {
      this.dtcInitialUnspscCode = null;
    } else {
      switch (this.dtcSelectedUnspscRecord.level) {
        case 0:
          this.dtcInitialUnspscCode = this.dtcSelectedUnspscRecord.segmentId;
          break;
        case 1:
          this.dtcInitialUnspscCode = this.dtcSelectedUnspscRecord.familyId;
          break;
        case 2:
          this.dtcInitialUnspscCode = this.dtcSelectedUnspscRecord.classId;
          break;
        case 3:
          this.dtcInitialUnspscCode = this.dtcSelectedUnspscRecord.commodityId;
          break;
      }
    }
    this.updateClicked.emit(this.dtcSelectedUnspscRecord);
  }

}
