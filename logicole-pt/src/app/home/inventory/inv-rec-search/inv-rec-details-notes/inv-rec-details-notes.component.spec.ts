import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {NavigationTestModule} from '@lc-test-modules';
import {LoggerService, NotificationService} from '@lc-services/*';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {InvRecDetailsNotesComponent} from './inv-rec-details-notes.component';
import {InventoryService} from '../../services/inventory.service';
import {InventoryServiceMock} from '../../services/inventory.service.mock';
import {InventoryApiService} from '../../services/inventory-api.service';
import {InventoryApiServiceMock} from '../../services/inventory-api.service.mock';
import {NotificationServiceMock} from '../../../../services/core/notification.service.mock';
import {CurrencyPipe} from '@angular/common';

describe('InvRecDetailsNotesComponent', () => {
  let component: InvRecDetailsNotesComponent;
  let fixture: ComponentFixture<InvRecDetailsNotesComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [NavigationTestModule.forRoot()],
      declarations: [InvRecDetailsNotesComponent],
      providers: [LoggerService, CurrencyPipe,
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: InventoryService, useClass: InventoryServiceMock},
        {provide: InventoryApiService, useClass: InventoryApiServiceMock}
        ]
    })
      .compileComponents();

    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(InvRecDetailsNotesComponent);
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
