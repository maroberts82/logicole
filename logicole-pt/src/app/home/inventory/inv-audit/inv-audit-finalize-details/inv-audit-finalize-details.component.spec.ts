import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {ToastrModule} from 'ngx-toastr';
import {HttpTestModule, NavigationTestModule} from '@lc-test-modules';
import {InvAuditsService} from '../services/inv-audits.service';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {LoggerService, StateNavigationService} from '@lc-services/*';
import {InvAuditFinalizeDetailsComponent} from './inv-audit-finalize-details.component';
import {StateService} from '@uirouter/angular';
import {UIRouter} from '@uirouter/core';
import {InvAuditCount} from '../models/inv-audit-count.model';
import {Observable, of} from 'rxjs';
import {InvAudit} from '../models/inv-audit.model';

export class InvAuditsServiceMock {

  public selectedAudit: InvAudit;

  constructor() {
    this.selectedAudit = new InvAudit();
    this.selectedAudit.controlNumber = 'Test';
    this.selectedAudit.auditTypeRef.name = 'Test';
  }

  public getFinalizeListByAudit(id): Observable<InvAuditCount[]> {
    return of([]);
  }

  public getSelectedAudit(): InvAudit {
    return this.selectedAudit;
  }
}

describe('InvAuditFinalizeDetailsComponent', () => {
  let component: InvAuditFinalizeDetailsComponent;
  let fixture: ComponentFixture<InvAuditFinalizeDetailsComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        HttpTestModule.forRoot(),
        NavigationTestModule.forRoot(),
        ToastrModule.forRoot(),
      ],
      declarations: [InvAuditFinalizeDetailsComponent],
      providers: [
        StateNavigationService,
        {provide: InvAuditsService, useClass: InvAuditsServiceMock},
        {
          provide: StateService, useClass: class {
            public mockStateService = new StateService(new UIRouter());
          }
        },
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    })
      .compileComponents();

    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(InvAuditFinalizeDetailsComponent);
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
