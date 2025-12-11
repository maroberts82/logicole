import {waitForAsync, ComponentFixture, TestBed} from '@angular/core/testing';
import {InvRecLocDetailsComponent} from './inv-rec-loc-details.component';
import {InventoryService} from '../../services/inventory.service';
import {HttpTestModule, NavigationTestModule} from '@lc-test-modules';
import {LoggerService, NotificationService} from '@lc-services/*';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {ToastrModule} from 'ngx-toastr';
import {InventoryApiService} from '../../services/inventory-api.service';
import {FormsModule, ReactiveFormsModule} from '@angular/forms';
import {PipesModule} from '../../../../pipes/pipes.module';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {InventoryApiServiceMock} from '../../services/inventory-api.service.mock';
import {InvStratificationRef} from '../../models/inv-stratification-ref.model';
import {InvRecord} from '../../models/inv-record.model';
import {LcDataWrapperComponent} from '@lc-common-components';
import {StringArrayCaseInsensitiveSortPipe} from '../../../../pipes/string-array-case-insensitive-sort.pipe';
import {Observable, of} from 'rxjs';
import {InvItemLocation} from '../../models/inv-item-location.model';
import {InventoryServiceMock} from '../../services/inventory.service.mock';

describe('InvRecLocDetailsComponent', () => {
  let component: InvRecLocDetailsComponent;
  let fixture: ComponentFixture<InvRecLocDetailsComponent>;
  let logger: LoggerService;
  const stringArrayCaseInsensitiveSortPipe: StringArrayCaseInsensitiveSortPipe = new StringArrayCaseInsensitiveSortPipe();

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule,
        PipesModule,
        ReactiveFormsModule,
        NavigationTestModule.forRoot(),
        HttpTestModule.forRoot(),
        ToastrModule.forRoot()
      ],
      declarations: [InvRecLocDetailsComponent],
      providers: [
        LoggerService,
        NotificationService,
        {provide: InventoryService, useClass: InventoryServiceMock},
        {provide: InventoryApiService, useClass: InventoryApiServiceMock},
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });

    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(InvRecLocDetailsComponent);
    component = fixture.componentInstance;
    component.stratificationRefsWithQuantities = [];
    component.selectedstratificationRefFrom = new InvStratificationRef();
    component.selectedstratificationRefTo = new InvStratificationRef();
    component.stratificationRefsWithQuantities.push(component.selectedstratificationRefFrom);
    component.invItemStorageWrapper.populateDataList = function (testArray) {};
    component.inventoryService.selectedInventoryRecord = new InvRecord();
    component.inventoryService.selectedInventoryItemLocation = new InvItemLocation();
    component.demandPlanningTableWrapper = new LcDataWrapperComponent(logger, stringArrayCaseInsensitiveSortPipe);
    component.pipelineTableWrapper = new LcDataWrapperComponent(logger, stringArrayCaseInsensitiveSortPipe);
    component.demandPlanningTableWrapper.populateDataList = function(testArray) {};
    component.pipelineTableWrapper.populateDataList = function(testArray) {};
    component.testingGainRecord = true;
    component.testingLossRecord = true;
    component.testingDestructRecord = true;
    component.testingTransferRecord = true;
    component.testingCustomerReturnRecord = true;
    component.testingCommercialReturnRecord = true;
    component.testingNonRoutineIssueRecord = true;
    fixture.whenStable().then(() => {
      fixture.detectChanges();
    });

  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  describe('Accessibility Tests', () => {
    it('should have no a11y violations', waitForAsync(() => {
      const options: any = {rules: {'label': {enabled: false}}};

      a11yTests(fixture.nativeElement, options)
        .then((results) => {
          expect(results.violations.length).toBe(0, `${prettyPrintA11Y(results.violations)}`);
        })
        .catch((error) => {
          logger.error(`${error}`);
        });
    }));
  });

});
