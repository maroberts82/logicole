import {Section} from './section.model';

export class SectionData {
  public sectionId: string = '';
  public quantity_1: number;
  public measurementUnit_1: string = '';
  public quantity_2: number;
  public measurementUnit_2: string = '';
  public sectionReplacementCost: number;
  public installYear: string = '';
  public installYearEstimatedInd: boolean = false;
  public renewalYear: string = '';
  public renewalYearEstimatedInd: boolean = false;
  public sectionAge: number;
  public remainingServiceLife: number;
  public externalSystemSectionGuid: string = '';
  public designLife: number;
  public designLifeRemaining: number;
  public sectionConditionIndex: number;
  public isLinkedToSMS: boolean = false;

  constructor(obj?: Section) {
    this.sectionId = obj && obj.id || '';
    this.quantity_1 = obj && obj.quantity_1 || 0;
    this.measurementUnit_1 = obj && obj.measurementUnit_1 || '';
    this.quantity_2 = obj && obj.quantity_2 || 0;
    this.measurementUnit_2 = obj && obj.measurementUnit_2 || '';
    this.sectionReplacementCost = obj && obj.sectionReplacementCost || 0;
    this.installYear = obj && obj.installYear || '';
    this.installYearEstimatedInd = obj && obj.installYearEstimatedInd || false;
    this.renewalYear = obj && obj.renewalYear || '';
    this.renewalYearEstimatedInd = obj && obj.renewalYearEstimatedInd || false;
    this.sectionAge = obj && obj.sectionAge || 0;
    this.remainingServiceLife = obj && obj.remainingServiceLife || 0;
    this.externalSystemSectionGuid = obj && obj.externalSystemSectionGuid || null;
    this.designLife = obj && obj.designLife || 0;
    this.designLifeRemaining = obj && obj.designLifeRemaining || 0;
    this.sectionConditionIndex = obj && obj.sectionConditionIndex || 0;
    this.isLinkedToSMS = obj && obj.isLinkedToSMS || false;
  }
}
