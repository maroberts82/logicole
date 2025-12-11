import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {InvPlanningDetailsComponent} from './inv-planning-details.component';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {ToastrModule} from 'ngx-toastr';
import {LoggerService, NotificationService, ProfileApiService} from '@lc-services/*';
import {InventoryService} from '../../services/inventory.service';
import {InventoryApiService} from '../../services/inventory-api.service';
import {HttpTestModule, NavigationTestModule} from '@lc-test-modules';
import {FormsModule} from '@angular/forms';
import {InvRecord} from '../../models/inv-record.model';
import {InvItemLocation} from '../../models/inv-item-location.model';

describe('InvPlanningDetailsComponent', () => {
  let component: InvPlanningDetailsComponent;
  let fixture: ComponentFixture<InvPlanningDetailsComponent>;
  let logger: LoggerService;
  let inventoryService: InventoryService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [FormsModule, HttpTestModule.forRoot(), ToastrModule.forRoot(), NavigationTestModule.forRoot()],
      declarations: [InvPlanningDetailsComponent],
      providers: [
        LoggerService,
        NotificationService,
        ProfileApiService,
        InventoryService,
        InventoryApiService,
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    })
      .compileComponents().then(() => {
      inventoryService = TestBed.inject(InventoryService);
      spyOn(inventoryService, 'getSelectedInventoryRecord').and.returnValue(new InvRecord());
      inventoryService.selectedInventoryRecord.itemLocations = [new InvItemLocation()];
    });

    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(InvPlanningDetailsComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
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
