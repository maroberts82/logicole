import {Injectable} from '@angular/core';
import {LoggerService} from '@lc-logger-service';
import {HttpClient} from '@angular/common/http';
import {ApiConstants} from '@lc-constants/*';
import {ApiService} from '../../../../services/api.service';
import {LoaderService} from '../../../../services/loader.service';
import {AuthenticationService} from '@lc-services/*';
import {CriticalItemCategoryRef} from '@lc-abi-models';
import {PackageUnit} from '../../../abi-search/models/package-unit.model';
import {UtilService} from '../../../../services/util.service';

@Injectable(
  {providedIn: 'root'}
)
export class PackageUnitApiService extends ApiService {
  public packageUnitList: Array<any> = [];
  public sizeUnitList: Array<any> = [];
  public weightUnitList: Array<any> = [];

  private packageUnitsMap: Map<String, PackageUnit> = new Map<String, PackageUnit>();
  private sizeUnitsMap: Map<String, PackageUnit> = new Map<String, PackageUnit>();
  private weightUnitsMap: Map<String, PackageUnit> = new Map<String, PackageUnit>();

  constructor(logger: LoggerService,
              http: HttpClient,
              authenticationService: AuthenticationService,
              private utilService: UtilService,
              protected loaderService: LoaderService) {
    super(ApiConstants.ABI_API, logger, http, authenticationService, loaderService);
    this.loadDropDownLists();
  }

  public loadDropDownLists(): void {
    this.getPackageUnitList().subscribe(response => {
      this.packageUnitList = [];
      for (let i: number = 0; i < response.length; i++) {
        const record: PackageUnit = response[i];
        if (record.isPackUnit) {
          this.packageUnitList.push({
            text: this.formatUnitText(record),
            value: record.ansiPackUnit
          });
          this.packageUnitsMap.set(record.ansiPackUnit, record);
        }
      }
    });
    this.getSizeUnitList().subscribe(response => {
      this.sizeUnitList = [];
      for (let i: number = 0; i < response.length; i++) {
        const record: PackageUnit = response[i];
        if (record.isSizeUnit) {
          this.sizeUnitList.push({
            text: this.formatUnitText(record),
            value: record.ansiPackUnit
          });
          this.sizeUnitsMap.set(record.ansiPackUnit, record);
        }
      }
    });
    this.getWeightUnitList().subscribe(response => {
      this.weightUnitList = [];
      for (let i: number = 0; i < response.length; i++) {
        const record: PackageUnit = response[i];
        if (record.isWeightUnit) {
          this.weightUnitList.push({
            text: this.formatUnitText(record),
            value: record.ansiPackUnit
          });
          this.weightUnitsMap.set(record.ansiPackUnit, record);
        }
      }
    });

  }

  public getPackageUnitList() {
    return this.get('getPackageUnitList');
  }

  public getSizeUnitList() {
    return this.get('getSizeUnitList');
  }

  public getWeightUnitList() {
    return this.get('getWeightUnitList');
  }

  public getPackageUnitTextByAnsiPackUnit(ansiPackUnit: string): string {
    let packageUnitText: string = null;
    if (!this.utilService.isStringNullOrEmpty(ansiPackUnit)) {
      packageUnitText = this.packageUnitsMap.get(ansiPackUnit).packText;
    }
    return packageUnitText;
  }

  public getSizeUnitTextByAnsiPackUnit(ansiPackUnit: string): string {
    let packageUnitText: string = null;
    if (!this.utilService.isStringNullOrEmpty(ansiPackUnit)) {
      packageUnitText = this.sizeUnitsMap.get(ansiPackUnit).packText;
    }
    return packageUnitText;
  }

  public getWeightUnitTextByAnsiPackUnit(ansiPackUnit: string): string {
    let packageUnitText: string = null;
    if (!this.utilService.isStringNullOrEmpty(ansiPackUnit)) {
      packageUnitText = this.weightUnitsMap.get(ansiPackUnit).packText;
    }
    return packageUnitText;
  }

  public getPackageUnitByAnsiPackUnit(ansiPackUnit: string): PackageUnit {
    let packageUnit: PackageUnit = null;
    if (!this.utilService.isStringNullOrEmpty(ansiPackUnit)) {
      packageUnit = this.packageUnitsMap.get(ansiPackUnit);
    }
    return packageUnit;
  }

  private formatUnitText(record: PackageUnit): string {
    return record.packText + ' (' + record.ansiPackUnit + ')';
  }
}
