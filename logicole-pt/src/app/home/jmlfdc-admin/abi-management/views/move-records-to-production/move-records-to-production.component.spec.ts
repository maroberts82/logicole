import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {MoveRecordsToProductionComponent} from './move-records-to-production.component';
import {LcButtonComponent, LcDataWrapperComponent, LcMessageBoxComponent} from '@lc-common-components';
import {FormsModule} from '@angular/forms';
import {LoggerService} from '@lc-logger-service';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {AbiStagingMoveRecordsApiService} from '../../services/abi-staging-move-records-api.service';
import {AbiStagingManagementApiService} from '../../services/abi-staging-management-api.service';
import {AbiRecordNavigationService} from '../../services/abi-record-navigation.service';
import {of} from 'rxjs';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {NgxBootstrapModule} from '../../../../../common-components/ngx-bootstrap/ngx-bootstrap.module';
import {NotificationService} from '@lc-services/*';
import {NotificationServiceMock} from '../../../../../services/core/notification.service.mock';
import {EhrInternalApiServiceMock} from '../../../ehr/services/ehr-internal-api-service.mock';
import {EhrInternalApiService} from '../../../ehr/services/ehr-internal-api.service';
import {AbiStagingMoveRecordsApiServiceMock} from '../../services/abi-staging-move-records-api.service.mock';
import {AbiStagingManagementApiServiceMock} from '../../services/abi-staging-management-api.service.mock';
import {PipesModule} from '../../../../../pipes/pipes.module';
import {UtilService} from '../../../../../services/util.service';
import {UtilServiceMock} from '../../../../../services/util.service.mock';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';

describe('MoveRecordsToProductionComponent', () => {
  let component: MoveRecordsToProductionComponent;
  let fixture: ComponentFixture<MoveRecordsToProductionComponent>;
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
        MoveRecordsToProductionComponent,
        LcButtonComponent,
        LcDataWrapperComponent,
        LcMessageBoxComponent
      ],
      providers: [
        LoggerService,
        AbiRecordNavigationService,
        {provide: AbiStagingMoveRecordsApiService, useClass: AbiStagingMoveRecordsApiServiceMock},
        {provide: AbiStagingManagementApiService, useClass: AbiStagingManagementApiServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: EhrInternalApiService, useClass: EhrInternalApiServiceMock},
        {provide: UtilService, useClass: UtilServiceMock}
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    logger = TestBed.inject(LoggerService);

    const abiStagingManagementApiService = TestBed.inject(AbiStagingManagementApiService);
    spyOn(abiStagingManagementApiService, 'searchRecords').and.returnValue(of([]));
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(MoveRecordsToProductionComponent);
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
