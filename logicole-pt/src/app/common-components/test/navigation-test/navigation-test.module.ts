import {ModuleWithProviders, NgModule} from '@angular/core';
import {CommonModule} from '@angular/common';
import {LoginService, ProfileApiService, StateNavigationService} from '@lc-services/*';
import {PermissionService} from '../../../services/permission.service';
import {StateService} from '@uirouter/angular';
import {Transition, UIRouter} from '@uirouter/core';
import {BreadcrumbService} from '../../../services/breadcrumb.service';
import {StateNavigationServiceMock} from '../../../services/state-navigation.service.mock';
import {LoginServiceMock} from '../../../services/core/login.service.mock';
import {ProfileApiServiceMock} from '../../../services/core/profile-api.service.mock';
import {PermissionServiceMock} from '../../../services/permission.service.mock';

@NgModule({
  imports: [
    CommonModule
  ],
  declarations: []
})
export class NavigationTestModule {

  public static forRoot(): ModuleWithProviders<NavigationTestModule> {
    return {
      ngModule: NavigationTestModule,
      providers: [
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        {provide: PermissionService, useClass: PermissionServiceMock},
        {provide: LoginService, useClass: LoginServiceMock},
        {provide: ProfileApiService, useClass: ProfileApiServiceMock},
        BreadcrumbService,
        {
          provide: StateService, useClass: class {
          public mockStateService = new StateService(new UIRouter());
        }},
        {
          provide: Transition, useValue: {
            params: function () {
              return {
                id: 'id'
              };
            }
          }}
      ]
    };
  }
}
