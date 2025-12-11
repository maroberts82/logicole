import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {BarcodeEntryControlComponent} from './barcode-entry-control.component';
import {FormsModule} from '@angular/forms';
import {BarcodeListBoxComponent} from './barcode-list-box/barcode-list-box.component';
import {LoggerService} from '@lc-logger-service';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {AbiService} from '../../../../abi-search/services/abi.service';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {NotificationService} from '@lc-services/*';
import {NotificationServiceMock} from '../../../../../services/core/notification.service.mock';
import {UtilService} from '../../../../../services/util.service';
import {AbiServiceMock} from '../../../../abi-search/services/abi.service.mock';
import {UtilServiceMock} from '../../../../../services/util.service.mock';

describe('BarcodeEntryControlComponent', () => {
  let component: BarcodeEntryControlComponent;
  let fixture: ComponentFixture<BarcodeEntryControlComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule
      ],
      declarations: [
        BarcodeEntryControlComponent,
        BarcodeListBoxComponent
      ],
      providers: [
        LoggerService,
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: AbiService, useClass: AbiServiceMock},
        {provide: UtilService, useClass: UtilServiceMock},
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(BarcodeEntryControlComponent);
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
