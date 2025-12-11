import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {BarcodeListBoxComponent} from './barcode-list-box.component';
import {LcButtonComponent} from '@lc-common-components';
import {FormsModule} from '@angular/forms';
import {ToastrModule} from 'ngx-toastr';
import {AbiService} from '../../../../../abi-search/services/abi.service';
import {LoggerService} from '@lc-logger-service';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {NotificationServiceMock} from '../../../../../../services/core/notification.service.mock';
import {AuthenticationService, NotificationService} from '@lc-services/*';
import {AuthenticationServiceMock} from '../../../../../../services/core/authentication.service.mock';
import {UtilService} from '../../../../../../services/util.service';
import {AbiServiceMock} from '../../../../../abi-search/services/abi.service.mock';
import {NgxBootstrapModule} from '../../../../../../common-components/ngx-bootstrap/ngx-bootstrap.module';
import {UtilServiceMock} from '../../../../../../services/util.service.mock';

describe('BarcodeListBoxComponent', () => {
  let component: BarcodeListBoxComponent;
  let fixture: ComponentFixture<BarcodeListBoxComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule,
        ToastrModule.forRoot(),
        NgxBootstrapModule.forRoot()
      ],
      declarations: [
        BarcodeListBoxComponent,
        LcButtonComponent
      ],
      providers: [
        LoggerService,
        {provide: UtilService, useClass: UtilServiceMock},
        {provide: AbiService, useClass: AbiServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: AuthenticationService, useClass: AuthenticationServiceMock},
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(BarcodeListBoxComponent);
    component = fixture.componentInstance;
    component.becId = 'test';
    component.becLabel = 'test';
    component.becPackagingModel = [];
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
