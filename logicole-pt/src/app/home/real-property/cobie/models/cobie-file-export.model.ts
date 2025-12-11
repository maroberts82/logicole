import {FileRef} from '@lc-app-models';
import {SiteRef} from '../../models/site-ref.model';
import {FacilityRef} from '../../models/facility-ref.model';

export class COBieFileExport {
  public id: string;
  public exportedBy: string = '';
  public exportedByName: string = '';
  public exportTemplateOnly: boolean = false;
  public siteRef: SiteRef;
  public facilityRef: FacilityRef;
  public exportFileName: string = '';
  public fileRef: FileRef;
  public processingStatus: string = '';
  public information: string[] = [];
  public warnings: string[] = [];
  public errors: string[] = [];
  public diagnostics: string[] = [];

  // PT Only
  public fileSizeStr: string = '';

  constructor(obj?: COBieFileExport) {
    this.id = obj && obj.id || '';
    this.exportedBy = obj && obj.exportedBy || '';
    this.exportedByName = obj && obj.exportedByName || '';
    this.exportTemplateOnly = obj && obj.exportTemplateOnly || false;
    this.siteRef = obj && obj.siteRef || null;
    this.facilityRef = obj && obj.facilityRef || null;
    this.exportFileName = obj && obj.exportFileName || '';
    this.fileRef = obj && obj.fileRef || null;
    this.processingStatus = obj && obj.processingStatus || '';
    this.information = obj && obj.information || [];
    this.warnings = obj && obj.warnings || [];
    this.errors = obj && obj.errors || [];
    this.diagnostics = obj && obj.diagnostics || [];
    this.fileSizeStr = obj && obj.fileSizeStr || '';
  }
}
