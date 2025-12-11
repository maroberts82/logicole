import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {ToastrModule} from 'ngx-toastr';
import {HttpTestModule} from '@lc-test-modules';
import {FormsModule} from '@angular/forms';
import {InvAuditsService} from '../services/inv-audits.service';
import {InvAuditSelectedStorageAreasComponent} from './inv-audit-selected-storage-areas.component';
import {LoggerService, NotificationService, ProfileApiService} from '@lc-services/*';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {InventoryService} from '../../services/inventory.service';
import {InventoryApiService} from '../../services/inventory-api.service';
import {InvAudit} from '../models/inv-audit.model';
import {of} from 'rxjs';
import {InventorySystem} from '../../models/inv-system.model';

export class InvAuditsServiceMock {
  public selectedAudit: InvAudit = new InvAudit();

  constructor() {
  }

  public getCurrentInventoryOwner() {
    return new InventorySystem();
  }

  public getStorageAreasByOrgId(orgId: string) {
    return of([]);
  }

  public saveAuditScopeInfo() {

  }
}

describe('InvAuditSelectedStorageAreasComponent', () => {
  let component: InvAuditSelectedStorageAreasComponent;
  let fixture: ComponentFixture<InvAuditSelectedStorageAreasComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [FormsModule, HttpTestModule.forRoot(), ToastrModule.forRoot()],
      declarations: [InvAuditSelectedStorageAreasComponent],
      providers: [
        LoggerService,
        NotificationService,
        ProfileApiService,
        {provide: InvAuditsService, useClass: InvAuditsServiceMock, useValue: {}},
        InventoryService,
        InventoryApiService,
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    })
      .compileComponents();

    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(InvAuditSelectedStorageAreasComponent);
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
