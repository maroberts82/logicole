import {waitForAsync, ComponentFixture, TestBed} from '@angular/core/testing';

import {SafetyContentComponent} from './safety-content.component';
import {LcButtonComponent, LcTextInputComponent} from '@lc-common-components';
import {FormsModule} from '@angular/forms';
import {RequestService} from '../../services/request.service';
import {RequestApiService} from '../../services/request-api.service';
import {RequestServiceMock} from '../../services/request.service.mock';
import {RequestApiServiceMock} from '../../services/request-api.service.mock';
import {NotesAttachmentsButtonsComponent} from '../notes-attachments-buttons/notes-attachments-buttons.component';
import {LoggerService, NotificationService} from '@lc-services/*';
import {EquipmentRequest} from '../../models/equipment-request.model';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {ReviewStatusResultLabelComponent} from '../review-status-result-label/review-status-result-label.component';
import {ReviewSubmitButtonsComponent} from '../review-submit-buttons/review-submit-buttons.component';
import {ReviewCommentsComponent} from '../review-comments/review-comments.component';
import {PipesModule} from '../../../../../pipes/pipes.module';
import {NO_ERRORS_SCHEMA} from '@angular/core';
import {PermissionService} from '../../../../../services/permission.service';
import {PermissionServiceMock} from '../../../../../services/permission.service.mock';
import {NotificationServiceMock} from '../../../../../services/core/notification.service.mock';
import {UtilService} from '../../../../../services/util.service';
import {UtilServiceMock} from '../../../../../services/util.service.mock';

describe('SafetyContentComponent', () => {
  let component: SafetyContentComponent;
  let fixture: ComponentFixture<SafetyContentComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule,
        PipesModule.forRoot()
      ],
      declarations: [
        SafetyContentComponent,
        NotesAttachmentsButtonsComponent,
        ReviewStatusResultLabelComponent,
        ReviewSubmitButtonsComponent,
        ReviewCommentsComponent,
        LcButtonComponent,
        LcTextInputComponent
      ],
      providers: [
        LoggerService,
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: PermissionService, useClass: PermissionServiceMock},
        {provide: RequestService, useClass: RequestServiceMock},
        {provide: RequestApiService, useClass: RequestApiServiceMock},
        {provide: UtilService, useClass: UtilServiceMock}
      ],
      schemas: [NO_ERRORS_SCHEMA]
    });
    logger = TestBed.inject(LoggerService);

    const requestService: RequestService = TestBed.inject(RequestService);
    requestService.request = new EquipmentRequest();
  }), 100000);

  beforeEach(() => {
    fixture = TestBed.createComponent(SafetyContentComponent);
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
  }));
});
