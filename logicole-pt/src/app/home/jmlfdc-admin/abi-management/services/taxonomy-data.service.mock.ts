import {Injectable} from '@angular/core';
import {UnspscRecord} from '../models/unspsc-record.model';
import {UtilService} from '../../../../services/util.service';

@Injectable()
export class TaxonomyDataServiceMock {

  public records: Array<UnspscRecord>;
  public isBusy: boolean;

  constructor(private utilService: UtilService) {
  }

  public clearSearch(): void {
    this.records = null;
  }

  public getDisplayName(record: UnspscRecord): string {
    let displayName = '';
    if (record !== null) {
      switch (record.level) {
        case 0:
          displayName = record.segmentId + '-' + record.segmentTitle;
          break;
        case 1:
          displayName = record.familyId + '-' + record.familyTitle;
          break;
        case 2:
          displayName = record.classId + '-' + record.classTitle;
          break;
        case 3:
          displayName = record.commodityId + '-' + record.commodityTitle;
          break;
      }
    }
    return displayName;
  }

  public loadSegments(): void {
    this.records = null;
    this.isBusy = true;
    this.records = [];
    this.addCustomColumnsToRecords(this.records, 0);
    this.isBusy = false;
  }

  public loadFamilies(segmentId: string): void {
    this.records = null;
    this.isBusy = true;
    this.records = [];
    this.addCustomColumnsToRecords(this.records, 1);
    this.isBusy = false;
  }

  public loadClasses(familyId: string): void {
    this.records = null;
    this.isBusy = true;
    this.records = [];
    this.addCustomColumnsToRecords(this.records, 2);
    this.isBusy = false;
  }

  public loadCommodities(classId: string): void {
    this.records = null;
    this.isBusy = true;
    this.records = [];
    this.addCustomColumnsToRecords(this.records, 3);
    this.isBusy = false;
  }

  public searchTaxonomies(startsWithCode: string, titlesContain: string): void {
    this.records = null;
    this.isBusy = true;
    this.records = [];
    this.setCustomColumnsBasedOnData(this.records);
    this.isBusy = false;
  }

  public getUnspscCode(record: UnspscRecord): string {
    let code: string = record.commodityId;
    if (code === null) {
      code = record.classId;
    }
    if (code === null) {
      code = record.familyId;
    }
    if (code === null) {
      code = record.segmentId;
    }
    return code;
  }

  private addCustomColumnsToRecords(recordList: Array<UnspscRecord>, level: number): void {
    recordList.forEach((record) => {
      record.checked = false;
      record.level = level;
    });
  }

  private setCustomColumnsBasedOnData(recordList: Array<UnspscRecord>): void {
    recordList.forEach((record) => {
      record.checked = false;
      record.level = this.determineRecordLevel(record);
    });
  }

  private determineRecordLevel(record: UnspscRecord): number {
    let level: number = 3;
    if (this.utilService.isNullOrEmpty(record.commodityId)) {
      level--;
    }
    if (this.utilService.isNullOrEmpty(record.classId)) {
      level--;
    }
    if (this.utilService.isNullOrEmpty(record.familyId)) {
      level--;
    }
    return level;
  }
}
