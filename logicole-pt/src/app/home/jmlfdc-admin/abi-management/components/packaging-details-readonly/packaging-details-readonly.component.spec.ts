import {waitForAsync, ComponentFixture, TestBed} from '@angular/core/testing';

import {PackagingDetailsReadonlyComponent} from './packaging-details-readonly.component';
import {LcReadonlyLabelValueComponent} from '@lc-common-components';
import {FormsModule} from '@angular/forms';
import {AbiRecordNavigationService} from '../../services/abi-record-navigation.service';
import {LoggerService} from '@lc-logger-service';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {AbiCatalogStagingRecord} from '../../models/abi-catalog-staging-record.model';
import {LcSwitchComponent} from '../../../../../common-components/lc-switch/lc-switch.component';
import {NotificationServiceMock} from '../../../../../services/core/notification.service.mock';
import {NotificationService} from '@lc-services/*';
import {EhrInternalApiServiceMock} from '../../../ehr/services/ehr-internal-api-service.mock';
import {EhrInternalApiService} from '../../../ehr/services/ehr-internal-api.service';
import {UtilService} from '../../../../../services/util.service';
import {UtilServiceMock} from '../../../../../services/util.service.mock';

describe('PackagingDetailsReadonlyComponent', () => {
  let component: PackagingDetailsReadonlyComponent;
  let fixture: ComponentFixture<PackagingDetailsReadonlyComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule
      ],
      declarations: [
        PackagingDetailsReadonlyComponent,
        LcReadonlyLabelValueComponent,
        LcSwitchComponent
      ],
      providers: [
        AbiRecordNavigationService, LoggerService,
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: EhrInternalApiService, useClass: EhrInternalApiServiceMock},
        {provide: UtilService, useClass: UtilServiceMock}
      ]
    });
    logger = TestBed.inject(LoggerService);
    const abiRecordNavigationService = TestBed.inject(AbiRecordNavigationService);
    abiRecordNavigationService.selectedRecord = new AbiCatalogStagingRecord();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(PackagingDetailsReadonlyComponent);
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
