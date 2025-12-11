import {SectionConditionDistress} from './section-condition-distress.model';

export class SectionCondition {
  public dataSource: string = '';
  public conditionType: string = '';
  public currentConditionIndex: number = 0;
  public inspectorName: string = '';
  public inspectionType: string = '';
  public inspectionSampledInd: string = '';
  public inspectionEvent: string = '';
  public inspectionDate: Date;
  public initialConditionIndex: number = 0;
  public inspectionComments: string = '';
  public isCurrent: boolean = false;
  public distressDetails: SectionConditionDistress[] = [];

  // PT only
  public isNewRecord: boolean = false;
  public isMarkedForDelete: boolean = false;
  public conditionTypeLabel: string = null;

  constructor(obj?: SectionCondition) {
    this.dataSource = obj && obj.dataSource || '';
    this.conditionType = obj && obj.conditionType || '';
    this.currentConditionIndex = obj && obj.currentConditionIndex || 0;
    this.inspectorName = obj && obj.inspectorName || '';
    this.inspectionType = obj && obj.inspectionType || '';
    this.inspectionSampledInd = obj && obj.inspectionSampledInd || '';
    this.inspectionEvent = obj && obj.inspectionEvent || '';
    this.inspectionDate = obj && obj.inspectionDate || null;
    this.initialConditionIndex = obj && obj.initialConditionIndex || 0;
    this.inspectionComments = obj && obj.inspectionComments || '';
    this.isCurrent = obj && obj.isCurrent || false;
    if (obj && obj.distressDetails) {
      this.distressDetails = [];
      for (let i = 0; i < obj.distressDetails.length; i++) {
        this.distressDetails.push(new SectionConditionDistress(obj.distressDetails[i]));
      }
    } else {
      this.distressDetails = [];
    }

    // PT only
    this.isNewRecord = obj && obj.isNewRecord || false;
    this.isMarkedForDelete = obj && obj.isMarkedForDelete || false;
    this.conditionTypeLabel = obj && obj.conditionTypeLabel || null;
  }

  public getServerObject(): any {
    const { isNewRecord, isMarkedForDelete, conditionTypeLabel, ...rest } = this;
    return rest;
  }
}
