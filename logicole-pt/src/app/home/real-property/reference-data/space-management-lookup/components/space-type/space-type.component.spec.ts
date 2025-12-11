import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {SpaceTypeComponent} from './space-type.component';
import {FormsModule} from '@angular/forms';
import {LcButtonComponent, LcTextInputComponent} from '@lc-common-components';
import {LoggerService} from '@lc-logger-service';
import {SpaceManagementLookupService} from '../../../../services/space-management-lookup.service';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {SpaceManagementLookupApiService} from '../../../../services/space-management-lookup-api.service';
import {SpaceManagementLookupApiServiceMock} from '../../../../services/space-management-lookup-api.service.mock';
import {NgxBootstrapModule} from '../../../../../../common-components/ngx-bootstrap/ngx-bootstrap.module';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {LoginService, NotificationService, StateNavigationService} from '@lc-services/*';
import {NotificationServiceMock} from '../../../../../../services/core/notification.service.mock';
import {StateNavigationServiceMock} from '../../../../../../services/state-navigation.service.mock';
import {LoginServiceMock} from '../../../../../../services/core/login.service.mock';
import {PermissionService} from '../../../../../../services/permission.service';
import {PermissionServiceMock} from '../../../../../../services/permission.service.mock';
import {LcElementCheckerDirective} from '../../../../../../directives/lc-element-checker.directive';
import {UtilServiceMock} from '../../../../../../services/util.service.mock';
import {UtilService} from '../../../../../../services/util.service';

describe('SpaceTypeComponent', () => {
  let component: SpaceTypeComponent;
  let fixture: ComponentFixture<SpaceTypeComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule,
        NgxBootstrapModule.forRoot()
      ],
      declarations: [
        SpaceTypeComponent,
        LcElementCheckerDirective,
        LcButtonComponent,
        LcTextInputComponent
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA],
      providers: [
        {provide: LoginService, useClass: LoginServiceMock},
        {provide: PermissionService, useClass: PermissionServiceMock},
        LoggerService, SpaceManagementLookupService,
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        {provide: SpaceManagementLookupApiService, useClass: SpaceManagementLookupApiServiceMock},
        {provide: UtilService, useClass: UtilServiceMock}
      ]
    });

    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(SpaceTypeComponent);
    component = fixture.componentInstance;
    component.lookupWrapperComponent.populateDataList = function (testArray) {

    };
    component.lookupWrapperComponent.recordCount = 10;
    fixture.detectChanges();
  });

  it('should create', () => {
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
