import {FileRef} from '@lc-app-models';
import {SiteRef} from '../../models/site-ref.model';
import {FacilityRef} from '../../models/facility-ref.model';

export class COBieFileImport {
  public id: string;
  public userId: string = '';
  public processingStatus: string = '';
  public createdDate: Date;
  public siteRef: SiteRef;
  public facilityRef: FacilityRef;
  public fileRef: FileRef;
  public information: string[] = [];
  public warnings: string[] = [];
  public errors: string[] = [];
  public diagnostics: string[] = [];

  // PT Only
  public fileSizeStr: string = '';

  constructor(obj?: COBieFileImport) {
    this.id = obj && obj.id || '';
    this.userId = obj && obj.userId || '';
    this.processingStatus = obj && obj.processingStatus || '';
    this.createdDate = obj && obj.createdDate || null;
    this.siteRef = obj && obj.siteRef || null;
    this.facilityRef = obj && obj.facilityRef || null;
    this.fileRef = obj && obj.fileRef || null;
    this.information = obj && obj.information || [];
    this.warnings = obj && obj.warnings || [];
    this.errors = obj && obj.errors || [];
    this.diagnostics = obj && obj.diagnostics || [];
    this.fileSizeStr = obj && obj.fileSizeStr || '';
  }
}
