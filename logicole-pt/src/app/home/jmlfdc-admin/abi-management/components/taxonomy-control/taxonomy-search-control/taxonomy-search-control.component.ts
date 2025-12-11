import {Component, EventEmitter, Input, OnInit, Output} from '@angular/core';
import {UnspscRecord} from '../../../models/unspsc-record.model';
import {LoggerService} from '@lc-logger-service';
import {TaxonomyDataService} from '../../../services/taxonomy-data.service';
import {UtilService} from '../../../../../../services/util.service';
import {AbiUtilityApiService} from '../../../services/abi-utility-api.service';

@Component({
  selector: 'lc-taxonomy-search-control',
  templateUrl: './taxonomy-search-control.component.html'
})
export class TaxonomySearchControlComponent implements OnInit {

  @Input()
  public initialUnspscCode: string;
  @Input()
  public selectedUnspscRecord: UnspscRecord;
  @Output()
  public upspscRecordUpdated: EventEmitter<UnspscRecord> = new EventEmitter<UnspscRecord>();

  public startsWithCode: string;
  public titlesContain: string;
  public filter: string;

  constructor(private logger: LoggerService,
              public taxonomyDataService: TaxonomyDataService,
              private utilService: UtilService,
              private abiUtilityService: AbiUtilityApiService) {
  }

  public ngOnInit(): void {
    this.resetUnspscCode();
    if (!this.abiUtilityService.isNullOrUndefined(this.initialUnspscCode)) {
      this.resetUnspscCode();
      this.startsWithCode = this.initialUnspscCode;
      this.onSearchUnspsc();
    }
  }

  private resetUnspscCode(): void {
    this.startsWithCode = '';
    this.titlesContain = '';
  }

  public hasData(): boolean {
    return (this.taxonomyDataService.records != null);
  }

  public onSearchUnspsc(): void {
    this.taxonomyDataService.searchTaxonomies(this.startsWithCode, this.titlesContain);
  }

  public itemClicked(record: UnspscRecord): void {
    this.selectedUnspscRecord = this.utilService.deepCopy(record);
    this.upspscRecordUpdated.emit(this.selectedUnspscRecord);
  }

  public isSearchButtonDisabled(): boolean {
    let isDisabled: boolean = true;
    if ((!this.utilService.isNullOrEmpty(this.startsWithCode)) && (this.startsWithCode.length > 3)) {
      isDisabled = false;
    } else if ((!this.utilService.isNullOrEmpty(this.titlesContain)) && (this.titlesContain.length > 2)) {
      isDisabled = false;
    }
    return isDisabled;
  }

  public trackByKey(index, value: UnspscRecord) {
    return value.key;
  }

}
