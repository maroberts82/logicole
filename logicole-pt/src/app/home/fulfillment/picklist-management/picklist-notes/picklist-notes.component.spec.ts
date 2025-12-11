import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {NavigationTestModule} from '@lc-test-modules';
import {LoggerService, NotificationService, StateNavigationService} from '@lc-services/*';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {PicklistNotesComponent} from './picklist-notes.component';
import {NotificationServiceMock} from '../../../../services/core/notification.service.mock';
import {CurrencyPipe} from '@angular/common';
import {PicklistManagementService} from '../services/picklist-management.service';
import {InventoryApiService} from '../../../inventory/services/inventory-api.service';
import {InventoryApiServiceMock} from '../../../inventory/services/inventory-api.service.mock';
import {InventoryService} from '../../../inventory/services/inventory.service';
import {InventoryServiceMock} from '../../../inventory/services/inventory.service.mock';
import {StateNavigationServiceMock} from '../../../../services/state-navigation.service.mock';

describe('InvRecDetailsNotesComponent', () => {
  let component: PicklistNotesComponent;
  let fixture: ComponentFixture<PicklistNotesComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [NavigationTestModule.forRoot()],
      declarations: [PicklistNotesComponent],
      providers: [LoggerService, CurrencyPipe,
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: PicklistManagementService, useClass: PicklistManagementService},
        {provide: InventoryApiService, useClass: InventoryApiServiceMock},
        {provide: InventoryService, useClass: InventoryServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        ]
    })
      .compileComponents();

    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(PicklistNotesComponent);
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
