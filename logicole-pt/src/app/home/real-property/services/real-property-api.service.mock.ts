import {Injectable} from '@angular/core';
import {Installation} from '../models/installation.model';
import {of} from 'rxjs';
import {Site} from '../models/site.model';
import {Facility} from '../models/facility.model';
import {RealEstateTree} from '../models/real-estate-tree.model';
import {TagRef} from '../../../models/tag-ref.model';

@Injectable()
export class RealPropertyApiServiceMock {

  constructor() {
  }

  public getAllInstallations() {
    return of([new Installation()]);
  }

  public getInstallationById(id: string) {
    return of(new Installation());
  }

  public getSitesByInstallationId(installId: string) {
    return of([new Site()]);
  }

  public getSiteBySiteId(siteId: string) {
    return of(new Site());
  }

  public getFacilitiesForSite(siteId: string) {
    return of([new Facility()]);
  }

  public getRealEstateTree() {
    return of([new RealEstateTree()]);
  }

  public getRealPropertyTags() {
    return of ([new TagRef()]);
  }
}
