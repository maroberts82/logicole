import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {ToastrModule} from 'ngx-toastr';
import {HttpTestModule, NavigationTestModule} from '@lc-test-modules';
import {FormsModule} from '@angular/forms';
import {BsDatepickerModule} from 'ngx-bootstrap/datepicker';
import {InvAuditsService} from '../services/inv-audits.service';
import {InvAudit} from '../models/inv-audit.model';
import {LoggerService, NotificationService, ProfileApiService} from '@lc-services/*';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {InvAuditScheduledCreateComponent} from './inv-audit-scheduled-create.component';
import {of} from 'rxjs';
import {InventorySystem} from '../../models/inv-system.model';

export class InvAuditsServiceMock {
  constructor() {
  }

  public createSchedule() {
    return of(new InvAudit());
  }

  public getCurrentInventoryOwner() {
    return new InventorySystem();
  }

  public getSelectedAudit(): InvAudit {
    return new InvAudit();
  }

  public setSelectedAudit(audit: InvAudit): void {
  }
}

describe('InvAuditScheduledCreateComponent', () => {
  let component: InvAuditScheduledCreateComponent;
  let fixture: ComponentFixture<InvAuditScheduledCreateComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule,
        NavigationTestModule.forRoot(),
        HttpTestModule.forRoot(),
        BsDatepickerModule.forRoot(),
        ToastrModule.forRoot()
      ],
      declarations: [InvAuditScheduledCreateComponent],
      providers: [LoggerService, NotificationService, ProfileApiService,
        {provide: InvAuditsService, useClass: InvAuditsServiceMock},
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    })
      .compileComponents();

    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(InvAuditScheduledCreateComponent);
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
