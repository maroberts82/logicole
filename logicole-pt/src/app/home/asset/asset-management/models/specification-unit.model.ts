import {OrganizationRef} from '@lc-app-models';

export class SpecificationUnit {
  public id: string = '';
  public specificationUnitText: string = '';
  public isCentrallyManaged: Boolean;
  public siteRef: OrganizationRef = new OrganizationRef();
}
