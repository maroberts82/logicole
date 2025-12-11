import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {RequestContentComponent} from './request-content.component';
import {
  LcButtonComponent,
  LcCurrencyInputComponent,
  LcDateInputComponent,
  LcEmailInputComponent,
  LcMessageBoxComponent,
  LcNumberInputComponent,
  LcReadonlyLabelValueComponent,
  LcSelectInputComponent,
  LcTextAreaInputComponent,
  LcTextInputComponent,
  LcTypeaheadComponent
} from '@lc-common-components';
import {FormsModule} from '@angular/forms';
import {RequestService} from '../../services/request.service';
import {RequestApiService} from '../../services/request-api.service';
import {AuthenticationService, LoggerService, LoginService, NotificationService, StateNavigationService} from '@lc-services/*';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {CompAccSupComponent} from './comp-acc-sup/comp-acc-sup.component';
import {CompAccSupReadonlyComponent} from './comp-acc-sup-readonly/comp-acc-sup-readonly.component';
import {CustomerInfoComponent} from './customer-info/customer-info.component';
import {CustomerInfoReadonlyComponent} from './customer-info-readonly/customer-info-readonly.component';
import {EquipmentInfoComponent} from './equipment-info/equipment-info.component';
import {EquipmentInfoReadonlyComponent} from './equipment-info-readonly/equipment-info-readonly.component';
import {RequestInfoComponent} from './request-info/request-info.component';
import {RequestInfoReadonlyComponent} from './request-info-readonly/request-info-readonly.component';
import {SuggestedSourceComponent} from './suggested-source/suggested-source.component';
import {SuggestedSourceReadonlyComponent} from './suggested-source-readonly/suggested-source-readonly.component';
import {TrainingComponent} from './training/training.component';
import {TrainingReadonlyComponent} from './training-readonly/training-readonly.component';
import {NotesAttachmentsButtonsComponent} from '../notes-attachments-buttons/notes-attachments-buttons.component';
import {PipesModule} from '../../../../../pipes/pipes.module';
import {SourceAdditionalInfoComponent} from './suggested-source/source-additional-info/source-additional-info.component';
import {EquipmentRecordService} from '../../../equipment-records/services/equipment-record.service';
import {RequestServiceMock} from '../../services/request.service.mock';
import {RequestApiServiceMock} from '../../services/request-api.service.mock';
import {NO_ERRORS_SCHEMA} from '@angular/core';
import {ModalModule} from 'ngx-bootstrap/modal';
import {CurrencyPipe} from '@angular/common';
import {LcSwitchComponent} from '../../../../../common-components/lc-switch/lc-switch.component';
import {NgxBootstrapModule} from '../../../../../common-components/ngx-bootstrap/ngx-bootstrap.module';
import {LoginServiceMock} from '../../../../../services/core/login.service.mock';
import {NotificationServiceMock} from '../../../../../services/core/notification.service.mock';
import {UtilService} from '../../../../../services/util.service';
import {StateNavigationServiceMock} from '../../../../../services/state-navigation.service.mock';
import {EquipmentRecordSearchServiceMock} from '../../../equipment-records/services/equipment-record-search.service.mock';
import {UtilServiceMock} from '../../../../../services/util.service.mock';
import {AuthenticationServiceMock} from '../../../../../services/core/authentication.service.mock';
import {FileManagerService} from '../../../../../services/file-manager.service';
import {FileManagerServiceMock} from '../../../../../services/file-manager.service.mock';
import {PermissionServiceMock} from '../../../../../services/permission.service.mock';
import {PermissionService} from '../../../../../services/permission.service';
import {HttpClient} from '@angular/common/http';
import {LcDropdownComponent} from '../../../../../common-components/form-inputs/lc-dropdown/lc-dropdown.component';

describe('RequestContentComponent', () => {
  let component: RequestContentComponent;
  let fixture: ComponentFixture<RequestContentComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule,
        PipesModule.forRoot(),
        ModalModule.forRoot(),
        NgxBootstrapModule.forRoot()
      ],
      declarations: [
        RequestContentComponent,
        CompAccSupComponent,
        CompAccSupReadonlyComponent,
        CustomerInfoComponent,
        CustomerInfoReadonlyComponent,
        EquipmentInfoComponent,
        EquipmentInfoReadonlyComponent,
        RequestInfoComponent,
        RequestInfoReadonlyComponent,
        SuggestedSourceComponent,
        SuggestedSourceReadonlyComponent,
        TrainingComponent,
        TrainingReadonlyComponent,
        NotesAttachmentsButtonsComponent,
        SourceAdditionalInfoComponent,
        LcButtonComponent,
        LcMessageBoxComponent,
        LcSelectInputComponent,
        LcTextInputComponent,
        LcNumberInputComponent,
        LcCurrencyInputComponent,
        LcTypeaheadComponent,
        LcEmailInputComponent,
        LcTextAreaInputComponent,
        LcDropdownComponent,
        LcSwitchComponent,
        LcReadonlyLabelValueComponent,
        LcDateInputComponent
      ],
      providers: [
        LoggerService, CurrencyPipe, HttpClient,
        {provide: UtilService, useClass: UtilServiceMock},
        {provide: PermissionService, useClass: PermissionServiceMock},
        {provide: FileManagerService, useClass: FileManagerServiceMock},
        {provide: AuthenticationService, useClass: AuthenticationServiceMock},
        {provide: EquipmentRecordService, useClass: EquipmentRecordSearchServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: LoginService, useClass: LoginServiceMock},
        {provide: RequestService, useClass: RequestServiceMock},
        {provide: RequestApiService, useClass: RequestApiServiceMock}
      ],
      schemas: [NO_ERRORS_SCHEMA]
    });
    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(RequestContentComponent);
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
          logger.error(`${error}`);
        });
    }));
  });
});
