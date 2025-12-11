import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {CoreDetailsComponent} from './core-details.component';
import {LoggerService} from '@lc-logger-service';
import {CommonComponentsModule} from '@lc-common-components';
import {HttpTestModule, NavigationTestModule} from '@lc-test-modules';
import {FormsModule} from '@angular/forms';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {CoreWorkOrderApiService} from '../../core-work-orders/services/core-work-order-api.service';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {runA11yTests} from '../../../../spec-helper/a11y-tests.spec';
import {CoreWorkOrderApiServiceMock} from '../../core-work-orders/services/core-work-order-api.service.mock';
import {CoreWorkOrdersTestModule} from '../../core-work-orders/core-work-orders-test.module';

describe('CoreDetailsComponent', () => {
  let component: CoreDetailsComponent;
  let fixture: ComponentFixture<CoreDetailsComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        CommonComponentsModule,
        HttpTestModule.forRoot(),
        NavigationTestModule.forRoot(),
        FormsModule,
        BrowserAnimationsModule,
        CoreWorkOrdersTestModule.forRoot()
      ],
      declarations: [CoreDetailsComponent],
      providers: [
        {provide: CoreWorkOrderApiService, useClass: CoreWorkOrderApiServiceMock},
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(CoreDetailsComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should have no a11y violations', waitForAsync(() => {
    runA11yTests(fixture.nativeElement, loggerService);
  }));
});
