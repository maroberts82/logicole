import {waitForAsync, ComponentFixture, TestBed} from '@angular/core/testing';

import {PackagingControlComponent} from './packaging-control.component';
import {LcButtonComponent, LcNumberInputComponent, LcSelectInputComponent, LcTextInputComponent} from '@lc-common-components';
import {FormsModule, NgForm} from '@angular/forms';
import {PipesModule} from '../../../../../pipes/pipes.module';
import {AbiUtilityApiService} from '../../services/abi-utility-api.service';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {StringListComponent} from '../string-list/string-list.component';
import {BarcodeEntryControlComponent} from '../barcode-entry-control/barcode-entry-control.component';
import {PackageUnitDescriptionComponent} from '../package-unit-description/package-unit-description.component';
import {BarcodeListBoxComponent} from '../barcode-entry-control/barcode-list-box/barcode-list-box.component';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {AuthenticationService, LoggerService, NotificationService} from '@lc-services/*';
import {NotificationServiceMock} from '../../../../../services/core/notification.service.mock';
import {AbiUtilityApiServiceMock} from '../../services/abi-utility-api.service.mock';
import {NgxBootstrapModule} from '../../../../../common-components/ngx-bootstrap/ngx-bootstrap.module';
import {UtilService} from '../../../../../services/util.service';
import {UtilServiceMock} from '../../../../../services/util.service.mock';
import {HttpClientTestingModule} from '@angular/common/http/testing';
import {AuthenticationServiceMock} from '../../../../../services/core/authentication.service.mock';
import {DropDownListsApiService} from '../../../../catalog/services/drop-down-lists-api/drop-down-lists-api.service';
import {DropDownListsApiServiceMock} from '../../../../catalog/services/drop-down-lists-api/drop-down-lists-api.service.mock';

describe('PackagingControlComponent', () => {
  let component: PackagingControlComponent;
  let fixture: ComponentFixture<PackagingControlComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        HttpClientTestingModule,
        FormsModule,
        PipesModule.forRoot(),
        NgxBootstrapModule.forRoot()
      ],
      declarations: [
        PackagingControlComponent,
        StringListComponent,
        BarcodeEntryControlComponent,
        PackageUnitDescriptionComponent,
        BarcodeListBoxComponent,
        LcSelectInputComponent,
        LcTextInputComponent,
        LcNumberInputComponent,
        LcButtonComponent
      ],
      providers: [
        NgForm,
        LoggerService,
        {provide: UtilService, useClass: UtilServiceMock},
        {provide: AbiUtilityApiService, useClass: AbiUtilityApiServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: DropDownListsApiService, useClass: DropDownListsApiServiceMock},


        {provide: AuthenticationService, useClass: AuthenticationServiceMock},
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(PackagingControlComponent);
    component = fixture.componentInstance;
    component.abiCatalogRecordModel = {
      packaging: []
    };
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
