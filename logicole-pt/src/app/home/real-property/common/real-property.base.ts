import {Component, OnDestroy} from '@angular/core';
import {Subject} from 'rxjs';
import {Installation} from '../models/installation.model';
import {Site} from '../models/site.model';
import {OrganizationRef} from '@lc-app-models';
import {Facility} from '../models/facility.model';

export class LocationHierarchy {
  public installation: Installation;
  public site: Site;
  public organizationRef?: OrganizationRef;
  public facility: Facility;
  public loadingLocationHierarchy?: boolean = false;

  constructor(obj?: LocationHierarchy) {
    this.installation = obj && obj.installation || null;
    this.site = obj && obj.site || null;
    this.organizationRef = obj && obj.organizationRef || null;
    this.facility = obj && obj.facility || null;
    this.loadingLocationHierarchy = obj && obj.loadingLocationHierarchy || false;
  }
}

@Component({
  selector: 'real-property-base',
  template: ``
})
// eslint-disable-next-line @angular-eslint/component-class-suffix
export class RealPropertyBase implements OnDestroy {
  protected destroy$: Subject<boolean> = new Subject<boolean>();

  constructor() {  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }
}
