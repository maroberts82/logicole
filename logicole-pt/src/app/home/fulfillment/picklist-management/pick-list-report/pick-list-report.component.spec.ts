import {waitForAsync, ComponentFixture, TestBed} from '@angular/core/testing';

import {PickListReportComponent} from './pick-list-report.component';
import {PicklistManagementService} from '../services/picklist-management.service';
import {PicklistManagementServiceMock} from '../services/picklist-management.service.mock';
import {LoggerService} from '@lc-logger-service';
import {runA11yTests} from '../../../../spec-helper/a11y-tests.spec';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {HttpTestModule, NavigationTestModule} from '@lc-test-modules';
import {ToastrModule} from 'ngx-toastr';
import {CommonComponentsModule} from '@lc-common-components';
import {FormsModule} from '@angular/forms';
import {PipesModule} from '../../../../pipes/pipes.module';
import {FulfillmentPipesModule} from '../../pipes/fulfillment-pipes.module';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';

describe('PickListReportComponent', () => {
  let component: PickListReportComponent;
  let fixture: ComponentFixture<PickListReportComponent>;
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
      declarations: [PickListReportComponent],
      providers: [
        {provide: PicklistManagementService, useClass: PicklistManagementServiceMock},
        LoggerService
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(PickListReportComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
  describe('Accessibility Tests', () => {
    it('should have no a11y violations', waitForAsync(() => {
      runA11yTests(fixture.nativeElement, loggerService);
    }));
  });
});
