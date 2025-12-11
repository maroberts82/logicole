import { Pipe, PipeTransform } from '@angular/core';

@Pipe({
  name: 'fundingNodeSearchPipe'
})
export class FundingNodeSearchPipe implements PipeTransform {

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

  public transform(fundingNodes: any[], searchText: string, statusFilter?: string, typeFilter?: string, filterField?: string): any[] {
    if (!fundingNodes || fundingNodes.length === 0) {
      return [];
    }
    if (!searchText && !statusFilter && !typeFilter) {
      return fundingNodes;
    }
    if (searchText) {
      searchText = searchText.toLowerCase();
    }

    return fundingNodes.filter(fundingNode => {
      let found = true;
      let statusFound = true;
      let typeFound = true;
      if (searchText && filterField) {
        found = false;
        const property: any = this.getProperty(fundingNode, filterField);
        if (property !== null && property !== undefined) {
          if (this.isString(property) && property.toLowerCase().includes(searchText)) {
            found = true;
          }
          if (!isNaN(property) && property.toString().includes(searchText)) {
            found = true;
          }
          for (const child of fundingNode.children) {
            const childProperty: any = this.getProperty(child, filterField);
            if (property !== null && childProperty !== undefined) {
              if (this.isString(childProperty) && childProperty.toLowerCase().includes(searchText)) {
                found = true;
              }
              if (!isNaN(childProperty) && childProperty.toString().includes(searchText)) {
                found = true;
              }
            }
          }
        }
      } else if (searchText) {
        found = false;
        if (fundingNode.name && fundingNode.name.toLowerCase().includes(searchText)) {
          found = true;
        }
        if (fundingNode.description && fundingNode.description.toLowerCase().includes(searchText)) {
          found = true;
        }
        if (fundingNode.status && fundingNode.status.toLowerCase().includes(searchText)) {
          found = true;
        }
        if (fundingNode.type && fundingNode.type.toLowerCase().includes(searchText)) {
          found = true;
        }
        if (fundingNode.fiscalYear && fundingNode.fiscalYear.toLowerCase().includes(searchText)) {
          found = true;
        }
        if (fundingNode.target && fundingNode.target.toString().includes(searchText)) {
          found = true;
        }
        if (fundingNode.targetLevel && fundingNode.targetLevel.toLowerCase().includes(searchText)) {
          found = true;
        }
        if (fundingNode.financialSystmeRef && fundingNode.financialSystmeRef.name.toLowerCase().includes(searchText)) {
          found = true;
        }
        if (fundingNode.fundingSourceRef && fundingNode.fundingSourceRef.sloa) {
          if (fundingNode.fundingSourceRef.sloa.mainAccountCode && fundingNode.fundingSourceRef.sloa.mainAccountCode.toLowerCase().includes(searchText)) {
            found = true;
          }
          if (fundingNode.fundingSourceRef.sloa.mainAccountType && fundingNode.fundingSourceRef.sloa.mainAccountType.toLowerCase().includes(searchText)) {
            found = true;
          }
          if (fundingNode.fundingSourceRef.sloa.departmentRegular && fundingNode.fundingSourceRef.sloa.departmentRegular.toLowerCase().includes(searchText)) {
            found = true;
          }
          if (fundingNode.fundingSourceRef.sloa.departmentTransfer && fundingNode.fundingSourceRef.sloa.departmentTransfer.toLowerCase().includes(searchText)) {
            found = true;
          }
          if (fundingNode.fundingSourceRef.sloa.functionalArea && fundingNode.fundingSourceRef.sloa.functionalArea.toLowerCase().includes(searchText)) {
            found = true;
          }
          if (fundingNode.fundingSourceRef.sloa.subAccount && fundingNode.fundingSourceRef.sloa.subAccount.toLowerCase().includes(searchText)) {
            found = true;
          }
          if (fundingNode.fundingSourceRef.sloa.availabilityType && fundingNode.fundingSourceRef.sloa.availabilityType.toLowerCase().includes(searchText)) {
            found = true;
          }
          if (fundingNode.fundingSourceRef.sloa.agencyDisbursingId && fundingNode.fundingSourceRef.sloa.agencyDisbursingId.toLowerCase().includes(searchText)) {
            found = true;
          }
          if (fundingNode.fundingSourceRef.sloa.agencyAccountingId && fundingNode.fundingSourceRef.sloa.agencyAccountingId.toLowerCase().includes(searchText)) {
            found = true;
          }
          if (fundingNode.fundingSourceRef.sloa.businessEventType && fundingNode.fundingSourceRef.sloa.businessEventType.toLowerCase().includes(searchText)) {
            found = true;
          }
          if (fundingNode.fundingSourceRef.sloa.fundCode && fundingNode.fundingSourceRef.sloa.fundCode.toLowerCase().includes(searchText)) {
            found = true;
          }
          if (fundingNode.fundingSourceRef.sloa.budgetSubActivity && fundingNode.fundingSourceRef.sloa.budgetSubActivity.toLowerCase().includes(searchText)) {
            found = true;
          }
          if (fundingNode.fundingSourceRef.sloa.reimbursable && fundingNode.fundingSourceRef.sloa.reimbursable.toLowerCase().includes(searchText)) {
            found = true;
          }
          if (fundingNode.fundingSourceRef.sloa.fundingCenter && fundingNode.fundingSourceRef.sloa.fundingCenter.toLowerCase().includes(searchText)) {
            found = true;
          }
          if (fundingNode.fundingSourceRef.sloa.subAllocationHolder && fundingNode.fundingSourceRef.sloa.subAllocationHolder.toLowerCase().includes(searchText)) {
            found = true;
          }
          if (fundingNode.fundingSourceRef.sloa.activity && fundingNode.fundingSourceRef.sloa.activity.toLowerCase().includes(searchText)) {
            found = true;
          }
          if (fundingNode.fundingSourceRef.sloa.budgetActivity && fundingNode.fundingSourceRef.sloa.budgetActivity.toLowerCase().includes(searchText)) {
            found = true;
          }
          if (fundingNode.fundingSourceRef.sloa.budgetAllotmentLineItemId
            && fundingNode.fundingSourceRef.sloa.budgetAllotmentLineItemId.toLowerCase().includes(searchText)) {
            found = true;
          }
          if (fundingNode.fundingSourceRef.sloa.budgetLineItemId && fundingNode.fundingSourceRef.sloa.budgetLineItemId.toLowerCase().includes(searchText)) {
            found = true;
          }
          if (fundingNode.fundingSourceRef.sloa.costCenter && fundingNode.fundingSourceRef.sloa.costCenter.toLowerCase().includes(searchText)) {
            found = true;
          }
          if (fundingNode.fundingSourceRef.sloa.projectIdentifier && fundingNode.fundingSourceRef.sloa.projectIdentifier.toLowerCase().includes(searchText)) {
            found = true;
          }
          if (fundingNode.fundingSourceRef.sloa.workOrderId && fundingNode.fundingSourceRef.sloa.workOrderId.toLowerCase().includes(searchText)) {
            found = true;
          }
        }
        for (const child of fundingNode.children) {
          if (child.name && child.name.toLowerCase().includes(searchText)) {
            found = true;
          }
          if (child.description && child.description.toLowerCase().includes(searchText)) {
            found = true;
          }
          if (child.status && child.status.toLowerCase().includes(searchText)) {
            found = true;
          }
          if (child.type && child.type.toLowerCase().includes(searchText)) {
            found = true;
          }
          if (child.fiscalYear && child.fiscalYear.toLowerCase().includes(searchText)) {
            found = true;
          }
          if (child.target && child.target.toString().includes(searchText)) {
            found = true;
          }
          if (child.targetLevel && child.targetLevel.toLowerCase().includes(searchText)) {
            found = true;
          }
          if (child.financialSystmeRef && child.financialSystmeRef.name.toLowerCase().includes(searchText)) {
            found = true;
          }
        }
      }
      if (statusFilter) {
        statusFound = false;
        if (statusFilter && fundingNode.status && statusFilter === 'INACTIVE') {
          if (fundingNode.status.toUpperCase() !== 'ACTIVE') {
            statusFound = true;
          }
        } else if (statusFilter && fundingNode.status && fundingNode.status.toUpperCase() === statusFilter) {
          statusFound = true;
        }
      }
      if (typeFilter && typeFilter !== 'All Types') {
        typeFound = false;
        for (const child of fundingNode.children) {
          if (child.usage && child.usage.length > 0) {
            for (const usage of child.usage) {
              if (usage === typeFilter) {
                typeFound = true;
              }
            }
          }
        }
      }
      return (found && statusFound && typeFound);
    });
  }

}
