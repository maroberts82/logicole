import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {FacilitiesContentReadonlyComponent} from './facilities-content-readonly.component';
import {LoggerService, NotificationService} from '@lc-services/*';
import {ToastrModule} from 'ngx-toastr';
import {NotesAttachmentsButtonsComponent} from '../notes-attachments-buttons/notes-attachments-buttons.component';
import {RequestService} from '../../services/request.service';
import {EquipmentRequest} from '../../models/equipment-request.model';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {RequestServiceMock} from '../../services/request.service.mock';
import {ReviewStatusResultLabelComponent} from '../review-status-result-label/review-status-result-label.component';
import {ReviewCommentsComponent} from '../review-comments/review-comments.component';
import {PipesModule} from '../../../../../pipes/pipes.module';
import {RequestApiService} from '../../services/request-api.service';
import {RequestApiServiceMock} from '../../services/request-api.service.mock';
import {FormsModule} from '@angular/forms';
import {CUSTOM_ELEMENTS_SCHEMA, NO_ERRORS_SCHEMA} from '@angular/core';
import {NotificationServiceMock} from '../../../../../services/core/notification.service.mock';

describe('FacilitiesContentReadonlyComponent', () => {
  let component: FacilitiesContentReadonlyComponent;
  let fixture: ComponentFixture<FacilitiesContentReadonlyComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule,
        ToastrModule.forRoot(),
        PipesModule.forRoot()
      ],
      declarations: [
        FacilitiesContentReadonlyComponent,
        NotesAttachmentsButtonsComponent,
        ReviewStatusResultLabelComponent,
        ReviewCommentsComponent
      ],
      providers: [
        LoggerService, {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: RequestService, useClass: RequestServiceMock},
        {provide: RequestApiService, useClass: RequestApiServiceMock}
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA, NO_ERRORS_SCHEMA]
    });
    logger = TestBed.inject(LoggerService);

    const requestService: RequestService = TestBed.inject(RequestService);
    requestService.request = new EquipmentRequest();
  }), 15000);

  beforeEach(() => {
    fixture = TestBed.createComponent(FacilitiesContentReadonlyComponent);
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
