import {OrganizationRef, OrganizationTypeReference, PhoneNumber} from '@lc-app-models';

export class FMUserOrganizationConversionResponse {
  public id: string;
  public profileName: string;
  public expirationDate: Date;
  public firstName: string;
  public lastName: string;
  public email: string;
  public phoneNumbers: PhoneNumber[] = [];
  public pkiDn: string;
  public oldNodeTypeRef: OrganizationTypeReference;
  public newNodeTypeRef: OrganizationTypeReference;
  public oldOrganizationRef: OrganizationRef;
  public newOrganizationRef: OrganizationRef;
  public oldScopedOrganizationRefs: OrganizationRef[] = [];
  public updatedScopedOrganizationRefs: OrganizationRef[] = [];
  public messages: string[] = [];
  public userId: string;
  public conversionStatus: string;
  public flattenedMessages?: string;

  constructor(obj?: FMUserOrganizationConversionResponse) {
    this.id = obj && obj.id || '';
    this.profileName = obj && obj.profileName || '';
    this.expirationDate = obj && obj.expirationDate || null;
    this.firstName = obj && obj.firstName || '';
    this.lastName = obj && obj.lastName || '';
    this.email = obj && obj.email || '';
    this.phoneNumbers = obj && obj.phoneNumbers || null;
    this.pkiDn = obj && obj.pkiDn || '';
    this.oldNodeTypeRef = obj && obj.oldNodeTypeRef || null;
    this.newNodeTypeRef = obj && obj.newNodeTypeRef || null;
    this.oldOrganizationRef = obj && obj.oldOrganizationRef || null;
    this.newOrganizationRef = obj && obj.newOrganizationRef || null;
    this.oldScopedOrganizationRefs = obj && obj.oldScopedOrganizationRefs || null;
    this.updatedScopedOrganizationRefs = obj && obj.updatedScopedOrganizationRefs || null;
    this.userId = obj && obj.id || '';
    this.conversionStatus = obj && obj.conversionStatus || '';
  }
}
