import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {FacilitiesContentComponent} from './facilities-content.component';
import {NotesAttachmentsButtonsComponent} from '../notes-attachments-buttons/notes-attachments-buttons.component';
import {FormsModule} from '@angular/forms';
import {RequestService} from '../../services/request.service';
import {ServicesModule} from '../../../../../services/services.module';
import {RequestApiService} from '../../services/request-api.service';
import {RequestServiceMock} from '../../services/request.service.mock';
import {RequestApiServiceMock} from '../../services/request-api.service.mock';
import {HttpClient, HttpHandler} from '@angular/common/http';
import {ToastrModule} from 'ngx-toastr';
import {EquipmentRequest} from '../../models/equipment-request.model';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {LoggerService} from '@lc-services/*';
import {ReviewStatusResultLabelComponent} from '../review-status-result-label/review-status-result-label.component';
import {ReviewSubmitButtonsComponent} from '../review-submit-buttons/review-submit-buttons.component';
import {ReviewCommentsComponent} from '../review-comments/review-comments.component';
import {PipesModule} from '../../../../../pipes/pipes.module';
import {NO_ERRORS_SCHEMA} from '@angular/core';
import {LcButtonComponent, LcCurrencyInputComponent, LcTextAreaInputComponent, LcTextInputComponent} from '@lc-common-components';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {UtilService} from '../../../../../services/util.service';
import {UtilServiceMock} from '../../../../../services/util.service.mock';
import {LcSwitchComponent} from '../../../../../common-components/lc-switch/lc-switch.component';

describe('FacilitiesContentComponent', () => {
  let component: FacilitiesContentComponent;
  let fixture: ComponentFixture<FacilitiesContentComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule,
        ServicesModule.forRoot(),
        ToastrModule.forRoot(),
        PipesModule.forRoot(),
        BrowserAnimationsModule
      ],
      declarations: [
        FacilitiesContentComponent,
        NotesAttachmentsButtonsComponent,
        ReviewStatusResultLabelComponent,
        ReviewSubmitButtonsComponent,
        ReviewCommentsComponent,
        LcButtonComponent,
        LcTextInputComponent,
        LcTextAreaInputComponent,
        LcCurrencyInputComponent,
        LcSwitchComponent
      ],
      providers: [
        HttpClient, HttpHandler,
        {provide: RequestService, useClass: RequestServiceMock},
        {provide: UtilService, useClass: UtilServiceMock},
        {provide: RequestApiService, useClass: RequestApiServiceMock}
      ],
      schemas: [NO_ERRORS_SCHEMA]
    });
    logger = TestBed.inject(LoggerService);

    const requestService: RequestService = TestBed.inject(RequestService);
    requestService.request = new EquipmentRequest();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(FacilitiesContentComponent);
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
