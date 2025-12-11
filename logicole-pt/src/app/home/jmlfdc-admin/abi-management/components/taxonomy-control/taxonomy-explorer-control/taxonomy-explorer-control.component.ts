import {Component, EventEmitter, Input, OnInit, Output} from '@angular/core';
import {UnspscRecord} from '../../../models/unspsc-record.model';
import {TaxonomyDataService} from '../../../services/taxonomy-data.service';
import {UtilService} from '../../../../../../services/util.service';

@Component({
  selector: 'lc-taxonomy-explorer-control',
  templateUrl: './taxonomy-explorer-control.component.html'
})
export class TaxonomyExplorerControlComponent implements OnInit {

  @Input()
  public selectedUnspscRecord: UnspscRecord;
  @Output()
  public upspscRecordUpdated: EventEmitter<UnspscRecord> = new EventEmitter<UnspscRecord>();
  private currentLevel: number;
  public segmentRecord: UnspscRecord;
  public familyRecord: UnspscRecord;
  public classRecord: UnspscRecord;
  public commodityRecord: UnspscRecord;
  public filter: string;

  constructor(public taxonomyDataService: TaxonomyDataService, private utilService: UtilService) {
  }

  public ngOnInit(): void {
    this.currentLevel = 0;
    this.segmentRecord = null;
    this.familyRecord = null;
    this.classRecord = null;
    this.commodityRecord = null;
    this.refreshData();
  }

  private refreshData(): void {
    this.taxonomyDataService.records = [];
    switch (this.currentLevel) {
      case 0:
        this.taxonomyDataService.loadSegments();
        break;
      case 1:
        this.taxonomyDataService.loadFamilies(this.segmentRecord.segmentId);
        break;
      case 2:
        this.taxonomyDataService.loadClasses(this.familyRecord.familyId);
        break;
      case 3:
        this.taxonomyDataService.loadCommodities(this.classRecord.classId);
        break;
    }
  }

  public hasData(): boolean {
    return (this.taxonomyDataService.records != null);
  }

  public itemDoubleClicked(record: UnspscRecord): void {
    this.itemClicked(record);
    this.filter = null;
    if (this.currentLevel < 3) {
      this.currentLevel++;
      this.refreshData();
    }
  }

  public itemClicked(record: UnspscRecord): void {
    this.selectedUnspscRecord = this.utilService.deepCopy(record);
    this.upspscRecordUpdated.emit(this.selectedUnspscRecord);
    switch (record.level) {
      case 0:
        this.segmentRecord = this.utilService.deepCopy(record);
        break;
      case 1:
        this.familyRecord = this.utilService.deepCopy(record);
        break;
      case 2:
        this.classRecord = this.utilService.deepCopy(record);
        break;
      case 3:
        this.commodityRecord = this.utilService.deepCopy(record);
        break;
    }
  }

  public showSegmentBreadcrumb(): boolean {
    return (this.segmentRecord !== null);
  }

  public showFamilyBreadcrumb(): boolean {
    return (this.familyRecord !== null);
  }

  public showClassBreadcrumb(): boolean {
    return (this.classRecord !== null);
  }

  public showCommodityBreadcrumb(): boolean {
    return (this.commodityRecord !== null);
  }

  public onSegmentBreadcrumbClicked(): void {
    this.currentLevel = 0;
    this.familyRecord = null;
    this.classRecord = null;
    this.commodityRecord = null;
    this.refreshData();
  }

  public onFamilyBreadcrumbClicked(): void {
    this.currentLevel = 1;
    this.classRecord = null;
    this.commodityRecord = null;
    this.refreshData();
  }

  public onClassBreadcrumbClicked(): void {
    this.currentLevel = 2;
    this.commodityRecord = null;
    this.refreshData();
  }

  public getTaxonomyRecords(): UnspscRecord[] {
    let filterFunction: any = () => true;
    if (this.filter) {
      switch (this.currentLevel) {
        case 0:
          filterFunction = (record) => record.segmentTitle.toLowerCase().indexOf(this.filter.toLowerCase()) > -1;
          break;
        case 1:
          filterFunction = (record) => record.familyTitle.toLowerCase().indexOf(this.filter.toLowerCase()) > -1;
          break;
        case 2:
          filterFunction = (record) => record.classTitle.toLowerCase().indexOf(this.filter.toLowerCase()) > -1;
          break;
        case 3:
          filterFunction = (record) => record.commodityTitle.toLowerCase().indexOf(this.filter.toLowerCase()) > -1;
          break;
      }
    }
    return this.taxonomyDataService.records.filter(filterFunction);
  }

  public trackByKey(index, value: UnspscRecord) {
    return value.key;
  }

}
