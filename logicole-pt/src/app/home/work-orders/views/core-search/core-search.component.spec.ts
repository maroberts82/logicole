import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {CoreSearchComponent} from './core-search.component';
import {LoggerService} from '@lc-logger-service';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {CommonComponentsModule} from '@lc-common-components';
import {CoreWorkOrdersModule} from '../../core-work-orders/core-work-orders.module';
import {HttpTestModule, NavigationTestModule} from '@lc-test-modules';
import {CoreWorkOrderApiService} from '../../core-work-orders/services/core-work-order-api.service';
import {FormsModule} from '@angular/forms';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {SearchUtilityService} from '../../../../services/search-utility.service';
import {SearchUtilityServiceMock} from '../../../../services/search-utility.service.mock';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {UtilService} from '../../../../services/util.service';
import {UtilServiceMock} from '../../../../services/util.service.mock';
import {SidePanelService} from '../../../../services/side-panel.service';

describe('CoreSearchComponent', () => {
  let component: CoreSearchComponent;
  let fixture: ComponentFixture<CoreSearchComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        CommonComponentsModule.forRoot(),
        HttpTestModule.forRoot(),
        NavigationTestModule.forRoot(),
        FormsModule,
        BrowserAnimationsModule,
        CoreWorkOrdersModule
      ],
      declarations: [CoreSearchComponent],
      providers: [
        CoreWorkOrderApiService,
        SidePanelService,
        {provide: UtilService, useClass: UtilServiceMock},
        {provide: SearchUtilityService, useClass: SearchUtilityServiceMock},
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(CoreSearchComponent);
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
