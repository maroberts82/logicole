import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {ToastrModule} from 'ngx-toastr';
import {HttpTestModule} from '@lc-test-modules';

import {FormsModule} from '@angular/forms';
import {InvAuditsService} from '../services/inv-audits.service';
import {InvAudit} from '../models/inv-audit.model';
import {InvAuditPocInfoComponent} from './inv-audit-poc-info.component';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {LoggerService, NotificationService, ProfileApiService} from '@lc-services/*';

export class InvAuditsServiceMock {

  public selectedAudit: InvAudit = new InvAudit();

  constructor() {
  }

  public getSelectedAudit(): InvAudit {
    return new InvAudit();
  }

  public saveAuditPOCInfo() {
  }
}

describe('InvAuditPocInfoComponent', () => {
  let component: InvAuditPocInfoComponent;
  let fixture: ComponentFixture<InvAuditPocInfoComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [FormsModule, HttpTestModule.forRoot(), ToastrModule.forRoot()],
      declarations: [InvAuditPocInfoComponent],
      providers: [LoggerService, NotificationService, ProfileApiService,
        {provide: InvAuditsService, useClass: InvAuditsServiceMock, useValue: {}},
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    })
      .compileComponents();

    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(InvAuditPocInfoComponent);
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
