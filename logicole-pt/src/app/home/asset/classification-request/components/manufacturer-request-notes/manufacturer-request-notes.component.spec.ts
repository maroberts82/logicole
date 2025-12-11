import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {ManufacturerRequestNotesComponent} from './manufacturer-request-notes.component';
import {LoggerService} from '@lc-logger-service';
import {CommonComponentsModule} from '@lc-common-components';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {FormsModule} from '@angular/forms';
import {PipesModule} from '../../../../../pipes/pipes.module';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {ClassificationRequestService} from '../../services/classification-request.service';
import {UtilService} from '../../../../../services/util.service';
import {UtilServiceMock} from '../../../../../services/util.service.mock';
import {LoginService, NotificationService} from '@lc-services/*';
import {LoginServiceMock} from '../../../../../services/core/login.service.mock';
import {NotificationServiceMock} from '../../../../../services/core/notification.service.mock';
import {PermissionService} from '../../../../../services/permission.service';
import {PermissionServiceMock} from '../../../../../services/permission.service.mock';
import {ClassificationRequestApiService} from '../../services/classification-request-api.service';
import {ClassificationRequestApiServiceMock} from '../../services/classification-request-api.service.mock';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';

describe('ManufacturerRequestNotesComponent', () => {
  let component: ManufacturerRequestNotesComponent;
  let fixture: ComponentFixture<ManufacturerRequestNotesComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        CommonComponentsModule.forRoot(),
        BrowserAnimationsModule,
        FormsModule,
        PipesModule.forRoot()
      ],
      declarations: [
        ManufacturerRequestNotesComponent
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA],
      providers: [
        LoggerService, ClassificationRequestService,
        {provide: UtilService, useClass: UtilServiceMock},
        {provide: LoginService, useClass: LoginServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: PermissionService, useClass: PermissionServiceMock},
        {provide: ClassificationRequestApiService, useClass: ClassificationRequestApiServiceMock}
      ]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(ManufacturerRequestNotesComponent);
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
