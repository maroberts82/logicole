import {OrganizationTreeStructure} from '../../../models/organization-tree-structure.model';
import {OrganizationTypeReference} from '@lc-app-models';
import { Observable, of } from 'rxjs';

export class OrganizationTreeStructureApiServiceMock {


  public getOrganizationTreeStructures(orgId: string) {
    const treeStructures: Array<OrganizationTreeStructure> = [];
    const orgTreeStructure = new OrganizationTreeStructure();
    orgTreeStructure.id = '233';
    orgTreeStructure.organizationTypeRef = new OrganizationTypeReference();
    orgTreeStructure.allowChildOrgTypeRefs = [];
    treeStructures.push(orgTreeStructure);
    return of(treeStructures);
  }
  public getOrganizationTreeStructure(orgTreeStructureId: string){
    return of(null);
  }

  public createOrganizationTreeStructure(organizationTreeStructure: OrganizationTreeStructure): Observable<OrganizationTreeStructure> {
    return of(null);
  }

  public updateOrganizationTreeStructure(organizationTreeStructure: OrganizationTreeStructure): Observable<OrganizationTreeStructure> {
    return of(null);
  }

  public deleteOrganizationTreeStructure(orgTreeStructureId: string) {
    return of(null);
  }


}
