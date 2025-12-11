import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {InvRecAccountabilityDetailsComponent} from './inv-rec-accountability-details.component';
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
import {Observable, of} from 'rxjs';
import {InvItemLocation} from '../../models/inv-item-location.model';
import {InventoryServiceMock} from '../../services/inventory.service.mock';
import {Transition} from '@uirouter/core';
import {ItemRef} from '../../../catalog/models/item-ref.model';

describe('InvRecAccountabilityDetailsComponent', () => {
  let component: InvRecAccountabilityDetailsComponent;
  let fixture: ComponentFixture<InvRecAccountabilityDetailsComponent>;
  let logger: LoggerService;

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
      declarations: [InvRecAccountabilityDetailsComponent],
      providers: [
        LoggerService,
        NotificationService,
        {provide: InventoryService, useClass: InventoryServiceMock},
        {provide: InventoryApiService, useClass: InventoryApiServiceMock},
        {
          provide: Transition, useValue: {
            params: function () {
            }
          }
        },
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });

    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(InvRecAccountabilityDetailsComponent);
    component = fixture.componentInstance;
    component.stratificationRefsWithQuantities = [];
    component.selectedstratificationRefFrom = new InvStratificationRef();
    component.selectedstratificationRefTo = new InvStratificationRef();
    component.stratificationRefsWithQuantities.push(component.selectedstratificationRefFrom);
    component.testingGainRecord = true;
    component.testingLossRecord = true;
    component.testingDestructRecord = true;
    component.testingTransferRecord = true;
    component.testingCustomerReturnRecord = true;
    component.testingCommercialReturnRecord = true;
    component.testingTitle = true;
    component.inventoryService.selectedInventoryRecord = new InvRecord();
    component.inventoryService.selectedInventoryRecord.itemRef = new ItemRef();
    component.inventoryService.selectedInventoryRecord.itemRef.shortItemDescription = 'Item Description';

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
