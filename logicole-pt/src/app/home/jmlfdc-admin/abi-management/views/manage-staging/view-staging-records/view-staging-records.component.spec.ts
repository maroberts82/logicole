import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {ViewStagingRecordsComponent} from './view-staging-records.component';
import {LcDataWrapperComponent, LcReadonlyLabelValueComponent} from '@lc-common-components';
import {FormsModule} from '@angular/forms';
import {AbiStagingSearchComponent} from '../../../components/abi-staging-search/abi-staging-search.component';
import {AbiUtilityApiService} from '../../../services/abi-utility-api.service';
import {AbiStagingManagementApiService} from '../../../services/abi-staging-management-api.service';
import {AbiRecordNavigationService} from '../../../services/abi-record-navigation.service';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {AbiSelectedRowsService} from '../../../services/abi-selected-rows.service';
import {AbiStagingJoinManagementApiService} from '../../../services/abi-staging-join-management-api.service';
import {of} from 'rxjs';
import {LoggerService} from '@lc-logger-service';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {LcSwitchComponent} from '../../../../../../common-components/lc-switch/lc-switch.component';
import {NotificationService, StateNavigationService} from '@lc-services/*';
import {NotificationServiceMock} from '../../../../../../services/core/notification.service.mock';
import {UtilService} from '../../../../../../services/util.service';
import {StateNavigationServiceMock} from '../../../../../../services/state-navigation.service.mock';
import {EhrInternalApiService} from '../../../../ehr/services/ehr-internal-api.service';
import {EhrInternalApiServiceMock} from '../../../../ehr/services/ehr-internal-api-service.mock';
import {AbiStagingManagementApiServiceMock} from '../../../services/abi-staging-management-api.service.mock';
import {AbiStagingJoinManagementApiServiceMock} from '../../../services/abi-staging-join-management-api.service.mock';
import {NgxBootstrapModule} from '../../../../../../common-components/ngx-bootstrap/ngx-bootstrap.module';
import {AbiUtilityApiServiceMock} from '../../../services/abi-utility-api.service.mock';
import {UtilServiceMock} from '../../../../../../services/util.service.mock';
import {PipesModule} from '../../../../../../pipes/pipes.module';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';

describe('ViewStagingRecordsComponent', () => {
  let component: ViewStagingRecordsComponent;
  let fixture: ComponentFixture<ViewStagingRecordsComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule,
        PipesModule.forRoot(),
        BrowserAnimationsModule,
        NgxBootstrapModule.forRoot()
      ],
      declarations: [
        ViewStagingRecordsComponent,
        AbiStagingSearchComponent,
        LcReadonlyLabelValueComponent,
        LcDataWrapperComponent,
        LcSwitchComponent
      ],
      providers: [
        LoggerService,
        AbiRecordNavigationService,
        AbiSelectedRowsService,
        {provide: AbiStagingManagementApiService, useClass: AbiStagingManagementApiServiceMock},
        {provide: AbiStagingJoinManagementApiService, useClass: AbiStagingJoinManagementApiServiceMock},
        {provide: AbiUtilityApiService, useClass: AbiUtilityApiServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        {provide: EhrInternalApiService, useClass: EhrInternalApiServiceMock},
        {provide: UtilService, useClass: UtilServiceMock}
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    logger = TestBed.inject(LoggerService);

    const abiStagingManagementService = TestBed.inject(AbiStagingManagementApiService);
    spyOn(abiStagingManagementService, 'getStatistics').and.returnValue(of());
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(ViewStagingRecordsComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', waitForAsync(() => {
    expect(component).toBeTruthy();
  }));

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
