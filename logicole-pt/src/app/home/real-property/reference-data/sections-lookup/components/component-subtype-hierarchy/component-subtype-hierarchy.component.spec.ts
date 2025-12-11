import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {ComponentSubtypeHierarchyComponent} from './component-subtype-hierarchy.component';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {LoggerService} from '@lc-logger-service';
import {SectionsLookupService} from '../../../../services/sections-lookup.service';
import {FormsModule} from '@angular/forms';
import {LcButtonComponent, LcTextInputComponent} from '@lc-common-components';
import {SectionsLookupApiService} from '../../../../services/sections-lookup-api.service';
import {SectionsLookupApiServiceMock} from '../../../../services/sections-lookup-api.service.mock';
import {NgxBootstrapModule} from '../../../../../../common-components/ngx-bootstrap/ngx-bootstrap.module';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {LoginService, NotificationService, StateNavigationService} from '@lc-services/*';
import {NotificationServiceMock} from '../../../../../../services/core/notification.service.mock';
import {StateNavigationServiceMock} from '../../../../../../services/state-navigation.service.mock';
import {LoginServiceMock} from '../../../../../../services/core/login.service.mock';
import {PermissionService} from '../../../../../../services/permission.service';
import {PermissionServiceMock} from '../../../../../../services/permission.service.mock';
import {LcElementCheckerDirective} from '../../../../../../directives/lc-element-checker.directive';
import {UtilService} from '../../../../../../services/util.service';
import {UtilServiceMock} from '../../../../../../services/util.service.mock';
import {MaintenanceProceduresApiService} from '../../../../../asset/maintenance-procedures/services/maintenance-procedures-api.service';
import {MaintenanceProceduresApiServiceMock} from '../../../../../asset/maintenance-procedures/services/maintenance-procedures-api.service.mock';


describe('ComponentSubtypeHierarchyComponent', () => {
  let component: ComponentSubtypeHierarchyComponent;
  let fixture: ComponentFixture<ComponentSubtypeHierarchyComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule,
        NgxBootstrapModule.forRoot()
      ],
      declarations: [
        ComponentSubtypeHierarchyComponent,
        LcElementCheckerDirective,
        LcButtonComponent,
        LcTextInputComponent
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA],
      providers: [
        {provide: LoginService, useClass: LoginServiceMock},
        {provide: PermissionService, useClass: PermissionServiceMock},
        LoggerService, SectionsLookupService,
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        {provide: SectionsLookupApiService, useClass: SectionsLookupApiServiceMock},
        {provide: UtilService, useClass: UtilServiceMock},
        {provide: MaintenanceProceduresApiService, useClass: MaintenanceProceduresApiServiceMock}
      ]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(ComponentSubtypeHierarchyComponent);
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

