import {OrganizationRef} from '@lc-app-models';
import {AuthoritativeSourceRef} from '../../asset/data-management/models/authoritative-source-ref';
import {WorkflowState} from '../../../common-components/lc-workflow/models/workflow-state.model';
import {WorkflowItem} from '../../../common-components/lc-workflow/models/workflow-item';

export class AuthoritativeAssemblage implements WorkflowItem {
  public id: string = '';
  public externalReferenceNumber: number;
  public identifier: string;
  public increment: string;
  public type: string;
  public description: string;
  public authoritativeAssemblageDescription: string;
  public buildControlNumber: string;
  public stockNumber: string;
  public subAssemblage: string;
  public managedByNodeRef: OrganizationRef;
  public authoritativeSourceRef: AuthoritativeSourceRef;
  public selected: boolean = false;
  public publishedDate: Date;
  public updateDate: Date;
  public associatedOrganization: string;
  public displayAssociatedOrganization: string;
  public rejectComments: string;
  public workflowState: WorkflowState;
  public createdBy: string;
  public allowanceStandardManager: string;
  public unitTypeCode: string;
  public pilotUnitOrganizationRef: OrganizationRef;
  public levelOfCare: string;
  public manpowerAndEquipmentForcePackaging: string;
  public itemCount: string;
  public criticalItemsCount: string;

  constructor(obj?: any) {
    this.id = obj && obj.id || '';
    this.externalReferenceNumber = obj && obj.externalReferenceNumber || '';
    this.identifier = obj && obj.identifier || '';
    this.increment = obj && obj.increment || '';
    this.type = obj && obj.type || '';
    this.buildControlNumber = obj && obj.buildControlNumber || '';
    this.stockNumber = obj && obj.stockNumber || '';
    this.description = obj && obj.description || '';
    this.authoritativeAssemblageDescription = obj && obj.authoritativeAssemblageDescription || '';
    this.subAssemblage = obj && obj.subAssemblage || '';
    this.managedByNodeRef = (obj && obj.managedByNodeRef ? new OrganizationRef(obj.managedByNodeRef) : new OrganizationRef());
    this.authoritativeSourceRef = (obj && obj.authoritativeSourceRef ? new AuthoritativeSourceRef(obj.authoritativeSourceRef) : new AuthoritativeSourceRef());
    this.selected = obj && obj.selected || false;
    this.publishedDate = obj && obj.publishedDate || null;
    this.updateDate = obj && obj.updateDate || null;
    this.associatedOrganization = obj && obj.associatedOrganization || '';
    this.displayAssociatedOrganization = obj && obj.displayAssociatedOrganization || '';
    this.workflowState = obj && obj.workflowState || new WorkflowState();
    this.rejectComments = obj && obj.rejectComments || '';
    this.createdBy = obj && obj.createdBy || '';
    this.allowanceStandardManager = obj && obj.allowanceStandardManager || '';
    this.unitTypeCode = obj && obj.unitTypeCode || '';
    this.pilotUnitOrganizationRef = (obj && obj.pilotUnitOrganizationRef ? new OrganizationRef(obj.pilotUnitOrganizationRef) : new OrganizationRef());
    this.levelOfCare = obj && obj.levelOfCare || '';
    this.manpowerAndEquipmentForcePackaging = obj && obj.manpowerAndEquipmentForcePackaging || '';
    this.itemCount = obj && obj.itemCount || '';
    this.criticalItemsCount = obj && obj.criticalItemsCount || '';
  }

  public getWorkflowState(): WorkflowState {
    return this.workflowState;
  }
}
