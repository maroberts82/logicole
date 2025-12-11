import {FacilityRef} from '../../models/facility-ref.model';
import {FloorRef} from './floor-ref.model';
import {SiteRef} from '../../models/site-ref.model';
import {Attachment} from '@lc-app-models';

export class DrawingSummary {
  public installationId: string = '';
  public installationName: string = '';

  public siteRef: SiteRef = null;
  public facilityRef: FacilityRef = null;
  public floorRef: FloorRef =  null;
  public unitOfMeasure: string = '';

  public drawing: Attachment = null;
  public drawingName: string = '';
  public drawingDescription: string = '';
  public isDrawingActive: boolean = false;

  // PT Only
  public selected: boolean = false;
  public fileSizeStr: string = '';

  constructor(obj?: DrawingSummary) {
    this.installationId = obj && obj.installationId || '';
    this.installationName = obj && obj.installationName || '';

    this.siteRef = obj && obj.siteRef || new SiteRef();
    this.facilityRef = obj && obj.facilityRef || new FacilityRef();
    this.floorRef = obj && obj.floorRef || new FloorRef();
    this.unitOfMeasure = obj && obj.unitOfMeasure || '';

    this.drawing = obj && obj.drawing || null;
    this.drawingName = obj && obj.drawingName || '';
    this.drawingDescription = obj && obj.drawingDescription || '';
    this.isDrawingActive = obj && obj.isDrawingActive || false;

    this.selected = obj && obj.selected || false;
    this.fileSizeStr = obj && obj.fileSizeStr || '';
  }
}
