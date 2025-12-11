import { Pipe, PipeTransform } from '@angular/core';

@Pipe({
  name: 'fundingSourceSearchPipe'
})
export class FundingSourceSearchPipe implements PipeTransform {

  private getProperty (value: { [key: string]: any}, key: string): number|string {
    if (value == null || typeof value !== 'object') {
      return undefined;
    }
    const keys: string[] = key.split('.');
    let result: any = value[keys.shift()];
    for (const key of keys) {
      if (result === null || result === undefined) { // check null or undefined
        return undefined;
      }

      result = result[key];
    }

    return result;
  }

  private isString(arg: any): arg is string {
    return arg.toLowerCase !== undefined;
  }

  public transform(fundingSources: any[], searchText: string, statusFilter: string, typeFilter: string, filterField: string): any[] {
    if (!fundingSources || fundingSources.length === 0) {
      return [];
    }
    if (!searchText && !statusFilter && !typeFilter) {
      return fundingSources;
    }
    if (searchText) {
      searchText = searchText.toLowerCase();
    }
    return fundingSources.filter(fundingSource => {
      let found = true;
      let statusFound = true;
      let typeFound = true;
      if (searchText && filterField) {
        found = false;
        const property: any = this.getProperty(fundingSource, filterField);
        if (property !== null && property !== undefined) {
          if (this.isString(property) && property.toLowerCase().includes(searchText)) {
            found = true;
          }
          if (!isNaN(property) && property.toString().includes(searchText)) {
            found = true;
          }
        }
      } else if (searchText) {
        found = false;
        if (fundingSource.id.includes(searchText)) {
          found = true;
        }
        if (fundingSource.name && fundingSource.name.toLowerCase().includes(searchText)) {
          found = true;
        }
        if (fundingSource.description && fundingSource.description.toLowerCase().includes(searchText)) {
          found = true;
        }
        if (fundingSource.status && fundingSource.status.toLowerCase().includes(searchText)) {
          found = true;
        }
        if (fundingSource.type && fundingSource.type.toLowerCase().includes(searchText)) {
          found = true;
        }
        if (fundingSource.subtype && fundingSource.subtype.toLowerCase().includes(searchText)) {
          found = true;
        }
        if (fundingSource.owningOrg.label && fundingSource.owningOrg.label.toLowerCase().includes(searchText)) {
          found = true;
        }
        if (fundingSource.financialSystmeRef && fundingSource.financialSystmeRef.name.toLowerCase().includes(searchText)) {
          found = true;
        }
        if (fundingSource.beginDate !== undefined && fundingSource.beginDate !== null) {
          const tryDate: Date = new Date(fundingSource.beginDate);
          if (tryDate.toString().toLowerCase().includes(searchText)) {
            found = true;
          }
        }
        if (fundingSource.endDate !== undefined && fundingSource.endDate !== null) {
          const tryDate: Date = new Date(fundingSource.endDate);
          if (tryDate.toString().toLowerCase().includes(searchText)) {
            found = true;
          }
        }
        if (fundingSource.startFiscalYear && fundingSource.startFiscalYear.toLowerCase().includes(searchText)) {
          found = true;
        }
        if (fundingSource.endFiscalYear && fundingSource.endFiscalYear.toLowerCase().includes(searchText)) {
          found = true;
        }
        if (fundingSource.expirationDate !== undefined && fundingSource.expirationDate !== null) {
          const tryDate: Date = new Date(fundingSource.expirationDate);
          if (tryDate.toString().toLowerCase().includes(searchText)) {
            found = true;
          }
        }
        if (fundingSource.sloa !== undefined && fundingSource.sloa !== null) {
          if (fundingSource.sloa.mainAccountCode && fundingSource.sloa.mainAccountCode.toLowerCase().includes(searchText)) {
            found = true;
          }
          if (fundingSource.sloa.mainAccountType && fundingSource.sloa.mainAccountType.toLowerCase().includes(searchText)) {
            found = true;
          }
          if (fundingSource.sloa.departmentRegular && fundingSource.sloa.departmentRegular.toLowerCase().includes(searchText)) {
            found = true;
          }
          if (fundingSource.sloa.departmentTransfer && fundingSource.sloa.departmentTransfer.toLowerCase().includes(searchText)) {
            found = true;
          }
          if (fundingSource.sloa.functionalArea && fundingSource.sloa.functionalArea.toLowerCase().includes(searchText)) {
            found = true;
          }
          if (fundingSource.sloa.subAccount && fundingSource.sloa.subAccount.toLowerCase().includes(searchText)) {
            found = true;
          }
          if (fundingSource.sloa.availabilityType && fundingSource.sloa.availabilityType.toLowerCase().includes(searchText)) {
            found = true;
          }
          if (fundingSource.sloa.agencyDisbursingId && fundingSource.sloa.agencyDisbursingId.toLowerCase().includes(searchText)) {
            found = true;
          }
          if (fundingSource.sloa.agencyAccountingId && fundingSource.sloa.agencyAccountingId.toLowerCase().includes(searchText)) {
            found = true;
          }
          if (fundingSource.sloa.businessEventType && fundingSource.sloa.businessEventType.toLowerCase().includes(searchText)) {
            found = true;
          }
          if (fundingSource.sloa.fundCode && fundingSource.sloa.fundCode.toLowerCase().includes(searchText)) {
            found = true;
          }
          if (fundingSource.sloa.budgetSubActivity && fundingSource.sloa.budgetSubActivity.toLowerCase().includes(searchText)) {
            found = true;
          }
          if (fundingSource.sloa.reimbursable && fundingSource.sloa.reimbursable.toLowerCase().includes(searchText)) {
            found = true;
          }
          if (fundingSource.sloa.fundingCenter && fundingSource.sloa.fundingCenter.toLowerCase().includes(searchText)) {
            found = true;
          }
          if (fundingSource.sloa.subAllocationHolder && fundingSource.sloa.subAllocationHolder.toLowerCase().includes(searchText)) {
            found = true;
          }
          if (fundingSource.sloa.activity && fundingSource.sloa.activity.toLowerCase().includes(searchText)) {
            found = true;
          }
          if (fundingSource.sloa.budgetActivity && fundingSource.sloa.budgetActivity.toLowerCase().includes(searchText)) {
            found = true;
          }
          if (fundingSource.sloa.budgetAllotmentLineItemId && fundingSource.sloa.budgetAllotmentLineItemId.toLowerCase().includes(searchText)) {
            found = true;
          }
          if (fundingSource.sloa.budgetLineItemId && fundingSource.sloa.budgetLineItemId.toLowerCase().includes(searchText)) {
            found = true;
          }
          if (fundingSource.sloa.costCenter && fundingSource.sloa.costCenter.toLowerCase().includes(searchText)) {
            found = true;
          }
          if (fundingSource.sloa.projectIdentifier && fundingSource.sloa.projectIdentifier.toLowerCase().includes(searchText)) {
            found = true;
          }
          if (fundingSource.sloa.workOrderId && fundingSource.sloa.workOrderId.toLowerCase().includes(searchText)) {
            found = true;
          }
        }
      }
      if (statusFilter) {
        statusFound = false;
        if (statusFilter && fundingSource.status && statusFilter === 'INACTIVE') {
          if (fundingSource.status.toUpperCase() !== 'ACTIVE') {
            statusFound = true;
          }
        } else if (statusFilter && fundingSource.status && fundingSource.status.toUpperCase() === statusFilter) {
          statusFound = true;
        }
      }
      if (typeFilter && typeFilter !== 'All Types') {
        typeFound = (fundingSource.subType && fundingSource.subType.toLowerCase() === typeFilter.toLowerCase());
      }
      return (found && statusFound && typeFound);
    });
  }

}
