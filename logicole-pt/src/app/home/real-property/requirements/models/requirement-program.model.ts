
export class RequirementProgram {
  public id: string;
  public programType: string;
  public isFciIndicator: boolean;
  public engineeringNumber: string;
  public designFiscalYear: string;
  public programFiscalYear: string;
  public requirementSource: string;
  public localProjectNumber: string;
  public otherLocation: string;
  public designStatusExplanation: string;
  public designStatus: string;

  constructor(obj?: RequirementProgram) {
    this.id = obj && obj.id || '';
    this.programType = obj && obj.programType || null;
    this.isFciIndicator = obj && obj.isFciIndicator || null;
    this.engineeringNumber = obj && obj.engineeringNumber || '';
    this.designFiscalYear = obj && obj.designFiscalYear || '';
    this.programFiscalYear = obj && obj.programFiscalYear || '';
    this.requirementSource = obj && obj.requirementSource || null;
    this.localProjectNumber = obj && obj.localProjectNumber || '';
    this.otherLocation = obj && obj.otherLocation || '';
    this.designStatusExplanation = obj && obj.designStatusExplanation || null;
    this.designStatus = obj && obj.designStatus || null;
  }
}
