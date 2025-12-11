import {Installation} from './installation.model';
import {Site} from './site.model';
import {FacilityRef} from './facility-ref.model';
import {FacilitySummary} from './facility-summary.model';
import {OrganizationRef} from '@lc-app-models';

interface Container {
  name: string;
  value?: string;
}

export interface InstallationContainer extends Container{
  installation: Installation;
}

export interface SiteContainer extends Container{
  site: Site;
}

export interface ResponsibleOrganizationContainer extends Container{
  organizationRef: OrganizationRef;
}

export interface FacilityContainer extends Container{
  facilityRef: FacilityRef;
  facilitySummary?: FacilitySummary;
}

export interface LocationHierarchyContainer {
  installation: InstallationContainer;
  site?: SiteContainer;
  responsibleOrganization?: ResponsibleOrganizationContainer;
  facility?: any;
}
