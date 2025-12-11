import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {Observable, of} from 'rxjs';
import {ToastrModule} from 'ngx-toastr';
import {HttpTestModule} from '@lc-test-modules';
import {FormsModule} from '@angular/forms';
import {LoggerService, NotificationService, ProfileApiService} from '@lc-services/*';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {InvRecAccountabilityInfoComponent} from './inv-rec-accountability-info.component';
import {InventoryService} from '../../services/inventory.service';
import {InvRecord} from '../../models/inv-record.model';
import {PipesModule} from '../../../../pipes/pipes.module';
import {InventoryServiceMock} from '../../services/inventory.service.mock';

describe('InvRecAccountabilityInfoComponent', () => {
  let component: InvRecAccountabilityInfoComponent;
  let fixture: ComponentFixture<InvRecAccountabilityInfoComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [FormsModule, PipesModule, HttpTestModule.forRoot(), ToastrModule.forRoot()],
      declarations: [InvRecAccountabilityInfoComponent],
      providers: [LoggerService, NotificationService, ProfileApiService,
        {provide: InventoryService, useClass: InventoryServiceMock}
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA],
    })
      .compileComponents();

    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(InvRecAccountabilityInfoComponent);
    component = fixture.componentInstance;
    component.inventoryService.selectedInventoryRecord = new InvRecord();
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
