import {ApiConstants} from '@lc-constants/*';
import {AuthenticationService, LoggerService} from '@lc-services/*';
import {HttpClient} from '@angular/common/http';
import {Injectable} from '@angular/core';
import {Observable} from 'rxjs';
import {ApiService} from '../../../../services/api.service';
import {CriticalItemCategoryRef} from '@lc-abi-models';
import {LoaderService} from '../../../../services/loader.service';

@Injectable()
export class DropDownListsApiService extends ApiService {

  private listsAreLoaded: boolean = false;
  public productStatusList: Array<any> = [];
  public disposableReusableList: Array<any> = [];
  public sterileNonsterileList: Array<any> = [];
  public hazardCodeList: Array<any> = [];
  public latexCodeList: Array<any> = [];
  public genderList: Array<any> = [];
  public configurableItemList: Array<string> = ['Yes', 'No'];
  public customizableItemList: Array<string> = ['Yes', 'No'];
  public implantList: Array<string> = ['Yes', 'No'];
  public chargeableIndicatorList: Array<string> = ['Yes', 'No'];
  public ehrIndicatorList: Array<string> = ['Yes', 'No'];
  public brandGenericList: Array<any> = [];
  public deaCodeList: Array<any> = [];
  public dosageFormList: Array<any> = [];
  public drugCategoryCodeList: Array<any> = [];
  public manufacturerTypeaheadList: Array<any> = [];
  public documentTypeList: Array<any> = [];
  public packageUnitList: Array<any> = [];
  public commodityTypeList: Array<string> = [];
  public gudidIdentifierTypeList: Array<string> = [];
  public netContentTextList: Array<string> = [];
  public productNounList: Array<string> = [];
  public productTypeList: Array<string> = [];
  public enterpriseProductIdentifierTypeList: Array<string> = [];
  public criticalItemCategoryList: Array<any> = [];

  constructor(authenticationService: AuthenticationService,
              http: HttpClient,
              logger: LoggerService,
              loaderService: LoaderService) {
    super(ApiConstants.ABI_STAGING_LOOKUP_API, logger, http, authenticationService, loaderService);
    this.loadDropDownLists();
  }

  public loadDropDownLists() {
    this.getEnterpriseProductIdentifierTypeList().subscribe(response => {
      this.enterpriseProductIdentifierTypeList = response;
    });

    this.getCriticalItemCategoryList().subscribe(response => {
      this.criticalItemCategoryList = [];
      for (let i: number = 0; i < response.length; i++) {
        const record: CriticalItemCategoryRef = response[i];

        this.criticalItemCategoryList.push({
          text: record.name,
          value: record.id
        });

      }
    });

    // Lists before this if statement will always be refreshed when loadDropDownLists() is
    // called; lists after this if statement will be 'cached'.
    if (this.listsAreLoaded) {
      return;
    }
    this.listsAreLoaded = true;

    this.getPackageUnitList().subscribe(response => {
      this.packageUnitList = response;
    });

    this.getProductStatusList().subscribe(response => {
      this.productStatusList = response;
    });
    this.getDisposableReusableList().subscribe(response => {
      this.disposableReusableList = response;
    });
    this.getSterileNonSterileList().subscribe(response => {
      this.sterileNonsterileList = response;
    });
    this.getHazardCodeList().subscribe(response => {
      this.hazardCodeList = response;
    });
    this.getLatexCodeList().subscribe(response => {
      this.latexCodeList = response;
    });
    this.getGenderList().subscribe(response => {
      this.genderList = response;
    });

    this.getBrandGenericList().subscribe((response: string[]) => {
      this.brandGenericList = response.sort();
    });

    this.getDeaCodeList().subscribe((response: string[]) => {
      this.deaCodeList = response.sort();
    });

    this.getDosageFormList().subscribe(response => {
      this.dosageFormList = response;
    });

    this.getDrugCategoryCodeList().subscribe(response => {
      this.drugCategoryCodeList = response;
    });

    this.manufacturerTypeaheadList = [];

    this.getDocumentTypeList().subscribe(response => {
      this.documentTypeList = response;
    });

    this.getCommodityTypeList().subscribe(response => {
      this.commodityTypeList = response;
      this.sortStringList(this.commodityTypeList);
    });

    this.getGudidIdentifierTypeList().subscribe((response: string[]) => {
      this.gudidIdentifierTypeList = response.sort();
    });

    this.getNetContentTextList().subscribe(response => {
      this.netContentTextList = response;
    });

    this.getProductNounList().subscribe(response => {
      this.productNounList = response;
    });

    this.getProductTypeList().subscribe(response => {
      this.productTypeList = response;
    });

  }

  private getPackageUnitList() {
    return this.get('getPackageUnitList');
  }

  private getProductStatusList() {
    return this.get('getProductStatusList');
  }

  private getDisposableReusableList() {
    return this.get('getDisposableReusableList');
  }

  private getSterileNonSterileList() {
    return this.get('getSterileNonSterileList');
  }

  private getHazardCodeList() {
    return this.get('getHazardCodeList');
  }

  private getLatexCodeList() {
    return this.get('getLatexCodeList');
  }

  private getGenderList() {
    return this.get('getGenderList');
  }

  private getBrandGenericList() {
    return this.get('getBrandGenericList');
  }

  private getDeaCodeList() {
    return this.get('getDeaCodeList');
  }

  private getDosageFormList() {
    return this.get('getDosageFormList');
  }

  private getDrugCategoryCodeList() {
    return this.get('getDrugCategoryCodeList');
  }

  private getDocumentTypeList() {
    return this.get('getDocumentTypeList');
  }

  private getCommodityTypeList() {
    return this.get('getCommodityTypeList');
  }

  private getGudidIdentifierTypeList() {
    return this.get('getGudidIdentifierTypeList');
  }

  private getNetContentTextList() {
    return this.get('getNetContentTextList');
  }

  private getEnterpriseProductIdentifierTypeList() {
    return this.get('getEnterpriseProductIdentifierTypeList');
  }

  private getCriticalItemCategoryList(): Observable<CriticalItemCategoryRef[]> {
    return this.get( 'getCriticalItemCategoryList');
  }

  public getProductNounList(): Observable<string[]> {
    return this.get('getProductNounList');
  }

  public getProductTypeList(): Observable<string[]> {
    return this.get('getProductTypeList');
  }

  public reloadEnterpriseProductIdentifierTypeList() {
    this.getEnterpriseProductIdentifierTypeList().subscribe(response => {
      this.enterpriseProductIdentifierTypeList = response;
    });
  }

  public reloadPackageUnitList() {
    this.getPackageUnitList().subscribe(response => {
      this.packageUnitList = response;
    });
  }

  public reloadProductNounList(){
    this.getProductNounList().subscribe(response => {
      this.productNounList = response;
    });
  }

  public reloadProductTypeList() {
    this.getProductTypeList().subscribe(response => {
      this.productTypeList = response;
    });
  }

  public reloadNetContentTextList() {
    this.getNetContentTextList().subscribe(response => {
      this.netContentTextList = response;
    });
  }

  public reloadCriticalItemCategoryList(){
    this.getCriticalItemCategoryList().subscribe(response => {
      this.criticalItemCategoryList = [];
      for (let i: number = 0; i < response.length; i++) {
        const record: CriticalItemCategoryRef = response[i];

        this.criticalItemCategoryList.push({
          text: record.name,
          value: record.id
        });
      }
    });
  }

  private sortStringList(listObject: Array<any>) {
    listObject.sort((left, right) => {
      if (left === null) {
        return 1;
      } else if (right === null) {
        return -1;
      } else {
        return (left.localeCompare(right));
      }
    });
  }

}
