import {waitForAsync, ComponentFixture, TestBed} from '@angular/core/testing';

import {PaintTypeComponent} from './paint-type.component';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {LoggerService} from '@lc-logger-service';
import {SectionsLookupService} from '../../../../services/sections-lookup.service';
import {FormsModule} from '@angular/forms';
import {LcButtonComponent, LcTextInputComponent} from '@lc-common-components';
import {SectionsLookupApiService} from '../../../../services/sections-lookup-api.service';
import {SectionsLookupApiServiceMock} from '../../../../services/sections-lookup-api.service.mock';
import {NgxBootstrapModule} from '../../../../../../common-components/ngx-bootstrap/ngx-bootstrap.module';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {AuthenticationService, LoginService, NotificationService, StateNavigationService} from '@lc-services/*';
import {NotificationServiceMock} from '../../../../../../services/core/notification.service.mock';
import {StateNavigationServiceMock} from '../../../../../../services/state-navigation.service.mock';
import {LoginServiceMock} from '../../../../../../services/core/login.service.mock';
import {PermissionService} from '../../../../../../services/permission.service';
import {PermissionServiceMock} from '../../../../../../services/permission.service.mock';
import {LcElementCheckerDirective} from '../../../../../../directives/lc-element-checker.directive';
import {BusinessIntelligenceService} from '../../../../../../services/business-intelligence.service';
import {BusinessIntelligenceServiceMock} from '../../../../../../services/business-intelligence.service.mock';
import {FileManagerServiceMock} from '../../../../../../services/file-manager.service.mock';
import {FileManagerService} from '../../../../../../services/file-manager.service';
import {FloorPlanApiService} from '../../../../../../services/floor-plan-api.service';
import {FloorPlanApiServiceMock} from '../../../../../../services/floor-plan-api.service.mock';
import {AuthenticationServiceMock} from '../../../../../../services/core/authentication.service.mock';
import {HttpClientModule} from '@angular/common/http';
import {LoaderService} from '../../../../../../services/loader.service';
import {MaintenanceProceduresApiService} from '../../../../../asset/maintenance-procedures/services/maintenance-procedures-api.service';
import {MaintenanceProceduresApiServiceMock} from '../../../../../asset/maintenance-procedures/services/maintenance-procedures-api.service.mock';

describe('PaintTypeComponent', () => {
  let component: PaintTypeComponent;
  let fixture: ComponentFixture<PaintTypeComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule,
        HttpClientModule,
        NgxBootstrapModule.forRoot()
      ],
      declarations: [
        PaintTypeComponent,
        LcElementCheckerDirective,
        LcButtonComponent,
        LcTextInputComponent
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA],
      providers: [
        {provide: LoginService, useClass: LoginServiceMock},
        {provide: PermissionService, useClass: PermissionServiceMock},
        LoggerService, SectionsLookupService,
        LoaderService,
        {provide: AuthenticationService, useClass: AuthenticationServiceMock},
        {provide: FileManagerService, useClass: FileManagerServiceMock},
        {provide: FloorPlanApiService, useClass: FloorPlanApiServiceMock},
        {provide: BusinessIntelligenceService, useClass: BusinessIntelligenceServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        {provide: MaintenanceProceduresApiService, useClass: MaintenanceProceduresApiServiceMock},
        {provide: SectionsLookupApiService, useClass: SectionsLookupApiServiceMock}
      ]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(PaintTypeComponent);
    component = fixture.componentInstance;
    component.lookupWrapperComponent.populateDataList = function (testArray) {
    };
    component.lookupWrapperComponent.recordCount = 10;
    fixture.detectChanges();
  });

  it ('should create', () => {
    expect(component).toBeTruthy();
  });

  describe('Accessibility Tests', () => {
    it('should have no a11y violations', waitForAsync(() => {
      const options: any = {rules: {'label': {enabled: false}}};

      a11yTests(fixture.nativeElement, options)
        .then((results) => {
          expect(results.violations.length).toBe(0, `${prettyPrintA11Y(results.violations)}`);
        })
        .catch((error) => {
          loggerService.error(`${error}`);
        });
    }));
  });
});

