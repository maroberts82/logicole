import {Injectable} from '@angular/core';
import {EhrInternalApiService} from '../../ehr/services/ehr-internal-api.service';
import {NotificationService} from '../../../../services/core';
import {UtilService} from '../../../../services/util.service';

@Injectable()
export class AbiRecordNavigationService {
  private productsData: Array<any> = null;
  private lastSearchFilter: string = null;
  public rowsReturned: number = 0;
  public selectedRecord: any;
  public selectedRecordPage: number;
  public selectedRecordIndex: number;
  private initialRecord: any;
  public dataNeedsRefresh: boolean = false;
  public isSelectedProductEhr: boolean = false;

  constructor(private ehrInternalApiService: EhrInternalApiService, private utilService: UtilService,
              private notificationService: NotificationService) {
  }

  public clearProductsData(): void {
    this.productsData = [];
    this.rowsReturned = 0;
  }

  public clearLastSearchFilter(): void {
    this.lastSearchFilter = null;
  }

  public setLastSearchFilter(searchFilter: string): void {
    this.lastSearchFilter = searchFilter;
  }

  public getLastSearchFilter(): string {
    return this.lastSearchFilter;
  }

  public setProductsData(list: Array<any>): void {
    this.productsData = list;
  }

  public getProductsData(): Array<any> {
    if (this.productsData === null) {
      this.productsData = [];
    }
    return this.productsData;
  }

  public goToPageIndex(pageIndex: number): void {
    let productRecord: any = null;
    const dataSet = this.getProductsData();
    if ((dataSet !== null) && (dataSet.length > pageIndex)) {
      productRecord = dataSet[pageIndex];
    }
    if (productRecord !== null) {
      this.setInitialRecord(productRecord);
    }
  }

  public setInitialRecord(record: any): void {
    if (record != null) {
      this.initialRecord = record;
    } else {
      this.initialRecord = null;
    }
    this.resetSelectedRecord();
  }

  public resetSelectedRecord() {
    if (this.initialRecord !== null) {
      this.selectedRecord = this.utilService.deepCopy(this.initialRecord);
      this.selectedRecordIndex = this.findRecordIndexById(this.getProductsData(), this.selectedRecord.id);
      this.selectedRecordPage = this.selectedRecordIndex + 1;
    } else {
      this.selectedRecord = null;
      this.selectedRecordIndex = -1;
      this.selectedRecordPage = -1;
    }
  }

  public selectedRecordHasChanges(overrodeDeltaEnterpriseProductIdentifier: boolean): boolean {
    let selectedRecordHasChanges: boolean = false;

    if ((this.selectedRecord !== null) && (this.selectedRecord !== undefined) &&
      (this.initialRecord !== null) && (this.initialRecord !== undefined)) {
      const selected = this.utilService.deepCopy(this.selectedRecord);
      const initial = this.utilService.deepCopy(this.initialRecord);

      // NOTE: Setting fields I don't want to compare to null.
      // tried using 'delete' to remove the property, but that didn't work.
      selected.publishedDate = null;
      selected.updatedDate = null;
      selected.index = null;
      if ((selected.packaging !== null) && (selected.packaging !== undefined)) {
        for (let i = 0; i < selected.packaging.length; i++) {
          const packagingItem = selected.packaging[i];
          packagingItem.$$hasKey = null;
          packagingItem.index = null;
        }
      }

      initial.publishedDate = null;
      initial.updatedDate = null;
      initial.index = null;
      if ((initial.packaging !== null) && (initial.packaging !== undefined)) {
        for (let i = 0; i < initial.packaging.length; i++) {
          const packagingItem = initial.packaging[i];
          packagingItem.$$hasKey = null;
          packagingItem.index = null;
        }
      }

      if (overrodeDeltaEnterpriseProductIdentifier) {
        selected.enterpriseProductIdentifier = null;
        selected.enterpriseProductIdentifierType = null;
        selected.siteCount = null;
        selected.inUseIndicator = null;

        initial.enterpriseProductIdentifier = null;
        initial.enterpriseProductIdentifierType = null;
        initial.siteCount = null;
        initial.inUseIndicator = null;
      }

      // Format empty strings to null before comparison
      const formatSelectedJson = JSON.stringify(selected).split('\"\"').join('null');
      const formatInitialJson = JSON.stringify(initial).split('\"\"').join('null');

      selectedRecordHasChanges = formatSelectedJson !== formatInitialJson;
    }
    return selectedRecordHasChanges;
  }

  public updateProductsDataRecord(updatedRecord: any): void {
    const recordId = updatedRecord.id;
    const index = this.findRecordIndexById(this.productsData, recordId);
    if (index !== -1) {
      this.productsData[index] = updatedRecord;
    }
    this.dataNeedsRefresh = true;
  }

  public removeRecord(index: number): number {
    const productList: Array<any> = this.getProductsData();
    const recordToFind: any = productList[index];
    const productListIndex: number = this.findPageIndexInProductsDataList(recordToFind);

    let newIndex: number = index;
    productList.splice(productListIndex, 1);
    if (newIndex >= productList.length) {
      newIndex--;
    }

    return newIndex;
  }

  public findPageIndexInProductsDataList(recordToFind: any): number {
    let index: number = -1;
    const recordId = recordToFind.id;
    const list: Array<any> = this.getProductsData();
    if ((list !== null) && (list !== undefined) && (recordToFind !== null) && (recordToFind !== undefined)) {
      index = this.findRecordIndexById(list, recordId);
    }
    return index;
  }

  private findRecordIndexById(list: Array<any>, recordId: string): number {
    let index = -1;
    if ((list !== null) && (list !== undefined)) {
      for (let x = 0; x < list.length; x++) {
        if (list[x].id === recordId) {
          index = x;
          break;
        }
      }
    }
    return index;
  }

  public isProductEhr()  {
    this.ehrInternalApiService.enterpriseProductIdentifierIsEHREnabled(
      this.selectedRecord.enterpriseProductIdentifier
    ).subscribe(response => {
        this.isSelectedProductEhr = response;
      },
      () => {
        this.notificationService.errorMsg('Unable to determine if Record is synced in EHR.');
      });
  }

}
