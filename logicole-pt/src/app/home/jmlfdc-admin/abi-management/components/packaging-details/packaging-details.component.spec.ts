import {waitForAsync, ComponentFixture, TestBed} from '@angular/core/testing';

import {PackagingDetailsComponent} from './packaging-details.component';
import {LcButtonComponent, LcNumberInputComponent, LcReadonlyLabelValueComponent, LcSelectInputComponent, LcTextInputComponent} from '@lc-common-components';
import {FormsModule} from '@angular/forms';
import {LoggerService} from '@lc-logger-service';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {AbiStagingManagementApiService} from '../../services/abi-staging-management-api.service';
import {AbiRecordNavigationService} from '../../services/abi-record-navigation.service';
import {AbiUtilityApiService} from '../../services/abi-utility-api.service';
import {BarcodeEntryControlComponent} from '../barcode-entry-control/barcode-entry-control.component';
import {BarcodeListBoxComponent} from '../barcode-entry-control/barcode-list-box/barcode-list-box.component';
import {StringListComponent} from '../string-list/string-list.component';
import {PackageUnitDescriptionComponent} from '../package-unit-description/package-unit-description.component';
import {AbiCatalogStagingRecord} from '../../models/abi-catalog-staging-record.model';
import {LcSwitchComponent} from '../../../../../common-components/lc-switch/lc-switch.component';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {AbiUtilityApiServiceMock} from '../../services/abi-utility-api.service.mock';
import {AbiStagingManagementApiServiceMock} from '../../services/abi-staging-management-api.service.mock';
import {NgxBootstrapModule} from '../../../../../common-components/ngx-bootstrap/ngx-bootstrap.module';
import {EhrInternalApiService} from '../../../ehr/services/ehr-internal-api.service';
import {EhrInternalApiServiceMock} from '../../../ehr/services/ehr-internal-api-service.mock';
import {NotificationService} from '@lc-services/*';
import {NotificationServiceMock} from '../../../../../services/core/notification.service.mock';
import {UtilService} from '../../../../../services/util.service';
import {UtilServiceMock} from '../../../../../services/util.service.mock';
import {DropDownListsApiService} from '../../../../catalog/services/drop-down-lists-api/drop-down-lists-api.service';
import {DropDownListsApiServiceMock} from '../../../../catalog/services/drop-down-lists-api/drop-down-lists-api.service.mock';

describe('PackagingDetailsComponent', () => {
  let component: PackagingDetailsComponent;
  let fixture: ComponentFixture<PackagingDetailsComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule,
        NgxBootstrapModule.forRoot()
      ],
      declarations: [
        PackagingDetailsComponent,
        BarcodeEntryControlComponent,
        BarcodeListBoxComponent,
        StringListComponent,
        PackageUnitDescriptionComponent,
        LcTextInputComponent,
        LcSelectInputComponent,
        LcNumberInputComponent,
        LcSwitchComponent,
        LcButtonComponent,
        LcReadonlyLabelValueComponent
      ],
      providers: [
        LoggerService,
        AbiRecordNavigationService,
        {provide: AbiUtilityApiService, useClass: AbiUtilityApiServiceMock},
        {provide: DropDownListsApiService, useClass: DropDownListsApiServiceMock},
        {provide: AbiStagingManagementApiService, useClass: AbiStagingManagementApiServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: EhrInternalApiService, useClass: EhrInternalApiServiceMock},
        {provide: UtilService, useClass: UtilServiceMock}
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    logger = TestBed.inject(LoggerService);
    const abiRecordNavigationService = TestBed.inject(AbiRecordNavigationService);
    abiRecordNavigationService.selectedRecord = new AbiCatalogStagingRecord();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(PackagingDetailsComponent);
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
