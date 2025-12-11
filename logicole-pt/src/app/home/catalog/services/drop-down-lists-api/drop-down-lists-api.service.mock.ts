import {Injectable} from '@angular/core';

@Injectable()
export class DropDownListsApiServiceMock {
  private listsAreLoaded: boolean = false;
  public productStatusList: Array<any> = [];
  public disposableReusableList: Array<any> = [];
  public sterileNonsterileList: Array<any> = [];
  public hazardCodeList: Array<any> = [];
  public latexCodeList: Array<any> = [];
  public genderList: Array<any> = [];
  public configurableItemList: Array<string> = ['Yes', 'No'];
  public customizableItemList: Array<string> = ['Yes', 'No'];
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
  public implantList: Array<string> = ['Yes', 'No'];
  public chargeableIndicatorList: Array<string> = ['Yes', 'No'];
  public ehrIndicatorList: Array<string> = ['Yes', 'No'];
  public enterpriseProductIdentifierTypeList: Array<string> = [];

  constructor() {
  }

  public loadDropDownLists() {
  }

}
