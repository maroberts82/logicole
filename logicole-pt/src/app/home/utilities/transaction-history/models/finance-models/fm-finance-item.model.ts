export class FmFinanceItem {
  public workRequirementNumber: string;
  public projectNumber: string;
  public contractNumber: string;
  public projectContractType: string;
  public fmOrgCode: string;
  public fmOrgName: string;

  constructor(obj?: FmFinanceItem) {
    this.workRequirementNumber = obj && obj.workRequirementNumber || '';
    this.projectNumber = obj && obj.projectNumber || '';
    this.contractNumber = obj && obj.contractNumber || '';
    this.projectContractType = obj && obj.projectContractType || '';
    this.fmOrgCode = obj && obj.fmOrgCode || '';
    this.fmOrgName = obj && obj.fmOrgName || '';
  }
}
