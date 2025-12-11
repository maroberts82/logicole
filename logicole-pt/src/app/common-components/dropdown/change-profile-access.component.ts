import {Component, OnDestroy, OnInit} from '@angular/core';
import {Observable, Subject} from 'rxjs';
import {LoggerService, ProfileService} from '@lc-services/*';

import {RouteInfo, RouteConstants, ElementConstants} from '@lc-constants/*';
import {StateNavigationService} from 'app/services/state-navigation.service';
import {takeUntil} from 'rxjs/operators';
import {PermissionService} from '../../services/permission.service';

@Component({
  selector: 'lc-not-used',
  templateUrl: './change-profile-access.component.html',
})
export class ChangeProfileAccessComponent implements OnInit, OnDestroy {
  protected destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(protected logger: LoggerService,
              protected profileService: ProfileService,
              protected navigationService: StateNavigationService,
              protected permissionService: PermissionService) { }


  public ngOnInit() {
    this.profileService.initSignedInProfile()
      .pipe(takeUntil(this.destroy$))
      .subscribe(() => {
        this.checkPermissions();
    });
  }

  private doSwitch(id: string, routeInfo: RouteInfo, invoke: (param: string) => Observable<any>) {
    this.navigationService.navigateToState(RouteConstants.LOADING)
      .then(() => {
        invoke(id)
          .pipe(takeUntil(this.destroy$))
          .subscribe(() => {
            this.checkPermissions();
            this.navigationService.navigateToState(routeInfo);
          });
      });
  }

  private checkPermissions(){
    this.profileService.hasServiceRequestPermission = this.permissionService.checkElements(ElementConstants.SERVICE_REQUESTS_HEADER);
  }

  public changeAccess(newNodeId: string, routeInfo: RouteInfo = RouteConstants.MY_DASHBOARD): void {
    this.doSwitch(newNodeId, routeInfo, () => this.profileService.changeAccess(newNodeId));
  }

  public changeProfile(newProfileId: string, routeInfo: RouteInfo = RouteConstants.MY_DASHBOARD): void {
    this.doSwitch(newProfileId, routeInfo, () => this.profileService.changeProfile(newProfileId));
  }

  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }
}
