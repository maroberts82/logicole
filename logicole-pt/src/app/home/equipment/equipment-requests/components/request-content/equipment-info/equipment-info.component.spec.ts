import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {EquipmentInfoComponent} from './equipment-info.component';
import {LoggerService, LoginService, NotificationService, StateNavigationService} from '@lc-services/*';
import {FormsModule} from '@angular/forms';
import {RequestService} from '../../../services/request.service';
import {RequestApiService} from '../../../services/request-api.service';
import {RequestServiceMock} from '../../../services/request.service.mock';
import {RequestApiServiceMock} from '../../../services/request-api.service.mock';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {PipesModule} from '../../../../../../pipes/pipes.module';
import {EquipmentRecordService} from '../../../../equipment-records/services/equipment-record.service';
import {CUSTOM_ELEMENTS_SCHEMA, NO_ERRORS_SCHEMA} from '@angular/core';
import {LoginServiceMock} from '../../../../../../services/core/login.service.mock';
import {NotificationServiceMock} from '../../../../../../services/core/notification.service.mock';
import {UtilService} from '../../../../../../services/util.service';
import {CurrencyPipe} from '@angular/common';
import {EquipmentRecordSearchServiceMock} from '../../../../equipment-records/services/equipment-record-search.service.mock';
import {ServicesModule} from '../../../../../../services/services.module';
import {ToastrModule} from 'ngx-toastr';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {UtilServiceMock} from '../../../../../../services/util.service.mock';
import {
  LcButtonComponent,
  LcCurrencyInputComponent,
  LcDataWrapperComponent,
  LcNotesComponent,
  LcNumberInputComponent,
  LcSelectInputComponent,
  LcTextAreaInputComponent,
  LcTextInputComponent,
  LcTypeaheadComponent
} from '@lc-common-components';
import {LcSwitchComponent} from '../../../../../../common-components/lc-switch/lc-switch.component';
import {NgxBootstrapModule} from '../../../../../../common-components/ngx-bootstrap/ngx-bootstrap.module';
import {LcDropdownComponent} from '../../../../../../common-components/form-inputs/lc-dropdown/lc-dropdown.component';
import {PermissionService} from '../../../../../../services/permission.service';
import {PermissionServiceMock} from '../../../../../../services/permission.service.mock';
import {StateNavigationServiceMock} from '../../../../../../services/state-navigation.service.mock';

describe('EquipmentInfoComponent', () => {
  let component: EquipmentInfoComponent;
  let fixture: ComponentFixture<EquipmentInfoComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule,
        ServicesModule.forRoot(),
        ToastrModule.forRoot(),
        PipesModule.forRoot(),
        BrowserAnimationsModule,
        NgxBootstrapModule.forRoot()
      ],
      declarations: [
        EquipmentInfoComponent,
        LcSwitchComponent,
        LcButtonComponent,
        LcSelectInputComponent,
        LcTextInputComponent,
        LcTextAreaInputComponent,
        LcCurrencyInputComponent,
        LcTypeaheadComponent,
        LcNumberInputComponent,
        LcNotesComponent,
        LcDropdownComponent,
        LcDataWrapperComponent
      ],
      providers: [
        LoggerService, CurrencyPipe,
        {provide: UtilService, useClass: UtilServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: LoginService, useClass: LoginServiceMock},
        {provide: PermissionService, useClass: PermissionServiceMock},
        {provide: RequestService, useClass: RequestServiceMock},
        {provide: RequestApiService, useClass: RequestApiServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        {provide: EquipmentRecordService, useClass: EquipmentRecordSearchServiceMock},

      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA, NO_ERRORS_SCHEMA]
    });
    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(EquipmentInfoComponent);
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
