import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {MaintenanceContentComponent} from './maintenance-content.component';
import {FormsModule} from '@angular/forms';
import {RequestService} from '../../services/request.service';
import {RequestApiService} from '../../services/request-api.service';
import {NotesAttachmentsButtonsComponent} from '../notes-attachments-buttons/notes-attachments-buttons.component';
import {EquipmentRequest} from '../../models/equipment-request.model';
import {AuthenticationService, LoggerService, LoginService, MainNavService, NotificationService, ProfileApiService} from '@lc-services/*';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {ReviewStatusResultLabelComponent} from '../review-status-result-label/review-status-result-label.component';
import {ReviewSubmitButtonsComponent} from '../review-submit-buttons/review-submit-buttons.component';
import {ReviewCommentsComponent} from '../review-comments/review-comments.component';
import {PipesModule} from '../../../../../pipes/pipes.module';
import {RequestServiceMock} from '../../services/request.service.mock';
import {RequestApiServiceMock} from '../../services/request-api.service.mock';
import {CUSTOM_ELEMENTS_SCHEMA, NO_ERRORS_SCHEMA} from '@angular/core';
import {LcCurrencyInputComponent} from '@lc-common-components';
import {LcSwitchComponent} from '../../../../../common-components/lc-switch/lc-switch.component';
import {NotificationServiceMock} from '../../../../../services/core/notification.service.mock';
import {UtilService} from '../../../../../services/util.service';
import {CurrencyPipe} from '@angular/common';
import {PermissionService} from '../../../../../services/permission.service';
import {PermissionServiceMock} from '../../../../../services/permission.service.mock';
import {AuthenticationServiceMock} from '../../../../../services/core/authentication.service.mock';
import {BusinessIntelligenceService} from '../../../../../services/business-intelligence.service';
import {BusinessIntelligenceServiceMock} from '../../../../../services/business-intelligence.service.mock';
import {MainNavServiceMock} from '../../../../main-nav/main-nav.service.mock';
import {ProfileApiServiceMock} from '../../../../../services/core/profile-api.service.mock';
import {UtilServiceMock} from '../../../../../services/util.service.mock';

describe('MaintenanceContentComponent', () => {
  let component: MaintenanceContentComponent;
  let fixture: ComponentFixture<MaintenanceContentComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule,
        PipesModule.forRoot()
      ],
      declarations: [
        MaintenanceContentComponent,
        NotesAttachmentsButtonsComponent,
        ReviewStatusResultLabelComponent,
        ReviewSubmitButtonsComponent,
        ReviewCommentsComponent,
        LcSwitchComponent,
        LcCurrencyInputComponent
      ],
      providers: [
        LoggerService, LoginService, CurrencyPipe,
        {provide: ProfileApiService, useClass: ProfileApiServiceMock},
        {provide: MainNavService, useClass: MainNavServiceMock},
        {provide: BusinessIntelligenceService, useClass: BusinessIntelligenceServiceMock},
        {provide: AuthenticationService, useClass: AuthenticationServiceMock},
        {provide: PermissionService, useClass: PermissionServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: RequestService, useClass: RequestServiceMock},
        {provide: RequestApiService, useClass: RequestApiServiceMock},
        {provide: UtilService, useClass: UtilServiceMock}
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA, NO_ERRORS_SCHEMA]
    });
    logger = TestBed.inject(LoggerService);

    const requestService: RequestService = TestBed.inject(RequestService);
    requestService.request = new EquipmentRequest();

  }), 100000);

  beforeEach(() => {
    fixture = TestBed.createComponent(MaintenanceContentComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should have no a11y violations', waitForAsync(() => {
    a11yTests(fixture.nativeElement)
      .then((results) => {
        expect(results.violations.length).toBe(0, `${prettyPrintA11Y(results.violations)}`);
      })
      .catch((error) => {
        logger.error(`${error}`);
      });
  }), 10000);
});
