import {Section} from './section.model';
import {FacilityRef} from '../../models/facility-ref.model';
import {FloorRef} from '../../space/models/floor-ref.model';
import {TagRef} from '../../../../models/tag-ref.model';
import {OrganizationRef} from '@lc-app-models';

export class SectionHeader {
  public sectionId: string = '';
  public sectionName: string = '';
  public facilityRef: FacilityRef;
  public floorRef: FloorRef;
  public isRecordActive: boolean = false;
  public tagRefList: TagRef[] = [];
  public managedByNodeRef: OrganizationRef;

  constructor(obj?: Section) {
    this.sectionId = obj && obj.id || '';
    this.sectionName = obj && obj.sectionName || '';
    this.facilityRef = obj && obj.facilityRef || new FacilityRef();
    this.floorRef = obj && obj.floorRef || new FloorRef();
    this.isRecordActive = obj && obj.isRecordActive || false;
    this.managedByNodeRef = obj && obj.managedByNodeRef || null;
  }
}
