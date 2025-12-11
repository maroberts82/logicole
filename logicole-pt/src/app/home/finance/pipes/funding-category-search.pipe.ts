import { Pipe, PipeTransform } from '@angular/core';

@Pipe({
  name: 'fundingCategorySearchPipe'
})
export class FundingCategorySearchPipe implements PipeTransform {

  public transform(fundingCategories: any[], searchText: string): any[] {
    if (!fundingCategories || fundingCategories.length === 0) {
      return [];
    }
    if (!searchText) {
      return fundingCategories;
    }
    if (searchText) {
      searchText = searchText.toLowerCase();
    }
    return fundingCategories.filter(category => {
      let found = true;
      if (searchText) {
        found = false;
        if (category.name && category.name.toLowerCase().includes(searchText)) {
          found = true;
        }
        if (category.description && category.description.toLowerCase().includes(searchText)) {
          found = true;
        }
        if (category.status && category.status.toLowerCase().includes(searchText)) {
          found = true;
        }
        if (category.financialCommodityCode && category.financialCommodityCode.toLowerCase().includes(searchText)) {
          found = true;
        }
        if (category.financialCommodityCodeType && category.financialCommodityCodeType.toLowerCase().includes(searchText)) {
          found = true;
        }
        if (category.target && category.target.toString().includes(searchText)) {
          found = true;
        }
        if (category.objectClassCode && category.objectClassCode.toLowerCase().includes(searchText)) {
          found = true;
        }
        if (category.resourceCode && category.resourceCode.toLowerCase().includes(searchText)) {
          found = true;
        }
        if (category.commodityCodeRef) {
          if (category.commodityCodeRef.code && category.commodityCodeRef.code.toLowerCase().includes(searchText)) {
            found = true;
          }
          if (category.commodityCodeRef.type && category.commodityCodeRef.type.toLowerCase().includes(searchText)) {
            found = true;
          }
          if (category.commodityCodeRef.name && category.commodityCodeRef.name.toLowerCase().includes(searchText)) {
            found = true;
          }
          if (category.commodityCodeRef.commodityType && category.commodityCodeRef.commodityType.toLowerCase().includes(searchText)) {
            found = true;
          }
          if (category.commodityCodeRef.commodityClassName && category.commodityCodeRef.commodityClassName.toLowerCase().includes(searchText)) {
            found = true;
          }
        }
      }
      return (found);
    });
  }

}
