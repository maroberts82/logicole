import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {ToastrModule} from 'ngx-toastr';
import {HttpTestModule} from '@lc-test-modules';
import {FormsModule} from '@angular/forms';
import {LoggerService, NotificationService, ProfileApiService} from '@lc-services/*';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {InvRecInfoComponent} from './inv-rec-info.component';
import {InventoryService} from '../../services/inventory.service';
import {InvRecord} from '../../models/inv-record.model';
import {PipesModule} from '../../../../pipes/pipes.module';
import {InventoryServiceMock} from '../../services/inventory.service.mock';

/*export class InventoryServiceMock {

  constructor() {
  }

  public getSelectedInventoryRecord(): InvRecord {
    return new InvRecord();
  }

  public setSelectedInventoryRecord(rec: InvRecord): void {
  }

  public getInventoryRecord(id: number): Observable<InvRecord> {
    return of(new InvRecord());
  }
}*/

describe('InvRecInfoComponent', () => {
  let component: InvRecInfoComponent;
  let fixture: ComponentFixture<InvRecInfoComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [FormsModule, PipesModule, HttpTestModule.forRoot(), ToastrModule.forRoot()],
      declarations: [InvRecInfoComponent],
      providers: [LoggerService, NotificationService, ProfileApiService,
        {provide: InventoryService, useClass: InventoryServiceMock}
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA],
    })
      .compileComponents();

    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(InvRecInfoComponent);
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
