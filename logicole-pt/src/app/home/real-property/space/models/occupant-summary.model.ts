import {SiteRef} from '../../models/site-ref.model';
import {Occupant} from './occupant.model';
import {OrganizationRef} from '@lc-app-models';

export class OccupantSummary {
  public occupantId: string = '';
  public customerId: string = '';
  public customerName: string = '';
  public departmentId: string = '';
  public departmentName: string = '';
  public meprsCode: string = '';
  public officeSymbol: string = '';

  public spaceFillColor: string = '';
  public spaceFillPattern: string = '';

  public sharedSpace: number = 0;
  public sharedRoomSize: number = 0;

  public isPrimary: boolean = false;
  public isActive: boolean = false;

  public siteRef: SiteRef = new SiteRef();

  public roomIdList: string[] = [];

  // PT only
  public isActiveFormatted: string = '';
  public isNewRecord: boolean = false;
  public isMarkedForDelete: boolean = false;
  public selected: boolean = false;
  public customerList: Array<any> = [];
  public selectedDepartment: string = null;
  public selectedCustomer: string = null;
  public managedByNodeRef: OrganizationRef;

  constructor(obj?: OccupantSummary) {
    this.occupantId = obj && obj.occupantId || '';
    this.customerId = obj && obj.customerId || null;
    this.customerName = obj && obj.customerName || null;
    this.departmentId = obj && obj.departmentId || null;
    this.departmentName = obj && obj.departmentName || null;
    this.meprsCode = obj && obj.meprsCode || null;
    this.officeSymbol = obj && obj.officeSymbol || null;

    this.spaceFillColor = obj && obj.spaceFillColor || '#FFFFFF';
    this.spaceFillPattern = obj && obj.spaceFillPattern || '';

    this.sharedSpace = obj && obj.sharedSpace || 0;
    this.sharedRoomSize = obj && obj.sharedRoomSize || 0;

    this.isPrimary = obj && obj.isPrimary || false;
    this.isActive = obj && obj.isActive || false;

    this.siteRef = obj && obj.siteRef || new SiteRef();

    this.roomIdList = obj && obj.roomIdList || [];
    this.managedByNodeRef = (obj && obj.managedByNodeRef ? new OrganizationRef(obj.managedByNodeRef) : new OrganizationRef());

    // PT only
    this.isActiveFormatted = obj && obj.isActiveFormatted || '';
    this.isNewRecord = obj && obj.isNewRecord || false;
    this.isMarkedForDelete = obj && obj.isMarkedForDelete || false;
    this.selected = obj && obj.selected || false;
    this.customerList = obj && obj.customerList || [];
    this.selectedDepartment = obj && obj.selectedDepartment || null;
    this.selectedCustomer = obj && obj.selectedCustomer || null;
  }
}
