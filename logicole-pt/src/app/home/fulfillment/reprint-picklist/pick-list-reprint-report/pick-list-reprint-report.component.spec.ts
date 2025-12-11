import {waitForAsync, ComponentFixture, TestBed} from '@angular/core/testing';


import {PicklistManagementService} from '../../picklist-management/services/picklist-management.service';
import {PicklistManagementServiceMock} from '../../picklist-management/services/picklist-management.service.mock';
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
import {PickListReprintReportComponent} from './pick-list-reprint-report.component';

describe('PickListReprintReportComponent', () => {
  let component: PickListReprintReportComponent;
  let fixture: ComponentFixture<PickListReprintReportComponent>;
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
      declarations: [PickListReprintReportComponent],
      providers: [
        {provide: PicklistManagementService, useClass: PicklistManagementServiceMock},
        LoggerService
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(PickListReprintReportComponent);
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
