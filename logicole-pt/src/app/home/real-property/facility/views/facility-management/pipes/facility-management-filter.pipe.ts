import {Pipe, PipeTransform} from '@angular/core';

@Pipe({
  name: 'facilityManagementFilterPipe',
  pure: false
})
export class FacilityManagementFilterPipe implements PipeTransform {

  public transform(viewResults: any[], filterTest: string): any[] {
    if (!viewResults || viewResults.length === 0) {
      return [];
    }
    if (!filterTest) {
      return viewResults;
    }
    filterTest = filterTest.toLowerCase();
    return viewResults.filter(facility => {
      let found = false;
      if (facility.siteRef.name.toLowerCase().includes(filterTest)) {
        found = true;
      }
      if (facility.name.toLowerCase().includes(filterTest)) {
        found = true;
      }
      if (facility.facilityNumber.toLowerCase().includes(filterTest)) {
        found = true;
      }
      if (facility.facilityRpuid.toLowerCase().includes(filterTest)) {
        found = true;
      }
      if (facility.yearBuilt.toLowerCase().includes(filterTest)) {
        found = true;
      }
      if (facility.facilityType.toLowerCase().includes(filterTest)) {
        found = true;
      }
      if (facility.assetType.toLowerCase().includes(filterTest)) {
        found = true;
      }
      if (facility.constructionType.toLowerCase().includes(filterTest)) {
        found = true;
      }
      if (facility.commandClaimantCode.toLowerCase().includes(filterTest)) {
        found = true;
      }
      return found;
    });
  }
}
