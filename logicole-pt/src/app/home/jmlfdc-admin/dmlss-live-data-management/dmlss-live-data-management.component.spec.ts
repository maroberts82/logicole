import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {DmlssLiveDataManagementComponent} from './dmlss-live-data-management.component';
import {FormsModule} from '@angular/forms';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {DmlssApiServiceMock} from '../../abi-search/services/dmlss-api.service.mock';
import {LoggerService} from '@lc-logger-service';
import {PipesModule} from '../../../pipes/pipes.module';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {CommonComponentsModule} from '@lc-common-components';
import {DmlssApiService} from '../../abi-search/services/dmlss-api.service';
import {NotificationService} from '@lc-services/*';
import {NotificationServiceMock} from '../../../services/core/notification.service.mock';
import {PermissionService} from '../../../services/permission.service';
import {PermissionServiceMock} from '../../../services/permission.service.mock';
import {SystemRecurringFunctionApiService} from '../../../services/system-recurring-function-api.service';
import {SystemRecurringFunctionApiServiceMock} from '../../../services/system-recurring-function-api..service.mock';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';

describe('DmlssLiveDataManagementComponent', () => {
  let component: DmlssLiveDataManagementComponent;
  let fixture: ComponentFixture<DmlssLiveDataManagementComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule,
        PipesModule.forRoot(),
        CommonComponentsModule.forRoot(),
        BrowserAnimationsModule
      ],
      declarations: [
        DmlssLiveDataManagementComponent
      ],
      providers: [
        LoggerService,
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: DmlssApiService, useClass: DmlssApiServiceMock},
        {provide: PermissionService, useClass: PermissionServiceMock},
        {provide: SystemRecurringFunctionApiService, useClass: SystemRecurringFunctionApiServiceMock}
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });

    loggerService = TestBed.inject(LoggerService);
  }), 100000);

  beforeEach(() => {
    fixture = TestBed.createComponent(DmlssLiveDataManagementComponent);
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
