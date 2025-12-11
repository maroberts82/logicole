import {OrganizationRef} from '@lc-app-models';

export function mapOrgRefIdAndName(organizationRef: OrganizationRef): string {
  if (!organizationRef) {
    return '';
  }
  return organizationRef.organizationIdentifier ? `${organizationRef.organizationIdentifier} - ${organizationRef.name}` : `${organizationRef.name}`;
}
