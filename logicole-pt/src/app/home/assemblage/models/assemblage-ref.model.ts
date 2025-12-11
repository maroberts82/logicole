import {AssociatedOrganizationRef} from './associated-organization-ref.model';
import {OrganizationRef} from '@lc-app-models';
import {FundingNodeRef} from '../../finance/models/funding-node-ref.model';

export class AssemblageRef {

  public id: string = '';
  public assemblage: string;
  public identifier: string;
  public increment: string;
  public subAssemblage: string;
  public instance: string;
  public description: string;
  public buildControlNumber: string;
  public associatedOrganizationRef: AssociatedOrganizationRef;
  public managedByNodeRef: OrganizationRef;
  public customerNodeRef: OrganizationRef;
  public displayAssociatedOrganization: string;
  public externalReferenceNumber: number;
  public asioeType: string;
  public muagCode: string;


  constructor(obj?: any) {
    this.id = obj && obj.id || '';
    this.assemblage = obj && obj.assemblage || '';
    this.identifier = obj && obj.identifier || '';
    this.increment = obj && obj.increment || '';
    this.subAssemblage = obj && obj.subAssemblage || '';
    this.instance = obj && obj.instance || '';
    this.description = obj && obj.description || '';
    this.buildControlNumber = obj && obj.buildControlNumber || '';
    this.associatedOrganizationRef = obj && obj.associatedOrganizationRef || new AssociatedOrganizationRef();
    this.managedByNodeRef = obj && obj.managedByNodeRef || new OrganizationRef();
    this.customerNodeRef = obj && obj.customerNodeRef || new OrganizationRef();
    this.displayAssociatedOrganization = obj && obj.displayAssociatedOrganization || '';
    this.externalReferenceNumber = obj && obj.externalReferenceNumber || '';
    this.asioeType = obj && obj.asioeType || '';
    this.muagCode = obj && obj.muagCode || '';

  }
}
