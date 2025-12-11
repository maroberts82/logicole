import {Injectable} from '@angular/core';
import {UnspscRecord} from '../models/unspsc-record.model';
import {LoggerService, NotificationService} from '@lc-services/*';
import {UtilService} from '../../../../services/util.service';
import {AbiTaxonomyApiService} from './abi-taxonomy-api.service';

@Injectable()
export class TaxonomyDataService {

  public records: Array<UnspscRecord>;
  public isBusy: boolean;
  public unspscFilter: string;
  public filteredRecords: Array<UnspscRecord>;

  constructor(private logger: LoggerService,
              private abiTaxonomyApiService: AbiTaxonomyApiService,
              private notificationService: NotificationService,
              private utilService: UtilService) {
  }

  public clearSearch(): void {
    this.records = null;
    this.unspscFilter = null;
    this.filteredRecords = null;
  }

  public getDisplayName(record: UnspscRecord): string {
    let displayName = '';
    if (record !== null) {
      if (this.utilService.isNullOrUndefined(record.level)) {
        record.level = this.determineRecordLevel(record);
      }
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
    this.abiTaxonomyApiService.getSegmentRecords().subscribe(response => {
        this.records = response;
        this.addCustomColumnsToRecords(this.records, 0);
        this.filteredRecords = this.records;
        this.isBusy = false;
      },
      () => {
        this.notificationService.errorMsg('An error occurred while fetching the taxonomy segments.', null);
        this.isBusy = false;
      });
  }

  public loadFamilies(segmentId: string): void {
    this.records = null;
    this.isBusy = true;
    this.abiTaxonomyApiService.getFamilyRecords(segmentId).subscribe(response => {
        this.records = response;
        this.addCustomColumnsToRecords(this.records, 1);
        this.filteredRecords = this.records;
        this.isBusy = false;
      },
      () => {
        this.notificationService.errorMsg('An error occurred while fetching the taxonomy families.', null);
        this.isBusy = false;
      });
  }

  public loadClasses(familyId: string): void {
    this.records = null;
    this.isBusy = true;
    this.abiTaxonomyApiService.getClassRecords(familyId).subscribe(response => {
        this.records = response;
        this.addCustomColumnsToRecords(this.records, 2);
        this.filteredRecords = this.records;
        this.isBusy = false;
      },
      () => {
        this.notificationService.errorMsg('An error occurred while fetching the taxonomy classes.', null);
        this.isBusy = false;
      });
  }

  public loadCommodities(classId: string): void {
    this.records = null;
    this.isBusy = true;
    this.abiTaxonomyApiService.getCommodityRecords(classId).subscribe(response => {
        this.records = response;
        this.addCustomColumnsToRecords(this.records, 3);
        this.filteredRecords = this.records;
        this.isBusy = false;
      },
      () => {
        this.notificationService.errorMsg('An error occurred while fetching the taxonomy commodities.', null);
        this.isBusy = false;
      });
  }

  public searchTaxonomies(startsWithCode: string, titlesContain: string): void {
    this.records = null;
    this.isBusy = true;
    this.abiTaxonomyApiService.search(startsWithCode, titlesContain).subscribe(response => {
        this.records = response;
        this.setCustomColumnsBasedOnData(this.records);
        this.filteredRecords = this.records;
        this.isBusy = false;
      },
      () => {
        this.notificationService.errorMsg('An error occurred while searching for the taxonomy matches.', null);
        this.isBusy = false;
      });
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

  public applyUnspscFilter(unspscFilter: string): void {
    if (this.utilService.isNullOrEmpty(unspscFilter)) {
      return;
    }
    this.unspscFilter = unspscFilter.toLocaleLowerCase();
    this.filteredRecords = [];
    this.records.forEach((record) => {
      let foundMatch: boolean = false;
      if ((!this.utilService.isNullOrEmpty(record.commodityId)) && (!this.utilService.isNullOrEmpty(record.commodityTitle))) {
        if ((record.commodityId.toLocaleLowerCase().indexOf(unspscFilter) >= 0) ||
          (record.commodityTitle.toLocaleLowerCase().indexOf(unspscFilter) >= 0)) {
          foundMatch = true;
        }
      } else if ((!this.utilService.isNullOrEmpty(record.classId)) && (!this.utilService.isNullOrEmpty(record.classTitle))) {
        if ((record.classId.toLocaleLowerCase().indexOf(unspscFilter) >= 0) ||
          (record.classTitle.toLocaleLowerCase().indexOf(unspscFilter) >= 0)) {
          foundMatch = true;
        }
      } else if ((!this.utilService.isNullOrEmpty(record.familyId)) && (!this.utilService.isNullOrEmpty(record.familyTitle))) {
        if ((record.familyId.toLocaleLowerCase().indexOf(unspscFilter) >= 0) ||
          (record.familyTitle.toLocaleLowerCase().indexOf(unspscFilter) >= 0)) {
          foundMatch = true;
        }
      } else if ((!this.utilService.isNullOrEmpty(record.segmentId)) && (!this.utilService.isNullOrEmpty(record.segmentTitle))) {
        if ((record.segmentId.toLocaleLowerCase().indexOf(unspscFilter) >= 0) ||
          (record.segmentTitle.toLocaleLowerCase().indexOf(unspscFilter) >= 0)) {
          foundMatch = true;
        }
      }

      if (foundMatch) {
        this.filteredRecords.push(record);
      }
    });
  }

  public addCustomColumnsToRecords(recordList: Array<UnspscRecord>, level: number): void {
    recordList.forEach((record) => {
      record.checked = false;
      record.level = level;
    });
  }

  public setCustomColumnsBasedOnData(recordList: Array<UnspscRecord>): void {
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
