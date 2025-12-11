import {ProjectTypeRef} from './project-type-ref.model';
import {ProjectCodeRef} from './project-code-ref.model';

export class ProjectClassification {
  public id: string;
  public typeRefList: ProjectTypeRef[] = [];
  public rpirTypeRefList: ProjectTypeRef[] = [];
  public codeRefList: ProjectCodeRef[] = [];
  public priority: number = 0;
  public designFiscalYear: string = '';
  public workFiscalYear: string = '';
  public workOrderNumber: string = '';

  constructor(obj?: ProjectClassification) {
    this.id = obj?.id || '';
    this.typeRefList = obj?.typeRefList?.map(type => new ProjectTypeRef(type)) || [];
    this.rpirTypeRefList = obj?.rpirTypeRefList?.map(type => new ProjectTypeRef(type)) || [];
    this.codeRefList = obj?.codeRefList?.map(code => new ProjectCodeRef(code)) || [];
    this.priority = obj?.priority || 0;
    this.designFiscalYear = obj?.designFiscalYear || '';
    this.workFiscalYear = obj?.workFiscalYear || '';
    this.workOrderNumber = obj?.workOrderNumber || '';
  }
}
