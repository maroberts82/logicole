import {AllowanceItemImport} from './allowance-item-import.model';

export class AllowanceImport{
  public id: string = '';
  public serialReference: string;
  public assemblage: string;
  public description: string;
  public identifier: string;
  public increment: string;
  public type: string;
  public publishedDate: Date;
  public associatedOrganization: string;
  public subAssemblage: string;
  public fileName: string;
  public processingStatus: string;
  public uploadedBy: string;
  public errors: string[] = [];
  public relatedAllowanceItemImport: AllowanceItemImport[] = [];
  public selected: boolean;
  public formatError: boolean;

  constructor(obj?: any) {
    this.id = obj && obj.id || '';
    this.serialReference = obj && obj.serialReference || '';
    this.assemblage = obj && obj.assemblage || '';
    this.description = obj && obj.description || '';
    this.identifier = obj && obj.identifier || '';
    this.increment = obj && obj.increment || '';
    this.type = obj && obj.type || '';
    this.publishedDate = obj && obj.publishedDate || '';
    this.associatedOrganization = obj && obj.associatedOrganization || '';
    this.subAssemblage = obj && obj.subAssemblage || '';
    this.fileName = obj && obj.fileName || '';
    this.uploadedBy = obj && obj.uploadedBy || '';
    this.processingStatus = obj && obj.processingStatus || '';
    this.relatedAllowanceItemImport = obj && obj.relatedAllowanceItemImport || '';
    this.selected = obj && obj.selected || '';
    this.formatError = obj && obj.formatError || '';

    if (obj && obj.errors) {
      this.errors = [];
      for (let i = 0; i < obj.errors.length; i++) {
        this.errors.push(obj.errors[i]);
      }
    } else {
      this.errors = [];
    }
  }
}
