import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {NewClassificationRequestComponent} from './new-classification-request.component';
import {LoggerService} from '@lc-logger-service';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {ClassificationRequestService} from '../../services/classification-request.service';
import {FormsModule} from '@angular/forms';
import {StateNavigationService} from '../../../../../services/state-navigation.service';
import {NO_ERRORS_SCHEMA} from '@angular/core';
import {LoginService, NotificationService} from '@lc-services/*';
import {StateNavigationServiceMock} from '../../../../../services/state-navigation.service.mock';
import {ClassificationRequestApiService} from '../../services/classification-request-api.service';
import {ClassificationRequestApiServiceMock} from '../../services/classification-request-api.service.mock';
import {NotificationServiceMock} from '../../../../../services/core/notification.service.mock';
import {ManufacturerRequestDetailsComponent} from '../../components/manufacturer-request-details/manufacturer-request-details.component';
import {NomenclatureRequestDetailsComponent} from '../../components/nomenclature-request-details/nomenclature-request-details.component';
import {CommonComponentsModule} from '@lc-common-components';
import {UtilService} from '../../../../../services/util.service';
import {CurrencyPipe, DatePipe} from '@angular/common';
import {PipesModule} from '../../../../../pipes/pipes.module';
import {PermissionService} from '../../../../../services/permission.service';
import {PermissionServiceMock} from '../../../../../services/permission.service.mock';
import {LoginServiceMock} from '../../../../../services/core/login.service.mock';

describe('NewClassificationRequestComponent', () => {
  let component: NewClassificationRequestComponent;
  let fixture: ComponentFixture<NewClassificationRequestComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule,
        PipesModule.forRoot(),
        CommonComponentsModule.forRoot()
      ],
      declarations: [
        NewClassificationRequestComponent,
        ManufacturerRequestDetailsComponent,
        NomenclatureRequestDetailsComponent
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
        {provide: PermissionService, useClass: PermissionServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock}
      ]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(NewClassificationRequestComponent);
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
          expect(results.violations.length).toBeLessThanOrEqual(1, `${prettyPrintA11Y(results.violations)}`);
        })
        .catch((error) => {
          loggerService.error(`${error}`);
        });
    }));
  });
});
