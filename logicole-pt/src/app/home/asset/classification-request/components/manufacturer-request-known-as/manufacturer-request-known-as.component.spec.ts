import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {ManufacturerRequestKnownAsComponent} from './manufacturer-request-known-as.component';
import {LoggerService} from '@lc-logger-service';
import {FormsModule} from '@angular/forms';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {NO_ERRORS_SCHEMA} from '@angular/core';
import {ClassificationRequestService} from '../../services/classification-request.service';
import {ClassificationRequestApiService} from '../../services/classification-request-api.service';
import {ClassificationRequestApiServiceMock} from '../../services/classification-request-api.service.mock';
import {LcEmailInputComponent, LcTextInputComponent} from '@lc-common-components';
import {LcSwitchComponent} from '../../../../../common-components/lc-switch/lc-switch.component';
import {UtilService} from '../../../../../services/util.service';
import {CurrencyPipe, DatePipe} from '@angular/common';
import {NotificationServiceMock} from '../../../../../services/core/notification.service.mock';
import {LoginService, NotificationService} from '@lc-services/*';
import {PipesModule} from '../../../../../pipes/pipes.module';
import {PermissionService} from '../../../../../services/permission.service';
import {PermissionServiceMock} from '../../../../../services/permission.service.mock';
import {LoginServiceMock} from '../../../../../services/core/login.service.mock';
import {LcDropdownComponent} from '../../../../../common-components/form-inputs/lc-dropdown/lc-dropdown.component';

describe('ManufacturerRequestKnownAsComponent', () => {
  let component: ManufacturerRequestKnownAsComponent;
  let fixture: ComponentFixture<ManufacturerRequestKnownAsComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule,
        PipesModule.forRoot()
      ],
      declarations: [
        ManufacturerRequestKnownAsComponent,
        LcTextInputComponent,
        LcSwitchComponent,
        LcEmailInputComponent,
        LcDropdownComponent
      ],
      schemas: [NO_ERRORS_SCHEMA],
      providers: [
        ClassificationRequestService,
        CurrencyPipe,
        DatePipe,
        LoggerService,
        UtilService,
        {provide: ClassificationRequestApiService, useClass: ClassificationRequestApiServiceMock},
        {provide: LoginService, useClass: LoginServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: PermissionService, useClass: PermissionServiceMock}
      ]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(ManufacturerRequestKnownAsComponent);
    component = fixture.componentInstance;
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
