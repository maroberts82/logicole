import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {AddUpdateFeatureFlagComponent} from './add-update-feature-flag.component';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {AuthenticationService, LoggerService, NotificationService, StateNavigationService} from '@lc-services/*';
import {SystemFeatureFlagService} from '@lc-feature-flag-services';
import {SystemFeatureFlagServiceMock} from '../../../../../services/feature-flag/system-feature-flag.service.mock';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {FormsModule} from '@angular/forms';
import {CommonComponentsModule, DmlesSimpleTreeService, LcButtonComponent, LcSelectInputComponent, LcTextInputComponent} from '@lc-common-components';
import {OrganizationService} from '../../../../organization/services/organization.service';
import {OrganizationApiService} from '../../../../organization/services/organization-api.service';
import {OrganizationApiServiceMock} from '../../../../organization/services/organization-api.service.mock';
import {LcDateRangeInputComponent} from '../../../../../common-components/form-inputs/lc-date-range-input/lc-date-range-input.component';
import {OrganizationRefListComponent} from '../../../../organization/organization-ref-list/organization-ref-list.component';
import {OrganizationManagementComponent} from '../../../../organization/organization-management/organization-management.component';
import {PipesModule} from '../../../../../pipes/pipes.module';
import {NgxBootstrapModule} from '../../../../../common-components/ngx-bootstrap/ngx-bootstrap.module';
import {UtilService} from '../../../../../services/util.service';
import {CurrencyPipe} from '@angular/common';
import {NotificationServiceMock} from '../../../../../services/core/notification.service.mock';
import {StateNavigationServiceMock} from '../../../../../services/state-navigation.service.mock';
import {HttpClientTestingModule} from '@angular/common/http/testing';
import {AuthenticationServiceMock} from '../../../../../services/core/authentication.service.mock';
import {LoaderService} from '../../../../../services/loader.service';
import {LcExpandCollapseComponent} from '../../../../../common-components/lc-expand-collapse/lc-expand-collapse.component';
import {OrganizationServiceMock} from '../../../../organization/services/organization.service.mock';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {PermissionService} from '../../../../../services/permission.service';
import {PermissionServiceMock} from '../../../../../services/permission.service.mock';

describe('AddUpdateFeatureFlagComponent', () => {
  let component: AddUpdateFeatureFlagComponent;
  let fixture: ComponentFixture<AddUpdateFeatureFlagComponent>;
  let loggerService: LoggerService;


  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule,
        BrowserAnimationsModule,
        CommonComponentsModule.forRoot(),
        PipesModule.forRoot(),
        NgxBootstrapModule.forRoot(),
        HttpClientTestingModule
      ],
      declarations: [
        AddUpdateFeatureFlagComponent,
        LcExpandCollapseComponent,
        LcTextInputComponent,
        LcSelectInputComponent,
        LcDateRangeInputComponent,
        LcButtonComponent,
        OrganizationRefListComponent,
        OrganizationManagementComponent
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA],
      providers: [
        LoggerService, DmlesSimpleTreeService, UtilService, CurrencyPipe, LoaderService,
        {provide: OrganizationService, useClass: OrganizationServiceMock},
        {provide: AuthenticationService, useClass: AuthenticationServiceMock},
        {provide: SystemFeatureFlagService, useClass: SystemFeatureFlagServiceMock},
        {provide: OrganizationApiService, useClass: OrganizationApiServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        {provide: PermissionService, useClass: PermissionServiceMock}
      ]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(AddUpdateFeatureFlagComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  describe('Accessibility Tests', () => {
    it('should have no a11y violations', waitForAsync(() => {
      a11yTests(fixture.nativeElement)
        .then((results) => {
          expect(results.violations.length).toBe(0, `${prettyPrintA11Y(results.violations)}`);
        })
        .catch((error) => {
          loggerService.error(`${error}`);
        });
    }));
  });
});
