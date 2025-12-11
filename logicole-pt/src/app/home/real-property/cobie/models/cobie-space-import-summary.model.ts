import {FacilityRef} from '../../models/facility-ref.model';
import {SiteRef} from '../../models/site-ref.model';
import {COBieImportBase} from './cobie-import-base.model';

export class COBieSpaceImportSummary extends COBieImportBase {
  public id: string = '';
  public localRoomNumber: string = '';
  public cobieSpaceCategoryNumber: string = '';
  public roomFloorNumber: string = '';
  public roomDescription: string = '';
  public signageName: string = '';
  public usableHeight: number = null;
  public grossArea: number = null;
  public roomSize: number = null;
  public roomPerimeter: number = null;
  public architectRoomName: string = '';
  public departmentName: string = '';
  public serviceName: string = '';
  public meprsCode: string = '';
  public roomCode: string = '';

  public siteRef: SiteRef = null;
  public facilityRef: FacilityRef = null;

  // PT ONLY
  public selected: boolean = false;
  public serviceNameList: Array<string> = [];

  constructor(obj?: COBieSpaceImportSummary) {
    super(obj);
    this.id = obj && obj.id || '';
    this.localRoomNumber = obj && obj.localRoomNumber || '';
    this.cobieSpaceCategoryNumber = obj && obj.cobieSpaceCategoryNumber || '';
    this.roomFloorNumber = obj && obj.roomFloorNumber || '';
    this.roomDescription = obj && obj.roomDescription || '';
    this.signageName = obj && obj.signageName || '';
    this.usableHeight = obj && obj.usableHeight || null;
    this.grossArea = obj && obj.grossArea || null;
    this.roomSize = obj && obj.roomSize || null;
    this.roomPerimeter = obj && obj.roomPerimeter || null;
    this.architectRoomName = obj && obj.architectRoomName || '';
    this.departmentName = obj && obj.departmentName || '';
    this.serviceName = obj && obj.serviceName || '';
    this.meprsCode = obj && obj.meprsCode || '';
    this.roomCode = obj && obj.roomCode || '';
    this.siteRef = obj && obj.siteRef || null;
    this.facilityRef = obj && obj.facilityRef || null;
    this.selected = obj && obj.selected || false;
    this.serviceNameList = obj && obj.serviceNameList || [];
  }
}
