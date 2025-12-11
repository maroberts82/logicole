import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {ManageMergedRecordsComponent} from './manage-merged-records.component';
import {LoggerService} from '@lc-logger-service';
import {LcDataWrapperComponent, LcMessageBoxComponent} from '@lc-common-components';
import {FormsModule} from '@angular/forms';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {AbiStagingManagementApiService} from '../../../services/abi-staging-management-api.service';
import {AbiRecordNavigationService} from '../../../services/abi-record-navigation.service';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {AbiStagingJoinManagementApiService} from '../../../services/abi-staging-join-management-api.service';
import {of} from 'rxjs';
import {AbiSelectedRowsService} from '../../../services/abi-selected-rows.service';
import {NgxBootstrapModule} from '../../../../../../common-components/ngx-bootstrap/ngx-bootstrap.module';
import {NotificationService, StateNavigationService} from '@lc-services/*';
import {NotificationServiceMock} from '../../../../../../services/core/notification.service.mock';
import {StateNavigationServiceMock} from '../../../../../../services/state-navigation.service.mock';
import {EhrInternalApiServiceMock} from '../../../../ehr/services/ehr-internal-api-service.mock';
import {EhrInternalApiService} from '../../../../ehr/services/ehr-internal-api.service';
import {PipesModule} from '../../../../../../pipes/pipes.module';
import {AbiStagingManagementApiServiceMock} from '../../../services/abi-staging-management-api.service.mock';
import {AbiStagingJoinManagementApiServiceMock} from '../../../services/abi-staging-join-management-api.service.mock';
import {UtilService} from '../../../../../../services/util.service';
import {UtilServiceMock} from '../../../../../../services/util.service.mock';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {DropDownListsApiService} from '../../../../../catalog/services/drop-down-lists-api/drop-down-lists-api.service';
import {DropDownListsApiServiceMock} from '../../../../../catalog/services/drop-down-lists-api/drop-down-lists-api.service.mock';

describe('ManageMergedRecordsComponent', () => {
  let component: ManageMergedRecordsComponent;
  let fixture: ComponentFixture<ManageMergedRecordsComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule,
        PipesModule.forRoot(),
        NgxBootstrapModule.forRoot(),
        BrowserAnimationsModule
      ],
      declarations: [
        ManageMergedRecordsComponent,
        LcMessageBoxComponent,
        LcDataWrapperComponent
      ],
      providers: [
        LoggerService,
        AbiSelectedRowsService,
        AbiRecordNavigationService,
        {provide: AbiStagingManagementApiService, useClass: AbiStagingManagementApiServiceMock},
        {provide: AbiStagingJoinManagementApiService, useClass: AbiStagingJoinManagementApiServiceMock},
        {provide: DropDownListsApiService, useClass: DropDownListsApiServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        {provide: EhrInternalApiService, useClass: EhrInternalApiServiceMock},
        {provide: UtilService, useClass: UtilServiceMock}
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    logger = TestBed.inject(LoggerService);

    const abiStagingJoinManagementService = TestBed.inject(AbiStagingJoinManagementApiService);
    spyOn(abiStagingJoinManagementService, 'getMergedRecordList').and.returnValue(of([]));
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(ManageMergedRecordsComponent);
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
