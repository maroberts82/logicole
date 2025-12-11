import {Attachment, Note, OrganizationRef} from '@lc-app-models';
import {FacilityRef} from '../../models/facility-ref.model';
import {StagingFloorPlanRef} from './staging-floor-plan-ref.model';
import {SiteRef} from '../../models/site-ref.model';

export class Floor {
  public siteRef: SiteRef = null;
  public facilityRef: FacilityRef = null;
  public managedByNodeRef: OrganizationRef;

  public id: string = '';
  public identifier: string = '';
  public name: string = '';
  public description: string = '';
  public height: number = 0.0;
  public elevation: number = 0.0;
  public isVacant: boolean = false;
  public conversionNotes: Array<Note> = [];

  public drawingName: string = null;
  public isDrawingActive: boolean = false;
  public drawing: Attachment = null;
  public unitOfMeasure: string = null;
  public uploadedFileForConversion: StagingFloorPlanRef = null;

  // PT Only
  public isVacantStr: string = '';

  constructor(obj?: Floor) {
    this.siteRef = obj && obj.siteRef || null;
    this.facilityRef = obj && obj.facilityRef || null;
    this.managedByNodeRef = (obj && obj.managedByNodeRef ? new OrganizationRef(obj.managedByNodeRef) : new OrganizationRef());

    this.id = obj && obj.id || '';
    this.identifier = obj && obj.identifier || '';
    this.name = obj && obj.name || '';
    this.description = obj && obj.description || '';
    this.height = obj && obj.height || 0.0;
    this.elevation = obj && obj.elevation || 0.0;
    this.isVacant = obj && obj.isVacant || false;
    this.conversionNotes = obj && obj.conversionNotes || [];

    this.drawingName = obj && obj.drawingName || null;
    this.isDrawingActive = obj && obj.isDrawingActive || false;
    this.drawing = obj && obj.drawing || null;
    this.unitOfMeasure = obj && obj.unitOfMeasure || null;
    this.uploadedFileForConversion = obj && obj.uploadedFileForConversion || null;

    this.isVacantStr = obj && obj.isVacantStr || '';
  }
}
