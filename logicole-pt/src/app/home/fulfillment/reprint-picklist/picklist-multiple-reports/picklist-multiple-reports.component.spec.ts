import {waitForAsync, ComponentFixture, TestBed} from '@angular/core/testing';

import {PicklistMultipleReportsComponent} from './picklist-multiple-reports.component';
import {LoggerService} from '@lc-logger-service';
import {HttpTestModule, NavigationTestModule} from '@lc-test-modules';
import {ToastrModule} from 'ngx-toastr';
import {CommonComponentsModule} from '@lc-common-components';
import {FormsModule} from '@angular/forms';
import {PipesModule} from '../../../../pipes/pipes.module';
import {FulfillmentPipesModule} from '../../pipes/fulfillment-pipes.module';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {PicklistManagementService} from '../../picklist-management/services/picklist-management.service';
import {LocationService} from '../../../inventory/services/location.service';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';

describe('PicklistMultiplePrintComponent', () => {
  let component: PicklistMultipleReportsComponent;
  let fixture: ComponentFixture<PicklistMultipleReportsComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        HttpTestModule.forRoot(),
        ToastrModule.forRoot(),
        NavigationTestModule.forRoot(),
        CommonComponentsModule,
        FormsModule,
        PipesModule,
        FulfillmentPipesModule,
        BrowserAnimationsModule
      ],
      declarations: [PicklistMultipleReportsComponent],
      providers: [
        PicklistManagementService,
        LocationService
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA],
    })
      .compileComponents();
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(PicklistMultipleReportsComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  describe('Accessibility Tests', () => {
    it('should have no a11y violations', waitForAsync(() => {
      a11yTests(fixture.nativeElement)
        .then((results) => {
          expect(results.violations.length).toBe(0, `${prettyPrintA11Y(results.violations)}`);
        })
        .catch((error) => {
          loggerService.error(`${error}`);
        });
    }));
  });
});
