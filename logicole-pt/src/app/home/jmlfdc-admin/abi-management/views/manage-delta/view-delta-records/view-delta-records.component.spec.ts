import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {ViewDeltaRecordsComponent} from './view-delta-records.component';
import {LoggerService} from '@lc-logger-service';
import {LcButtonComponent, LcDataWrapperComponent, LcReadonlyLabelValueComponent} from '@lc-common-components';
import {FormsModule} from '@angular/forms';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {AbiUtilityApiService} from '../../../services/abi-utility-api.service';
import {AbiRecordNavigationService} from '../../../services/abi-record-navigation.service';
import {AbiDeltaManagementApiService} from '../../../services/abi-delta-management-api.service';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {AbiSelectedRowsService} from '../../../services/abi-selected-rows.service';
import {AbiTaskHistoryManagerApiService} from '../../../services/abi-task-history-manager-api.service';
import {AbiConfigurationManagerApiService} from '../../../services/abi-configuration-manager-api.service';
import {NgxBootstrapModule} from '../../../../../../common-components/ngx-bootstrap/ngx-bootstrap.module';
import {EhrInternalApiServiceMock} from '../../../../ehr/services/ehr-internal-api-service.mock';
import {EhrInternalApiService} from '../../../../ehr/services/ehr-internal-api.service';
import {NotificationServiceMock} from '../../../../../../services/core/notification.service.mock';
import {NotificationService, StateNavigationService} from '@lc-services/*';
import {AbiDeltaManagementApiServiceMock} from '../../../services/abi-delta-management-api.service.mock';
import {PipesModule} from '../../../../../../pipes/pipes.module';
import {AbiTaskHistoryManagerApiServiceMock} from '../../../services/abi-task-history-manager-api.service.mock';
import {AbiConfigurationManagerApiServiceMock} from '../../../services/abi-configuration-manager-api.service.mock';
import {AbiUtilityApiServiceMock} from '../../../services/abi-utility-api.service.mock';
import {StateNavigationServiceMock} from '../../../../../../services/state-navigation.service.mock';
import {UtilService} from '../../../../../../services/util.service';
import {UtilServiceMock} from '../../../../../../services/util.service.mock';

describe('ViewDeltaRecordsComponent', () => {
  let component: ViewDeltaRecordsComponent;
  let fixture: ComponentFixture<ViewDeltaRecordsComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule,
        BrowserAnimationsModule,
        NgxBootstrapModule.forRoot(),
        PipesModule.forRoot()
      ],
      declarations: [
        ViewDeltaRecordsComponent,
        LcButtonComponent,
        LcReadonlyLabelValueComponent,
        LcDataWrapperComponent
      ],
      providers: [
        LoggerService,
        AbiSelectedRowsService,
        AbiRecordNavigationService,
        {provide: AbiDeltaManagementApiService, useClass: AbiDeltaManagementApiServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: AbiTaskHistoryManagerApiService, useClass: AbiTaskHistoryManagerApiServiceMock},
        {provide: AbiConfigurationManagerApiService, useClass: AbiConfigurationManagerApiServiceMock},
        {provide: AbiUtilityApiService, useClass: AbiUtilityApiServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        {provide: EhrInternalApiService, useClass: EhrInternalApiServiceMock},
        {provide: UtilService, useClass: UtilServiceMock}

      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(ViewDeltaRecordsComponent);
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
