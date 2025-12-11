import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {AcquisitionContentComponent} from './acquisition-content.component';
import {NotesAttachmentsButtonsComponent} from '../notes-attachments-buttons/notes-attachments-buttons.component';
import {RequestService} from '../../services/request.service';
import {LoggerService, NotificationService, StateNavigationService} from '@lc-services/*';
import {RequestServiceMock} from '../../services/request.service.mock';
import {EquipmentRequest} from '../../models/equipment-request.model';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {ReviewStatusResultLabelComponent} from '../review-status-result-label/review-status-result-label.component';
import {ReviewCommentsComponent} from '../review-comments/review-comments.component';
import {PipesModule} from '../../../../../pipes/pipes.module';
import {RequestApiService} from '../../services/request-api.service';
import {RequestApiServiceMock} from '../../services/request-api.service.mock';
import {StateNavigationServiceMock} from '../../../../../services/state-navigation.service.mock';
import {NO_ERRORS_SCHEMA} from '@angular/core';
import {NotificationServiceMock} from '../../../../../services/core/notification.service.mock';
import {UtilService} from '../../../../../services/util.service';
import {UtilServiceMock} from '../../../../../services/util.service.mock';
import {PermissionService} from '../../../../../services/permission.service';
import {PermissionServiceMock} from '../../../../../services/permission.service.mock';

describe('AcquisitionContentComponent', () => {
  let component: AcquisitionContentComponent;
  let fixture: ComponentFixture<AcquisitionContentComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        PipesModule.forRoot()
      ],
      declarations: [
        AcquisitionContentComponent,
        NotesAttachmentsButtonsComponent,
        ReviewStatusResultLabelComponent,
        ReviewCommentsComponent
      ],
      providers: [
        LoggerService,
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: PermissionService, useClass: PermissionServiceMock},
        {provide: RequestService, useClass: RequestServiceMock},
        {provide: RequestApiService, useClass: RequestApiServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        {provide: UtilService, useClass: UtilServiceMock},
      ],
      schemas: [NO_ERRORS_SCHEMA]
    });
    logger = TestBed.inject(LoggerService);

    const requestService: RequestService = TestBed.inject(RequestService);
    requestService.request = new EquipmentRequest();
  }), 15000);

  beforeEach(() => {
    fixture = TestBed.createComponent(AcquisitionContentComponent);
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
